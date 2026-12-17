package com.enrollmentsystem.repositories;

import com.enrollmentsystem.enums.AuditModule;
import com.enrollmentsystem.models.AuditLog;
import com.enrollmentsystem.utils.filters.AuditFilter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class AuditRepositoryTest {
    private final AuditRepository repository = new AuditRepository();
    private Connection conn;

    @BeforeEach
    void connectAndAddOldEntries() throws IOException, SQLException {
        Properties properties = new Properties();
        try (FileInputStream file = new FileInputStream("database.properties")) {
            properties.load(file);
        }

        conn = DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")
        );
        conn.setAutoCommit(false);

        int userId = insertUser();
        // The words as they were stored before the screen showed readable names
        insertEntry(userId, "Auth_Management", "old login entry");
        insertEntry(userId, "Section Manangement", "old section entry");
    }

    @AfterEach
    void rollBackAndClose() throws SQLException {
        conn.rollback();
        conn.close();
    }

    @Test
    void theLoginModuleStillFindsOldEntries() throws SQLException {
        assertOnlyEntryFound(AuditModule.AUTH_MANAGEMENT, "old login entry");
    }

    @Test
    void theSectionModuleStillFindsOldEntries() throws SQLException {
        assertOnlyEntryFound(AuditModule.SECTION_MANAGEMENT, "old section entry");
    }

    private void assertOnlyEntryFound(AuditModule module, String description) throws SQLException {
        AuditFilter filter = new AuditFilter("test_user_67", null, module, null, null, 0);

        List<AuditLog> found = repository.getLogs(conn, filter);

        assertEquals(List.of(description), found.stream().map(AuditLog::getDescription).toList());
        assertEquals(module, found.get(0).getModuleAffected());
        assertEquals(1, repository.countLogs(conn, filter));
    }

    private int insertUser() throws SQLException {
        String sql = "INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) " +
                "VALUES ('Tester', 'Tina', 'T', 'test_user_67', 'not-a-real-hash', 'Admin', 'Active')";

        try (PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void insertEntry(int userId, String storedModule, String description) throws SQLException {
        String sql = "INSERT INTO audit_log (user_id, action_type, module_affected, target_key, description) " +
                "VALUES (?, 'Update', ?, 'TEST', ?)";

        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, storedModule);
            statement.setString(3, description);
            statement.executeUpdate();
        }
    }
}
