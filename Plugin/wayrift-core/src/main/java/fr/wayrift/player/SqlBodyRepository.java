package fr.wayrift.player;

import fr.wayrift.player.SqlComaRepository.Coma;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

public final class SqlBodyRepository {
    public record Slot(int index, byte[] payload) {}
    public record Receipt(UUID id, byte[] payload) {}
    private final DataSource source;

    public SqlBodyRepository(DataSource source) { this.source = source; }

    public void initialize() throws SQLException {
        try (var connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_body (episode VARCHAR(36) PRIMARY KEY)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_body_item (episode VARCHAR(36) NOT NULL, slot_index INT NOT NULL, payload LONGBLOB NOT NULL, PRIMARY KEY (episode, slot_index))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_loot_receipt (id VARCHAR(36) PRIMARY KEY, recipient VARCHAR(36) NOT NULL, payload LONGBLOB NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_racket (episode VARCHAR(36) NOT NULL, actor VARCHAR(36) NOT NULL, victim VARCHAR(36) NOT NULL, started BIGINT NOT NULL, takes INT NOT NULL, PRIMARY KEY (episode, actor, started))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_racket_guard (id INT PRIMARY KEY)");
            statement.executeUpdate("INSERT INTO wayrift_racket_guard (id) VALUES (1) ON DUPLICATE KEY UPDATE id = 1");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_live_racket (character_id VARCHAR(36) PRIMARY KEY, receipt_id VARCHAR(36) NOT NULL, slot_index INT NOT NULL, remainder LONGBLOB)");
        }
    }

    public boolean capture(Coma coma, List<Slot> slots) throws SQLException {
        return transaction(connection -> {
            if (!lockDown(connection, coma)) return false;
            if (exists(connection, coma.episode())) return true;
            try (var insert = connection.prepareStatement("INSERT INTO wayrift_body (episode) VALUES (?)")) {
                insert.setString(1, coma.episode().toString());
                insert.executeUpdate();
            }
            try (var insert = connection.prepareStatement("INSERT INTO wayrift_body_item (episode, slot_index, payload) VALUES (?, ?, ?)")) {
                for (Slot slot : slots) {
                    insert.setString(1, coma.episode().toString());
                    insert.setInt(2, slot.index());
                    insert.setBytes(3, slot.payload());
                    insert.addBatch();
                }
                insert.executeBatch();
            }
            return true;
        });
    }

    public Optional<List<Slot>> contents(UUID episode) throws SQLException {
        try (var connection = source.getConnection()) {
            if (!exists(connection, episode)) return Optional.empty();
            var slots = new ArrayList<Slot>();
            try (var query = connection.prepareStatement("SELECT slot_index, payload FROM wayrift_body_item WHERE episode = ? ORDER BY slot_index")) {
                query.setString(1, episode.toString());
                try (var rows = query.executeQuery()) {
                    while (rows.next()) slots.add(new Slot(rows.getInt(1), rows.getBytes(2)));
                }
            }
            return Optional.of(List.copyOf(slots));
        }
    }

    public Optional<Receipt> take(Coma coma, UUID actorAccount, UUID victimAccount, UUID recipient,
            int slot, byte[] expected, byte[] taken, byte[] remainder, Instant now) throws SQLException {
        return take(coma.episode(), actorAccount, victimAccount, recipient, coma.characterId(), 3, taken, now,
                (connection, receipt) -> changeBody(connection, coma, slot, expected, remainder));
    }

    public Optional<Receipt> takeLive(UUID attempt, Coma coma, UUID actorAccount, UUID victimAccount,
            UUID recipient, UUID victimCharacter, Slot remainder, byte[] taken, Instant now) throws SQLException {
        return take(attempt, actorAccount, victimAccount, recipient, victimCharacter, coma == null ? 4 : 3, taken, now,
                (connection, receipt) -> {
                    if (coma != null && (!lockDown(connection, coma) || exists(connection, coma.episode()))) return false;
                    if (coma == null) {
                        try (var query = connection.prepareStatement("SELECT 1 FROM wayrift_coma WHERE character_id = ?")) {
                            query.setString(1, victimCharacter.toString());
                            try (var result = query.executeQuery()) { if (result.next()) return false; }
                        }
                    }
                    saveRecovery(connection, victimCharacter, receipt, remainder);
                    return true;
                });
    }

    public record Recovery(UUID receipt, Slot remainder) {}

    public static void saveRecovery(Connection connection, UUID character, UUID operation, Slot remainder) throws SQLException {
        try (var insert = connection.prepareStatement("""
                INSERT INTO wayrift_live_racket (character_id, receipt_id, slot_index, remainder) VALUES (?, ?, ?, ?)
                """)) {
            insert.setString(1, character.toString());
            insert.setString(2, operation.toString());
            insert.setInt(3, remainder.index());
            insert.setBytes(4, remainder.payload());
            insert.executeUpdate();
        }
    }

    public Optional<Recovery> recovery(UUID character) throws SQLException {
        try (var connection = source.getConnection();
             var query = connection.prepareStatement("SELECT receipt_id, slot_index, remainder FROM wayrift_live_racket WHERE character_id = ?")) {
            query.setString(1, character.toString());
            try (var result = query.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.of(new Recovery(UUID.fromString(result.getString(1)), new Slot(result.getInt(2), result.getBytes(3))));
            }
        }
    }

    public void liveRestored(UUID character, UUID receipt) throws SQLException {
        try (var connection = source.getConnection();
             var delete = connection.prepareStatement("DELETE FROM wayrift_live_racket WHERE character_id = ? AND receipt_id = ?")) {
            delete.setString(1, character.toString());
            delete.setString(2, receipt.toString());
            delete.executeUpdate();
        }
    }

    private Optional<Receipt> take(UUID attempt, UUID actorAccount, UUID victimAccount, UUID recipient,
            UUID victimCharacter, int limit, byte[] taken, Instant now, Mutation mutation) throws SQLException {
        if (actorAccount.equals(victimAccount) || recipient.equals(victimCharacter)) throw new IllegalArgumentException("La cible doit être un autre joueur.");
        return transaction(connection -> {
            try (var lock = connection.createStatement();
                 var row = lock.executeQuery("SELECT id FROM wayrift_racket_guard WHERE id = 1 FOR UPDATE")) {
                if (!row.next()) throw new SQLException("Verrou de racket indisponible.");
            }
            long cutoff = now.minusSeconds(900).toEpochMilli();
            Long started = null;
            try (var query = connection.prepareStatement("""
                    SELECT episode, actor, victim, started, takes FROM wayrift_racket
                    WHERE episode = ? OR (started > ? AND (actor = ? OR victim = ?))
                    """)) {
                query.setString(1, attempt.toString());
                query.setLong(2, cutoff);
                query.setString(3, actorAccount.toString());
                query.setString(4, victimAccount.toString());
                var thieves = new java.util.HashSet<String>();
                int previousTakes = 0;
                try (var rows = query.executeQuery()) {
                    while (rows.next()) {
                        if (!rows.getString(1).equals(attempt.toString())) {
                            throw new IllegalStateException("Racket indisponible : délai de 15 minutes ou limite de prises.");
                        }
                        String thief = rows.getString(2);
                        thieves.add(thief);
                        if (thief.equals(actorAccount.toString())) {
                            previousTakes += rows.getInt(5);
                            started = rows.getLong(4);
                        }
                    }
                }
                if (previousTakes >= limit || (started == null && thieves.size() >= 3)) {
                    throw new IllegalStateException("Racket indisponible : limite de prises ou de voleurs.");
                }
            }
            var receipt = new Receipt(UUID.randomUUID(), taken);
            if (!mutation.apply(connection, receipt.id())) return Optional.empty();
            if (started == null) {
                try (var insert = connection.prepareStatement("INSERT INTO wayrift_racket (episode, actor, victim, started, takes) VALUES (?, ?, ?, ?, 1)")) {
                    insert.setString(1, attempt.toString());
                    insert.setString(2, actorAccount.toString());
                    insert.setString(3, victimAccount.toString());
                    insert.setLong(4, now.toEpochMilli());
                    insert.executeUpdate();
                }
            } else {
                try (var update = connection.prepareStatement("UPDATE wayrift_racket SET takes = takes + 1 WHERE episode = ? AND actor = ? AND started = ?")) {
                    update.setString(1, attempt.toString());
                    update.setString(2, actorAccount.toString());
                    update.setLong(3, started);
                    update.executeUpdate();
                }
            }
            try (var insert = connection.prepareStatement("INSERT INTO wayrift_loot_receipt (id, recipient, payload) VALUES (?, ?, ?)")) {
                insert.setString(1, receipt.id().toString());
                insert.setString(2, recipient.toString());
                insert.setBytes(3, taken);
                insert.executeUpdate();
            }
            return Optional.of(receipt);
        });
    }

    private static boolean changeBody(Connection connection, Coma coma, int slot, byte[] expected, byte[] remainder) throws SQLException {
        if (!lockDown(connection, coma)) return false;
        try (var query = connection.prepareStatement("SELECT payload FROM wayrift_body_item WHERE episode = ? AND slot_index = ?")) {
            query.setString(1, coma.episode().toString());
            query.setInt(2, slot);
            try (var rows = query.executeQuery()) {
                if (!rows.next() || !java.util.Arrays.equals(expected, rows.getBytes(1))) return false;
            }
        }
        String sql = remainder == null ? "DELETE FROM wayrift_body_item WHERE episode = ? AND slot_index = ?"
                : "UPDATE wayrift_body_item SET payload = ? WHERE episode = ? AND slot_index = ?";
        try (var change = connection.prepareStatement(sql)) {
            int parameter = 1;
            if (remainder != null) change.setBytes(parameter++, remainder);
            change.setString(parameter++, coma.episode().toString());
            change.setInt(parameter, slot);
            return change.executeUpdate() == 1;
        }
    }

    public List<Receipt> pending(UUID recipient) throws SQLException {
        try (var connection = source.getConnection();
             var query = connection.prepareStatement("SELECT id, payload FROM wayrift_loot_receipt WHERE recipient = ? ORDER BY id")) {
            query.setString(1, recipient.toString());
            try (var rows = query.executeQuery()) {
                var result = new ArrayList<Receipt>();
                while (rows.next()) result.add(new Receipt(UUID.fromString(rows.getString(1)), rows.getBytes(2)));
                return result;
            }
        }
    }

    public void acknowledge(UUID recipient, UUID receipt) throws SQLException {
        try (var connection = source.getConnection();
             var delete = connection.prepareStatement("DELETE FROM wayrift_loot_receipt WHERE recipient = ? AND id = ?")) {
            delete.setString(1, recipient.toString());
            delete.setString(2, receipt.toString());
            delete.executeUpdate();
        }
    }

    public void restoreComplete(UUID episode) throws SQLException {
        transaction(connection -> {
            for (String table : List.of("wayrift_body_item", "wayrift_body")) {
                try (var delete = connection.prepareStatement("DELETE FROM " + table + " WHERE episode = ?")) {
                    delete.setString(1, episode.toString());
                    delete.executeUpdate();
                }
            }
            return null;
        });
    }

    private static boolean exists(Connection connection, UUID episode) throws SQLException {
        try (var query = connection.prepareStatement("SELECT 1 FROM wayrift_body WHERE episode = ?")) {
            query.setString(1, episode.toString());
            try (var rows = query.executeQuery()) { return rows.next(); }
        }
    }

    private static boolean lockDown(Connection connection, Coma coma) throws SQLException {
        try (var query = connection.prepareStatement("SELECT episode, revived FROM wayrift_coma WHERE character_id = ? FOR UPDATE")) {
            query.setString(1, coma.characterId().toString());
            try (var rows = query.executeQuery()) {
                return rows.next() && rows.getString(1).equals(coma.episode().toString()) && !rows.getBoolean(2);
            }
        }
    }

    private <Result> Result transaction(Work<Result> work) throws SQLException {
        try (var connection = source.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Result result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException error) {
                try { connection.rollback(); }
                catch (SQLException rollbackError) { error.addSuppressed(rollbackError); }
                throw error;
            }
        }
    }

    @FunctionalInterface private interface Work<Result> { Result run(Connection connection) throws SQLException; }
    @FunctionalInterface private interface Mutation { boolean apply(Connection connection, UUID receipt) throws SQLException; }
}
