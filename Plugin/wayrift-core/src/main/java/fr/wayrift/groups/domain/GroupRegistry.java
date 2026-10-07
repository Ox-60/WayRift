package fr.wayrift.groups.domain;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class GroupRegistry {
    private final Map<UUID, Group> groups;
    private final Map<String, UUID> names;
    private final Map<UUID, Set<UUID>> memberships;

    public GroupRegistry(Collection<Group> values) {
        Map<UUID, Group> nextGroups = new HashMap<>();
        Map<String, UUID> nextNames = new HashMap<>();
        Map<UUID, Set<UUID>> nextMemberships = new HashMap<>();
        for (Group group : values) {
            if (nextGroups.put(group.id(), group) != null || nextNames.put(key(group.name()), group.id()) != null) {
                throw new IllegalArgumentException("Identifiant ou nom de groupe dupliqué");
            }
            validate(group);
            for (GroupMember member : group.members().values()) {
                if (!group.titles().keySet().containsAll(member.titles().keySet())) {
                    throw new IllegalArgumentException("Titre de membre introuvable");
                }
                nextMemberships.computeIfAbsent(member.playerId(), ignored -> new HashSet<>()).add(group.id());
            }
        }
        groups = Map.copyOf(nextGroups);
        names = Map.copyOf(nextNames);
        Map<UUID, Set<UUID>> frozen = new HashMap<>();
        nextMemberships.forEach((player, entries) -> frozen.put(player, Set.copyOf(entries)));
        memberships = Map.copyOf(frozen);
    }

    public static String key(String name) { return name.toLowerCase(Locale.ROOT); }
    public Collection<Group> all() { return groups.values(); }
    public Group require(UUID id) {
        Group group = groups.get(id);
        if (group == null) throw new GroupException("group-missing", "Ce groupe n'existe plus.");
        return group;
    }
    public Group find(String name) {
        UUID id = names.get(key(name));
        if (id == null) throw new GroupException("group-missing", "Groupe introuvable : " + name);
        return require(id);
    }
    public List<Group> forPlayer(UUID playerId) {
        return memberships.getOrDefault(playerId, Set.of()).stream().map(groups::get)
                .sorted(java.util.Comparator.comparing(Group::name)).toList();
    }
    public boolean nameExists(String name) { return names.containsKey(key(name)); }
    public GroupRegistry replace(UUID id, Group updated) {
        Group previous = groups.get(id);
        Map<UUID, Group> nextGroups = new HashMap<>(groups);
        Map<String, UUID> nextNames = new HashMap<>(names);
        Map<UUID, Set<UUID>> nextMemberships = new HashMap<>(memberships);
        if (previous != null) {
            nextGroups.remove(id);
            nextNames.remove(key(previous.name()));
            previous.members().keySet().forEach(player -> {
                Set<UUID> entries = new HashSet<>(nextMemberships.get(player));
                entries.remove(id);
                if (entries.isEmpty()) nextMemberships.remove(player);
                else nextMemberships.put(player, Set.copyOf(entries));
            });
        }
        if (updated != null) {
            validate(updated);
            if (!id.equals(updated.id()) || nextNames.containsKey(key(updated.name()))) {
                throw new IllegalArgumentException("Identifiant ou nom de groupe incohérent");
            }
            nextGroups.put(id, updated);
            nextNames.put(key(updated.name()), id);
            updated.members().keySet().forEach(player -> {
                Set<UUID> entries = new HashSet<>(nextMemberships.getOrDefault(player, Set.of()));
                entries.add(id);
                nextMemberships.put(player, Set.copyOf(entries));
            });
        }
        return new GroupRegistry(nextGroups, nextNames, nextMemberships);
    }

    private GroupRegistry(Map<UUID, Group> groups, Map<String, UUID> names, Map<UUID, Set<UUID>> memberships) {
        this.groups = Map.copyOf(groups);
        this.names = Map.copyOf(names);
        this.memberships = Map.copyOf(memberships);
    }

    private static void validate(Group group) {
        GroupMember chief = group.members().get(group.chiefId());
        if (chief == null || chief.kind() != MemberKind.MEMBER || !group.titles().containsKey("membre")) {
            throw new IllegalArgumentException("Groupe incohérent : " + group.id());
        }
        group.members().forEach((player, member) -> {
            if (!player.equals(member.playerId()) || !member.titles().containsKey("membre")
                    || !group.titles().keySet().containsAll(member.titles().keySet())) {
                throw new IllegalArgumentException("Membre ou titres incohérents");
            }
        });
        group.titles().forEach((titleId, title) -> {
            if (!titleId.equals(title.id())) throw new IllegalArgumentException("Identifiant de titre incohérent");
        });
        if (group.heirId() != null) {
            GroupMember heir = group.members().get(group.heirId());
            if (heir == null || heir.kind() != MemberKind.MEMBER || group.heirId().equals(group.chiefId())) {
                throw new IllegalArgumentException("Héritier incohérent");
            }
        }
    }
}
