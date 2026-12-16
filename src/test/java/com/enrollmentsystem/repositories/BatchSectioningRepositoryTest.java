package com.enrollmentsystem.repositories;

import com.enrollmentsystem.dtos.BatchRecordDTO;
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
class BatchSectioningRepositoryTest {
    private Connection conn;
    private int schoolYearId;
    private int trackId;
    private int strandId;
    private int userId;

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

        schoolYearId = insertRow("INSERT INTO school_year (start_year, end_year, status) VALUES (1990, 1991, 'Inactive')");
        trackId = insertRow("INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('TST', 'Test Track', 0)");
        strandId = insertRow("INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) VALUES ('TSTS', 'Test Strand', " + trackId + ", 0)");
        userId = insertRow("INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) VALUES ('Tester', 'Tina', 'T', 'test_user', 'not-a-real-hash', 'Admin', 'Active')");
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('TEST-0000000001', 'Dela Prueba', 'Juan', 'Santos', '1974-05-01', 16, 'Male')");
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('TEST-0000000002', 'Ejemplo', 'Maria', 'Reyes', '1974-08-12', 16, 'Female')");
    }

    @AfterEach
    void rollBackAndClose() throws SQLException {
        conn.rollback();
        conn.close();
    }

    // Juan is enrolled in both semesters and Maria in one: 3 enrollments, 2 students.
    @Test
    void theStudentListCountsAStudentEnrolledInBothSemestersOnce() throws SQLException {
        insertEnrollment("TEST-0000000001", "1st");
        insertEnrollment("TEST-0000000001", "2nd");
        insertEnrollment("TEST-0000000002", "1st");

        List<BatchRecordDTO> students = new BatchSectioningRepository().getAllEnrolledStudents(conn, schoolYearId);

        assertEquals(2, students.size());
    }

    // A section lasts the whole school year, so both of Juan's enrollments get it.
    @Test
    void savingASectionGivesBothSemestersOfAStudentTheSameSection() throws SQLException {
        int firstSemester = insertEnrollment("TEST-0000000001", "1st");
        int secondSemester = insertEnrollment("TEST-0000000001", "2nd");
        int sectionId = insertRow("INSERT INTO sections (name, school_year_id, shs_strand_id, room_assignment) VALUES ('TSTS 11-1', " + schoolYearId + ", " + strandId + ", 'TBA')");

        BatchSectioningRepository repository = new BatchSectioningRepository();
        List<BatchRecordDTO> students = repository.getAllEnrolledStudents(conn, schoolYearId);
        students.get(0).setSectionId(sectionId);
        repository.saveUpdatedRecords(conn, students);

        assertEquals(sectionId, sectionOf(firstSemester));
        assertEquals(sectionId, sectionOf(secondSemester));
    }

    // Maria's enrollment and Juan's Dropped enrollment are not part of Juan's Enrolled place, so they stay without a section.
    @Test
    void savingASectionLeavesOtherStudentsAndDroppedEnrollmentsAlone() throws SQLException {
        int juan = insertEnrollment("TEST-0000000001", "1st");
        int maria = insertEnrollment("TEST-0000000002", "1st");
        int juanDropped = insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('TEST-0000000001', '2nd', " + trackId + ", " + strandId + ", " + schoolYearId + ", 11, 'Dropped', '1990-06-01', " + userId + ")");
        int sectionId = insertRow("INSERT INTO sections (name, school_year_id, shs_strand_id, room_assignment) VALUES ('TSTS 11-1', " + schoolYearId + ", " + strandId + ", 'TBA')");

        BatchSectioningRepository repository = new BatchSectioningRepository();
        List<BatchRecordDTO> students = repository.getAllEnrolledStudents(conn, schoolYearId);
        for (BatchRecordDTO student : students) {
            if (student.getLrn().equals("TEST-0000000001")) {
                student.setSectionId(sectionId);
            }
        }
        students.removeIf(student -> student.getLrn().equals("TEST-0000000002"));
        repository.saveUpdatedRecords(conn, students);

        assertEquals(sectionId, sectionOf(juan));
        assertEquals(0, sectionOf(maria));
        assertEquals(0, sectionOf(juanDropped));
    }

    private int insertEnrollment(String lrn, String semester) throws SQLException {
        return insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('" + lrn + "', '" + semester + "', " + trackId + ", " + strandId + ", " + schoolYearId + ", 11, 'Enrolled', '1990-06-01', " + userId + ")");
    }

    private int sectionOf(int enrollmentId) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement("SELECT section_id FROM enrollments WHERE enrollment_id = ?")) {
            statement.setInt(1, enrollmentId);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt("section_id");
            }
        }
    }

    // Runs an INSERT and returns the id the database gave the new row (0 for a table without a generated id).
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
