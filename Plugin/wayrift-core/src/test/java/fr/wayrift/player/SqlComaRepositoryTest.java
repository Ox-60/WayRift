package fr.wayrift.player;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SqlComaRepositoryTest {
    @Test void restartPreservesComaAndPendingReviveWithEpisodeGuard() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        try (var keepAlive = source.getConnection()) {
            var repository = new SqlComaRepository(source);
            repository.initialize();
            UUID characterId = UUID.randomUUID();
            Instant start = Instant.parse("2026-10-07T10:00:00Z");
            var coma = new SqlComaRepository.Coma(characterId, UUID.randomUUID(), start, false);
            repository.down(coma);
            var restarted = new SqlComaRepository(source);
            restarted.initialize();
            assertEquals(coma, restarted.find(characterId).orElseThrow());
            assertFalse(restarted.delivered(coma));
            assertTrue(restarted.revive(coma, SqlComaRepository.Mode.GM, null, 0, start).isPresent());
            assertTrue(restarted.revive(coma, SqlComaRepository.Mode.GM, null, 0, start).isEmpty());
            assertTrue(new SqlComaRepository(source).find(characterId).orElseThrow().revived());
            assertTrue(restarted.delivered(coma));
            var next = new SqlComaRepository.Coma(characterId, UUID.randomUUID(), start.plusSeconds(5), false);
            restarted.down(next);
            assertTrue(restarted.revive(coma, SqlComaRepository.Mode.GM, null, 0, start).isEmpty());
            assertEquals(next, restarted.find(characterId).orElseThrow());
        }
    }

    @Test void paidReviveObservesAllGmBlocksAndCannotDoubleCharge() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        try (var connection = source.getConnection()) {
            var repository = new SqlComaRepository(source);
            repository.initialize();
            var restrictions = new SqlGmRestrictions(source);
            UUID patient = UUID.randomUUID();
            UUID healer = UUID.randomUUID();
            UUID firstGm = UUID.randomUUID();
            UUID secondGm = UUID.randomUUID();
            Instant at = Instant.parse("2026-10-07T10:00:00Z");
            var coma = new SqlComaRepository.Coma(patient, UUID.randomUUID(), at, false);
            repository.down(coma);
            try (var seed = connection.prepareStatement("INSERT INTO wayrift_obol_balance (owner_id, balance) VALUES (?, ?)")) {
                seed.setString(1, patient.toString());
                seed.setLong(2, 175);
                seed.executeUpdate();
            }
            restrictions.join("first", firstGm);
            restrictions.join("second", secondGm);
            restrictions.block("first", firstGm, patient, at.plusSeconds(60));
            restrictions.block("second", secondGm, patient, at.plusSeconds(60));
            restrictions.leave("first", firstGm);
            assertThrows(IllegalStateException.class, () -> repository.revive(coma, SqlComaRepository.Mode.COLLEAGUE, healer, 250, at));
            assertEquals(175, balance(connection, patient.toString()));
            restrictions.pruneAbsent(java.util.Set.of(secondGm));
            assertThrows(IllegalStateException.class, () -> repository.revive(coma, SqlComaRepository.Mode.AUTOMATIC, null, 450, at));
            restrictions.disconnected(secondGm);
            assertEquals(new SqlComaRepository.Payment(175, 150, 25),
                    repository.revive(coma, SqlComaRepository.Mode.COLLEAGUE, healer, 250, at).orElseThrow());
            assertTrue(repository.revive(coma, SqlComaRepository.Mode.AUTOMATIC, null, 450, at).isEmpty());
            assertEquals(0, balance(connection, patient.toString()));
            assertEquals(150, balance(connection, healer.toString()));
            assertEquals(25, balance(connection, "capital"));
            assertTrue(repository.delivered(coma));
            var next = new SqlComaRepository.Coma(patient, UUID.randomUUID(), at, false);
            repository.down(next);
            assertEquals(new SqlComaRepository.Payment(0, 0, 0),
                    repository.revive(next, SqlComaRepository.Mode.AUTOMATIC, null, 450, at).orElseThrow());
            assertEquals(SqlComaRepository.Mode.AUTOMATIC, repository.find(patient).orElseThrow().reviveMode());
        }
    }

    @Test void automaticTariffHasDayAndNightThresholdsAndHalfPriceFloor() {
        Instant day = Instant.parse("2026-10-07T05:00:00Z");
        Instant night = Instant.parse("2026-10-07T20:00:00Z");
        assertTrue(ReviveTariff.automatic(day, day.plusSeconds(899), ZoneOffset.UTC).isEmpty());
        assertEquals(450, ReviveTariff.automatic(day, day.plusSeconds(900), ZoneOffset.UTC).orElseThrow());
        assertEquals(225, ReviveTariff.automatic(day, day.plusSeconds(8100), ZoneOffset.UTC).orElseThrow());
        assertTrue(ReviveTariff.automatic(night, night.plusSeconds(3599), ZoneOffset.UTC).isEmpty());
        assertEquals(750, ReviveTariff.automatic(night, night.plusSeconds(3600), ZoneOffset.UTC).orElseThrow());
        assertEquals(375, ReviveTariff.automatic(night, night.plusSeconds(12000), ZoneOffset.UTC).orElseThrow());
    }

    private static long balance(java.sql.Connection connection, String owner) throws Exception {
        try (var statement = connection.prepareStatement("SELECT balance FROM wayrift_obol_balance WHERE owner_id = ?")) {
            statement.setString(1, owner);
            try (var result = statement.executeQuery()) { return result.next() ? result.getLong(1) : 0; }
        }
    }
}
