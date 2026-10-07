package fr.wayrift.groups.domain;

import java.util.Set;

public record GroupTitle(String id, String label, Set<GroupPermission> permissions) {
    public GroupTitle { permissions = Set.copyOf(permissions); }
}
