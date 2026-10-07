package fr.wayrift.groups;

import fr.wayrift.groups.domain.*;
import java.time.Duration;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GroupOperationsTest {
    private final TestClock clock = new TestClock();
    private final GroupOperations operations = new GroupOperations(GroupRules.defaults(), clock);
    private final UUID chief = UUID.randomUUID();

    private Group create() { return operations.create(new GroupRegistry(List.of()), chief, "Chef", "Aube"); }
    private Group join(Group group, UUID player, MemberKind kind) {
        clock.advance(100);
        Group invited = operations.invite(group, group.chiefId(), player, player.toString(), kind);
        return operations.accept(new GroupRegistry(List.of(invited)), invited, player, player.toString());
    }
    private Group title(Group group, String id, GroupPermission... permissions) {
        Group updated = operations.createTitle(group, chief, id, id);
        for (GroupPermission permission : permissions) updated = operations.permission(updated, chief, id, permission, true);
        return updated;
    }
    private void error(String code, Runnable operation) { assertEquals(code, assertThrows(GroupException.class, operation::run).code()); }

    @Test void chiefHasAllPowersButNewMembersHaveNone() {
        UUID member = UUID.randomUUID();
        Group group = join(create(), member, MemberKind.MEMBER);
        for (GroupPermission permission : GroupPermission.values()) {
            assertTrue(group.allows(chief, permission));
            assertFalse(group.allows(member, permission));
            assertFalse(group.allows(UUID.randomUUID(), permission));
        }
    }

    @Test void duplicateNamesAreCaseInsensitiveAndNormalized() {
        Group group = operations.create(new GroupRegistry(List.of()), chief, "Chef", "École");
        GroupRegistry registry = new GroupRegistry(List.of(group));
        error("name-taken", () -> operations.create(registry, UUID.randomUUID(), "Autre", "e\u0301cole"));
        assertEquals(group, registry.find("éCOLE"));
    }

    @Test void accountCannotCreateThirdGroup() {
        Group first = create();
        Group second = operations.create(new GroupRegistry(List.of(first)), chief, "Chef", "Autre");
        error("membership-limit", () -> operations.create(new GroupRegistry(List.of(first, second)), chief, "Chef", "Trois"));
    }

    @Test void capacityCountsMembersNotSupporters() {
        GroupOperations limited = new GroupOperations(new GroupRules(2,
                Map.of(GroupTier.GROUP, 1, GroupTier.ORGANIZATION_SIMPLE, 30, GroupTier.ORGANIZATION_ADVANCED, 50),
                Duration.ofMinutes(10), 3, 32), clock);
        Group group = create();
        error("group-full", () -> limited.invite(group, chief, UUID.randomUUID(), "Membre", MemberKind.MEMBER));
        UUID supporter = UUID.randomUUID();
        Group invited = limited.invite(group, chief, supporter, "Adherent", MemberKind.SUPPORTER);
        Group accepted = limited.accept(new GroupRegistry(List.of(invited)), invited, supporter, "Adherent");
        assertEquals(1, accepted.memberCount());
        assertEquals(2, accepted.members().size());
    }

    @Test void acceptingRechecksCapacity() {
        Group group = create();
        List<UUID> invitedPlayers = new ArrayList<>();
        for (int index = 0; index < 15; index++) {
            UUID player = UUID.randomUUID();
            invitedPlayers.add(player);
            group = operations.invite(group, chief, player, "Joueur" + index, MemberKind.MEMBER);
        }
        for (int index = 0; index < 14; index++) {
            group = operations.accept(new GroupRegistry(List.of(group)), group, invitedPlayers.get(index), "Joueur" + index);
        }
        Group full = group;
        error("group-full", () -> operations.accept(new GroupRegistry(List.of(full)), full, invitedPlayers.getLast(), "Dernier"));
    }

    @Test void invitationExpiresAndRevokedInviterCannotAdmit() {
        UUID recruiter = UUID.randomUUID();
        UUID guest = UUID.randomUUID();
        Group group = title(join(create(), recruiter, MemberKind.MEMBER), "recruteur", GroupPermission.INVITE);
        group = operations.assignTitle(group, chief, recruiter, "recruteur", true);
        group = operations.invite(group, recruiter, guest, "Invite", MemberKind.MEMBER);
        Group revoked = operations.assignTitle(group, chief, recruiter, "recruteur", false);
        error("permission-denied", () -> operations.accept(new GroupRegistry(List.of(revoked)), revoked, guest, "Invite"));
        clock.advance(Duration.ofMinutes(11).toMillis());
        error("invitation-missing", () -> operations.accept(new GroupRegistry(List.of(revoked)), revoked, guest, "Invite"));
    }

    @Test void delegationCannotCreateRightsActorDoesNotOwn() {
        UUID delegate = UUID.randomUUID();
        Group group = title(join(create(), delegate, MemberKind.MEMBER), "delegue",
                GroupPermission.MANAGE_PERMISSIONS, GroupPermission.INVITE, GroupPermission.ASSIGN_TITLE);
        group = title(group, "autre", GroupPermission.BANK_BREAK);
        group = operations.assignTitle(group, chief, delegate, "delegue", true);
        Group delegated = group;
        error("permission-delegation", () -> operations.permission(delegated, delegate, "autre", GroupPermission.BANK_BREAK, true));
        error("permission-delegation", () -> operations.assignTitle(delegated, delegate, delegate, "autre", true));
        Group updated = operations.permission(delegated, delegate, "autre", GroupPermission.INVITE, true);
        assertTrue(updated.titles().get("autre").permissions().contains(GroupPermission.INVITE));
        error("chief-required", () -> operations.createTitle(delegated, delegate, "test", "Test"));
    }

    @Test void multipleTitlesCombineAndKeepAssignmentSeniority() {
        UUID member = UUID.randomUUID();
        Group group = title(join(create(), member, MemberKind.MEMBER), "recruteur", GroupPermission.INVITE);
        group = title(group, "officier", GroupPermission.KICK);
        group = operations.assignTitle(group, chief, member, "recruteur", true);
        long assignedAt = group.members().get(member).titles().get("recruteur");
        clock.advance(500);
        group = operations.assignTitle(group, chief, member, "recruteur", true);
        group = operations.assignTitle(group, chief, member, "officier", true);
        assertTrue(group.allows(member, GroupPermission.INVITE));
        assertTrue(group.allows(member, GroupPermission.KICK));
        assertEquals(assignedAt, group.members().get(member).titles().get("recruteur"));
    }

    @Test void deletingTitleRemovesAssignmentsAndBaseIsProtected() {
        UUID member = UUID.randomUUID();
        Group group = title(join(create(), member, MemberKind.MEMBER), "recruteur", GroupPermission.INVITE);
        group = operations.assignTitle(group, chief, member, "recruteur", true);
        Group cleaned = operations.deleteTitle(group, chief, "recruteur");
        assertFalse(cleaned.members().get(member).titles().containsKey("recruteur"));
        assertFalse(cleaned.allows(member, GroupPermission.INVITE));
        error("base-title", () -> operations.deleteTitle(cleaned, chief, "membre"));
    }

    @Test void successionUsesSeniorityInResponsibilityNotJoinDate() {
        UUID older = UUID.randomUUID();
        UUID younger = UUID.randomUUID();
        Group group = join(join(create(), older, MemberKind.MEMBER), younger, MemberKind.MEMBER);
        group = title(group, "responsable", GroupPermission.RESPONSIBILITY);
        group = operations.assignTitle(group, chief, younger, "responsable", true);
        clock.advance(100);
        group = operations.assignTitle(group, chief, older, "responsable", true);
        assertEquals(younger, operations.depart(group, chief, DepartureCause.LEAVE).chiefId());
    }

    @Test void namedHeirAppliesToWipeButNotVoluntaryLeave() {
        UUID oldest = UUID.randomUUID();
        UUID heir = UUID.randomUUID();
        Group group = join(join(create(), oldest, MemberKind.MEMBER), heir, MemberKind.MEMBER);
        group = operations.designateHeir(group, chief, heir);
        assertEquals(heir, operations.depart(group, chief, DepartureCause.WIPE).chiefId());
        assertEquals(oldest, operations.depart(group, chief, DepartureCause.LEAVE).chiefId());
    }

    @Test void exactSeniorityTieRequiresExplicitDecision() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        Group group = join(join(create(), first, MemberKind.MEMBER), second, MemberKind.MEMBER);
        group = title(group, "responsable", GroupPermission.RESPONSIBILITY);
        group = operations.assignTitle(group, chief, first, "responsable", true);
        group = operations.assignTitle(group, chief, second, "responsable", true);
        Group tied = group;
        error("succession-tie", () -> operations.depart(tied, chief, DepartureCause.LEAVE));
    }

    @Test void lastFullMemberLeavingDissolvesEvenWithSupporters() {
        Group group = join(create(), UUID.randomUUID(), MemberKind.SUPPORTER);
        assertNull(operations.depart(group, chief, DepartureCause.LEAVE));
    }

    @Test void transferDemotesFormerChiefAndSupporterCannotInherit() {
        UUID member = UUID.randomUUID();
        UUID supporter = UUID.randomUUID();
        Group group = title(join(join(create(), member, MemberKind.MEMBER), supporter, MemberKind.SUPPORTER),
                "officier", GroupPermission.KICK);
        group = operations.assignTitle(group, chief, chief, "officier", true);
        Group initial = group;
        error("heir-invalid", () -> operations.designateHeir(initial, chief, supporter));
        Group transferred = operations.transfer(group, chief, member);
        assertEquals(member, transferred.chiefId());
        assertEquals(Set.of("membre"), transferred.members().get(chief).titles().keySet());
        assertFalse(transferred.allows(chief, GroupPermission.KICK));
    }

    @Test void registryReplacementUpdatesIndexesWithoutMutatingOldSnapshot() {
        Group first = create();
        UUID guest = UUID.randomUUID();
        Group second = operations.create(new GroupRegistry(List.of(first)), UUID.randomUUID(), "Autre", "Autre");
        GroupRegistry initial = new GroupRegistry(List.of(first, second));
        Group updated = join(first, guest, MemberKind.MEMBER);
        GroupRegistry replaced = initial.replace(first.id(), updated);
        assertTrue(initial.forPlayer(guest).isEmpty());
        assertEquals(List.of(updated), replaced.forPlayer(guest));
        GroupRegistry removed = replaced.replace(first.id(), null);
        assertTrue(removed.forPlayer(guest).isEmpty());
        assertEquals(second, removed.find("Autre"));
        error("group-missing", () -> removed.find("Aube"));
    }
}
