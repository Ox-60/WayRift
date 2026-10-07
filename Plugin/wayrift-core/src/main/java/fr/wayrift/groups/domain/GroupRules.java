package fr.wayrift.groups.domain;

import java.time.Duration;
import java.util.Map;

public record GroupRules(int maxMemberships, Map<GroupTier, Integer> capacities,
                         Duration invitationLifetime, int minNameLength, int maxNameLength) {
    public GroupRules {
        capacities = Map.copyOf(capacities);
        if (maxMemberships < 1 || minNameLength < 1 || maxNameLength < minNameLength
                || invitationLifetime.isNegative() || invitationLifetime.isZero()) {
            throw new IllegalArgumentException("Configuration des groupes invalide");
        }
        for (GroupTier tier : GroupTier.values()) {
            if (capacities.getOrDefault(tier, 0) < 1) throw new IllegalArgumentException("Capacité invalide : " + tier);
        }
    }

    public static GroupRules defaults() {
        return new GroupRules(2, Map.of(GroupTier.GROUP, 15, GroupTier.ORGANIZATION_SIMPLE, 30,
                GroupTier.ORGANIZATION_ADVANCED, 50), Duration.ofMinutes(10), 3, 32);
    }
}
