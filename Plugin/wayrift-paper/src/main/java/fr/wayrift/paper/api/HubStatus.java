package fr.wayrift.paper.api;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Persistent character admission state for a hub connector. */
public interface HubStatus {
    enum State { IDENTITY_REQUIRED, PLAYABLE, DOWN, REVIVE_AVAILABLE, REVIVED, WIPE_PENDING }

    CompletableFuture<State> status(UUID accountId);
}
