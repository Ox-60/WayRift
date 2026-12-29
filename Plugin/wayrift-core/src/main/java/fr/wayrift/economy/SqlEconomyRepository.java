package fr.wayrift.economy;

import fr.wayrift.player.SqlBodyRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

public final class SqlEconomyRepository {
    private static final long PAY_INTERVAL = 900_000;
    private final DataSource source;

    public record Participant(UUID account, UUID character) {}
    public enum Salary {
        PLAYER(50), VIP(100), VIP_PLUS(150), VIP_PREMIUM(250);
        private final long amount;
        Salary(long amount) { this.amount = amount; }
    }
    public record Capital(long balance, long totalCareIncome, long totalDeposits, long totalMineralSpend) {}

    public SqlEconomyRepository(DataSource source) { this.source = source; }

    public void initialize() throws SQLException {
        try (var connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_economy_log (
                        id VARCHAR(36) PRIMARY KEY, category VARCHAR(12) NOT NULL, payer VARCHAR(36),
                        recipient VARCHAR(36) NOT NULL, amount BIGINT NOT NULL, occurred_at BIGINT NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_salary_progress (
                        character_id VARCHAR(36) PRIMARY KEY, elapsed_ms BIGINT NOT NULL, sampled_at BIGINT NOT NULL,
                        FOREIGN KEY (character_id) REFERENCES wayrift_character(id) ON DELETE CASCADE
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_mineral_purchase (
                        id VARCHAR(36) PRIMARY KEY, material VARCHAR(24) NOT NULL, quantity INT NOT NULL,
                        unit_price INT NOT NULL,
                        FOREIGN KEY (id) REFERENCES wayrift_economy_log(id)
                    )
                    """);
        }
    }

    public long balance(Participant participant) throws SQLException {
        try (var connection = source.getConnection()) {
            requireActive(connection, participant);
            return ObolBalances.read(connection, participant.character().toString(), false);
        }
    }

    public Capital capital() throws SQLException {
        try (var connection = source.getConnection()) {
            connection.setAutoCommit(false);
            long balance = ObolBalances.read(connection, ObolBalances.CAPITAL, false);
            try (var statement = connection.createStatement();
                 var result = statement.executeQuery("""
                         SELECT (SELECT COALESCE(SUM(capital_credit), 0) FROM wayrift_revive_payment),
                                (SELECT COALESCE(SUM(amount), 0) FROM wayrift_economy_log WHERE category = 'DEPOSIT'),
                                (SELECT COALESCE(SUM(amount), 0) FROM wayrift_economy_log WHERE category = 'MINERAL')
                         """)) {
                result.next();
                return new Capital(balance, result.getLong(1), result.getLong(2), result.getLong(3));
            }
        }
    }

    public boolean transfer(UUID operation, Participant payer, Participant recipient, long amount, Instant now) throws SQLException {
        if (payer.account().equals(recipient.account()) || payer.character().equals(recipient.character())) {
            throw new IllegalArgumentException("Choisis un autre personnage.");
        }
        return payment(operation, payer, recipient, amount, now);
    }

    public boolean deposit(UUID operation, Participant payer, long amount, Instant now) throws SQLException {
        return payment(operation, payer, null, amount, now);
    }

    public boolean buyMinerals(UUID operation, Participant seller, CapitalMineral mineral, int quantity,
            int heldSlot, Instant now) throws SQLException {
        long amount = mineral.total(quantity);
        if (heldSlot < 0 || heldSlot >= 9) throw new IllegalArgumentException("Emplacement de vente invalide.");
        return transaction(connection -> {
            requireActive(connection, seller);
            if (recorded(connection, operation)) return false;
            if (ObolBalances.read(connection, ObolBalances.CAPITAL, true) < amount) {
                throw new IllegalStateException("La trésorerie est insuffisante pour acheter ce lot.");
            }
            SqlBodyRepository.saveRecovery(connection, seller.character(), operation, new SqlBodyRepository.Slot(heldSlot, null));
            ObolBalances.debit(connection, ObolBalances.CAPITAL, amount);
            ObolBalances.credit(connection, seller.character().toString(), amount);
            log(connection, operation, "MINERAL", ObolBalances.CAPITAL, seller.character().toString(), amount, now);
            try (var insert = connection.prepareStatement("""
                    INSERT INTO wayrift_mineral_purchase (id, material, quantity, unit_price) VALUES (?, ?, ?, ?)
                    """)) {
                insert.setString(1, operation.toString());
                insert.setString(2, mineral.name());
                insert.setInt(3, quantity);
                insert.setInt(4, mineral.unitPrice());
                insert.executeUpdate();
            }
            return true;
        });
    }

    private boolean payment(UUID operation, Participant payer, Participant recipient, long amount, Instant now) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Indique un montant positif en oboles.");
        return transaction(connection -> {
            var endpoints = new ArrayList<>(List.of(payer));
            if (recipient != null) endpoints.add(recipient);
            endpoints.sort(java.util.Comparator.comparing(value -> value.account().toString()));
            for (Participant endpoint : endpoints) requireActive(connection, endpoint);
            if (recorded(connection, operation)) return false;
            String payerId = payer.character().toString();
            String recipientId = recipient == null ? ObolBalances.CAPITAL : recipient.character().toString();
            ObolBalances.debit(connection, payerId, amount);
            ObolBalances.credit(connection, recipientId, amount);
            log(connection, operation, recipient == null ? "DEPOSIT" : "TRANSFER", payerId, recipientId, amount, now);
            return true;
        });
    }

    public long salary(Participant participant, Salary rank, long elapsedMillis, Instant sample) throws SQLException {
        if (elapsedMillis <= 0 || elapsedMillis > PAY_INTERVAL) throw new IllegalArgumentException("Durée de paie invalide.");
        return transaction(connection -> {
            requireActive(connection, participant);
            String character = participant.character().toString();
            long total = elapsedMillis;
            try (var query = connection.prepareStatement("SELECT elapsed_ms, sampled_at FROM wayrift_salary_progress WHERE character_id = ?")) {
                query.setString(1, character);
                try (var rows = query.executeQuery()) {
                    if (rows.next()) {
                        if (rows.getLong(2) >= sample.toEpochMilli()) return 0L;
                        total += rows.getLong(1);
                    }
                }
            }
            try (var save = connection.prepareStatement("""
                    INSERT INTO wayrift_salary_progress (character_id, elapsed_ms, sampled_at) VALUES (?, ?, ?)
                    ON DUPLICATE KEY UPDATE elapsed_ms = ?, sampled_at = ?
                    """)) {
                long remainder = total % PAY_INTERVAL;
                save.setString(1, character);
                save.setLong(2, remainder);
                save.setLong(3, sample.toEpochMilli());
                save.setLong(4, remainder);
                save.setLong(5, sample.toEpochMilli());
                save.executeUpdate();
            }
            if (total < PAY_INTERVAL) return 0L;
            ObolBalances.credit(connection, character, rank.amount);
            log(connection, UUID.randomUUID(), "SALARY", null, character, rank.amount, sample);
            return rank.amount;
        });
    }

    private static void requireActive(Connection connection, Participant participant) throws SQLException {
        try (var query = connection.prepareStatement("""
                SELECT c.id FROM wayrift_character c WHERE c.account_id = ? AND c.id = ?
                AND NOT EXISTS (SELECT 1 FROM wayrift_identity_reset r WHERE r.character_id = c.id)
                AND NOT EXISTS (SELECT 1 FROM wayrift_wipe w WHERE w.active_account = c.account_id)
                FOR UPDATE
                """)) {
            query.setString(1, participant.account().toString());
            query.setString(2, participant.character().toString());
            try (var rows = query.executeQuery()) {
                if (!rows.next()) throw new IllegalStateException("L’un des personnages n’est plus disponible.");
            }
        }
    }

    private static boolean recorded(Connection connection, UUID operation) throws SQLException {
        try (var query = connection.prepareStatement("SELECT 1 FROM wayrift_economy_log WHERE id = ?")) {
            query.setString(1, operation.toString());
            try (var rows = query.executeQuery()) { return rows.next(); }
        }
    }

    private static void log(Connection connection, UUID operation, String category, String payer, String recipient,
            long amount, Instant now) throws SQLException {
        try (var insert = connection.prepareStatement("""
                INSERT INTO wayrift_economy_log (id, category, payer, recipient, amount, occurred_at) VALUES (?, ?, ?, ?, ?, ?)
                """)) {
            insert.setString(1, operation.toString());
            insert.setString(2, category);
            insert.setString(3, payer);
            insert.setString(4, recipient);
            insert.setLong(5, amount);
            insert.setLong(6, now.toEpochMilli());
            insert.executeUpdate();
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
