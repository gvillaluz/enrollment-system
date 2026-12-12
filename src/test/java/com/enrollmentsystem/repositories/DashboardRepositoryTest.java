package com.enrollmentsystem.repositories;

import com.enrollmentsystem.dtos.DashboardDTO;
import com.enrollmentsystem.dtos.StrandCountDTO;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Uses the local XAMPP enrollment_db. Every row added here is rolled back after each test.
class DashboardRepositoryTest {
    private static final String STUDENT = "TEST-0000000001";
    private static final String SECOND_STUDENT = "TEST-0000000002";

    private Connection conn;

    // Made-up rows every test starts with.
    private int testSchoolYearId;
    private int testTrackId;
    private int testStrandId;
    private int testUserId;

    @BeforeEach
    void openConnectionAndAddRows() throws IOException, SQLException {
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

        testSchoolYearId = insertRow("INSERT INTO school_year (start_year, end_year, status) VALUES (1990, 1991, 'Inactive')");
        testTrackId = insertRow("INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('TST', 'Test Track', 0)");
        testStrandId = insertRow("INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) VALUES ('TSTS', 'Test Strand', " + testTrackId + ", 0)");
        testUserId = insertRow("INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) VALUES ('Tester', 'Tina', 'T', 'test_user', 'not-a-real-hash', 'Admin', 'Active')");
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('" + STUDENT + "', 'Dela Prueba', 'Juan', 'Santos', '1974-05-01', 16, 'Male')");
    }

    @AfterEach
    void rollBackAndClose() throws SQLException {
        conn.rollback();
        conn.close();
    }

