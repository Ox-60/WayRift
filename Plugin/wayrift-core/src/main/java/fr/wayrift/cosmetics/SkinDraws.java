package fr.wayrift.cosmetics;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import javax.sql.DataSource;

public final class SkinDraws {
    public enum Rarity {
        COMMON(70), RARE(25), EPIC(5);
        public final int weight;
        Rarity(int weight) { this.weight = weight; }
    }

    public record Skin(String id, String label, Rarity rarity, String texture) {}
    public record Preview(long keys, List<Skin> remaining, List<String> owned) {}

    private final DataSource source;

    public SkinDraws(DataSource source) { this.source = source; }

    public void initialize() throws SQLException {
        try (var connection = source.getConnection(); var sql = connection.createStatement()) {
            sql.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_skin_keys (account_id VARCHAR(36) PRIMARY KEY, balance BIGINT NOT NULL)");
            sql.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_skin_collection (
                        account_id VARCHAR(36) NOT NULL, skin_id VARCHAR(64) NOT NULL,
                        PRIMARY KEY (account_id, skin_id)
                    )
                    """);
        }
    }

    public Preview preview(UUID account, List<Skin> catalogue) throws SQLException {
        try (var connection = source.getConnection()) {
            return read(connection, account.toString(), catalogue, false);
        }
    }

    public long grant(UUID account, int amount) throws SQLException {
        if (amount < 1 || amount > 10000) throw new IllegalArgumentException("Quantité de clés invalide.");
        return transaction(account, (connection, id) -> {
            long total = Math.addExact(read(connection, id, List.of(), true).keys(), amount);
            balance(connection, id, total);
            return total;
        });
    }

    public Skin draw(UUID account, List<Skin> catalogue, List<Skin> quoted) throws SQLException {
        return transaction(account, (connection, id) -> {
            Preview state = read(connection, id, catalogue, true);
            if (state.remaining().isEmpty()) throw new IllegalStateException("Aucun nouveau skin à tirer. Ta clé est conservée.");
            if (!state.remaining().equals(quoted)) throw new IllegalStateException("Les chances ont changé. Ouvre un nouvel aperçu.");
            if (state.keys() < 1) throw new IllegalStateException("Tu n’as pas de clé de skin.");
            int roll = ThreadLocalRandom.current().nextInt(totalWeight(state.remaining()));
            Skin winner = null;
            for (Rarity rarity : Rarity.values()) {
                var candidates = state.remaining().stream().filter(skin -> skin.rarity() == rarity).toList();
                if (candidates.isEmpty()) continue;
                if (roll < rarity.weight) {
                    winner = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
                    break;
                }
                roll -= rarity.weight;
            }
            if (winner == null) throw new IllegalStateException("Aucun résultat de tirage.");
            try (var sql = connection.prepareStatement("INSERT INTO wayrift_skin_collection (account_id, skin_id) VALUES (?, ?)")) {
                sql.setString(1, id);
                sql.setString(2, winner.id());
                sql.executeUpdate();
            }
            balance(connection, id, state.keys() - 1);
            return winner;
        });
    }

    public static int totalWeight(List<Skin> skins) {
        return skins.stream().map(Skin::rarity).distinct().mapToInt(rarity -> rarity.weight).sum();
    }

    private static Preview read(Connection connection, String id, List<Skin> catalogue, boolean lock) throws SQLException {
        long balance;
        try (var sql = connection.prepareStatement("SELECT balance FROM wayrift_skin_keys WHERE account_id = ?" + (lock ? " FOR UPDATE" : ""))) {
            sql.setString(1, id);
            try (var rows = sql.executeQuery()) { balance = rows.next() ? rows.getLong(1) : 0; }
        }
        var owned = new ArrayList<String>();
        try (var sql = connection.prepareStatement("SELECT skin_id FROM wayrift_skin_collection WHERE account_id = ?")) {
            sql.setString(1, id);
            try (var rows = sql.executeQuery()) { while (rows.next()) owned.add(rows.getString(1)); }
        }
        return new Preview(balance, catalogue.stream().filter(skin -> !owned.contains(skin.id())).toList(), List.copyOf(owned));
    }

    private static void balance(Connection connection, String id, long value) throws SQLException {
        try (var sql = connection.prepareStatement("UPDATE wayrift_skin_keys SET balance = ? WHERE account_id = ?")) {
            sql.setLong(1, value);
            sql.setString(2, id);
            sql.executeUpdate();
        }
    }

    private <T> T transaction(UUID account, Work<T> work) throws SQLException {
        try (var connection = source.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String id = account.toString();
                try (var sql = connection.prepareStatement("""
                        INSERT INTO wayrift_skin_keys (account_id, balance) VALUES (?, 0)
                        ON DUPLICATE KEY UPDATE account_id = account_id
                        """)) {
                    sql.setString(1, id);
                    sql.executeUpdate();
                }
                var result = work.run(connection, id);
                connection.commit();
                return result;
            } catch (RuntimeException | SQLException error) {
                try { connection.rollback(); } catch (SQLException failure) { error.addSuppressed(failure); }
                throw error;
            }
        }
    }

    private interface Work<T> { T run(Connection connection, String account) throws SQLException; }
}
