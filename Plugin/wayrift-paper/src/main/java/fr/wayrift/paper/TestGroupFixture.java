package fr.wayrift.paper;

import fr.wayrift.groups.domain.Group;
import fr.wayrift.groups.domain.GroupException;
import fr.wayrift.groups.domain.GroupOperations;
import fr.wayrift.groups.domain.GroupPermission;
import fr.wayrift.groups.domain.GroupRegistry;
import fr.wayrift.groups.domain.MemberKind;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

final class TestGroupFixture {
    static final UUID GROUP_ID = UUID.nameUUIDFromBytes("wayrift:fixture:groups:test:v1".getBytes(StandardCharsets.UTF_8));
    static final String NAME = "Test";
    static final String[] MEMBERS = {"TestAlice", "TestBastien", "TestChloe", "TestDamien"};

    static Group create(GroupRegistry registry, GroupOperations operations, UUID chief, String chiefName) {
        if (registry.nameExists(NAME)) throw new GroupException("test-name-taken",
                "Un groupe Test existe déjà : aucun groupe existant ne sera remplacé.");
        if (registry.all().stream().anyMatch(group -> group.id().equals(GROUP_ID))) {
            throw new GroupException("test-already-created", "Le groupe de test existe déjà, éventuellement renommé.");
        }
        Group group = operations.create(registry, chief, chiefName, NAME);
        group = operations.createTitle(group, chief, "officier", "Officier");
        group = operations.permission(group, chief, "officier", GroupPermission.INVITE, true);
        group = operations.permission(group, chief, "officier", GroupPermission.KICK, true);
        group = operations.permission(group, chief, "officier", GroupPermission.RESPONSIBILITY, true);
        group = operations.createTitle(group, chief, "batisseur", "Bâtisseur");
        group = operations.permission(group, chief, "batisseur", GroupPermission.BUILD, true);
        group = operations.permission(group, chief, "batisseur", GroupPermission.BREAK, true);
        for (int index = 0; index < MEMBERS.length; index++) {
            String name = MEMBERS[index];
            UUID member = memberId(name);
            if (!registry.forPlayer(member).isEmpty()) throw new GroupException("test-member-used",
                    "Un identifiant fictif appartient déjà à un groupe : création annulée.");
            group = operations.invite(group, chief, member, name, MemberKind.MEMBER);
            group = operations.accept(registry, group, member, name);
            if (index == 0) group = operations.assignTitle(group, chief, member, "officier", true);
            if (index == 1 || index == 2) group = operations.assignTitle(group, chief, member, "batisseur", true);
        }
        return new Group(GROUP_ID, group.name(), group.tier(), chief, null, group.members(), group.titles(),
                group.invitations(), 0, group.createdAt());
    }

    static UUID memberId(String name) {
        return UUID.nameUUIDFromBytes(("wayrift:fixture:member:" + name).getBytes(StandardCharsets.UTF_8));
    }

    private TestGroupFixture() {}
}
