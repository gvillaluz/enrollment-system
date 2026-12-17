package com.enrollmentsystem.services;

import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.repositories.ArchiveRepository;
import com.enrollmentsystem.repositories.AuditRepository;
import com.enrollmentsystem.repositories.EnrollmentRepository;
import com.enrollmentsystem.repositories.SchoolYearRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class ArchiveServiceTest {
    private static final String LRN = "TEST-0000000001";

    private final ArchiveService service = new ArchiveService(
            new ArchiveRepository(), new AuditRepository(), new SchoolYearRepository(), new EnrollmentRepository());

    private Connection conn;
    private int schoolYearId;
    private int trackId;
    private int strandId;
    private int userId;

    @BeforeEach
    void connectAndAddMadeUpStudent() throws IOException, SQLException {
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

        schoolYearId = insertRow("INSERT INTO school_year (start_year, end_year, status) VALUES (1990, 1991, 'Inactive')");
        trackId = insertRow("INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('TST', 'Test Track', 0)");
        strandId = insertRow("INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) VALUES ('TSTS', 'Test Strand', " + trackId + ", 0)");
        userId = insertRow("INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) VALUES ('Tester', 'Tina', 'T', 'test_user', 'not-a-real-hash', 'Admin', 'Active')");
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('" + LRN + "', 'Dela Prueba', 'Juan', 'Santos', '1974-05-01', 16, 'Male')");

        // The Audit Trail entry is saved under the signed-in user
        UserSession.login(new UserDTO(userId, "Tester", "Tina", "T", "test_user", null, Role.ADMIN, UserStatus.ACTIVE));
    }

    @AfterEach
    void rollBackAndSignOut() throws SQLException {
        UserSession.logout();
        conn.rollback();
        conn.close();
    }

    @Test
    void restoreThatWouldMakeADuplicateIsRefused() throws SQLException {
        int archived = insertEnrollment("1st", "Archived");
        insertEnrollment("1st", "Enrolled");

        IllegalArgumentException refusal = assertThrows(IllegalArgumentException.class,
                () -> service.restoreRecord(conn, archived, LRN));

        assertEquals("This student already has a 1st semester enrollment for this school year. Check the list and Archived Records.",
                refusal.getMessage());
        assertEquals("Archived", readText("SELECT enrollment_status FROM enrollments WHERE enrollment_id = " + archived));
        assertEquals("0", readText("SELECT COUNT(*) FROM audit_log WHERE user_id = " + userId));
    }

    @Test
    void restoreWorksWhenTheStudentIsOnlyEnrolledInTheOtherSemester() throws SQLException {
        int archived = insertEnrollment("1st", "Archived");
        insertEnrollment("2nd", "Enrolled");

        restore(archived);

        assertEquals("Enrolled", readText("SELECT enrollment_status FROM enrollments WHERE enrollment_id = " + archived));
    }

    @Test
    void restoreIsLoggedAsRestore() throws SQLException {
        int archived = insertEnrollment("1st", "Archived");

        restore(archived);

        assertEquals("Restore", readText("SELECT action_type FROM audit_log WHERE user_id = " + userId));
    }

    private void restore(int enrollmentId) throws SQLException {
        try {
            service.restoreRecord(conn, enrollmentId, LRN);
        } catch (IllegalArgumentException e) {
            // Left for the test's own check to report
            System.out.println("Restore refused: " + e.getMessage());
        }
    }

    private int insertEnrollment(String semester, String status) throws SQLException {
        return insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('" + LRN + "', '" + semester + "', " + trackId + ", " + strandId + ", " + schoolYearId + ", 11, '" + status + "', '1990-06-01', " + userId + ")");
    }

    // Returns the first column of the first row, or null when there is no row.
    private String readText(String sql) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            if (rs.next()) {
                return rs.getString(1);
            }
            return null;
        }
    }

    // Runs one INSERT and returns the new row's id (0 when the table has no auto id).
    private int insertRow(String sql) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                return 0;
            }
        }
    }
}
