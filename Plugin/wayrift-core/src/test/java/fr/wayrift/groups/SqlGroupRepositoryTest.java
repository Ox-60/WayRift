package fr.wayrift.groups;

import fr.wayrift.groups.application.*;
import fr.wayrift.groups.domain.*;
import fr.wayrift.groups.storage.SqlGroupRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SqlGroupRepositoryTest {
    private final TestClock clock = new TestClock();
    private final GroupOperations operations = new GroupOperations(GroupRules.defaults(), clock);
    private final UUID chief = UUID.randomUUID();
    private JdbcDataSource dataSource;
    private SqlGroupRepository repository;
    private Group group;

    @BeforeEach void setUp() throws Exception {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        repository = new SqlGroupRepository(dataSource, false, "test");
        assertTrue(repository.load().isEmpty());
        group = operations.create(new GroupRegistry(List.of()), chief, "Chef", "Étoile");
    }

    private GroupAudit audit(String action) { return new GroupAudit(UUID.randomUUID(), chief, action, clock.millis()); }
    private long auditCount() throws Exception {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT COUNT(*) FROM wayrift_group_audit")) {
            result.next();
            return result.getLong(1);
        }
    }

    @Test void snapshotsRoundTripWithUuidKeysTitlesInvitationsAndTimestamps() throws Exception {
        UUID guest = UUID.randomUUID();
        group = operations.createTitle(group, chief, "officier", "Officier");
        group = operations.permission(group, chief, "officier", GroupPermission.RESPONSIBILITY, true);
        group = operations.assignTitle(group, chief, chief, "officier", true);
        group = operations.invite(group, chief, guest, "Invité", MemberKind.MEMBER);
        repository.commit(List.of(GroupChange.create(group)), audit("create"));
        assertEquals(List.of(group), repository.load());
        assertEquals(1, auditCount());
    }

    @Test void updateAndDeletionArePersistedAndAudited() throws Exception {
        repository.commit(List.of(GroupChange.create(group)), audit("create"));
        Group updated = operations.createTitle(group, chief, "test", "Test");
        repository.commit(List.of(GroupChange.update(group, updated)), audit("title"));
        assertEquals(List.of(updated), repository.load());
        repository.commit(List.of(GroupChange.update(updated, null)), audit("dissolve"));
        assertTrue(repository.load().isEmpty());
        assertEquals(3, auditCount());
    }

    @Test void staleRevisionCannotOverwriteNewState() throws Exception {
        repository.commit(List.of(GroupChange.create(group)), audit("create"));
        Group updated = operations.createTitle(group, chief, "test", "Test");
        repository.commit(List.of(GroupChange.update(group, updated)), audit("title"));
        assertThrows(SQLException.class, () -> repository.commit(List.of(GroupChange.update(group, null)), audit("stale")));
        assertEquals(List.of(updated), repository.load());
        assertEquals(2, auditCount());
    }

    @Test void multiGroupOperationRollsBackStateAndAuditTogether() throws Exception {
        repository.commit(List.of(GroupChange.create(group)), audit("create"));
        Group duplicate = operations.create(new GroupRegistry(List.of()), UUID.randomUUID(), "Autre", group.name());
        assertThrows(SQLException.class, () -> repository.commit(
                List.of(GroupChange.update(group, null), GroupChange.create(duplicate), GroupChange.create(duplicate)),
                audit("batch")));
        assertEquals(List.of(group), repository.load());
        assertEquals(1, auditCount());
    }

    @Test void unsupportedSchemaStopsStartupWithoutDeletingData() throws Exception {
        repository.commit(List.of(GroupChange.create(group)), audit("create"));
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("UPDATE wayrift_group_schema SET version = 99");
        }
        assertThrows(SQLException.class, repository::load);
        assertEquals(1, auditCount());
    }

    @Test void inconsistentStoredRevisionIsRejected() throws Exception {
        repository.commit(List.of(GroupChange.create(group)), audit("create"));
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("UPDATE wayrift_group_state SET revision = 999");
        }
        assertThrows(SQLException.class, repository::load);
    }
}
