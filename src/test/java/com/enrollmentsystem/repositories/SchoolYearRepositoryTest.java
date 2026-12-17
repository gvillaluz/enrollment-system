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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
// Made-up school years start in 1990 and 1992, years no real school year uses.
class SchoolYearRepositoryTest {
    private final SchoolYearRepository repository = new SchoolYearRepository();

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

    private int insertSchoolYear(int startYear, int endYear) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(
                "INSERT INTO school_year (start_year, end_year, status) VALUES (?, ?, 'Closed')",
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, startYear);
            statement.setInt(2, endYear);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    @Test
    void addFindsAStartYearThatIsAlreadyUsed() throws SQLException {
        insertSchoolYear(1990, 1991);

        assertTrue(repository.existsByStartYear(conn, 1990));
    }

    @Test
    void editIgnoresTheSchoolYearBeingEdited() throws SQLException {
        int schoolYearId = insertSchoolYear(1990, 1991);

        assertFalse(repository.existsByStartYearForOtherSchoolYear(conn, 1990, schoolYearId));
    }

    @Test
    void editFindsAStartYearUsedByAnotherSchoolYear() throws SQLException {
        insertSchoolYear(1990, 1991);
        int otherSchoolYearId = insertSchoolYear(1992, 1993);

        assertTrue(repository.existsByStartYearForOtherSchoolYear(conn, 1990, otherSchoolYearId));
    }
}
