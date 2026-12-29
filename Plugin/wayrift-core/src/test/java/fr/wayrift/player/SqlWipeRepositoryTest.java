package fr.wayrift.player;

import fr.wayrift.identity.SqlIdentityRepository;
import fr.wayrift.player.SqlWipeRepository.Scope;
import java.sql.Connection;
import java.time.Instant;
import java.util.UUID;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SqlWipeRepositoryTest {
    private static final Instant START = Instant.parse("2026-10-07T10:00:00Z");

    @Test void voluntaryWipeRechecksFourHoursEpisodeAndGmThenResumesWithoutLosingAccount() throws Exception {
        var source = source();
        try (var connection = source.getConnection()) {
            var identities = new SqlIdentityRepository(source);
            var comas = new SqlComaRepository(source);
            var restrictions = new SqlGmRestrictions(source);
            var wipes = initialize(source);
            UUID account = UUID.randomUUID();
            UUID character = identities.create(account, "Alba Mercier", START).characterId();
            UUID episode = UUID.randomUUID();
            comas.down(new SqlComaRepository.Coma(character, episode, START, false));
            deposit(connection, character.toString(), 470);
            deposit(connection, account.toString(), 900);
            deposit(connection, "capital", 123);
            Instant at = START.plusSeconds(14400);
            assertFalse(wipes.eligible(character, episode, at.minusSeconds(1)));
            assertFalse(wipes.eligible(character, UUID.randomUUID(), at));
            assertTrue(wipes.eligible(character, episode, at));
            UUID gm = UUID.randomUUID();
            restrictions.join("scene", gm);
            restrictions.block("scene", gm, character, at.plusSeconds(60));
            assertThrows(IllegalStateException.class, () -> wipes.begin(account, character, episode, Scope.FULL, account.toString(), "Volontaire", at));
            assertTrue(wipes.pending(account).isEmpty());
            restrictions.leave("scene", gm);
            var job = wipes.begin(account, character, episode, Scope.FULL, account.toString(), "Volontaire", at);
            assertThrows(IllegalStateException.class, () -> wipes.begin(account, character, episode, Scope.FULL, account.toString(), "Volontaire", at));
            var restarted = new SqlWipeRepository(source);
            assertEquals(job, restarted.pending(account).orElseThrow());
            assertThrows(java.sql.SQLException.class, () -> restarted.complete(job));
            var prepared = restarted.prepare(job);
            assertEquals(prepared, restarted.prepare(job));
            assertTrue(comas.find(character).isEmpty());
            assertEquals(0, number(connection, "SELECT COUNT(*) FROM wayrift_obol_balance WHERE owner_id = ?", character.toString()));
            assertEquals(470, number(connection, "SELECT removed_oboles FROM wayrift_wipe WHERE id = ?", job.id().toString()));
            assertEquals(900, number(connection, "SELECT balance FROM wayrift_obol_balance WHERE owner_id = ?", account.toString()));
            assertEquals(123, number(connection, "SELECT balance FROM wayrift_obol_balance WHERE owner_id = ?", "capital"));
            assertTrue(identities.find(account).isPresent());
            restarted.complete(prepared);
            assertTrue(identities.find(account).isEmpty());
            assertTrue(wipes.pending(account).isEmpty());
            assertEquals(new SqlWipeRepository.InventoryWipe(job.id(), Scope.FULL), wipes.lastInventoryWipe(account).orElseThrow());
            assertEquals(1, number(connection, "SELECT COUNT(*) FROM wayrift_account WHERE id = ?", account.toString()));
            assertNotEquals(character, identities.create(account, "Niels Durand", at).characterId());
        }
    }

    @Test void targetedWipeKeepsIdentityObolesAndComa() throws Exception {
        var source = source();
        try (var connection = source.getConnection()) {
            var wipes = initialize(source);
            var identities = new SqlIdentityRepository(source);
            var comas = new SqlComaRepository(source);
            UUID account = UUID.randomUUID();
            UUID character = identities.create(account, "Alba Mercier", START).characterId();
            var coma = new SqlComaRepository.Coma(character, UUID.randomUUID(), START, false);
            comas.down(coma);
            deposit(connection, character.toString(), 470);
            for (Scope scope : new Scope[]{Scope.INVENTORY, Scope.GROUPS}) {
                var job = wipes.begin(account, character, null, scope, "console", "Essai", START);
                wipes.complete(wipes.prepare(job));
                assertEquals(character, identities.find(account).orElseThrow().characterId());
                assertEquals(coma, comas.find(character).orElseThrow());
                assertEquals(470, number(connection, "SELECT balance FROM wayrift_obol_balance WHERE owner_id = ?", character.toString()));
            }
        }
    }

    @Test void identityWipeRequiresRecreationOnTheSameCharacterAndKeepsItsData() throws Exception {
        var source = source();
        try (var connection = source.getConnection()) {
            var wipes = initialize(source);
            var identities = new SqlIdentityRepository(source);
            var comas = new SqlComaRepository(source);
            var restraints = new SqlRestraintRepository(source);
            UUID account = UUID.randomUUID();
            UUID character = identities.create(account, "Alba Mercier", START).characterId();
            var coma = new SqlComaRepository.Coma(character, UUID.randomUUID(), START, false);
            var restraint = new Restraint(UUID.randomUUID(), Restraint.Kind.HOOD, UUID.randomUUID(), null);
            comas.down(coma);
            restraints.apply(character, restraint);
            deposit(connection, character.toString(), 470);
            deposit(connection, account.toString(), 900);
            var job = wipes.begin(account, character, null, Scope.IDENTITY, "console", "Identité RP", START);
            assertEquals("Alba Mercier", identities.find(account).orElseThrow().name());
            wipes.complete(wipes.prepare(job));
            var reopened = new SqlIdentityRepository(source);
            var pending = reopened.login(account).orElseThrow();
            assertTrue(pending.identityRequired());
            assertTrue(pending.name().isEmpty());
            assertNull(pending.oathAcceptedAt());
            assertEquals(character, pending.characterId());
            assertEquals(coma, comas.find(character).orElseThrow());
            assertEquals(java.util.List.of(restraint), restraints.find(character));
            assertEquals(470, number(connection, "SELECT balance FROM wayrift_obol_balance WHERE owner_id = ?", character.toString()));
            assertEquals(900, number(connection, "SELECT balance FROM wayrift_obol_balance WHERE owner_id = ?", account.toString()));
            assertTrue(wipes.lastInventoryWipe(account).isEmpty());
            var replacement = reopened.create(account, "Niels Durand", START.plusSeconds(6));
            assertFalse(replacement.identityRequired());
            assertEquals(character, replacement.characterId());
            assertEquals(START.plusSeconds(6), replacement.oathAcceptedAt());
            assertEquals(replacement, identities.find(account).orElseThrow());
            assertThrows(IllegalArgumentException.class, () -> reopened.create(account, "Odile Loire", START.plusSeconds(7)));
        }
    }

    private static JdbcDataSource source() {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        return source;
    }

    private static SqlWipeRepository initialize(JdbcDataSource source) throws Exception {
        new SqlIdentityRepository(source).initialize();
        new SqlComaRepository(source).initialize();
        new SqlBodyRepository(source).initialize();
        new SqlRestraintRepository(source).initialize();
        var repo = new SqlWipeRepository(source);
        repo.initialize();
        return repo;
    }

    private static void deposit(Connection connection, String owner, long balance) throws Exception {
        try (var insert = connection.prepareStatement("INSERT INTO wayrift_obol_balance (owner_id, balance) VALUES (?, ?)")) {
            insert.setString(1, owner);
            insert.setLong(2, balance);
            insert.executeUpdate();
        }
    }

    private static long number(Connection connection, String sql, String key) throws Exception {
        try (var query = connection.prepareStatement(sql)) {
            query.setString(1, key);
            try (var rows = query.executeQuery()) { assertTrue(rows.next()); return rows.getLong(1); }
        }
    }
}
