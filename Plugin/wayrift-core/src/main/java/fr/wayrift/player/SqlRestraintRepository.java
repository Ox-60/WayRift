package fr.wayrift.player;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

public final class SqlRestraintRepository {
    private final DataSource source;

    public SqlRestraintRepository(DataSource source) { this.source = source; }

    public void initialize() throws SQLException {
        try (var connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS wayrift_restraint (
                        character_id VARCHAR(36) NOT NULL, kind VARCHAR(8) NOT NULL,
                        restraint_id VARCHAR(36) NOT NULL, guard_id VARCHAR(36) NOT NULL,
                        PRIMARY KEY (character_id, kind)
                    )
                    """);
            statement.executeUpdate("UPDATE wayrift_restraint SET kind = 'CUFFS' WHERE kind = 'BOOTS'");
        }
    }

    public List<Restraint> find(UUID character) throws SQLException {
        try (var connection = source.getConnection();
             var query = connection.prepareStatement("SELECT restraint_id, kind, guard_id FROM wayrift_restraint WHERE character_id = ?")) {
            query.setString(1, character.toString());
            try (var result = query.executeQuery()) {
                var restraints = new ArrayList<Restraint>();
                while (result.next()) restraints.add(new Restraint(UUID.fromString(result.getString(1)),
                        Restraint.Kind.valueOf(result.getString(2)), UUID.fromString(result.getString(3)), null));
                return List.copyOf(restraints);
            }
        }
    }

    public void apply(UUID character, Restraint restraint) throws SQLException {
        try (var connection = source.getConnection();
             var insert = connection.prepareStatement("INSERT INTO wayrift_restraint (character_id, kind, restraint_id, guard_id) VALUES (?, ?, ?, ?)")) {
            insert.setString(1, character.toString());
            insert.setString(2, restraint.kind().name());
            insert.setString(3, restraint.id().toString());
            insert.setString(4, restraint.guard().toString());
            insert.executeUpdate();
        }
    }

    public boolean release(UUID character, Restraint restraint) throws SQLException {
        try (var connection = source.getConnection();
             var delete = connection.prepareStatement("DELETE FROM wayrift_restraint WHERE character_id = ? AND kind = ? AND restraint_id = ?")) {
            delete.setString(1, character.toString());
            delete.setString(2, restraint.kind().name());
            delete.setString(3, restraint.id().toString());
            return delete.executeUpdate() == 1;
        }
    }
}
