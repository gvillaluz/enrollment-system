package com.enrollmentsystem.repositories;

import com.enrollmentsystem.dtos.ArchiveDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.utils.filters.ArchiveFilter;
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
class ArchiveRepositoryTest {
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
    void archivedRecordIsListedWithArchivedStatus() throws SQLException {
        int schoolYearId = insertRow("INSERT INTO school_year (start_year, end_year, status) VALUES (1990, 1991, 'Inactive')");
        int trackId = insertRow("INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('TST', 'Test Track', 0)");
        int strandId = insertRow("INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) VALUES ('TSTS', 'Test Strand', " + trackId + ", 0)");
        int userId = insertRow("INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) VALUES ('Tester', 'Tina', 'T', 'test_user', 'not-a-real-hash', 'Admin', 'Active')");
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('TEST-0000000001', 'Dela Prueba', 'Juan', 'Santos', '1974-05-01', 16, 'Male')");
        insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('TEST-0000000001', '1st', " + trackId + ", " + strandId + ", " + schoolYearId + ", 11, 'Archived', '1990-06-01', " + userId + ")");

        ArchiveFilter onlyTheTestSchoolYear = new ArchiveFilter(0, schoolYearId, null, 0);
        List<ArchiveDTO> records = new ArchiveRepository().getArchiveEnrollments(conn, onlyTheTestSchoolYear);

        assertEquals(1, records.size());
        assertEquals("TEST-0000000001", records.get(0).getLrn());
        assertEquals(EnrollmentStatus.ARCHIVED, records.get(0).getStatus());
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
