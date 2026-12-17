package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.SchoolYearDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.DatabaseConnection;
import com.enrollmentsystem.viewmodels.admin.archive.ArchiveViewModel;
import com.zaxxer.hikari.HikariDataSource;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

// Opens the real Archived Records screen against the local XAMPP enrollment_db.
// One made-up student with an archived enrollment in 1990-1991 and in 1992-1993 is added
// before each test and deleted after it. Nothing on the screen is restored or deleted.
@ExtendWith(ApplicationExtension.class)
class ArchiveSchoolYearScreenTest {
    private static final String LRN = "TEST-67-ARCHIVE";

    private final UserDTO admin = new UserDTO(0, "Admin", "Test", null, "test-admin", null, Role.ADMIN, UserStatus.ACTIVE);
    private final UserDTO staff = new UserDTO(0, "Staff", "Test", null, "test-staff", null, Role.ENROLLMENT_STAFF, UserStatus.ACTIVE);

    private Stage stage;

    // Ids of the made-up rows
    private int firstYearId;
    private int secondYearId;
    private int trackId;
    private int strandId;
    private int userId;

    @Start
    void start(Stage stage) {
        this.stage = stage;
        stage.setScene(new Scene(new StackPane(), 1116, 620));
        stage.show();
    }

    @BeforeEach
    void connectSignInAndAddMadeUpEnrollments() throws SQLException {
        DatabaseConnection.validate();
        UserSession.login(admin);

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Saved together, so a failed insert leaves nothing behind
            conn.setAutoCommit(false);
            firstYearId = insertRow(conn, "INSERT INTO school_year (start_year, end_year, status) VALUES (1990, 1991, 'Inactive')");
            secondYearId = insertRow(conn, "INSERT INTO school_year (start_year, end_year, status) VALUES (1992, 1993, 'Inactive')");
            trackId = insertRow(conn, "INSERT INTO shs_track (track_code, track_description, is_archived) VALUES ('TST67', 'Test Track 67', 1)");
            strandId = insertRow(conn, "INSERT INTO shs_strand (strand_code, strand_description, shs_track_id, is_archived) VALUES ('TSTS67', 'Test Strand 67', " + trackId + ", 1)");
            userId = insertRow(conn, "INSERT INTO users (last_name, first_name, middle_name, username, password, role, status) VALUES ('Tester', 'Tina', 'T', 'test_user_67', 'not-a-real-hash', 'Enrollment Staff', 'Inactive')");
            insertRow(conn, "INSERT INTO student (student_lrn, last_name, first_name, middle_name, birthdate, age, sex) VALUES ('" + LRN + "', 'Dela Prueba', 'Juan', 'Santos', '1974-05-01', 16, 'Male')");
            insertArchivedEnrollment(conn, firstYearId);
            insertArchivedEnrollment(conn, secondYearId);
            conn.commit();
        }
    }

    // Other tests expect no database connection, so this one is closed and removed again.
    @AfterEach
    void deleteMadeUpRowsAndDisconnect() throws SQLException, ReflectiveOperationException {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement statement = conn.createStatement()) {
            statement.executeUpdate("DELETE FROM enrollments WHERE student_lrn = '" + LRN + "'");
            statement.executeUpdate("DELETE FROM student WHERE student_lrn = '" + LRN + "'");
            statement.executeUpdate("DELETE FROM users WHERE user_id = " + userId);
            statement.executeUpdate("DELETE FROM shs_strand WHERE shs_strand_id = " + strandId);
            statement.executeUpdate("DELETE FROM shs_track WHERE shs_track_id = " + trackId);
            statement.executeUpdate("DELETE FROM school_year WHERE school_year_id IN (" + firstYearId + ", " + secondYearId + ")");
        } finally {
            // Runs even if the delete fails, so the other tests still start with no connection
            Field pool = DatabaseConnection.class.getDeclaredField("pool");
            pool.setAccessible(true);
            ((HikariDataSource) pool.get(null)).close();
            pool.set(null, null);
            UserSession.logout();
        }
    }

    @Test
    void allSchoolYearsShowsEveryYearAgain(FxRobot robot) throws Exception {
        openScreen(robot);

        pickSchoolYear(robot, "1990-1991");
        assertEquals(List.of("1990-1991"), madeUpYearsInTheTable(robot));

        pickSchoolYear(robot, "All school years");
        assertEquals(List.of("1990-1991", "1992-1993"), madeUpYearsInTheTable(robot));
        assertEquals("All school years", schoolYearSelect(robot).getButtonCell().getText());
    }

    @Test
    void refreshFillsTheSchoolYearsAfterAFailedStart(FxRobot robot) throws Exception {
        // Only Admins may load this screen, so signing in as staff makes the first load fail
        UserSession.login(staff);
        openScreen(robot);
        assertEquals(List.of(), schoolYearChoices(robot));

        UserSession.login(admin);
        robot.interact(() -> robot.lookup("#refreshBtn").queryButton().fire());
        waitForTheLoad();

        List<String> choices = schoolYearChoices(robot);
        assertEquals(1, choices.stream().filter(choice -> choice.equals("1990-1991")).count(), "Choices: " + choices);
    }

    @Test
    void aGoodLoadWithNoRecordsReplacesTheFailedMessage(FxRobot robot) throws Exception {
        // Only Admins may load this screen, so signing in as staff makes the first load fail
        UserSession.login(staff);
        openScreen(robot);

        UserSession.login(admin);
        robot.interact(() -> robot.lookup("#refreshBtn").queryButton().fire());
        waitForTheLoad();

        // The made-up enrollment of this year is Grade 11, so Grade 12 has none
        pickSchoolYear(robot, "1990-1991");
        ComboBox<Integer> gradeSelect = robot.lookup("#gradeLevelSelect").queryComboBox();
        robot.interact(() -> gradeSelect.setValue(12));
        waitForTheLoad();

        TableView<ArchiveViewModel> table = robot.lookup("#archiveTable").queryTableView();
        Label label = assertInstanceOf(Label.class, table.getPlaceholder());
        assertEquals("No records found.", label.getText());
    }

    private void openScreen(FxRobot robot) throws Exception {
        robot.interact(() -> {
            Parent screen = new FXMLLoader(App.class.getResource("views/dashboard/admin/ArchivedRecords.fxml")).load();
            stage.getScene().setRoot(screen);
            return null;
        });
        waitForTheLoad();
    }

    // Picks the choice with these words, or nothing when there is no such choice.
    private void pickSchoolYear(FxRobot robot, String words) {
        ComboBox<SchoolYearDTO> select = schoolYearSelect(robot);
        for (SchoolYearDTO year : List.copyOf(select.getItems())) {
            if (select.getConverter().toString(year).equals(words)) {
                robot.interact(() -> select.setValue(year));
            }
        }
        waitForTheLoad();
    }

    private List<String> schoolYearChoices(FxRobot robot) {
        ComboBox<SchoolYearDTO> select = schoolYearSelect(robot);
        return select.getItems().stream().map(year -> select.getConverter().toString(year)).toList();
    }

    private List<String> madeUpYearsInTheTable(FxRobot robot) {
        TableView<ArchiveViewModel> table = robot.lookup("#archiveTable").queryTableView();
        return table.getItems().stream()
                .filter(row -> LRN.equals(row.lrnProperty().get()))
                .map(row -> row.schoolYearProperty().get())
                .sorted()
                .toList();
    }

    private ComboBox<SchoolYearDTO> schoolYearSelect(FxRobot robot) {
        return robot.lookup("#schoolYearSelect").queryComboBox();
    }

    private void waitForTheLoad() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    // Dated far ahead, so both made-up rows are on the first page
    private void insertArchivedEnrollment(Connection conn, int schoolYearId) throws SQLException {
        insertRow(conn, "INSERT INTO enrollments (student_lrn, sem_term, shs_track_id, shs_strand_id, school_year_id, grade_level, enrollment_status, date_enrolled, user_id) " +
                "VALUES ('" + LRN + "', '1st', " + trackId + ", " + strandId + ", " + schoolYearId + ", 11, 'Archived', '2099-01-01', " + userId + ")");
    }

    // Runs one INSERT and returns the new row's id (0 when the table has no auto id).
    private int insertRow(Connection conn, String sql) throws SQLException {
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
