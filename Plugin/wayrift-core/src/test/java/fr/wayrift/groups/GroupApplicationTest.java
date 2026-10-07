package fr.wayrift.groups;

import fr.wayrift.groups.application.*;
import fr.wayrift.groups.domain.*;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GroupApplicationTest {
    private final TestClock clock = new TestClock();
    private final UUID chief = UUID.randomUUID();
    private final GroupOperations operations = new GroupOperations(GroupRules.defaults(), clock);

    private static final class MemoryRepository implements GroupRepository {
        private GroupRegistry registry = new GroupRegistry(List.of());
        private boolean fail;
        private int commits;
        @Override public List<Group> load() { return List.copyOf(registry.all()); }
        @Override public void commit(List<GroupChange> changes, GroupAudit audit) throws IOException {
            if (fail) throw new IOException("Test failure");
            for (GroupChange change : changes) registry = registry.replace(change.groupId(), change.after());
            commits++;
        }
    }

    @Test void startupMustFinishBeforeAnyReadOrMutation() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        try (GroupApplication application = new GroupApplication(repository, clock, 16)) {
            assertFalse(application.ready());
            assertThrows(GroupException.class, application::snapshot);
            assertThrows(CompletionException.class, () -> application.mutate(chief, "test", ignored -> List.of()).join());
            application.start().get(3, TimeUnit.SECONDS);
            assertTrue(application.ready());
        }
    }

    @Test void commitCompletesBeforeNewSnapshotIsVisible() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        try (GroupApplication application = new GroupApplication(repository, clock, 16)) {
            application.start().get(3, TimeUnit.SECONDS);
            GroupRegistry old = application.snapshot();
            application.mutate(chief, "create", registry -> List.of(GroupChange.create(
                    operations.create(registry, chief, "Chef", "Aube")))).get(3, TimeUnit.SECONDS);
            assertTrue(old.all().isEmpty());
            assertEquals(1, repository.commits);
            assertEquals(repository.load(), List.copyOf(application.snapshot().all()));
        }
    }

    @Test void storageFailureFailsClosedWithoutPublishingProposedState() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        try (GroupApplication application = new GroupApplication(repository, clock, 16)) {
            application.start().get(3, TimeUnit.SECONDS);
            GroupRegistry old = application.snapshot();
            repository.fail = true;
            assertThrows(CompletionException.class, () -> application.mutate(chief, "create", registry ->
                    List.of(GroupChange.create(operations.create(registry, chief, "Chef", "Aube")))).join());
            assertTrue(old.all().isEmpty());
            assertTrue(repository.load().isEmpty());
            assertFalse(application.ready());
            assertThrows(GroupException.class, application::snapshot);
        }
    }

    @Test void concurrentAcceptsCannotOverfillLastMemberSlot() throws Exception {
        GroupOperations limited = new GroupOperations(new GroupRules(2, Map.of(GroupTier.GROUP, 2,
                GroupTier.ORGANIZATION_SIMPLE, 30, GroupTier.ORGANIZATION_ADVANCED, 50), Duration.ofMinutes(10), 3, 32), clock);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        Group group = limited.create(new GroupRegistry(List.of()), chief, "Chef", "Aube");
        group = limited.invite(group, chief, first, "Premier", MemberKind.MEMBER);
        group = limited.invite(group, chief, second, "Second", MemberKind.MEMBER);
        MemoryRepository repository = new MemoryRepository();
        repository.registry = new GroupRegistry(List.of(group));
        UUID groupId = group.id();
        try (GroupApplication application = new GroupApplication(repository, clock, 16)) {
            application.start().get(3, TimeUnit.SECONDS);
            List<CompletableFuture<List<GroupChange>>> futures = List.of(first, second).stream().map(player ->
                    application.mutate(player, "accept", registry -> {
                        Group before = registry.require(groupId);
                        return List.of(GroupChange.update(before, limited.accept(registry, before, player, player.toString())));
                    })).toList();
            long accepted = futures.stream().map(future -> future.handle((result, error) -> error == null).join())
                    .filter(Boolean::booleanValue).count();
            assertEquals(1, accepted);
            assertEquals(2, application.snapshot().require(groupId).memberCount());
            assertEquals(1, repository.commits);
            assertTrue(application.ready());
        }
    }

    @Test void invalidSecondGroupInBatchDoesNotModifyFirstGroup() throws Exception {
        Group first = operations.create(new GroupRegistry(List.of()), chief, "Chef", "Premier");
        Group second = operations.create(new GroupRegistry(List.of(first)), chief, "Chef", "Second");
        MemoryRepository repository = new MemoryRepository();
        repository.registry = new GroupRegistry(List.of(first, second));
        try (GroupApplication application = new GroupApplication(repository, clock, 16)) {
            application.start().get(3, TimeUnit.SECONDS);
            assertThrows(CompletionException.class, () -> application.mutate(chief, "batch", registry -> {
                GroupChange removal = GroupChange.update(registry.require(first.id()), null);
                registry.require(UUID.randomUUID());
                return List.of(removal);
            }).join());
            assertEquals(2, application.snapshot().all().size());
            assertEquals(0, repository.commits);
            assertTrue(application.ready());
        }
    }

    @Test void boundedQueueRejectsExcessWithoutBlockingCaller() throws Exception {
        CountDownLatch running = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        try (GroupApplication application = new GroupApplication(new MemoryRepository(), clock, 1)) {
            application.start().get(3, TimeUnit.SECONDS);
            var first = application.mutate(chief, "hold", registry -> {
                running.countDown();
                try { if (!release.await(3, TimeUnit.SECONDS)) throw new IllegalStateException("Timeout"); }
                catch (InterruptedException error) { Thread.currentThread().interrupt(); throw new IllegalStateException(error); }
                return List.of();
            });
            assertTrue(running.await(3, TimeUnit.SECONDS));
            var second = application.mutate(chief, "queued", ignored -> List.of());
            var third = application.mutate(chief, "overflow", ignored -> List.of());
            try {
                var error = assertThrows(CompletionException.class, third::join);
                assertEquals("storage-busy", ((GroupException) error.getCause()).code());
            } finally { release.countDown(); }
            first.get(3, TimeUnit.SECONDS);
            second.get(3, TimeUnit.SECONDS);
        }
    }
}
