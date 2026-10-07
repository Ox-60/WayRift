package fr.wayrift.groups.application;

import fr.wayrift.groups.domain.Group;
import java.util.UUID;

public record GroupChange(UUID groupId, Group before, Group after) {
    public GroupChange {
        if (groupId == null || (before == null && after == null)
                || (before != null && !groupId.equals(before.id()))
                || (after != null && !groupId.equals(after.id()))
                || (before != null && after != null && after.revision() != before.revision() + 1)) {
            throw new IllegalArgumentException("Changement de groupe incohérent");
        }
    }
    public static GroupChange create(Group group) { return new GroupChange(group.id(), null, group); }
    public static GroupChange update(Group before, Group after) { return new GroupChange(before.id(), before, after); }
}
