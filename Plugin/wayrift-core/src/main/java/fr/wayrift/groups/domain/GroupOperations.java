package fr.wayrift.groups.domain;

import java.text.Normalizer;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GroupOperations {
    private final GroupRules rules;
    private final Clock clock;

    public GroupOperations(GroupRules rules, Clock clock) { this.rules = rules; this.clock = clock; }

    public Group create(GroupRegistry registry, UUID playerId, String playerName, String requestedName) {
        requireMembershipSlot(registry, playerId);
        String name = Normalizer.normalize(requestedName.strip(), Normalizer.Form.NFC);
        int length = name.codePointCount(0, name.length());
        if (length < rules.minNameLength() || length > rules.maxNameLength()
                || !name.matches("[\\p{L}\\p{N}][\\p{L}\\p{N} _-]*")) {
            throw new GroupException("name-invalid", "Nom : " + rules.minNameLength() + " à "
                    + rules.maxNameLength() + " caractères, lettres, chiffres, espaces, _ ou -.");
        }
        if (registry.nameExists(name)) throw new GroupException("name-taken", "Ce nom est déjà utilisé.");
        long now = clock.millis();
        GroupMember chief = new GroupMember(playerId, playerName, MemberKind.MEMBER, now, Map.of("membre", now));
        return new Group(UUID.randomUUID(), name, GroupTier.GROUP, playerId, null, Map.of(playerId, chief),
                Map.of("membre", new GroupTitle("membre", "Membre", java.util.Set.of())), Map.of(), 0, now);
    }

    public Group invite(Group group, UUID actor, UUID target, String targetName, MemberKind kind) {
        requirePermission(group, actor, GroupPermission.INVITE);
        if (group.members().containsKey(target)) throw new GroupException("already-member", "Ce joueur appartient déjà au groupe.");
        if (kind == MemberKind.MEMBER && group.memberCount() >= rules.capacities().get(group.tier())) {
            throw new GroupException("group-full", "Le groupe a atteint sa capacité de membres.");
        }
        Map<UUID, GroupInvitation> invitations = new HashMap<>(group.invitations());
        invitations.values().removeIf(invitation -> invitation.expiresAt() <= clock.millis());
        invitations.put(target, new GroupInvitation(target, targetName, actor, kind,
                clock.millis() + rules.invitationLifetime().toMillis()));
        return changed(group, group.members(), group.titles(), invitations, group.chiefId(), group.heirId());
    }

    public Group accept(GroupRegistry registry, Group group, UUID target, String targetName) {
        GroupInvitation invitation = group.invitations().get(target);
        if (invitation == null || invitation.expiresAt() <= clock.millis()) {
            throw new GroupException("invitation-missing", "Invitation absente ou expirée.");
        }
        requirePermission(group, invitation.inviterId(), GroupPermission.INVITE);
        requireMembershipSlot(registry, target);
        if (group.members().containsKey(target)) throw new GroupException("already-member", "Vous êtes déjà dans ce groupe.");
        if (invitation.kind() == MemberKind.MEMBER && group.memberCount() >= rules.capacities().get(group.tier())) {
            throw new GroupException("group-full", "Le groupe est désormais complet.");
        }
        Map<UUID, GroupMember> members = new HashMap<>(group.members());
        members.put(target, new GroupMember(target, targetName, invitation.kind(), clock.millis(), Map.of("membre", clock.millis())));
        Map<UUID, GroupInvitation> invitations = new HashMap<>(group.invitations());
        invitations.remove(target);
        return changed(group, members, group.titles(), invitations, group.chiefId(), group.heirId());
    }

    public Group decline(Group group, UUID actor) {
        if (!group.invitations().containsKey(actor)) throw new GroupException("invitation-missing", "Aucune invitation à refuser.");
        Map<UUID, GroupInvitation> invitations = new HashMap<>(group.invitations());
        invitations.remove(actor);
        return changed(group, group.members(), group.titles(), invitations, group.chiefId(), group.heirId());
    }

    public Group createTitle(Group group, UUID actor, String requestedId, String label) {
        requireChief(group, actor);
        String id = requestedId.toLowerCase(java.util.Locale.ROOT);
        if (!id.matches("[a-z][a-z0-9_-]{1,23}") || label.isBlank() || label.length() > 48
                || label.chars().anyMatch(Character::isISOControl)) {
            throw new GroupException("title-invalid", "Identifiant de titre : 2–24 caractères simples ; libellé : 1–48 caractères.");
        }
        if (group.titles().containsKey(id)) throw new GroupException("title-exists", "Ce titre existe déjà.");
        Map<String, GroupTitle> titles = new HashMap<>(group.titles());
        titles.put(id, new GroupTitle(id, label, java.util.Set.of()));
        return changed(group, group.members(), titles, group.invitations(), group.chiefId(), group.heirId());
    }

    public Group deleteTitle(Group group, UUID actor, String titleId) {
        requireChief(group, actor);
        requireTitle(group, titleId);
        if (titleId.equals("membre")) throw new GroupException("base-title", "Le titre de base ne peut pas être supprimé.");
        Map<String, GroupTitle> titles = new HashMap<>(group.titles());
        titles.remove(titleId);
        Map<UUID, GroupMember> members = new HashMap<>();
        group.members().forEach((playerId, member) -> {
            Map<String, Long> assignments = new HashMap<>(member.titles());
            assignments.remove(titleId);
            members.put(playerId, memberWithTitles(member, assignments));
        });
        return changed(group, members, titles, group.invitations(), group.chiefId(), group.heirId());
    }

    public Group permission(Group group, UUID actor, String titleId, GroupPermission permission, boolean grant) {
        requirePermission(group, actor, GroupPermission.MANAGE_PERMISSIONS);
        if (!group.allows(actor, permission)) throw new GroupException("permission-delegation", "Vous ne pouvez gérer que vos propres permissions.");
        GroupTitle title = requireTitle(group, titleId);
        EnumSet<GroupPermission> permissions = EnumSet.noneOf(GroupPermission.class);
        permissions.addAll(title.permissions());
        if (grant) permissions.add(permission); else permissions.remove(permission);
        Map<String, GroupTitle> titles = new HashMap<>(group.titles());
        titles.put(titleId, new GroupTitle(title.id(), title.label(), permissions));
        return changed(group, group.members(), titles, group.invitations(), group.chiefId(), group.heirId());
    }

    public Group assignTitle(Group group, UUID actor, UUID target, String titleId, boolean assign) {
        requirePermission(group, actor, GroupPermission.ASSIGN_TITLE);
        GroupTitle title = requireTitle(group, titleId);
        for (GroupPermission permission : title.permissions()) {
            if (!group.allows(actor, permission)) throw new GroupException("permission-delegation", "Ce titre contient des droits que vous ne possédez pas.");
        }
        GroupMember member = requireMember(group, target);
        if (!assign && titleId.equals("membre")) throw new GroupException("base-title", "Le titre de base reste attribué.");
        Map<String, Long> assignments = new HashMap<>(member.titles());
        if (assign) assignments.putIfAbsent(titleId, clock.millis()); else assignments.remove(titleId);
        Map<UUID, GroupMember> members = new HashMap<>(group.members());
        members.put(target, memberWithTitles(member, assignments));
        return changed(group, members, group.titles(), group.invitations(), group.chiefId(), group.heirId());
    }

    public Group designateHeir(Group group, UUID actor, UUID target) {
        requireChief(group, actor);
        if (target != null && (target.equals(actor) || requireMember(group, target).kind() != MemberKind.MEMBER)) {
            throw new GroupException("heir-invalid", "L'héritier doit être un autre membre, pas un adhérent.");
        }
        return changed(group, group.members(), group.titles(), group.invitations(), group.chiefId(), target);
    }

    public Group transfer(Group group, UUID actor, UUID target) {
        requireChief(group, actor);
        if (actor.equals(target) || requireMember(group, target).kind() != MemberKind.MEMBER) {
            throw new GroupException("chief-invalid", "Choisissez un autre membre comme chef.");
        }
        Map<UUID, GroupMember> members = new HashMap<>(group.members());
        members.put(actor, memberWithTitles(members.get(actor), Map.of("membre", clock.millis())));
        return changed(group, members, group.titles(), group.invitations(), target, null);
    }

    public Group kick(Group group, UUID actor, UUID target) {
        requirePermission(group, actor, GroupPermission.KICK);
        if (target.equals(group.chiefId())) throw new GroupException("chief-protected", "Le chef doit transmettre son rôle ou quitter lui-même.");
        if (target.equals(actor)) throw new GroupException("use-leave", "Utilisez /f leave pour quitter le groupe.");
        return depart(group, target, DepartureCause.LEAVE);
    }

    public Group depart(Group group, UUID target, DepartureCause cause) {
        requireMember(group, target);
        Map<UUID, GroupMember> members = new HashMap<>(group.members());
        members.remove(target);
        if (members.values().stream().noneMatch(member -> member.kind() == MemberKind.MEMBER)) return null;
        UUID chief = group.chiefId();
        if (chief.equals(target)) chief = successor(group, members, cause);
        UUID heir = target.equals(group.heirId()) ? null : group.heirId();
        if (chief.equals(heir)) heir = null;
        Map<UUID, GroupInvitation> invitations = new HashMap<>(group.invitations());
        invitations.values().removeIf(invitation -> invitation.inviterId().equals(target));
        return changed(group, members, group.titles(), invitations, chief, heir);
    }

    public Group dissolve(Group group, UUID actor) { requireChief(group, actor); return null; }

    private UUID successor(Group group, Map<UUID, GroupMember> members, DepartureCause cause) {
        if (cause == DepartureCause.WIPE && group.heirId() != null) {
            GroupMember heir = members.get(group.heirId());
            if (heir != null && heir.kind() == MemberKind.MEMBER) return heir.playerId();
        }
        Map<UUID, Long> responsibility = new HashMap<>();
        for (GroupMember member : members.values()) {
            if (member.kind() != MemberKind.MEMBER) continue;
            member.titles().forEach((titleId, assignedAt) -> {
                if (group.titles().get(titleId).permissions().contains(GroupPermission.RESPONSIBILITY)) {
                    responsibility.merge(member.playerId(), assignedAt, Math::min);
                }
            });
        }
        if (responsibility.isEmpty()) {
            members.values().stream().filter(member -> member.kind() == MemberKind.MEMBER)
                    .forEach(member -> responsibility.put(member.playerId(), member.joinedAt()));
        }
        long earliest = responsibility.values().stream().min(Long::compare).orElseThrow();
        var candidates = new ArrayList<>(responsibility.entrySet().stream()
                .filter(entry -> entry.getValue() == earliest).map(Map.Entry::getKey).toList());
        candidates.sort(Comparator.comparing(UUID::toString));
        if (candidates.size() != 1) throw new GroupException("succession-tie", "Égalité exacte d'ancienneté : désignez un chef avant le départ, ou contactez le staff.");
        return candidates.getFirst();
    }

    public static void requireChief(Group group, UUID actor) {
        if (!group.chiefId().equals(actor)) throw new GroupException("chief-required", "Action réservée au chef du groupe.");
    }
    public static void requirePermission(Group group, UUID actor, GroupPermission permission) {
        if (!group.allows(actor, permission)) throw new GroupException("permission-denied", "Permission de groupe requise : " + permission.key());
    }
    private GroupMember requireMember(Group group, UUID playerId) {
        GroupMember member = group.members().get(playerId);
        if (member == null) throw new GroupException("member-missing", "Ce joueur n'appartient pas au groupe.");
        return member;
    }
    private GroupTitle requireTitle(Group group, String titleId) {
        GroupTitle title = group.titles().get(titleId);
        if (title == null) throw new GroupException("title-missing", "Titre introuvable : " + titleId);
        return title;
    }
    private void requireMembershipSlot(GroupRegistry registry, UUID playerId) {
        if (registry.forPlayer(playerId).size() >= rules.maxMemberships()) {
            throw new GroupException("membership-limit", "Limite atteinte : " + rules.maxMemberships() + " groupes par joueur.");
        }
    }
    private GroupMember memberWithTitles(GroupMember member, Map<String, Long> titles) {
        return new GroupMember(member.playerId(), member.lastKnownName(), member.kind(), member.joinedAt(), titles);
    }
    private Group changed(Group group, Map<UUID, GroupMember> members, Map<String, GroupTitle> titles,
                          Map<UUID, GroupInvitation> invitations, UUID chief, UUID heir) {
        return group.changed(group.name(), chief, heir, members, titles, invitations);
    }
}
