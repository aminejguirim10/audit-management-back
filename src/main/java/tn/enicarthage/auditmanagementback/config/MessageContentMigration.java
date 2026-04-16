package tn.enicarthage.auditmanagementback.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class MessageContentMigration implements ApplicationRunner {

    private static final String TABLE_NAME = "messages";
    private static final String COLUMN_NAME = "content";

    private final DataSource dataSource;

    public MessageContentMigration(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            String typeName = getColumnTypeName(connection);
            if (typeName == null) {
                return;
            }

            String normalizedType = typeName.toLowerCase();
            if ("oid".equals(normalizedType)) {
                statement.executeUpdate(
                        "ALTER TABLE " + TABLE_NAME +
                                " ALTER COLUMN " + COLUMN_NAME +
                                " TYPE TEXT USING convert_from(lo_get(" + COLUMN_NAME + "), 'UTF8')"
                );
            } else if (!"text".equals(normalizedType)) {
                statement.executeUpdate(
                        "ALTER TABLE " + TABLE_NAME +
                                " ALTER COLUMN " + COLUMN_NAME +
                                " TYPE TEXT USING " + COLUMN_NAME + "::TEXT"
                );
            }

            // Si une ancienne migration a deja transforme des OID en nombres texte,
            // on restaure le vrai contenu depuis les large objects quand disponibles.
            statement.executeUpdate(
                    "UPDATE " + TABLE_NAME + " m " +
                            "SET " + COLUMN_NAME + " = convert_from(lo_get((m." + COLUMN_NAME + ")::oid), 'UTF8') " +
                            "WHERE m." + COLUMN_NAME + " ~ '^[0-9]+$' " +
                            "AND EXISTS (SELECT 1 FROM pg_largeobject_metadata lom WHERE lom.oid = (m." + COLUMN_NAME + ")::oid)"
            );
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Impossible de migrer messages.content vers TEXT",
                    exception
            );
        }
    }

    private String getColumnTypeName(Connection connection) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        try (ResultSet columns = metaData.getColumns(null, null, TABLE_NAME, COLUMN_NAME)) {
            if (!columns.next()) {
                return null;
            }

            return columns.getString("TYPE_NAME");
        }
    }
}