package fr.wayrift.groups.domain;

import java.util.Map;
import java.util.UUID;

public record GroupMember(UUID playerId, String lastKnownName, MemberKind kind, long joinedAt,
                          Map<String, Long> titles) {
    public GroupMember { titles = Map.copyOf(titles); }
}
