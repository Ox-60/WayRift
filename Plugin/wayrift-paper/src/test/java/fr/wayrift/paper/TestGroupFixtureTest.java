package fr.wayrift.paper;

import fr.wayrift.groups.domain.*;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TestGroupFixtureTest {
    private final GroupOperations operations = new GroupOperations(GroupRules.defaults(), Clock.systemUTC());
    private final UUID chief = UUID.randomUUID();

    @Test void fixtureContainsChiefFourFictionalMembersAndDelegatedRoles() {
        Group group = TestGroupFixture.create(new GroupRegistry(List.of()), operations, chief, "Ox60");
        assertEquals("Test", group.name());
        assertEquals(chief, group.chiefId());
        assertEquals(5, group.memberCount());
        assertEquals(0, group.revision());
        assertTrue(group.invitations().isEmpty());
        assertTrue(group.allows(TestGroupFixture.memberId("TestAlice"), GroupPermission.INVITE));
        assertFalse(group.allows(TestGroupFixture.memberId("TestAlice"), GroupPermission.MANAGE_PERMISSIONS));
        assertTrue(group.allows(TestGroupFixture.memberId("TestBastien"), GroupPermission.BUILD));
        assertFalse(group.allows(TestGroupFixture.memberId("TestDamien"), GroupPermission.INVITE));
        assertDoesNotThrow(() -> new GroupRegistry(List.of(group)));
    }

    @Test void existingTestGroupIsNeverOverwritten() {
        Group existing = operations.create(new GroupRegistry(List.of()), chief, "Ox60", "Test");
        assertThrows(GroupException.class, () -> TestGroupFixture.create(new GroupRegistry(List.of(existing)), operations, chief, "Ox60"));
    }

    @Test void creationHonorsConfiguredCapacity() {
        var defaults = GroupRules.defaults();
        var capacities = new java.util.EnumMap<GroupTier, Integer>(GroupTier.class);
        capacities.putAll(defaults.capacities());
        capacities.put(GroupTier.GROUP, 4);
        var limited = new GroupOperations(new GroupRules(2, capacities, defaults.invitationLifetime(), 3, 32), Clock.systemUTC());
        assertThrows(GroupException.class, () -> TestGroupFixture.create(new GroupRegistry(List.of()), limited, chief, "Ox60"));
    }
}
