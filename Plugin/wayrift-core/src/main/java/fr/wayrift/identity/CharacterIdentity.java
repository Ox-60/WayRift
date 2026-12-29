package fr.wayrift.identity;

import java.time.Instant;
import java.util.UUID;

public record CharacterIdentity(UUID accountId, UUID characterId, String name, Instant oathAcceptedAt,
                                boolean identityRequired, String givenName, String familyName) {
    public CharacterIdentity(UUID accountId, UUID characterId, String name, Instant oathAcceptedAt, boolean identityRequired) {
        this(accountId, characterId, name, oathAcceptedAt, identityRequired, null, null);
    }

    public CharacterIdentity(UUID accountId, UUID characterId, String name, Instant oathAcceptedAt) {
        this(accountId, characterId, name, oathAcceptedAt, false);
    }
}
