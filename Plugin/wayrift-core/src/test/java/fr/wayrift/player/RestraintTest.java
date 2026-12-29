package fr.wayrift.player;

import java.time.Instant;
import java.util.UUID;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RestraintTest {
    @Test void guardReturnResetsOnlyTheirOwnRestraint() {
        Instant start = Instant.parse("2026-10-07T10:00:00Z");
        var boots = new Restraint(UUID.randomUUID(), Restraint.Kind.CUFFS, UUID.randomUUID(), null);
        var hood = new Restraint(UUID.randomUUID(), Restraint.Kind.HOOD, UUID.randomUUID(), null);
        assertTrue(Restraint.withinGuardRange(225));
        assertFalse(Restraint.withinGuardRange(225.01));
        boots = boots.observe(false, start);
        hood = hood.observe(false, start);
        assertFalse(boots.removable(start.plusSeconds(59)));
        assertTrue(boots.observe(false, start.plusSeconds(119)).removable(start.plusSeconds(180)));
        boots = boots.observe(true, start.plusSeconds(59)).observe(false, start.plusSeconds(60));
        assertFalse(boots.removable(start.plusSeconds(179)));
        assertTrue(boots.removable(start.plusSeconds(180)));
        assertTrue(hood.removable(start.plusSeconds(60)));
    }

    @Test void eachRestraintPersistsAndAnOldRemovalCannotDeleteReplacement() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        try (var connection = source.getConnection()) {
            var repository = new SqlRestraintRepository(source);
            repository.initialize();
            UUID prisoner = UUID.randomUUID();
            var boots = new Restraint(UUID.randomUUID(), Restraint.Kind.CUFFS, UUID.randomUUID(), null);
            var hood = new Restraint(UUID.randomUUID(), Restraint.Kind.HOOD, UUID.randomUUID(), null);
            repository.apply(prisoner, boots);
            repository.apply(prisoner, hood);
            var restarted = new SqlRestraintRepository(source);
            assertEquals(2, restarted.find(prisoner).size());
            assertTrue(restarted.find(prisoner).contains(hood));
            assertTrue(restarted.release(prisoner, boots));
            var replacement = new Restraint(UUID.randomUUID(), Restraint.Kind.CUFFS, UUID.randomUUID(), null);
            restarted.apply(prisoner, replacement);
            assertFalse(repository.release(prisoner, boots));
            assertTrue(repository.find(prisoner).contains(replacement));
            assertTrue(repository.find(prisoner).contains(hood));
        }
    }
}
