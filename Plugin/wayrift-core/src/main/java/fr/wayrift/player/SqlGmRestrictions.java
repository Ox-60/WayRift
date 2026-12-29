package fr.wayrift.player;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;

public final class SqlGmRestrictions {
    private final DataSource source;

    public SqlGmRestrictions(DataSource source) {
        this.source = source;
    }

    public void initialize() throws SQLException {
        try (var connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_gm_event (id VARCHAR(40) PRIMARY KEY)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_gm_member (event_id VARCHAR(40) NOT NULL, gm_id VARCHAR(36) NOT NULL, PRIMARY KEY (event_id, gm_id))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_gm_block (event_id VARCHAR(40) NOT NULL, character_id VARCHAR(36) NOT NULL, expires_at BIGINT NOT NULL, PRIMARY KEY (event_id, character_id))");
        }
    }

    public void join(String event, UUID gm) throws SQLException {
        transaction(connection -> {
            update(connection, "INSERT INTO wayrift_gm_event (id) VALUES (?) ON DUPLICATE KEY UPDATE id = id", event);
            update(connection, "INSERT INTO wayrift_gm_member (event_id, gm_id) VALUES (?, ?) ON DUPLICATE KEY UPDATE gm_id = gm_id", event, gm.toString());
        });
    }

    public void leave(String event, UUID gm) throws SQLException {
        transaction(connection -> {
            update(connection, "DELETE FROM wayrift_gm_member WHERE event_id = ? AND gm_id = ?", event, gm.toString());
            releaseEmpty(connection);
        });
    }

    public void disconnected(UUID gm) throws SQLException {
        transaction(connection -> {
            update(connection, "DELETE FROM wayrift_gm_member WHERE gm_id = ?", gm.toString());
            releaseEmpty(connection);
        });
    }

    public void pruneAbsent(Set<UUID> online) throws SQLException {
        transaction(connection -> {
            var absent = new java.util.HashSet<UUID>();
            try (var statement = connection.createStatement(); var result = statement.executeQuery("SELECT DISTINCT gm_id FROM wayrift_gm_member")) {
                while (result.next()) {
                    UUID gm = UUID.fromString(result.getString(1));
                    if (!online.contains(gm)) absent.add(gm);
                }
            }
            for (UUID gm : absent) update(connection, "DELETE FROM wayrift_gm_member WHERE gm_id = ?", gm.toString());
            releaseEmpty(connection);
        });
    }

    public void block(String event, UUID gm, UUID character, Instant expiry) throws SQLException {
        transaction(connection -> {
            requireMember(connection, event, gm);
            update(connection, "DELETE FROM wayrift_gm_block WHERE event_id = ? AND character_id = ?", event, character.toString());
            try (var statement = connection.prepareStatement("INSERT INTO wayrift_gm_block (event_id, character_id, expires_at) VALUES (?, ?, ?)")) {
                statement.setString(1, event);
                statement.setString(2, character.toString());
                statement.setLong(3, expiry.toEpochMilli());
                statement.executeUpdate();
            }
        });
    }

    public void unblock(String event, UUID gm, UUID character) throws SQLException {
        transaction(connection -> {
            requireMember(connection, event, gm);
            if (character == null) update(connection, "DELETE FROM wayrift_gm_block WHERE event_id = ?", event);
            else update(connection, "DELETE FROM wayrift_gm_block WHERE event_id = ? AND character_id = ?", event, character.toString());
        });
    }

    static boolean blocked(Connection connection, UUID character, Instant now) throws SQLException {
        try (var statement = connection.prepareStatement("""
                SELECT 1 FROM wayrift_gm_block b WHERE b.character_id = ? AND b.expires_at > ?
                AND EXISTS (SELECT 1 FROM wayrift_gm_member m WHERE m.event_id = b.event_id)
                """)) {
            statement.setString(1, character.toString());
            statement.setLong(2, now.toEpochMilli());
            try (var result = statement.executeQuery()) { return result.next(); }
        }
    }

    private static void requireMember(Connection connection, String event, UUID gm) throws SQLException {
        try (var statement = connection.prepareStatement("SELECT 1 FROM wayrift_gm_member WHERE event_id = ? AND gm_id = ?")) {
            statement.setString(1, event);
            statement.setString(2, gm.toString());
            try (var result = statement.executeQuery()) {
                if (!result.next()) throw new IllegalStateException("Inscris-toi à cet événement GM avant cette action.");
            }
        }
    }

    private static void releaseEmpty(Connection connection) throws SQLException {
        update(connection, "DELETE FROM wayrift_gm_block WHERE event_id NOT IN (SELECT event_id FROM wayrift_gm_member)");
    }

    private static void update(Connection connection, String sql, String... values) throws SQLException {
        try (var statement = connection.prepareStatement(sql)) {
            for (int index = 0; index < values.length; index++) statement.setString(index + 1, values[index]);
            statement.executeUpdate();
        }
    }

    private void transaction(Work work) throws SQLException {
        try (var connection = source.getConnection()) {
            connection.setAutoCommit(false);
            try {
                work.run(connection);
                connection.commit();
            } catch (SQLException | RuntimeException error) {
                try { connection.rollback(); }
                catch (SQLException rollbackError) { error.addSuppressed(rollbackError); }
                throw error;
            }
        }
    }

    @FunctionalInterface private interface Work { void run(Connection connection) throws SQLException; }
}
