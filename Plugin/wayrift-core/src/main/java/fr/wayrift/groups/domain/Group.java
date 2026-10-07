package fr.wayrift.groups.domain;

import java.util.Map;
import java.util.UUID;

public record Group(UUID id, String name, GroupTier tier, UUID chiefId, UUID heirId,
                    Map<UUID, GroupMember> members, Map<String, GroupTitle> titles,
                    Map<UUID, GroupInvitation> invitations, long revision, long createdAt) {
    public Group {
        members = Map.copyOf(members);
        titles = Map.copyOf(titles);
        invitations = Map.copyOf(invitations);
    }

    public boolean allows(UUID playerId, GroupPermission permission) {
        GroupMember member = members.get(playerId);
        if (member == null) return false;
        if (chiefId.equals(playerId)) return true;
        return member.titles().keySet().stream().map(titles::get)
                .anyMatch(title -> title != null && title.permissions().contains(permission));
    }

    public long memberCount() {
        return members.values().stream().filter(member -> member.kind() == MemberKind.MEMBER).count();
    }

    public Group changed(String nextName, UUID nextChief, UUID nextHeir,
                         Map<UUID, GroupMember> nextMembers, Map<String, GroupTitle> nextTitles,
                         Map<UUID, GroupInvitation> nextInvitations) {
        return new Group(id, nextName, tier, nextChief, nextHeir, nextMembers, nextTitles,
                nextInvitations, revision + 1, createdAt);
    }
}
