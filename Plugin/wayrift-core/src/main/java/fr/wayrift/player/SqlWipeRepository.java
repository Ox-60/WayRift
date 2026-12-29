package fr.wayrift.player;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

public final class SqlWipeRepository {
    public enum Scope {
        FULL, INVENTORY, GROUPS, IDENTITY;
        public boolean inventory() { return this == FULL || this == INVENTORY; }
        public boolean groups() { return this == FULL || this == GROUPS; }
    }

    public record Job(UUID id, UUID account, UUID character, Scope scope, boolean prepared) {}
    public record InventoryWipe(UUID id, Scope scope) {}
    private final DataSource source;

    private final boolean gmEventsEnabled;

    public SqlWipeRepository(DataSource source) { this(source, true); }

    public SqlWipeRepository(DataSource source, boolean gmEventsEnabled) {
        this.source = source;
        this.gmEventsEnabled = gmEventsEnabled;
    }

    public void initialize() throws SQLException {
        try (var connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_wipe (
                        id VARCHAR(36) PRIMARY KEY, account_id VARCHAR(36) NOT NULL,
                        active_account VARCHAR(36) UNIQUE, character_id VARCHAR(36) NOT NULL,
                        scope VARCHAR(10) NOT NULL, actor VARCHAR(36) NOT NULL, reason VARCHAR(240) NOT NULL,
                        started_at BIGINT NOT NULL, phase VARCHAR(12) NOT NULL, removed_oboles BIGINT NOT NULL
                    )
                    """);
        }
    }

    public static boolean afterFourHours(Instant started, Instant now) {
        return Duration.between(started, now).compareTo(Duration.ofHours(4)) >= 0;
    }

    public boolean eligible(UUID character, UUID episode, Instant now) throws SQLException {
        try (var connection = source.getConnection()) {
            return eligible(connection, character, episode, now);
        }
    }

    private boolean eligible(Connection connection, UUID character, UUID episode, Instant now) throws SQLException {
        try (var statement = connection.prepareStatement("""
                SELECT started_at FROM wayrift_coma WHERE character_id = ? AND episode = ? AND revived = FALSE FOR UPDATE
                """)) {
            statement.setString(1, character.toString());
            statement.setString(2, episode.toString());
            try (var result = statement.executeQuery()) {
                if (!result.next() || !afterFourHours(Instant.ofEpochMilli(result.getLong(1)), now)) return false;
            }
        }
        return !gmEventsEnabled || !SqlGmRestrictions.blocked(connection, character, now);
    }

    public Job begin(UUID account, UUID character, UUID voluntaryEpisode, Scope scope, String actor,
            String reason, Instant now) throws SQLException {
        if (voluntaryEpisode != null && (scope != Scope.FULL || !account.toString().equals(actor))) {
            throw new IllegalArgumentException("Un wipe volontaire efface uniquement son propre personnage.");
        }
        return transaction(connection -> {
            try (var statement = connection.prepareStatement("SELECT id FROM wayrift_character WHERE account_id = ? FOR UPDATE")) {
                statement.setString(1, account.toString());
                try (var result = statement.executeQuery()) {
                    if (!result.next() || !character.toString().equals(result.getString(1))) {
                        throw new IllegalStateException("Le personnage a changé. Relance la demande.");
                    }
                }
            }
            if (find(connection, account).isPresent()) throw new IllegalStateException("Un wipe est déjà en cours.");
            if (scope == Scope.IDENTITY) {
                try (var query = connection.prepareStatement("SELECT 1 FROM wayrift_identity_reset WHERE character_id = ?")) {
                    query.setString(1, character.toString());
                    try (var row = query.executeQuery()) {
                        if (row.next()) throw new IllegalStateException("Ce personnage doit déjà recréer son identité RP.");
                    }
                }
            }
            if (voluntaryEpisode != null && !eligible(connection, character, voluntaryEpisode, now)) {
                throw new IllegalStateException("Wipe indisponible : quatre heures de coma et aucun blocage GM sont nécessaires.");
            }
            UUID id = UUID.randomUUID();
            try (var insert = connection.prepareStatement("""
                    INSERT INTO wayrift_wipe (id, account_id, active_account, character_id, scope, actor, reason, started_at, phase, removed_oboles)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'GROUPS', 0)
                    """)) {
                insert.setString(1, id.toString());
                insert.setString(2, account.toString());
                insert.setString(3, account.toString());
                insert.setString(4, character.toString());
                insert.setString(5, scope.name());
                insert.setString(6, actor);
                insert.setString(7, reason);
                insert.setLong(8, now.toEpochMilli());
                insert.executeUpdate();
            }
            return new Job(id, account, character, scope, false);
        });
    }

    public Optional<Job> pending(UUID account) throws SQLException {
        try (var connection = source.getConnection()) { return find(connection, account); }
    }

    public Optional<InventoryWipe> lastInventoryWipe(UUID account) throws SQLException {
        try (var connection = source.getConnection(); var query = connection.prepareStatement("""
                SELECT id, scope FROM wayrift_wipe
                WHERE account_id = ? AND phase = 'DONE' AND scope IN ('FULL', 'INVENTORY')
                ORDER BY started_at DESC, id DESC LIMIT 1
                """)) {
            query.setString(1, account.toString());
            try (var result = query.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.of(new InventoryWipe(UUID.fromString(result.getString(1)), Scope.valueOf(result.getString(2))));
            }
        }
    }

    private static Optional<Job> find(Connection connection, UUID account) throws SQLException {
        try (var query = connection.prepareStatement("SELECT id, character_id, scope, phase FROM wayrift_wipe WHERE active_account = ?")) {
            query.setString(1, account.toString());
            try (var result = query.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.of(new Job(UUID.fromString(result.getString(1)), account, UUID.fromString(result.getString(2)),
                        Scope.valueOf(result.getString(3)), result.getString(4).equals("PREPARED")));
            }
        }
    }

    public Job prepare(Job job) throws SQLException {
        return transaction(connection -> {
            Job active = require(connection, job);
            if (active.prepared()) return active;
            long removed = 0;
            String character = active.character().toString();
            if (active.scope() == Scope.FULL) {
                try (var query = connection.prepareStatement("SELECT balance FROM wayrift_obol_balance WHERE owner_id = ? FOR UPDATE")) {
                    query.setString(1, character);
                    try (var rows = query.executeQuery()) { if (rows.next()) removed = rows.getLong(1); }
                }
                update(connection, "DELETE FROM wayrift_obol_balance WHERE owner_id = ?", character);
                update(connection, "DELETE FROM wayrift_loot_receipt WHERE recipient = ?", character);
                update(connection, "DELETE FROM wayrift_restraint WHERE character_id = ?", character);
                update(connection, "DELETE FROM wayrift_gm_block WHERE character_id = ?", character);
            }
            if (active.scope().inventory()) {
                update(connection, "DELETE FROM wayrift_live_racket WHERE character_id = ?", character);
                update(connection, "DELETE FROM wayrift_body_item WHERE episode IN (SELECT episode FROM wayrift_coma WHERE character_id = ?)", character);
            }
            if (active.scope() == Scope.FULL) {
                update(connection, "DELETE FROM wayrift_body WHERE episode IN (SELECT episode FROM wayrift_coma WHERE character_id = ?)", character);
                update(connection, "DELETE FROM wayrift_coma WHERE character_id = ?", character);
            }
            try (var statement = connection.prepareStatement("UPDATE wayrift_wipe SET phase = 'PREPARED', removed_oboles = ? WHERE id = ?")) {
                statement.setLong(1, removed);
                statement.setString(2, active.id().toString());
                statement.executeUpdate();
            }
            return new Job(active.id(), active.account(), active.character(), active.scope(), true);
        });
    }

    public void complete(Job job) throws SQLException {
        transaction(connection -> {
            Job active = require(connection, job);
            if (!active.prepared()) throw new SQLException("Wipe non préparé.");
            if (active.scope() == Scope.FULL && update(connection, "DELETE FROM wayrift_character WHERE account_id = ? AND id = ?",
                    active.account().toString(), active.character().toString()) != 1) {
                throw new SQLException("Le personnage à effacer ne correspond plus au journal.");
            }
            if (active.scope() == Scope.IDENTITY) {
                if (update(connection, """
                        INSERT INTO wayrift_identity_reset (character_id)
                        SELECT id FROM wayrift_character WHERE account_id = ? AND id = ?
                        """, active.account().toString(), active.character().toString()) != 1) {
                    throw new SQLException("Le personnage à recréer ne correspond plus au journal.");
                }
            }
            update(connection, "UPDATE wayrift_wipe SET phase = 'DONE', active_account = NULL WHERE id = ?", active.id().toString());
            return null;
        });
    }

    private static Job require(Connection connection, Job job) throws SQLException {
        try (var lock = connection.prepareStatement("SELECT id FROM wayrift_wipe WHERE id = ? AND active_account = ? FOR UPDATE")) {
            lock.setString(1, job.id().toString());
            lock.setString(2, job.account().toString());
            try (var row = lock.executeQuery()) { if (!row.next()) throw new SQLException("Wipe actif introuvable."); }
        }
        return find(connection, job.account()).orElseThrow(() -> new SQLException("Wipe actif introuvable."));
    }

    private static int update(Connection connection, String sql, String... values) throws SQLException {
        try (var statement = connection.prepareStatement(sql)) {
            for (int index = 0; index < values.length; index++) statement.setString(index + 1, values[index]);
            return statement.executeUpdate();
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
}
