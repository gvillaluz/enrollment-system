package com.enrollmentsystem.repositories;

import com.enrollmentsystem.dtos.StudentRecordDTO;
import com.enrollmentsystem.enums.Gender;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.utils.filters.StudentFilter;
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
class StudentRepositoryTest {
    private Connection conn;
    private int schoolYearId;
    private int trackId;
    private int strandId;
    private int userId;

    @BeforeEach
    void openConnectionAndAddTestSetup() throws IOException, SQLException {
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
        userId = insertRow("INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) VALUES ('Tester', 'Tina', 'T', 'test_recs', 'not-a-real-hash', 'Admin', 'Active')");
    }

    @AfterEach
    void rollBackAndClose() throws SQLException {
        conn.rollback();
        conn.close();
    }

    // One page holds 16 rows. Exporting must return all 18 matching rows across every page.
    @Test
    void exportQueryReturnsAllMatchingStudentsAcrossPages() throws SQLException {
        for (int i = 1; i <= 18; i++) {
            String lrn = String.format("999000000%03d", i);
            insertStudent(lrn, "Santos", "Student" + i, "Male");
            insertEnrollment(lrn, 11, "1st", "Enrolled");
        }
        // Dropped students must not appear in Student Records
        insertStudent("999000000099", "Santos", "DroppedOne", "Male");
        insertEnrollment("999000000099", 11, "1st", "Dropped");

        StudentFilter allInSchoolYear = new StudentFilter(null, null, null, null, 0, null, 0, 0, 0, 0);
        StudentRepository repository = new StudentRepository();

        List<StudentRecordDTO> firstPage = repository.getLatestStudentRecords(conn, allInSchoolYear, schoolYearId);
        List<StudentRecordDTO> allRows = repository.getAllStudentRecords(conn, allInSchoolYear, schoolYearId);

        assertEquals(16, firstPage.size());
        assertEquals(18, allRows.size());
        assertEquals("999000000018", firstPage.getFirst().getLrn());
        assertEquals("999000000003", firstPage.getLast().getLrn());
        assertEquals("999000000018", allRows.getFirst().getLrn());
        assertEquals("999000000001", allRows.getLast().getLrn());
    }

    @Test
    void exportQueryAppliesTheChosenFilters() throws SQLException {
        insertStudent("999000000101", "Dela Cruz", "Juan", "Male");
        insertStudent("999000000102", "Dela Rosa", "Maria", "Female");
        insertStudent("999000000103", "Reyes", "Pedro", "Male");

        insertEnrollment("999000000101", 11, "1st", "Enrolled");
        insertEnrollment("999000000102", 12, "2nd", "Enrolled");
        insertEnrollment("999000000103", 11, "1st", "Enrolled");

        StudentFilter filter = new StudentFilter(null, "Dela", null, Gender.FEMALE, 12, Semester.SECOND, trackId, strandId, 0, 0);
        List<StudentRecordDTO> rows = new StudentRepository().getAllStudentRecords(conn, filter, schoolYearId);

        assertEquals(1, rows.size());
        assertEquals("999000000102", rows.get(0).getLrn());
        assertEquals("Dela Rosa", rows.get(0).getLastName());
    }

    private void insertStudent(String lrn, String lastName, String firstName, String sex) throws SQLException {
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) " +
                "VALUES ('" + lrn + "', '" + lastName + "', '" + firstName + "', 'Test', '2008-05-01', 16, '" + sex + "')");
    }

    private void insertEnrollment(String lrn, int gradeLevel, String semester, String status) throws SQLException {
        insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('" + lrn + "', '" + semester + "', " + trackId + ", " + strandId + ", " + schoolYearId + ", " + gradeLevel + ", '" + status + "', '1990-06-01', " + userId + ")");
    }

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
