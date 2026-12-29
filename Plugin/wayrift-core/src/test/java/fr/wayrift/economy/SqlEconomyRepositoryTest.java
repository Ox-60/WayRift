package fr.wayrift.economy;

import fr.wayrift.economy.SqlEconomyRepository.Participant;
import fr.wayrift.economy.SqlEconomyRepository.Salary;
import fr.wayrift.identity.SqlIdentityRepository;
import fr.wayrift.player.SqlComaRepository;
import fr.wayrift.player.SqlBodyRepository;
import fr.wayrift.player.SqlWipeRepository;
import java.time.Instant;
import java.util.UUID;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SqlEconomyRepositoryTest {
    private static final Instant START = Instant.parse("2026-10-07T10:00:00Z");

    @Test void salaryProgressSurvivesReopeningAndDuplicateSamplesDoNotPayTwice() throws Exception {
        var source = source();
        try (var connection = source.getConnection()) {
            var economy = initialize(source);
            var identity = new SqlIdentityRepository(source);
            var player = participant(identity, "Alba Mercier");
            assertEquals(0, economy.salary(player, Salary.VIP_PLUS, 899_000, START));
            var reopened = new SqlEconomyRepository(source);
            assertEquals(0, reopened.salary(player, Salary.VIP_PLUS, 899_000, START));
            assertEquals(150, reopened.salary(player, Salary.VIP_PLUS, 1_000, START.plusSeconds(1)));
            assertEquals(0, economy.salary(player, Salary.VIP_PLUS, 1_000, START.plusSeconds(1)));
            assertEquals(150, economy.balance(player));
            var wipes = new SqlWipeRepository(source);
            wipes.begin(player.account(), player.character(), null, SqlWipeRepository.Scope.FULL, "console", "Essai", START);
            assertThrows(IllegalStateException.class, () -> reopened.salary(player, Salary.VIP_PLUS, 900_000, START.plusSeconds(2)));
        }
    }

    @Test void paymentsAndCareShareCapitalAndDoNotDuplicateMoney() throws Exception {
        var source = source();
        try (var connection = source.getConnection()) {
            var economy = initialize(source);
            var identities = new SqlIdentityRepository(source);
            var payer = participant(identities, "Alba Mercier");
            var receiver = participant(identities, "Tobias Leroy");
            assertEquals(250, economy.salary(payer, Salary.VIP_PREMIUM, 900_000, START));
            UUID payment = UUID.randomUUID();
            assertTrue(economy.transfer(payment, payer, receiver, 70, START));
            assertFalse(economy.transfer(payment, payer, receiver, 70, START));
            assertThrows(IllegalStateException.class, () -> economy.transfer(UUID.randomUUID(), payer, receiver, 181, START));
            assertEquals(180, economy.balance(payer));
            assertEquals(70, economy.balance(receiver));
            assertTrue(economy.deposit(UUID.randomUUID(), payer, 30, START));
            var coma = new SqlComaRepository(source);
            var episode = new SqlComaRepository.Coma(payer.character(), UUID.randomUUID(), START, false);
            coma.down(episode);
            assertEquals(150, coma.revive(episode, SqlComaRepository.Mode.AUTOMATIC, null, 450, START)
                    .orElseThrow().capitalCredit());
            assertEquals(new SqlEconomyRepository.Capital(180, 150, 30, 0), economy.capital());
            assertEquals(0, economy.balance(payer));
            assertEquals(70, economy.balance(receiver));
        }
    }

    @Test void mineralPurchaseUsesTreasuryAndPersistsInventoryRecoveryOnce() throws Exception {
        var source = source();
        try (var connection = source.getConnection()) {
            var economy = initialize(source);
            var identities = new SqlIdentityRepository(source);
            var seller = participant(identities, "Alba Mercier");
            var donor = participant(identities, "Tobias Leroy");
            UUID purchase = UUID.randomUUID();
            assertThrows(IllegalStateException.class,
                    () -> economy.buyMinerals(purchase, seller, CapitalMineral.RAW_IRON, 2, 4, START));
            var inventory = new SqlBodyRepository(source);
            assertTrue(inventory.recovery(seller.character()).isEmpty());
            assertEquals(0, economy.balance(seller));
            economy.salary(donor, Salary.VIP_PREMIUM, 900_000, START);
            economy.deposit(UUID.randomUUID(), donor, 250, START);
            assertTrue(economy.buyMinerals(purchase, seller, CapitalMineral.RAW_IRON, 2, 4, START));
            assertFalse(new SqlEconomyRepository(source).buyMinerals(purchase, seller, CapitalMineral.RAW_IRON, 2, 4, START));
            assertEquals(152, economy.balance(seller));
            assertEquals(new SqlEconomyRepository.Capital(98, 0, 250, 152), economy.capital());
            var recovery = new SqlBodyRepository(source).recovery(seller.character()).orElseThrow();
            assertEquals(purchase, recovery.receipt());
            assertEquals(4, recovery.remainder().index());
            assertNull(recovery.remainder().payload());
            inventory.liveRestored(seller.character(), purchase);
            assertTrue(inventory.recovery(seller.character()).isEmpty());
            try (var statement = connection.createStatement();
                 var row = statement.executeQuery("SELECT material, quantity, unit_price FROM wayrift_mineral_purchase")) {
                assertTrue(row.next());
                assertEquals("RAW_IRON", row.getString(1));
                assertEquals(2, row.getInt(2));
                assertEquals(76, row.getInt(3));
                assertFalse(row.next());
            }
        }
    }

    private static Participant participant(SqlIdentityRepository identity, String name) throws Exception {
        UUID account = UUID.randomUUID();
        return new Participant(account, identity.create(account, name, START).characterId());
    }

    private static JdbcDataSource source() {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        return source;
    }

    private static SqlEconomyRepository initialize(JdbcDataSource source) throws Exception {
        new SqlIdentityRepository(source).initialize();
        new SqlComaRepository(source).initialize();
        new SqlBodyRepository(source).initialize();
        new SqlWipeRepository(source).initialize();
        var economy = new SqlEconomyRepository(source);
        economy.initialize();
        return economy;
    }
}