    @Test
    void studentEnrolledInBothSemestersCountsOnce() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 11, "Enrolled");

        DashboardDTO data = load();

        assertEquals(1, data.getTotalGrade11());
        assertEquals(1, data.getG11Male());
        assertEquals(0, data.getG11Female());
    }

    @Test
    void girlInGrade11IsCountedAsAGirl() throws SQLException {
        makeStudentAGirl();
        enroll("1st", 11, "Enrolled");

        DashboardDTO data = load();

        assertEquals(1, data.getG11Female());
        assertEquals(0, data.getG11Male());
    }

    @Test
    void girlInGrade12IsCountedAsAGirl() throws SQLException {
        makeStudentAGirl();
        enroll("1st", 12, "Enrolled");

        DashboardDTO data = load();

        assertEquals(1, data.getG12Female());
        assertEquals(0, data.getG12Male());
    }

    @Test
    void twoRowsInTheSameSemesterCountOnce() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("1st", 12, "Enrolled");

        DashboardDTO data = load();

        assertEquals(0, data.getTotalGrade11());
        assertEquals(1, data.getTotalGrade12());
    }

    @Test
    void studentDroppedInTheSecondSemesterIsNotCounted() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 11, "Dropped");

        assertEquals(0, load().getTotalGrade11());
    }

    @Test
    void studentDroppedInTheFirstSemesterIsNotCountedEvenWhenEnrolledAgain() throws SQLException {
        enroll("1st", 11, "Dropped");
        enroll("2nd", 11, "Enrolled");

        assertEquals(0, load().getTotalGrade11());
    }

    @Test
    void studentEnrolledOnlyInTheFirstSemesterIsCounted() throws SQLException {
        enroll("1st", 11, "Enrolled");

        assertEquals(1, load().getTotalGrade11());
    }

    @Test
    void archivedRowIsIgnored() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 12, "Archived");

        DashboardDTO data = load();

        assertEquals(1, data.getTotalGrade11());
        assertEquals(0, data.getTotalGrade12());
    }

    @Test
    void rowThatIsNotEnrolledOrDroppedDoesNotHideAnEnrolledSemester() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 11, "Pending");

        assertEquals(1, load().getTotalGrade11());
    }

    @Test
    void studentWithOnlyAnArchivedRowIsNotCounted() throws SQLException {
        enroll("1st", 11, "Archived");

        assertEquals(0, load().getTotalGrade11());
    }

    @Test
    void studentWhoChangedGradeIsCountedUnderTheLatestSemester() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 12, "Enrolled");

        DashboardDTO data = load();

        assertEquals(0, data.getTotalGrade11());
        assertEquals(1, data.getTotalGrade12());
        assertEquals(1, data.getG12Male());
    }

    @Test
    void sectionsAreCountedPerGradeForThatSchoolYearOnly() throws SQLException {
        int otherSchoolYearId = insertRow("INSERT INTO school_year (start_year, end_year, status) VALUES (1989, 1990, 'Inactive')");
        addSection("TEST 11-A", testSchoolYearId);
        addSection("TEST 11-B", testSchoolYearId);
        addSection("TEST 12-A", testSchoolYearId);
        addSection("TEST 11-C", otherSchoolYearId);

        DashboardDTO data = load();

        assertEquals(2, data.getTotalGrade11Section());
        assertEquals(1, data.getTotalGrade12Section());

        DashboardDTO otherYear = new DashboardRepository().getData(conn, otherSchoolYearId);
        assertEquals(1, otherYear.getTotalGrade11Section());
        assertEquals(0, otherYear.getTotalGrade12Section());
    }

    @Test
    void previousSchoolYearIsTheOneThatStartedOneYearEarlier() throws SQLException {
        addSchoolYear(1988);
        int oneYearEarlier = addSchoolYear(1989);

        assertEquals(oneYearEarlier, new SchoolYearRepository().getPreviousSchoolYearId(conn, testSchoolYearId));
    }

    @Test
    void thereIsNoPreviousSchoolYearWhenNoneStartedOneYearEarlier() throws SQLException {
        addSchoolYear(1988);

        assertNull(new SchoolYearRepository().getPreviousSchoolYearId(conn, testSchoolYearId));
    }

    private int addSchoolYear(int startYear) throws SQLException {
        return insertRow("INSERT INTO school_year (start_year, end_year, status) VALUES (" + startYear + ", " + (startYear + 1) + ", 'Inactive')");
    }

    @Test
    void studentDroppedInTheSecondSemesterCountsAsOneDropped() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 11, "Dropped");

        assertEquals(1, droppedIn(11));
        assertEquals(0, droppedIn(12));
    }

    @Test
    void studentDroppedInBothSemestersCountsOnce() throws SQLException {
        enroll("1st", 11, "Dropped");
        enroll("2nd", 11, "Dropped");

        assertEquals(1, droppedIn(11));
    }

    @Test
    void droppedStudentIsCountedUnderTheLatestSemestersGrade() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 12, "Dropped");
        enroll("2nd", 11, "Archived");

        assertEquals(0, droppedIn(11));
        assertEquals(1, droppedIn(12));
    }

    @Test
    void studentWhoWasNeverDroppedThatYearIsNotCountedAsDropped() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 11, "Archived");
        int otherSchoolYearId = addSchoolYear(1989);
        insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('" + STUDENT + "', '1st', " + testTrackId + ", " + testStrandId + ", " + otherSchoolYearId + ", 11, 'Dropped', '1989-06-01', " + testUserId + ")");

        assertEquals(0, droppedIn(11));
    }

    @Test
    void firstSemesterRowsAloneAreNotASecondSemester() throws SQLException {
        enroll("1st", 11, "Enrolled");
        enroll("2nd", 11, "Archived");

        assertFalse(new DashboardRepository().hasSecondSemester(conn, testSchoolYearId));
    }

    @Test
    void anEnrolledSecondSemesterRowIsASecondSemester() throws SQLException {
        enroll("2nd", 11, "Enrolled");

        assertTrue(new DashboardRepository().hasSecondSemester(conn, testSchoolYearId));
    }

    @Test
    void aDroppedSecondSemesterRowIsASecondSemester() throws SQLException {
        enroll("2nd", 11, "Dropped");

        assertTrue(new DashboardRepository().hasSecondSemester(conn, testSchoolYearId));
    }

    @Test
    void enrolledAndDroppedStudentsAreCountedPerStrand() throws SQLException {
        int previousYearId = addSchoolYear(1989);
        addSecondStudent();
        enroll("1st", 11, "Enrolled");
        enroll(SECOND_STUDENT, testSchoolYearId, testStrandId, "1st", "Enrolled");
        enroll(SECOND_STUDENT, testSchoolYearId, testStrandId, "2nd", "Dropped");

        assertEquals("TST TSTS: enrolled 0 to 1, dropped 0 to 1", strandCounts(previousYearId));
    }

    @Test
    void studentWhoSwitchedStrandIsCountedUnderTheLatestSemesters() throws SQLException {
        int previousYearId = addSchoolYear(1989);
        int otherStrandId = addStrand("TSTT");
        enroll(STUDENT, testSchoolYearId, testStrandId, "1st", "Enrolled");
        enroll(STUDENT, testSchoolYearId, otherStrandId, "2nd", "Enrolled");

        assertEquals("TST TSTT: enrolled 0 to 1, dropped 0 to 0", strandCounts(previousYearId));
    }

    @Test
    void eachSchoolYearCountsItsOwnStudentsPerStrand() throws SQLException {
        int previousYearId = addSchoolYear(1989);
        int otherStrandId = addStrand("TSTT");
        addSecondStudent();
        enroll(STUDENT, previousYearId, testStrandId, "1st", "Enrolled");
        enroll(SECOND_STUDENT, previousYearId, testStrandId, "1st", "Dropped");
        enroll(STUDENT, testSchoolYearId, otherStrandId, "1st", "Enrolled");

        assertEquals("TST TSTS: enrolled 1 to 0, dropped 1 to 0\n"
                + "TST TSTT: enrolled 0 to 1, dropped 0 to 0", strandCounts(previousYearId));
    }

    @Test
    void archivedRowIsNotCountedPerStrand() throws SQLException {
        int previousYearId = addSchoolYear(1989);
        int otherStrandId = addStrand("TSTT");
        enroll(STUDENT, testSchoolYearId, testStrandId, "1st", "Enrolled");
        enroll(STUDENT, testSchoolYearId, otherStrandId, "2nd", "Archived");

        assertEquals("TST TSTS: enrolled 0 to 1, dropped 0 to 0", strandCounts(previousYearId));
    }

    @Test
    void strandArchivedLaterIsStillListed() throws SQLException {
        int previousYearId = addSchoolYear(1989);
        enroll(STUDENT, previousYearId, testStrandId, "1st", "Enrolled");
        insertRow("UPDATE shs_strand SET is_archived = 1 WHERE shs_strand_id = " + testStrandId);

        assertEquals("TST TSTS: enrolled 1 to 0, dropped 0 to 0", strandCounts(previousYearId));
    }

    @Test
    void strandWithoutStudentsInEitherYearIsLeftOut() throws SQLException {
        int previousYearId = addSchoolYear(1989);
        addStrand("TSTT");
        enroll("1st", 11, "Enrolled");

        assertEquals("TST TSTS: enrolled 0 to 1, dropped 0 to 0", strandCounts(previousYearId));
    }

    @Test
    void eachSchoolYearHasItsOwnBoysAndGirls() throws SQLException {
        int previousYearId = addSchoolYear(1989);
        addSecondStudent();
        enroll(SECOND_STUDENT, previousYearId, testStrandId, "1st", "Enrolled");
        enroll("1st", 11, "Enrolled");

        DashboardDTO previous = new DashboardRepository().getData(conn, previousYearId);
        DashboardDTO active = load();

        assertEquals(0, previous.getG11Male());
        assertEquals(1, previous.getG11Female());
        assertEquals(1, active.getG11Male());
        assertEquals(0, active.getG11Female());
    }

    private int addStrand(String code) throws SQLException {
        return insertRow("INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) VALUES ('" + code + "', 'Test Strand', " + testTrackId + ", 0)");
    }

    private void addSecondStudent() throws SQLException {
        insertRow("INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('" + SECOND_STUDENT + "', 'Dela Prueba', 'Maria', 'Santos', '1974-06-01', 16, 'Female')");
    }

    private void enroll(String studentLrn, int schoolYearId, int strandId, String semester, String status) throws SQLException {
        enroll(studentLrn, schoolYearId, strandId, semester, 11, status);
    }

    private void enroll(String studentLrn, int schoolYearId, int strandId, String semester, int gradeLevel, String status) throws SQLException {
        insertRow("INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('" + studentLrn + "', '" + semester + "', " + testTrackId + ", " + strandId + ", " + schoolYearId + ", " + gradeLevel + ", '" + status + "', '1990-06-01', " + testUserId + ")");
    }

    // One line for each strand, for example "TST TSTS: enrolled 0 to 1, dropped 0 to 0" (previous year to this year).
    private String strandCounts(int previousYearId) throws SQLException {
        String text = "";
        for (StrandCountDTO count : new DashboardRepository().getStrandCounts(conn, previousYearId, testSchoolYearId)) {
            if (!text.isEmpty()) {
                text = text + "\n";
            }
            text = text + count.getTrack() + " " + count.getStrand()
                    + ": enrolled " + count.getPreviousEnrolled() + " to " + count.getEnrolled()
                    + ", dropped " + count.getPreviousDropped() + " to " + count.getDropped();
        }
        return text;
    }

    private void makeStudentAGirl() throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement("UPDATE student SET sex = 'Female' WHERE student_lrn = '" + STUDENT + "'")) {
            statement.executeUpdate();
        }
    }

    private DashboardDTO load() throws SQLException {
        return new DashboardRepository().getData(conn, testSchoolYearId);
    }

    private int droppedIn(int gradeLevel) throws SQLException {
        return new DashboardRepository().getDroppedCount(conn, testSchoolYearId, gradeLevel);
    }

    // Adds one enrollment of the made-up student in the made-up school year.
    private void enroll(String semester, int gradeLevel, String status) throws SQLException {
        enroll(STUDENT, testSchoolYearId, testStrandId, semester, gradeLevel, status);
    }

    private void addSection(String name, int schoolYearId) throws SQLException {
        insertRow("INSERT INTO sections (name, school_year_id, shs_strand_id, room_assignment) VALUES ('" + name + "', " + schoolYearId + ", " + testStrandId + ", 'Test Room')");
    }

    // Runs one statement. For an INSERT it returns the new row's id (0 when the table has no auto id).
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
