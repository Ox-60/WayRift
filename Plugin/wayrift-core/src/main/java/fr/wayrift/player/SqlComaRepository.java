package fr.wayrift.player;

import fr.wayrift.economy.ObolBalances;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

public final class SqlComaRepository {
    public record Coma(UUID characterId, UUID episode, Instant startedAt, boolean revived, Mode reviveMode) {
        public Coma(UUID characterId, UUID episode, Instant startedAt, boolean revived) {
            this(characterId, episode, startedAt, revived, null);
        }
    }
    public record Payment(long debited, long healerCredit, long capitalCredit) {}
    public enum Mode { GM, COLLEAGUE, AUTOMATIC }

    private final DataSource source;

    private final boolean gmEventsEnabled;

    public SqlComaRepository(DataSource source) { this(source, true); }

    public SqlComaRepository(DataSource source, boolean gmEventsEnabled) {
        this.source = source;
        this.gmEventsEnabled = gmEventsEnabled;
    }

    public void initialize() throws SQLException {
        try (var connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_coma (
                        character_id VARCHAR(36) PRIMARY KEY,
                        episode VARCHAR(36) NOT NULL,
                        started_at BIGINT NOT NULL,
                        revived BOOLEAN NOT NULL
                    )
                    """);
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_obol_balance (owner_id VARCHAR(36) PRIMARY KEY, balance BIGINT NOT NULL)");
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_revive_payment (
                        episode VARCHAR(36) PRIMARY KEY, patient_id VARCHAR(36) NOT NULL,
                        healer_id VARCHAR(36), mode VARCHAR(12) NOT NULL, charged_at BIGINT NOT NULL,
                        debited BIGINT NOT NULL, healer_credit BIGINT NOT NULL, capital_credit BIGINT NOT NULL
                    )
                    """);
        }
        new SqlGmRestrictions(source).initialize();
    }

    public Optional<Coma> find(UUID characterId) throws SQLException {
        try (var connection = source.getConnection();
             var statement = connection.prepareStatement("""
                     SELECT c.episode, c.started_at, c.revived, p.mode
                     FROM wayrift_coma c LEFT JOIN wayrift_revive_payment p ON p.episode = c.episode
                     WHERE c.character_id = ?
                     """)) {
            statement.setString(1, characterId.toString());
            try (var result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                String mode = result.getString(4);
                return Optional.of(new Coma(characterId, UUID.fromString(result.getString(1)),
                        Instant.ofEpochMilli(result.getLong(2)), result.getBoolean(3), mode == null ? null : Mode.valueOf(mode)));
            }
        }
    }

    public void down(Coma coma) throws SQLException {
        try (var connection = source.getConnection();
             var statement = connection.prepareStatement("INSERT INTO wayrift_coma (character_id, episode, started_at, revived) VALUES (?, ?, ?, FALSE)")) {
            statement.setString(1, coma.characterId().toString());
            statement.setString(2, coma.episode().toString());
            statement.setLong(3, coma.startedAt().toEpochMilli());
            statement.executeUpdate();
        }
    }

    public Optional<Payment> revive(Coma coma, Mode mode, UUID healer, int tariff, Instant now) throws SQLException {
        if (tariff < 0 || (mode == Mode.COLLEAGUE) != (healer != null) || coma.characterId().equals(healer)) {
            throw new IllegalArgumentException("Paramètres de réanimation invalides.");
        }
        try (var connection = source.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (gmEventsEnabled && SqlGmRestrictions.blocked(connection, coma.characterId(), now)) {
                    throw new IllegalStateException("La réanimation est bloquée par un événement GM.");
                }
                if (!transition(connection, coma, "UPDATE wayrift_coma SET revived = TRUE WHERE character_id = ? AND episode = ? AND revived = FALSE")) {
                    connection.rollback();
                    return Optional.empty();
                }
                long debit = mode == Mode.GM ? 0 : ObolBalances.debitAvailable(connection, coma.characterId().toString(), tariff);
                long healerCredit = mode == Mode.COLLEAGUE ? Math.min(debit, 150) : 0;
                long capitalCredit = debit - healerCredit;
                if (healerCredit > 0) ObolBalances.credit(connection, healer.toString(), healerCredit);
                if (capitalCredit > 0) ObolBalances.credit(connection, ObolBalances.CAPITAL, capitalCredit);
                try (var statement = connection.prepareStatement("""
                        INSERT INTO wayrift_revive_payment
                        (episode, patient_id, healer_id, mode, charged_at, debited, healer_credit, capital_credit)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                        """)) {
                    statement.setString(1, coma.episode().toString());
                    statement.setString(2, coma.characterId().toString());
                    statement.setString(3, healer == null ? null : healer.toString());
                    statement.setString(4, mode.name());
                    statement.setLong(5, now.toEpochMilli());
                    statement.setLong(6, debit);
                    statement.setLong(7, healerCredit);
                    statement.setLong(8, capitalCredit);
                    statement.executeUpdate();
                }
                connection.commit();
                return Optional.of(new Payment(debit, healerCredit, capitalCredit));
            } catch (SQLException | RuntimeException error) {
                try { connection.rollback(); }
                catch (SQLException rollbackError) { error.addSuppressed(rollbackError); }
                throw error;
            }
        }
    }

    public boolean delivered(Coma coma) throws SQLException {
        try (var connection = source.getConnection()) {
            return transition(connection, coma, "DELETE FROM wayrift_coma WHERE character_id = ? AND episode = ? AND revived = TRUE");
        }
    }

    private static boolean transition(java.sql.Connection connection, Coma coma, String sql) throws SQLException {
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, coma.characterId().toString());
            statement.setString(2, coma.episode().toString());
            return statement.executeUpdate() == 1;
        }
    }
}
