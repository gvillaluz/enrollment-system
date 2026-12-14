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
import java.sql.Statement;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    // The list shows one row per student with an Enrolled enrollment, so the page count must count the same.
    @Test
    void thePageCountMatchesTheChecklist() throws SQLException {
        addStudent("TEST-0000000003");
        int schoolYearId = insertRow("INSERT INTO school_year (start_year, end_year, status) VALUES (1990, 1991, 'Inactive')");
        int trackId = insertRow("INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('TST', 'Test Track', 0)");
        int strandId = insertRow("INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) VALUES ('TSTS', 'Test Strand', " + trackId + ", 0)");
        int userId = insertRow("INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) VALUES ('Tester', 'Tina', 'T', 'test_user', 'not-a-real-hash', 'Admin', 'Active')");
        String enrollment = "INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES (?, ?, " + trackId + ", " + strandId + ", " + schoolYearId + ", 11, ?, '1990-06-01', " + userId + ")";
        addEnrollment(enrollment, "TEST-0000000001", "1st", "Enrolled");
        addEnrollment(enrollment, "TEST-0000000001", "2nd", "Enrolled");
        addEnrollment(enrollment, "TEST-0000000002", "1st", "Dropped");
        addEnrollment(enrollment, "TEST-0000000003", "1st", "Archived");

        RequirementRepository repository = new RequirementRepository();

        assertEquals(1, repository.getRequirementRowCount(conn, schoolYearId, null));
        assertEquals(1, repository.getAllChecklist(conn, schoolYearId, null, 0).size());

        // Searching is counted the same way
        assertEquals(1, repository.getRequirementRowCount(conn, schoolYearId, "Dela Prueba"));
        assertEquals(1, repository.getAllChecklist(conn, schoolYearId, "Dela Prueba", 0).size());
    }

    private void addEnrollment(String sql, String lrn, String semester, String status) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, lrn);
            statement.setString(2, semester);
            statement.setString(3, status);
            statement.executeUpdate();
        }
    }

    // Runs one INSERT and returns the new row's id.
    private int insertRow(String sql) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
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
