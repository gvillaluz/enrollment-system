package com.enrollmentsystem.repositories;

import com.enrollmentsystem.dtos.ClasslistRecordDTO;
import com.enrollmentsystem.dtos.EnrollmentDTO;
import com.enrollmentsystem.dtos.EnrollmentFormDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.models.Enrollment;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class EnrollmentRepositoryTest {
    private Connection conn;
    private int schoolYearId;
    private int trackId;
    private int strandId;
    private int userId;

    @BeforeEach
    void openConnectionAndAddTestStudent() throws IOException, SQLException {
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
    }

    @AfterEach
    void rollBackAndClose() throws SQLException {
        conn.rollback();
        conn.close();
    }

    @Test
    void markAsDroppedChangesOnlyThatEnrollment() throws SQLException {
        int firstSemester = insertEnrollment("1st", "Enrolled");
        int secondSemester = insertEnrollment("2nd", "Enrolled");

        int rowsChanged = new EnrollmentRepository().markEnrollmentAsDropped(conn, firstSemester);

        assertEquals(1, rowsChanged);
        assertEquals("Dropped", statusOf(firstSemester));
        assertEquals("Enrolled", statusOf(secondSemester));
    }

    @Test
    void markAsDroppedLeavesAnArchivedEnrollmentUnchanged() throws SQLException {
        int archived = insertEnrollment("1st", "Archived");

        int rowsChanged = new EnrollmentRepository().markEnrollmentAsDropped(conn, archived);

        assertEquals(0, rowsChanged);
        assertEquals("Archived", statusOf(archived));
    }

    @Test
    void theEnrollmentBeingEditedIsNotCounted() throws SQLException {
        int edited = insertEnrollment("1st", "Enrolled");

        assertFalse(isAlreadyEnrolled(Semester.FIRST, schoolYearId, edited));
    }

    @Test
    void anotherEnrollmentForTheSameSemesterAndSchoolYearIsFound() throws SQLException {
        int edited = insertEnrollment("1st", "Enrolled");
        insertEnrollment("1st", "Enrolled");

        assertTrue(isAlreadyEnrolled(Semester.FIRST, schoolYearId, edited));
    }

    @Test
    void theSameSemesterInAnotherSchoolYearIsNotCounted() throws SQLException {
        insertEnrollment("1st", "Enrolled");

        assertFalse(isAlreadyEnrolled(Semester.FIRST, schoolYearId + 1, 0));
    }

    @Test
    void theOtherSemesterIsNotCounted() throws SQLException {
        insertEnrollment("1st", "Enrolled");

        assertFalse(isAlreadyEnrolled(Semester.SECOND, schoolYearId, 0));
    }

    @Test
    void archivedAndDroppedEnrollmentsAreStillFound() throws SQLException {
        insertEnrollment("1st", "Archived");
        insertEnrollment("2nd", "Dropped");

        assertTrue(isAlreadyEnrolled(Semester.FIRST, schoolYearId, 0));
        assertTrue(isAlreadyEnrolled(Semester.SECOND, schoolYearId, 0));
    }

    // Add leaves nothing out (0 is never an enrollment id).
    @Test
    void withNothingLeftOutAnEnrollmentIsFound() throws SQLException {
        insertEnrollment("1st", "Enrolled");

        assertTrue(isAlreadyEnrolled(Semester.FIRST, schoolYearId, 0));
    }

    @Test
    void anEnrollmentWithNoSectionCanBeUpdated() throws SQLException {
        int id = insertEnrollment("1st", "Enrolled");
        Enrollment edited = new Enrollment(id, "TEST-0000000001", null, schoolYearId, Semester.SECOND, trackId, strandId, 11,
                EnrollmentStatus.ENROLLED, LocalDate.of(1990, 6, 1), userId);

        assertDoesNotThrow(() -> new EnrollmentRepository().updateEnrollment(conn, edited));

        try (PreparedStatement statement = conn.prepareStatement("SELECT sem_term, section_id FROM enrollments WHERE enrollment_id = ?")) {
            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                assertEquals("2nd", rs.getString("sem_term"));
                assertNull(rs.getString("section_id"));
            }
        }
    }

    @Test
    void theLookupByLrnGivesTheMostRecentEnrollment() throws SQLException {
        int laterYearId = insertRow("INSERT INTO school_year (start_year, end_year, status) VALUES (1991, 1992, 'Inactive')");

        // Added out of order, so neither the first nor the last row added is the most recent one.
        insertEnrollment(schoolYearId, "1st", "Enrolled");
        int mostRecent = insertEnrollment(laterYearId, "2nd", "Enrolled");
        insertEnrollment(laterYearId, "1st", "Enrolled");
        insertEnrollment(schoolYearId, "2nd", "Enrolled");

        EnrollmentFormDTO found = new EnrollmentRepository().getEnrollmentDataByLRN(conn, "TEST-0000000001");

        assertNotNull(found);
        assertEquals(mostRecent, found.getEnrollmentId());
    }

    // The list shows only Enrolled rows, so the page count must count only those.
    @Test
    void thePageCountMatchesTheEnrolledList() throws SQLException {
        insertEnrollment("1st", "Enrolled");
        insertEnrollment("2nd", "Enrolled");
        insertEnrollment("1st", "Dropped");
        insertEnrollment("1st", "Archived");
        insertGrade12Enrollment("Enrolled");
        insertGrade12Enrollment("Dropped");

        EnrollmentRepository repository = new EnrollmentRepository();

        assertEquals(2, repository.getRowsCount(conn, noFilters(11), schoolYearId, null));
        assertEquals(2, repository.getLatest20(conn, noFilters(11), schoolYearId, null).size());
        assertEquals(1, repository.getRowsCount(conn, noFilters(12), schoolYearId, null));
        assertEquals(1, repository.getLatest20(conn, noFilters(12), schoolYearId, null).size());

        // Searching is counted the same way
        assertEquals(2, repository.getRowsCount(conn, noFilters(11), schoolYearId, "Dela Prueba"));
        assertEquals(2, repository.getLatest20(conn, noFilters(11), schoolYearId, "Dela Prueba").size());
    }

    // A section keeps its students for the whole school year, so both semesters point at it.
    @Test
    void theClasslistListsAStudentEnrolledInBothSemestersOnce() throws SQLException {
        int sectionId = insertRow("INSERT INTO sections (name, school_year_id, shs_strand_id, room_assignment) VALUES ('TSTS 11-A', " + schoolYearId + ", " + strandId + ", 'TBA')");
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('TEST-0000000002', 'Ejemplo', 'Maria', 'Reyes', '1974-08-12', 16, 'Female')");
        insertSectionEnrollment("TEST-0000000001", "1st", sectionId);
        insertSectionEnrollment("TEST-0000000001", "2nd", sectionId);
        insertSectionEnrollment("TEST-0000000002", "1st", sectionId);

        List<ClasslistRecordDTO> classlist = new EnrollmentRepository().getClasslistRecords(conn, 11, sectionId);

        assertEquals(2, classlist.size());
    }

    // The made-up rows for the filter tests (all Grade 11, Enrolled, in the test school year):
    //   first    Juan Dela Prueba  1st sem  track TST  strand TSTS  section A
    //   second   Juan Dela Prueba  2nd sem  track TST  strand TSTS  section A
    //   third    Maria Ejemplo     1st sem  track TS2  strand TS2S  section B
    //   fourth   Maria Ejemplo     2nd sem  track TS2  strand TS2S  no section
    private int otherTrackId;
    private int otherStrandId;
    private int sectionA;
    private int sectionB;
    private int first;
    private int second;
    private int third;
    private int fourth;

    @Test
    void withNoFilterSetAllFourEnrollmentsAreListed() throws SQLException {
        addFilterRows();

        assertListAndCount(noFilters(11), null, List.of(first, second, third, fourth));
    }

    @Test
    void theSemesterFilterListsOnlyThatSemester() throws SQLException {
        addFilterRows();
        StudentFilter filter = noFilters(11);
        filter.setSemester(Semester.SECOND);

        assertListAndCount(filter, null, List.of(second, fourth));
    }

    @Test
    void theTrackFilterListsOnlyThatTrack() throws SQLException {
        addFilterRows();
        StudentFilter filter = noFilters(11);
        filter.setTrackId(otherTrackId);

        assertListAndCount(filter, null, List.of(third, fourth));
    }

    @Test
    void theStrandFilterListsOnlyThatStrand() throws SQLException {
        addFilterRows();
        StudentFilter filter = noFilters(11);
        filter.setStrandId(strandId);

        assertListAndCount(filter, null, List.of(first, second));
    }

    @Test
    void theSectionFilterListsOnlyThatSection() throws SQLException {
        addFilterRows();
        StudentFilter filter = noFilters(11);
        filter.setSectionId(sectionB);

        assertListAndCount(filter, null, List.of(third));
    }

    // 2nd semester alone gives second and fourth; strand TSTS alone gives first and second.
    @Test
    void twoFiltersListOnlyEnrollmentsMatchingBoth() throws SQLException {
        addFilterRows();
        StudentFilter filter = noFilters(11);
        filter.setSemester(Semester.SECOND);
        filter.setStrandId(strandId);

        assertListAndCount(filter, null, List.of(second));
    }

    // 1st semester alone gives first and third; the search "Ejemplo" alone gives third and fourth.
    @Test
    void aFilterAndASearchListOnlyEnrollmentsMatchingBoth() throws SQLException {
        addFilterRows();
        StudentFilter filter = noFilters(11);
        filter.setSemester(Semester.FIRST);

        assertListAndCount(filter, "Ejemplo", List.of(third));
    }

    private void addFilterRows() throws SQLException {
        otherTrackId = insertRow("INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('TS2', 'Second Test Track', 0)");
        otherStrandId = insertRow("INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) VALUES ('TS2S', 'Second Test Strand', " + otherTrackId + ", 0)");
        sectionA = insertRow("INSERT INTO sections (name, school_year_id, shs_strand_id, room_assignment) VALUES ('TSTS 11-A', " + schoolYearId + ", " + strandId + ", 'TBA')");
        sectionB = insertRow("INSERT INTO sections (name, school_year_id, shs_strand_id, room_assignment) VALUES ('TS2S 11-B', " + schoolYearId + ", " + otherStrandId + ", 'TBA')");
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('TEST-0000000002', 'Ejemplo', 'Maria', 'Reyes', '1974-08-12', 16, 'Female')");

        first = insertFilterEnrollment("TEST-0000000001", "1st", trackId, strandId, String.valueOf(sectionA));
        second = insertFilterEnrollment("TEST-0000000001", "2nd", trackId, strandId, String.valueOf(sectionA));
        third = insertFilterEnrollment("TEST-0000000002", "1st", otherTrackId, otherStrandId, String.valueOf(sectionB));
        fourth = insertFilterEnrollment("TEST-0000000002", "2nd", otherTrackId, otherStrandId, "NULL");
    }

    private int insertFilterEnrollment(String lrn, String semester, int track, int strand, String section) throws SQLException {
        return insertRow("INSERT INTO enrollments (student_lrn, section_id, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('" + lrn + "', " + section + ", '" + semester + "', " + track + ", " + strand + ", " + schoolYearId + ", 11, 'Enrolled', '1990-06-01', " + userId + ")");
    }

    // Checks the list holds exactly the expected enrollments, and the count says the same number.
    private void assertListAndCount(StudentFilter filter, String search, List<Integer> expectedIds) throws SQLException {
        EnrollmentRepository repository = new EnrollmentRepository();

        List<Integer> listedIds = new ArrayList<>();
        for (EnrollmentDTO enrollment : repository.getLatest20(conn, filter, schoolYearId, search)) {
            listedIds.add(enrollment.getEnrollmentId());
        }
        Collections.sort(listedIds);

        assertEquals(expectedIds, listedIds);
        assertEquals(expectedIds.size(), repository.getRowsCount(conn, filter, schoolYearId, search));
    }

    // A filter with only the grade set, like the screen sends when no filter is chosen.
    private StudentFilter noFilters(int gradeLevel) {
        return new StudentFilter(null, null, null, null, gradeLevel, null, 0, 0, 0, 0);
    }

    private void insertSectionEnrollment(String lrn, String semester, int sectionId) throws SQLException {
        insertRow("INSERT INTO enrollments (student_lrn, section_id, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('" + lrn + "', " + sectionId + ", '" + semester + "', " + trackId + ", " + strandId + ", " + schoolYearId + ", 11, 'Enrolled', '1990-06-01', " + userId + ")");
    }

    private void insertGrade12Enrollment(String status) throws SQLException {
        insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('TEST-0000000001', '1st', " + trackId + ", " + strandId + ", " + schoolYearId + ", 12, '" + status + "', '1990-06-01', " + userId + ")");
    }

    private boolean isAlreadyEnrolled(Semester semester, int yearId, int excludedEnrollmentId) throws SQLException {
        return new EnrollmentRepository().checkEnrollmentExists(conn, "TEST-0000000001", semester, yearId, excludedEnrollmentId);
    }

    // Adds one enrollment for the test student and returns its id.
    private int insertEnrollment(String semester, String status) throws SQLException {
        return insertEnrollment(schoolYearId, semester, status);
    }

    // Adds one enrollment for the test student in the given school year and returns its id.
    private int insertEnrollment(int yearId, String semester, String status) throws SQLException {
        return insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('TEST-0000000001', '" + semester + "', " + trackId + ", " + strandId + ", " + yearId + ", 11, '" + status + "', '1990-06-01', " + userId + ")");
    }

    private String statusOf(int enrollmentId) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement("SELECT enrollment_status FROM enrollments WHERE enrollment_id = ?")) {
            statement.setInt(1, enrollmentId);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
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
