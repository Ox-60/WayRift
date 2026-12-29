package fr.wayrift.identity;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class SqlIdentityRepositoryTest {
    @TempDir Path directory;
    private static final Instant ACCEPTED = Instant.parse("2026-10-07T10:00:00Z");

    private SqlIdentityRepository open() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:file:" + directory.resolve("identity") + ";MODE=MySQL");
        var store = new SqlIdentityRepository(source);
        store.initialize();
        return store;
    }

    @Test void firstLoginAndReconnectDoNotCreateOrReplaceCharacter() throws Exception {
        UUID account = UUID.randomUUID();
        var store = open();
        assertTrue(store.login(account).isEmpty());
        var identity = store.create(account, "Émile Rivière", ACCEPTED);
        assertNotEquals(account, identity.characterId());
        var restarted = open();
        assertEquals(identity, restarted.login(account).orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> restarted.create(account, "Jean Forêt", ACCEPTED));
        assertEquals("Émilie Rivière", restarted.create(UUID.randomUUID(), "Émilie Rivière", ACCEPTED).name());
        assertEquals("Aurore Belle", restarted.create(UUID.randomUUID(), " Aurore  Belle ", ACCEPTED).name());
    }

    @Test void concurrentIdenticalNamesCanBothCommit() throws Exception {
        var firstStore = open();
        var secondStore = open();
        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var first = workers.submit(() -> tryCreate(firstStore, "Robin Martin", start));
            var second = workers.submit(() -> tryCreate(secondStore, "Robin Martin", start));
            start.countDown();
            assertTrue(first.get(5, TimeUnit.SECONDS));
            assertTrue(second.get(5, TimeUnit.SECONDS));
        }
    }

    private static boolean tryCreate(SqlIdentityRepository store, String name, CountDownLatch start) throws Exception {
        if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test de concurrence non démarré.");
        try {
            store.create(UUID.randomUUID(), name, ACCEPTED);
            return true;
        } catch (IllegalArgumentException refused) {
            return false;
        }
    }
}
