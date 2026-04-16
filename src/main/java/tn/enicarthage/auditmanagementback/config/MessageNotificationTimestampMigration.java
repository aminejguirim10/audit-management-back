package tn.enicarthage.auditmanagementback.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class MessageNotificationTimestampMigration implements ApplicationRunner {

    private final DataSource dataSource;

    public MessageNotificationTimestampMigration(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            migrateToTimestamp(statement, "messages", "sent_at");
            migrateToTimestamp(statement, "notifications", "created_at");

            setDefaultNow(statement, "messages", "sent_at");
            setDefaultNow(statement, "notifications", "created_at");

            fillNullWithNow(statement, "messages", "sent_at");
            fillNullWithNow(statement, "notifications", "created_at");

            backfillMessageTimeFromNotification(statement);
            backfillNotificationTimeFromMessage(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Impossible de migrer les colonnes de timestamp", exception);
        }
    }

    private void migrateToTimestamp(Statement statement, String tableName, String columnName)
            throws SQLException {
        statement.executeUpdate(
                "ALTER TABLE IF EXISTS " + tableName
                        + " ALTER COLUMN " + columnName
                        + " TYPE TIMESTAMP WITHOUT TIME ZONE USING " + columnName + "::timestamp"
        );
    }

    private void setDefaultNow(Statement statement, String tableName, String columnName)
            throws SQLException {
        statement.executeUpdate(
                "ALTER TABLE IF EXISTS " + tableName
                        + " ALTER COLUMN " + columnName
                        + " SET DEFAULT CURRENT_TIMESTAMP"
        );
    }

    private void fillNullWithNow(Statement statement, String tableName, String columnName)
            throws SQLException {
        statement.executeUpdate(
                "UPDATE " + tableName
                        + " SET " + columnName + " = CURRENT_TIMESTAMP"
                        + " WHERE " + columnName + " IS NULL"
        );
    }

    private void backfillMessageTimeFromNotification(Statement statement) throws SQLException {
        statement.executeUpdate(
                "UPDATE messages m "
                        + "SET sent_at = n.created_at "
                        + "FROM notifications n "
                        + "WHERE n.message_id = m.id "
                        + "AND m.sent_at IS NOT NULL "
                        + "AND m.sent_at::time = time '00:00:00' "
                        + "AND n.created_at IS NOT NULL "
                        + "AND n.created_at::time <> time '00:00:00'"
        );
    }

    private void backfillNotificationTimeFromMessage(Statement statement) throws SQLException {
        statement.executeUpdate(
                "UPDATE notifications n "
                        + "SET created_at = m.sent_at "
                        + "FROM messages m "
                        + "WHERE n.message_id = m.id "
                        + "AND n.created_at IS NOT NULL "
                        + "AND n.created_at::time = time '00:00:00' "
                        + "AND m.sent_at IS NOT NULL "
                        + "AND m.sent_at::time <> time '00:00:00'"
        );
    }
}
