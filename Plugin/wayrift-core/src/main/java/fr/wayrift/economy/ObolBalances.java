package fr.wayrift.economy;

import java.sql.Connection;
import java.sql.SQLException;

public final class ObolBalances {
    public static final String CAPITAL = "capital";

    private ObolBalances() {}

    public static long read(Connection connection, String owner, boolean lock) throws SQLException {
        String sql = "SELECT balance FROM wayrift_obol_balance WHERE owner_id = ?" + (lock ? " FOR UPDATE" : "");
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, owner);
            try (var result = statement.executeQuery()) {
                long balance = result.next() ? result.getLong(1) : 0;
                if (balance < 0) throw new SQLException("Solde d’oboles invalide.");
                return balance;
            }
        }
    }

    public static long debitAvailable(Connection connection, String owner, long maximum) throws SQLException {
        long amount = Math.min(read(connection, owner, true), maximum);
        if (amount > 0) debit(connection, owner, amount);
        return amount;
    }

    public static void debit(Connection connection, String owner, long amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Le montant doit être positif.");
        try (var statement = connection.prepareStatement("""
                UPDATE wayrift_obol_balance SET balance = balance - ? WHERE owner_id = ? AND balance >= ?
                """)) {
            statement.setLong(1, amount);
            statement.setString(2, owner);
            statement.setLong(3, amount);
            if (statement.executeUpdate() != 1) throw new IllegalStateException("Solde d’oboles insuffisant.");
        }
    }

    public static void credit(Connection connection, String owner, long amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Le montant doit être positif.");
        try (var statement = connection.prepareStatement("""
                INSERT INTO wayrift_obol_balance (owner_id, balance) VALUES (?, ?)
                ON DUPLICATE KEY UPDATE balance = balance + ?
                """)) {
            statement.setString(1, owner);
            statement.setLong(2, amount);
            statement.setLong(3, amount);
            statement.executeUpdate();
        }
    }
}
