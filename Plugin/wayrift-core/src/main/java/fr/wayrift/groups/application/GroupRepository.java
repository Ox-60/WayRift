package fr.wayrift.groups.application;

import fr.wayrift.groups.domain.Group;
import java.util.List;

public interface GroupRepository extends AutoCloseable {
    List<Group> load() throws Exception;
    void commit(List<GroupChange> changes, GroupAudit audit) throws Exception;
    @Override default void close() throws Exception {}
}
