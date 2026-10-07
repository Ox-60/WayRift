package fr.wayrift.paper.api;

import fr.wayrift.groups.application.GroupApplication;
import fr.wayrift.groups.application.GroupChange;
import fr.wayrift.groups.domain.DepartureCause;
import fr.wayrift.groups.domain.Group;
import fr.wayrift.groups.domain.GroupOperations;
import fr.wayrift.groups.domain.GroupPermission;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class GroupsApi {
    private final GroupApplication application;
    private final Supplier<GroupOperations> operations;

    public GroupsApi(GroupApplication application, Supplier<GroupOperations> operations) {
        this.application = application;
        this.operations = operations;
    }
    public boolean ready() { return application.ready(); }
    public List<Group> memberships(UUID player) { return application.snapshot().forPlayer(player); }
    public boolean allows(UUID groupId, UUID player, GroupPermission permission) {
        return application.snapshot().require(groupId).allows(player, permission);
    }
    public CompletableFuture<List<GroupChange>> removeCharacter(UUID player) {
        return application.mutate(player, "character-wipe", registry -> registry.forPlayer(player).stream()
                .map(group -> GroupChange.update(group, operations.get().depart(group, player, DepartureCause.WIPE))).toList());
    }
}
