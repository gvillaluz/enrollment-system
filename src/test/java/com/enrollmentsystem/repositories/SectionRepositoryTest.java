package com.enrollmentsystem.repositories;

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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class SectionRepositoryTest {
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
    void aSchoolYearWithNoSectionsHasNone() throws SQLException {
        int schoolYearId;
        try (PreparedStatement statement = conn.prepareStatement(
                "INSERT INTO school_year (start_year, end_year, status) VALUES (1990, 1991, 'Inactive')",
                Statement.RETURN_GENERATED_KEYS)) {
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                schoolYearId = keys.getInt(1);
            }
        }

        assertFalse(new SectionRepository().checkSectionsExists(conn, schoolYearId));
    }

    // With no open school year there is no id to look up.
    @Test
    void withNoOpenSchoolYearThereAreNoSections() {
        boolean exists = assertDoesNotThrow(() -> new SectionRepository().checkSectionsExists(conn, null));

        assertFalse(exists);
    }
}
