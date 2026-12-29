package fr.wayrift.paper.api;

import fr.wayrift.identity.CharacterIdentity;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface IdentityApi {
    CompletableFuture<Optional<CharacterIdentity>> activeCharacter(UUID accountId);
}
