package fr.wayrift.groups.application;

import fr.wayrift.groups.domain.Group;
import fr.wayrift.groups.domain.GroupException;
import fr.wayrift.groups.domain.GroupRegistry;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public final class GroupApplication implements AutoCloseable {
    private final GroupRepository repository;
    private final Clock clock;
    private final ThreadPoolExecutor writer;
    private volatile GroupRegistry registry = new GroupRegistry(List.of());
    private volatile boolean ready;
    private volatile boolean closing;

    public GroupApplication(GroupRepository repository, Clock clock, int queueCapacity) {
        this.repository = repository;
        this.clock = clock;
        writer = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(queueCapacity),
                task -> new Thread(task, "WayRift-group-storage"), new ThreadPoolExecutor.AbortPolicy());
    }

    public CompletableFuture<Void> start() {
        return submit(() -> { registry = new GroupRegistry(repository.load()); ready = true; return null; });
    }
    public boolean ready() { return ready && !closing; }
    public GroupRegistry snapshot() {
        if (!ready()) throw new GroupException("storage-unavailable", "Groupes indisponibles. Réessayez ou ouvrez un ticket d'assistance.");
        return registry;
    }

    public CompletableFuture<List<GroupChange>> mutate(UUID actor, String action,
            Function<GroupRegistry, List<GroupChange>> operation) {
        if (!ready()) return CompletableFuture.failedFuture(new GroupException("storage-unavailable", "Stockage des groupes indisponible."));
        return submit(() -> {
            if (!ready) throw new GroupException("storage-unavailable", "Stockage indisponible : vérification et redémarrage nécessaires.");
            List<GroupChange> changes = List.copyOf(operation.apply(registry));
            if (changes.isEmpty()) return changes;
            GroupRegistry updated = registry;
            for (GroupChange change : changes) updated = updated.replace(change.groupId(), change.after());
            try {
                repository.commit(changes, new GroupAudit(UUID.randomUUID(), actor, action, clock.millis()));
            } catch (Exception error) {
                ready = false;
                throw error;
            }
            registry = updated;
            return changes;
        });
    }

    private <Result> CompletableFuture<Result> submit(CheckedSupplier<Result> task) {
        CompletableFuture<Result> result = new CompletableFuture<>();
        try {
            writer.execute(() -> { try { result.complete(task.get()); } catch (Exception error) { result.completeExceptionally(error); } });
        } catch (RejectedExecutionException error) {
            result.completeExceptionally(new GroupException("storage-busy", "Le serveur traite trop de demandes. Réessayez dans un instant."));
        }
        return result;
    }

    @Override public void close() throws Exception {
        closing = true;
        writer.shutdown();
        if (!writer.awaitTermination(10, TimeUnit.SECONDS)) throw new IllegalStateException("Écritures encore en cours : attendre leur fin avant de fermer le stockage.");
        repository.close();
        ready = false;
    }
    @FunctionalInterface private interface CheckedSupplier<Result> { Result get() throws Exception; }
}
