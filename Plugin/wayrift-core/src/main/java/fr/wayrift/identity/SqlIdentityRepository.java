package fr.wayrift.identity;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

public final class SqlIdentityRepository {
    private final DataSource dataSource;

    public SqlIdentityRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void initialize() throws SQLException {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_identity_schema (id INT PRIMARY KEY, version INT NOT NULL)");
            statement.executeUpdate("INSERT INTO wayrift_identity_schema (id, version) VALUES (1, 1) ON DUPLICATE KEY UPDATE id = 1");
            try (var result = statement.executeQuery("SELECT version FROM wayrift_identity_schema WHERE id = 1")) {
                if (!result.next() || result.getInt(1) != 1) throw new SQLException("Version du schéma d'identité inconnue.");
            }
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_account (id VARCHAR(36) PRIMARY KEY)");
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_character (
                        account_id VARCHAR(36) PRIMARY KEY, id VARCHAR(36) NOT NULL UNIQUE,
                        rp_name VARCHAR(96) NOT NULL, name_key VARCHAR(96) NOT NULL UNIQUE,
                        oath_accepted_at BIGINT NOT NULL,
                        FOREIGN KEY (account_id) REFERENCES wayrift_account(id)
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_identity_reset (
                        character_id VARCHAR(36) PRIMARY KEY,
                        FOREIGN KEY (character_id) REFERENCES wayrift_character(id) ON DELETE CASCADE
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_character_name (
                        character_id VARCHAR(36) PRIMARY KEY, given_name VARCHAR(96) NOT NULL, family_name VARCHAR(96) NOT NULL,
                        FOREIGN KEY (character_id) REFERENCES wayrift_character(id) ON DELETE CASCADE
                    )
                    """);
        }
    }

    public Optional<CharacterIdentity> login(UUID accountId) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            ensureAccount(connection, accountId);
            return find(connection, accountId);
        }
    }

    public Optional<CharacterIdentity> find(UUID accountId) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            return find(connection, accountId);
        }
    }

    public CharacterIdentity create(UUID accountId, String proposedName, Instant acceptedAt) throws SQLException {
        return saveIdentity(accountId, CharacterNames.validate(proposedName), null, null, acceptedAt);
    }

    public CharacterIdentity create(UUID accountId, String givenName, String familyName, Instant acceptedAt) throws SQLException {
        String given = CharacterNames.part(givenName);
        String family = CharacterNames.part(familyName);
        return saveIdentity(accountId, CharacterNames.validate(given + " " + family), given, family, acceptedAt);
    }

    private CharacterIdentity saveIdentity(UUID accountId, String name, String given, String family, Instant acceptedAt) throws SQLException {
        // The legacy unique column remains compatible with existing databases.
        String key = UUID.randomUUID().toString();
        try (var connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (var lock = connection.createStatement();
                     var result = lock.executeQuery("SELECT version FROM wayrift_identity_schema WHERE id = 1 FOR UPDATE")) {
                    if (!result.next() || result.getInt(1) != 1) throw new SQLException("Schéma d'identité indisponible.");
                }
                var existing = find(connection, accountId);
                if (existing.isPresent() && !existing.orElseThrow().identityRequired()) {
                    throw new IllegalArgumentException("Ton compte possède déjà un personnage actif.");
                }
                UUID character = existing.map(CharacterIdentity::characterId).orElseGet(UUID::randomUUID);
                var identity = new CharacterIdentity(accountId, character, name, Instant.ofEpochMilli(acceptedAt.toEpochMilli()),
                        false, given, family);
                if (existing.isPresent()) replaceIdentity(connection, identity, key);
                else {
                    ensureAccount(connection, accountId);
                    insertIdentity(connection, identity, key);
                }
                saveParts(connection, identity);
                connection.commit();
                return identity;
            } catch (SQLException | RuntimeException error) {
                try { connection.rollback(); }
                catch (SQLException rollbackError) { error.addSuppressed(rollbackError); }
                throw error;
            }
        }
    }

    private static void saveParts(Connection connection, CharacterIdentity identity) throws SQLException {
        try (var delete = connection.prepareStatement("DELETE FROM wayrift_character_name WHERE character_id = ?")) {
            delete.setString(1, identity.characterId().toString());
            delete.executeUpdate();
        }
        if (identity.givenName() == null) return;
        try (var insert = connection.prepareStatement("INSERT INTO wayrift_character_name (character_id, given_name, family_name) VALUES (?, ?, ?)")) {
            insert.setString(1, identity.characterId().toString());
            insert.setString(2, identity.givenName());
            insert.setString(3, identity.familyName());
            insert.executeUpdate();
        }
    }

    private static void replaceIdentity(Connection connection, CharacterIdentity identity, String key) throws SQLException {
        try (var delete = connection.prepareStatement("DELETE FROM wayrift_identity_reset WHERE character_id = ?")) {
            delete.setString(1, identity.characterId().toString());
            if (delete.executeUpdate() != 1) throw new SQLException("La demande de recréation d’identité a changé.");
        }
        try (var update = connection.prepareStatement("""
                UPDATE wayrift_character SET rp_name = ?, name_key = ?, oath_accepted_at = ? WHERE account_id = ? AND id = ?
                """)) {
            update.setString(1, identity.name());
            update.setString(2, key);
            update.setLong(3, identity.oathAcceptedAt().toEpochMilli());
            update.setString(4, identity.accountId().toString());
            update.setString(5, identity.characterId().toString());
            if (update.executeUpdate() != 1) throw new SQLException("Le personnage à recréer a changé.");
        }
    }

    private static void insertIdentity(Connection connection, CharacterIdentity identity, String key) throws SQLException {
        try (var insert = connection.prepareStatement("INSERT INTO wayrift_character (account_id, id, rp_name, name_key, oath_accepted_at) VALUES (?, ?, ?, ?, ?)")) {
            insert.setString(1, identity.accountId().toString());
            insert.setString(2, identity.characterId().toString());
            insert.setString(3, identity.name());
            insert.setString(4, key);
            insert.setLong(5, identity.oathAcceptedAt().toEpochMilli());
            insert.executeUpdate();
        }
    }

    private static void ensureAccount(Connection connection, UUID accountId) throws SQLException {
        try (var statement = connection.prepareStatement("INSERT INTO wayrift_account (id) VALUES (?) ON DUPLICATE KEY UPDATE id = id")) {
            statement.setString(1, accountId.toString());
            statement.executeUpdate();
        }
    }

    private static Optional<CharacterIdentity> find(Connection connection, UUID accountId) throws SQLException {
        try (var statement = connection.prepareStatement("""
                SELECT c.id, c.rp_name, c.oath_accepted_at, r.character_id, n.given_name, n.family_name
                FROM wayrift_character c LEFT JOIN wayrift_identity_reset r ON r.character_id = c.id
                LEFT JOIN wayrift_character_name n ON n.character_id = c.id WHERE c.account_id = ?
                """)) {
            statement.setString(1, accountId.toString());
            try (var result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                UUID character = UUID.fromString(result.getString(1));
                if (result.getString(4) != null) return Optional.of(new CharacterIdentity(accountId, character, "", null, true));
                return Optional.of(new CharacterIdentity(accountId, character, result.getString(2), Instant.ofEpochMilli(result.getLong(3)),
                        false, result.getString(5), result.getString(6)));
            }
        }
    }
}
