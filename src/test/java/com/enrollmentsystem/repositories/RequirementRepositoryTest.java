package com.enrollmentsystem.repositories;

import com.enrollmentsystem.models.StudentRequirement;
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
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class RequirementRepositoryTest {
    private Connection conn;

    @BeforeEach
    void openConnectionAndAddTestStudents() throws IOException, SQLException {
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

        addStudent("TEST-0000000001");
        addStudent("TEST-0000000002");
    }

    @AfterEach
    void rollBackAndClose() throws SQLException {
        conn.rollback();
        conn.close();
    }

    @Test
    void ticksSentWithoutARowNumberAreSaved() throws SQLException {
        addRequirement("TEST-0000000001", 1, false);
        addRequirement("TEST-0000000001", 2, true);

        new RequirementRepository().updateStudentRequirements(conn, List.of(
                popupRequirement("TEST-0000000001", 1, true),
                popupRequirement("TEST-0000000001", 2, false)
        ));

        assertTrue(isSubmitted("TEST-0000000001", 1));
        assertFalse(isSubmitted("TEST-0000000001", 2));
    }

    @Test
    void anotherStudentsRequirementIsNotChanged() throws SQLException {
        addRequirement("TEST-0000000001", 1, false);
        addRequirement("TEST-0000000002", 1, false);

        new RequirementRepository().updateStudentRequirements(conn, List.of(
                popupRequirement("TEST-0000000001", 1, true)
        ));

        assertFalse(isSubmitted("TEST-0000000002", 1));
    }

    // The popup knows the LRN and which requirement, but not the saved row's number.
    private StudentRequirement popupRequirement(String lrn, int refId, boolean submitted) {
        StudentRequirement requirement = new StudentRequirement();
        requirement.setStudentLrn(lrn);
        requirement.setRequirementReferenceId(refId);
        requirement.setSubmitted(submitted);
        return requirement;
    }

    private void addStudent(String lrn) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(
                "INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) " +
                "VALUES (?, 'Dela Prueba', 'Juan', 'Santos', '1974-05-01', 16, 'Male')")) {
            statement.setString(1, lrn);
            statement.executeUpdate();
        }
    }

    private void addRequirement(String lrn, int refId, boolean submitted) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(
                "INSERT INTO student_requirements (student_lrn, requirement_ref_id, is_submitted) VALUES (?, ?, ?)")) {
            statement.setString(1, lrn);
            statement.setInt(2, refId);
            statement.setBoolean(3, submitted);
            statement.executeUpdate();
        }
    }

    private boolean isSubmitted(String lrn, int refId) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(
                "SELECT is_submitted FROM student_requirements WHERE student_lrn = ? AND requirement_ref_id = ?")) {
            statement.setString(1, lrn);
            statement.setInt(2, refId);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        }
    }
}
