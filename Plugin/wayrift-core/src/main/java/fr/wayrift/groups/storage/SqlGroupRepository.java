package fr.wayrift.groups.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.wayrift.groups.application.GroupAudit;
import fr.wayrift.groups.application.GroupChange;
import fr.wayrift.groups.application.GroupRepository;
import fr.wayrift.groups.domain.Group;
import fr.wayrift.groups.domain.GroupRegistry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public final class SqlGroupRepository implements GroupRepository {
    private final DataSource dataSource;
    private final boolean mysql;
    private final Gson gson = new GsonBuilder().disableHtmlEscaping().create();
    private Connection ownership;
    private final String lockName;
    private String effectiveLock;

    public SqlGroupRepository(DataSource dataSource, boolean mysql, String lockName) {
        this.dataSource = dataSource;
        this.mysql = mysql;
        this.lockName = lockName;
    }

    @Override public List<Group> load() throws SQLException {
        if (mysql) {
            ownership = dataSource.getConnection();
            String database = ownership.getCatalog();
            if (database == null || database.isBlank()) throw new SQLException("Aucune base MySQL sélectionnée.");
            try {
                effectiveLock = lockName + ":" + java.util.HexFormat.of().formatHex(
                        MessageDigest.getInstance("SHA-256").digest(database.getBytes(StandardCharsets.UTF_8))).substring(0, 32);
            } catch (NoSuchAlgorithmException error) { throw new SQLException("Calcul du verrou impossible", error); }
            try (PreparedStatement statement = ownership.prepareStatement("SELECT GET_LOCK(?, 0)")) {
                statement.setString(1, effectiveLock);
                try (var result = statement.executeQuery()) {
                    if (!result.next() || result.getInt(1) != 1) throw new SQLException("Un autre serveur utilise déjà ce stockage de groupes.");
                }
            }
        }
        try (Connection connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_group_schema (schema_id INT PRIMARY KEY, version INT NOT NULL)");
            boolean initializeSchema;
            try (var result = statement.executeQuery("SELECT version FROM wayrift_group_schema WHERE schema_id = 1")) {
                initializeSchema = !result.next();
                if (!initializeSchema) {
                    if (result.getInt(1) != 1) throw new SQLException("Version du schéma de groupes non prise en charge.");
                }
            }
            if (initializeSchema) statement.executeUpdate("INSERT INTO wayrift_group_schema (schema_id, version) VALUES (1, 1)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_group_state (id VARCHAR(36) PRIMARY KEY, name_key VARCHAR(191) NOT NULL UNIQUE, revision BIGINT NOT NULL, payload LONGTEXT NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wayrift_group_audit (operation_id VARCHAR(36) NOT NULL, group_id VARCHAR(36) NOT NULL, actor_id VARCHAR(36) NOT NULL, action VARCHAR(64) NOT NULL, occurred_at BIGINT NOT NULL, before_payload LONGTEXT, after_payload LONGTEXT, PRIMARY KEY (operation_id, group_id))");
            List<Group> groups = new ArrayList<>();
            try (var result = statement.executeQuery("SELECT id, name_key, revision, payload FROM wayrift_group_state")) {
                while (result.next()) {
                    Group group = gson.fromJson(result.getString("payload"), Group.class);
                    if (!group.id().toString().equals(result.getString("id")) || group.revision() != result.getLong("revision")
                            || !GroupRegistry.key(group.name()).equals(result.getString("name_key"))) {
                        throw new SQLException("Identité/révision incohérente dans le stockage.");
                    }
                    groups.add(group);
                }
            }
            return List.copyOf(groups);
        }
    }

    @Override public void commit(List<GroupChange> changes, GroupAudit audit) throws SQLException {
        verifyOwnership();
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                for (GroupChange change : changes) {
                    persist(connection, change);
                    try (var statement = connection.prepareStatement("INSERT INTO wayrift_group_audit (operation_id, group_id, actor_id, action, occurred_at, before_payload, after_payload) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                        statement.setString(1, audit.operationId().toString());
                        statement.setString(2, change.groupId().toString());
                        statement.setString(3, audit.actorId().toString());
                        statement.setString(4, audit.action());
                        statement.setLong(5, audit.occurredAt());
                        statement.setString(6, change.before() == null ? null : gson.toJson(change.before()));
                        statement.setString(7, change.after() == null ? null : gson.toJson(change.after()));
                        statement.executeUpdate();
                    }
                }
                connection.commit();
            } catch (Exception failure) {
                try { connection.rollback(); } catch (SQLException rollbackFailure) { failure.addSuppressed(rollbackFailure); }
                if (failure instanceof SQLException sqlFailure) throw sqlFailure;
                throw new SQLException("Écriture du groupe impossible", failure);
            }
        }
    }

    private void persist(Connection connection, GroupChange change) throws SQLException {
        Group before = change.before();
        Group after = change.after();
        String sql = before == null
                ? "INSERT INTO wayrift_group_state (name_key, revision, payload, id) VALUES (?, ?, ?, ?)"
                : after == null ? "DELETE FROM wayrift_group_state WHERE id = ? AND revision = ?"
                : "UPDATE wayrift_group_state SET name_key = ?, revision = ?, payload = ? WHERE id = ? AND revision = ?";
        try (var statement = connection.prepareStatement(sql)) {
            if (after != null) {
                statement.setString(1, GroupRegistry.key(after.name()));
                statement.setLong(2, after.revision());
                statement.setString(3, gson.toJson(after));
                statement.setString(4, change.groupId().toString());
                if (before != null) statement.setLong(5, before.revision());
            } else {
                statement.setString(1, change.groupId().toString());
                statement.setLong(2, before.revision());
            }
            if (statement.executeUpdate() != 1) throw new SQLException("Révision modifiée : l'opération a été refusée.");
        }
    }

    private void verifyOwnership() throws SQLException {
        if (!mysql) return;
        if (ownership == null || !ownership.isValid(2)) throw new SQLException("Verrou du stockage perdu : redémarrage requis.");
        try (var statement = ownership.prepareStatement("SELECT IS_USED_LOCK(?) = CONNECTION_ID()")) {
            statement.setString(1, effectiveLock);
            try (var result = statement.executeQuery()) {
                if (!result.next() || result.getInt(1) != 1) throw new SQLException("Verrou du stockage perdu.");
            }
        }
    }

    @Override public void close() throws Exception {
        if (ownership != null) ownership.close();
        if (dataSource instanceof AutoCloseable closeable) closeable.close();
    }
}
