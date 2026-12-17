package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.SchoolYearDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.SchoolYearStatus;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.DatabaseConnection;
import com.enrollmentsystem.viewmodels.academic.schoolyear.SchoolYearViewModel;
import com.zaxxer.hikari.HikariDataSource;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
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
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Edit School Year popup against the local XAMPP enrollment_db.
// Made-up school years 1990-1991 and 1992-1993 are added before each test and deleted after it.
// The made-up admin (user id 0) is not in the users table, so the database refuses
// the Audit Trail entry of a save and no audit row is ever left behind.
@ExtendWith(ApplicationExtension.class)
class SchoolYearFormScreenTest {
    private int firstId;
    private int secondId;

    private Stage popup;
    private SYFormController controller;

    @Start
    void start(Stage stage) throws Exception {
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/SchoolYearForm.fxml"));
        Parent form = loader.load();
        form.getStylesheets().add(App.class.getResource("styles/shared/form.css").toExternalForm());
        controller = loader.getController();

        // The popup shows its messages on the screen that opened it.
        // That screen needs a page, or the headless test screen waits forever to draw it.
        stage.setScene(new Scene(new StackPane(), 800, 600));
        stage.show();
        popup = new Stage();
        popup.initOwner(stage);
        popup.setScene(new Scene(form));
        popup.show();
    }

    @BeforeEach
    void connectSignInAndAddMadeUpYears() throws SQLException {
        DatabaseConnection.validate();
        UserSession.login(new UserDTO(0, "Admin", "Test", null, "test-admin", null, Role.ADMIN, UserStatus.ACTIVE));

        try (Connection conn = DatabaseConnection.getConnection()) {
            firstId = insertSchoolYear(conn, 1990, 1991);
            secondId = insertSchoolYear(conn, 1992, 1993);
        }
    }

    // Other tests expect no database connection, so this one is closed and removed again.
    @AfterEach
    void deleteMadeUpYearsAndDisconnect() throws SQLException, ReflectiveOperationException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement statement = conn.prepareStatement(
                     "DELETE FROM school_year WHERE school_year_id IN (?, ?)")) {
            statement.setInt(1, firstId);
            statement.setInt(2, secondId);
            statement.executeUpdate();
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
    void editWithTheSameStartYearSaves(FxRobot robot) throws SQLException {
        robot.interact(() -> controller.setOriginalSy(schoolYear(firstId, 1990, 1991)));

        robot.clickOn(".saveBtn");
        waitForTheDatabaseWork();

        assertTrue(robot.lookup("School year successfully updated.").tryQuery().isPresent(),
                "The success message should be shown");
        assertEquals("1990-1991", savedSchoolYear(firstId));
    }

    @Test
    void editWithAWrongEndYearIsRefused(FxRobot robot) throws SQLException {
        robot.interact(() -> controller.setOriginalSy(schoolYear(firstId, 1990, 1991)));
        typeEndYear(robot, "1995");

        robot.clickOn(".saveBtn");
        waitForTheDatabaseWork();

        assertTrue(robot.lookup("End year must be exactly one year after start year.").tryQuery().isPresent(),
                "The end year message should be shown");
        assertEquals("1990-1991", savedSchoolYear(firstId));
    }

    @Test
    void editToAStartYearAnotherSchoolYearUsesIsRefused(FxRobot robot) throws SQLException {
        robot.interact(() -> controller.setOriginalSy(schoolYear(secondId, 1992, 1993)));
        robot.interact(() -> field(robot, "#startField").setText("1990"));
        typeEndYear(robot, "1991");

        robot.clickOn(".saveBtn");
        waitForTheDatabaseWork();

        assertTrue(robot.lookup("Start year already existing.").tryQuery().isPresent(),
                "The start year message should be shown");
        assertEquals("1992-1993", savedSchoolYear(secondId));
    }

    private SchoolYearViewModel schoolYear(int id, int startYear, int endYear) {
        return new SchoolYearViewModel(new SchoolYearDTO(id, startYear, endYear, SchoolYearStatus.CLOSED));
    }

    // The end year field takes a typed year once the user leaves it or presses Enter
    private void typeEndYear(FxRobot robot, String year) {
        robot.interact(() -> {
            TextField endField = field(robot, "#endField");
            endField.setText(year);
            endField.commitValue();
        });
    }

    private TextField field(FxRobot robot, String id) {
        return robot.lookup(id).queryAs(TextField.class);
    }

    private int insertSchoolYear(Connection conn, int startYear, int endYear) throws SQLException {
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

    private String savedSchoolYear(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement statement = conn.prepareStatement(
                     "SELECT start_year, end_year FROM school_year WHERE school_year_id = ?")) {
            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt("start_year") + "-" + rs.getInt("end_year");
            }
        }
    }

    // Waits for the background work, then for what it sends back to the screen.
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
