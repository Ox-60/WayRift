package fr.wayrift.player;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SqlBodyRepositoryTest {
    @Test void standingAcceptanceSharesVictimAndActorCooldownsWithBothDownPaths() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        try (var connection = source.getConnection()) {
            var episodes = new SqlComaRepository(source);
            var bodies = new SqlBodyRepository(source);
            episodes.initialize();
            bodies.initialize();
            Instant at = Instant.parse("2026-10-07T10:00:00Z");
            UUID victimAccount = UUID.randomUUID();
            UUID victim = UUID.randomUUID();
            UUID actor = UUID.randomUUID();
            UUID recipient = UUID.randomUUID();
            UUID inspection = UUID.randomUUID();
            byte[] pile = {4};
            for (int index = 0; index < 4; index++) {
                var receipt = bodies.takeLive(inspection, null, actor, victimAccount, recipient, victim,
                        new SqlBodyRepository.Slot(index, new byte[]{3}), new byte[]{1}, at).orElseThrow();
                var recovery = new SqlBodyRepository(source).recovery(victim).orElseThrow();
                assertEquals(index, recovery.remainder().index());
                assertArrayEquals(new byte[]{3}, recovery.remainder().payload());
                bodies.liveRestored(victim, receipt.id());
            }
            assertThrows(IllegalStateException.class, () -> bodies.takeLive(inspection, null, actor, victimAccount,
                    recipient, victim, new SqlBodyRepository.Slot(5, null), pile, at));
            var down = new SqlComaRepository.Coma(victim, UUID.randomUUID(), at, false);
            episodes.down(down);
            assertThrows(IllegalStateException.class, () -> bodies.takeLive(down.episode(), down, UUID.randomUUID(), victimAccount,
                    UUID.randomUUID(), victim, new SqlBodyRepository.Slot(0, null), pile, at));
            bodies.capture(down, List.of(new SqlBodyRepository.Slot(0, pile)));
            assertThrows(IllegalStateException.class, () -> bodies.take(down, UUID.randomUUID(), victimAccount,
                    UUID.randomUUID(), 0, pile, pile, null, at));
            var other = new SqlComaRepository.Coma(UUID.randomUUID(), UUID.randomUUID(), at, false);
            episodes.down(other);
            bodies.capture(other, List.of(new SqlBodyRepository.Slot(0, pile)));
            assertThrows(IllegalStateException.class, () -> bodies.take(other, actor, UUID.randomUUID(),
                    recipient, 0, pile, pile, null, at));
            assertEquals(4, bodies.pending(recipient).size());
        }
    }

    @Test void downConnectedAndDisconnectedContinueTheSameThreeTakes() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        try (var connection = source.getConnection()) {
            var episodes = new SqlComaRepository(source);
            var bodies = new SqlBodyRepository(source);
            episodes.initialize();
            bodies.initialize();
            Instant at = Instant.parse("2026-10-07T10:00:00Z");
            UUID actor = UUID.randomUUID();
            UUID recipient = UUID.randomUUID();
            UUID victim = UUID.randomUUID();
            var down = new SqlComaRepository.Coma(UUID.randomUUID(), UUID.randomUUID(), at, false);
            episodes.down(down);
            byte[] pile = {1};
            var receipt = bodies.takeLive(down.episode(), down, actor, victim, recipient, down.characterId(),
                    new SqlBodyRepository.Slot(0, null), pile, at).orElseThrow();
            assertNull(bodies.recovery(down.characterId()).orElseThrow().remainder().payload());
            bodies.capture(down, List.of(new SqlBodyRepository.Slot(1, pile),
                    new SqlBodyRepository.Slot(2, pile), new SqlBodyRepository.Slot(3, pile)));
            bodies.liveRestored(down.characterId(), receipt.id());
            assertTrue(bodies.take(down, actor, victim, recipient, 1, pile, pile, null, at).isPresent());
            assertTrue(bodies.take(down, actor, victim, recipient, 2, pile, pile, null, at).isPresent());
            assertThrows(IllegalStateException.class,
                    () -> bodies.take(down, actor, victim, recipient, 3, pile, pile, null, at));
            assertEquals(3, bodies.pending(recipient).size());
        }
    }

    @Test void threeTakesShareAWindowAndReverseRolesAreIndependent() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        try (var connection = source.getConnection()) {
            var episodes = new SqlComaRepository(source);
            var bodies = new SqlBodyRepository(source);
            episodes.initialize();
            bodies.initialize();
            UUID victimAccount = UUID.randomUUID();
            UUID actor = UUID.randomUUID();
            UUID victimCharacter = UUID.randomUUID();
            UUID actorCharacter = UUID.randomUUID();
            Instant at = Instant.parse("2026-10-07T10:00:00Z");
            var target = new SqlComaRepository.Coma(victimCharacter, UUID.randomUUID(), at, false);
            var reverse = new SqlComaRepository.Coma(actorCharacter, UUID.randomUUID(), at, false);
            episodes.down(target);
            episodes.down(reverse);
            byte[] pile = {1};
            bodies.capture(target, java.util.stream.IntStream.range(0, 4)
                    .mapToObj(index -> new SqlBodyRepository.Slot(index, pile)).toList());
            bodies.capture(reverse, List.of(new SqlBodyRepository.Slot(0, pile)));
            for (int index = 0; index < 3; index++) {
                assertTrue(bodies.take(target, actor, victimAccount, actorCharacter, index, pile, pile, null, at).isPresent());
            }
            assertThrows(IllegalStateException.class,
                    () -> bodies.take(target, actor, victimAccount, actorCharacter, 3, pile, pile, null, at));
            assertTrue(bodies.take(reverse, victimAccount, actor, victimCharacter, 0, pile, pile, null, at).isPresent());
            assertThrows(IllegalStateException.class,
                    () -> bodies.take(target, actor, victimAccount, actorCharacter, 3, pile, pile, null, at.plusSeconds(900)));
            for (int index = 0; index < 2; index++) {
                assertTrue(bodies.take(target, UUID.randomUUID(), victimAccount, UUID.randomUUID(),
                        3, pile, pile, pile, at).isPresent());
            }
            var reopened = new SqlBodyRepository(source);
            assertThrows(IllegalStateException.class, () -> reopened.take(target, UUID.randomUUID(),
                    victimAccount, UUID.randomUUID(), 3, pile, pile, null, at.plusSeconds(1800)));
        }
    }

    @Test void simultaneousTakeRejectsStalePileAndRestoreKeepsOnlyRemainingItems() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        try (var keepAlive = source.getConnection(); var pool = Executors.newFixedThreadPool(2)) {
            var episodes = new SqlComaRepository(source);
            var bodies = new SqlBodyRepository(source);
            episodes.initialize();
            bodies.initialize();
            UUID victimAccount = UUID.randomUUID();
            UUID actor = UUID.randomUUID();
            UUID recipient = UUID.randomUUID();
            Instant at = Instant.parse("2026-10-07T10:00:00Z");
            var coma = new SqlComaRepository.Coma(UUID.randomUUID(), UUID.randomUUID(), at, false);
            episodes.down(coma);
            byte[] full = {64};
            byte[] half = {32};
            assertTrue(bodies.capture(coma, List.of(new SqlBodyRepository.Slot(0, full))));
            var first = pool.submit(() -> bodies.take(coma, actor, victimAccount, recipient, 0, full, half, half, at));
            var second = pool.submit(() -> bodies.take(coma, actor, victimAccount, recipient, 0, full, half, half, at));
            assertNotEquals(first.get().isPresent(), second.get().isPresent());
            assertTrue(bodies.capture(coma, List.of(new SqlBodyRepository.Slot(0, full))));
            assertArrayEquals(half, bodies.contents(coma.episode()).orElseThrow().getFirst().payload());
            assertEquals(1, bodies.pending(recipient).size());
            var receipt = bodies.pending(recipient).getFirst();
            assertArrayEquals(half, receipt.payload());
            var gm = new SqlGmRestrictions(source);
            UUID gmId = UUID.randomUUID();
            gm.join("scene", gmId);
            gm.block("scene", gmId, coma.characterId(), at.plusSeconds(60));
            assertThrows(IllegalStateException.class, () -> episodes.revive(coma, SqlComaRepository.Mode.COLLEAGUE, recipient, 250, at));
            gm.leave("scene", gmId);
            assertTrue(episodes.revive(coma, SqlComaRepository.Mode.COLLEAGUE, recipient, 250, at).isPresent());
            assertTrue(bodies.take(coma, actor, victimAccount, recipient, 0, half, half, null, at).isEmpty());
            assertEquals(SqlComaRepository.Mode.COLLEAGUE, episodes.find(coma.characterId()).orElseThrow().reviveMode());
            bodies.restoreComplete(coma.episode());
            assertTrue(bodies.contents(coma.episode()).isEmpty());
            bodies.acknowledge(recipient, receipt.id());
            bodies.acknowledge(recipient, receipt.id());
            assertTrue(bodies.pending(recipient).isEmpty());
        }
    }
}
