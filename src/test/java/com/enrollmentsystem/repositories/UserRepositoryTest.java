package com.enrollmentsystem.repositories;

import com.enrollmentsystem.models.User;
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
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class UserRepositoryTest {
    private static final int NEW_USER = -1;

    private final UserRepository repository = new UserRepository();
    private Connection conn;

    @BeforeEach
    void openConnection() throws IOException, SQLException {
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
    }

    @AfterEach
    void rollBackAndClose() throws SQLException {
        conn.rollback();
        conn.close();
    }

    @Test
    void addFindsATakenUsername() throws SQLException {
        insertUser("madeup7731", "Active");

        assertTrue(repository.existsByUsername(conn, "madeup7731", NEW_USER));
    }

    @Test
    void addFindsAUsernameTakenByAnInactiveUser() throws SQLException {
        insertUser("madeup7731", "Inactive");

        assertTrue(repository.existsByUsername(conn, "madeup7731", NEW_USER));
    }

    @Test
    void addAllowsAFreeUsername() throws SQLException {
        insertUser("madeup7731", "Active");

        assertFalse(repository.existsByUsername(conn, "madeup7732", NEW_USER));
    }

    @Test
    void editIgnoresTheUserBeingEdited() throws SQLException {
        int userId = insertUser("madeup7731", "Active");

        assertFalse(repository.existsByUsername(conn, "madeup7731", userId));
    }

    @Test
    void editFindsAUsernameTakenByAnotherUser() throws SQLException {
        insertUser("madeup7731", "Active");
        int editedUserId = insertUser("madeup7732", "Active");

        assertTrue(repository.existsByUsername(conn, "madeup7731", editedUserId));
    }

    @Test
    void loadsEveryUserNotJustTheFirstFifteen() throws SQLException {
        for (int number = 1; number <= 16; number++) {
            insertUser("madeup77" + number, "Active");
        }

        int found = 0;
        for (User user : repository.getAllUsers(conn)) {
            if (user.getUsername().startsWith("madeup77")) {
                found++;
            }
        }
        assertEquals(16, found);
    }

    private int insertUser(String username, String status) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(
                "INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) " +
                        "VALUES ('Reyes', 'Ana', 'Cruz', ?, 'not-a-real-hash', 'Enrollment Staff', ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, status);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }
}
