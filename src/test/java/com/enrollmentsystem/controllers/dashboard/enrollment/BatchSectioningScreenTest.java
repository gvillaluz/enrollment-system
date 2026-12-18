package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.DatabaseConnection;
import com.zaxxer.hikari.HikariDataSource;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Run Batch Sectioning screen with no database connection. Two tests turn on the
// local enrollment_db only to read it, and turn it off before the warning is answered,
// so nothing in these tests can make or delete sections.
@ExtendWith(ApplicationExtension.class)
class BatchSectioningScreenTest {
    private Parent screen;
    private BatchSectioningController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserDTO admin = new UserDTO();
        admin.setRole(Role.ADMIN);
        UserSession.login(admin);

        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/enrollment/RunBatchSectioning.fxml"));
        screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/enrollment/runbatchsectioning.css").toExternalForm());
        // The content area of a 1366x768 laptop beside the sidebar
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut(FxRobot robot) {
        // Also closes a popup that a failed test left open
        robot.interact(() -> List.copyOf(Window.getWindows()).forEach(Window::hide));
        UserSession.logout();
    }

    @Test
    void screenUsesTheSharedStyleWithTheButtonBesideTheClassSize(FxRobot robot) {
        waitForTheDatabaseWork();

        assertTrue(screen.getStyleClass().contains("screen"), "Root should use the shared screen style");
        assertTrue(screen.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "FXML should load shared/screen.css");
        assertTrue(isShown(robot, "Class size"), "The field should be called Class size");
        assertTrue(isShown(robot, "25 to 40 students per section."), "The allowed sizes should be under the field");
        assertTrue(robot.lookup("Classroom Size (Maximum Capacity per Section)").tryQuery().isEmpty(),
                "The old field name should be gone");

        Button runBtn = robot.lookup("#runBtn").queryButton();
        assertEquals("Run Batch Sectioning", runBtn.getText());
        assertTrue(runBtn.getStyleClass().contains("main-btn"), "Run Batch Sectioning should be the main button");

        Bounds field = placeOnScreen(robot, "#sizeField");
        Bounds button = placeOnScreen(robot, "#runBtn");
        assertTrue(field.getMaxX() < button.getMinX(), "The button should be to the right of the field");
        assertEquals(field.getMinY(), button.getMinY(), 1.0, "The button should line up with the field");
    }

    @Test
    void notesSayWhatRunningReallyDoes(FxRobot robot) {
        waitForTheDatabaseWork();

        assertTrue(isShown(robot, "Sections are about the class size. If fewer than 10 students are left over, "
                + "they join the other sections, so a section can have a few more."), "Leftover note");
        assertTrue(isShown(robot, "Every room starts as TBA. Set the rooms in Manage Sections."), "Room note");
        assertTrue(isShown(robot, "Running it again deletes this year's sections, with any name or room changes, "
                + "and makes new ones."), "Re-run note");
        assertTrue(robot.lookup("• Each section will not exceed the specified capacity").tryQuery().isEmpty(),
                "The old, wrong note should be gone");
    }

    @Test
    void lastRunLineIsHiddenUntilTheFirstRun(FxRobot robot) {
        waitForTheDatabaseWork();

        Label lastRun = label(robot, "#lastRunLabel");
        assertFalse(lastRun.isVisible(), "No last-run line before the first run");
        assertFalse(lastRun.isManaged(), "The hidden line should not leave a gap");

        robot.interact(() -> controller.viewModel.lastRunProperty().set("Last run by Jose Ramirez"));

        assertTrue(lastRun.isVisible(), "The last-run line should show after a run");
        assertEquals("Last run by Jose Ramirez", lastRun.getText());
    }

    @Test
    void aClassSizeOf24IsRefusedInRedUnderTheField(FxRobot robot) {
        waitForTheDatabaseWork();

        robot.clickOn("#sizeField").write("24");
        robot.clickOn("#runBtn");
        waitForTheDatabaseWork();

        Label error = label(robot, "#errorLabel");
        assertTrue(error.isVisible(), "The error should show");
        assertEquals("Class size must be 25 to 40.", error.getText());
        assertTrue(robot.lookup("#sizeField").query().getStyleClass().contains("field-error"), "The field should have a red border");
        assertFalse(robot.lookup("#runBtn").query().isDisabled(), "The button should work again");
    }

    @Test
    void anEmptyClassSizeIsRefused(FxRobot robot) {
        waitForTheDatabaseWork();

        robot.clickOn("#runBtn");
        waitForTheDatabaseWork();

        assertEquals("Enter a class size.", label(robot, "#errorLabel").getText());
    }

    @Test
    void whenTheSectionCheckFailsNothingRunsAndTheScreenSaysSo(FxRobot robot) {
        waitForTheDatabaseWork();
        // As if a last run had been found. With no database here, the section check fails.
        robot.interact(() -> controller.viewModel.schoolYearProperty().set("S.Y. 2026-2027"));

        robot.clickOn("#sizeField").write("30");
        robot.clickOn("#runBtn");
        waitForTheDatabaseWork();

        assertEquals("Could not check this year's sections. Nothing was changed. Try again.",
                label(robot, "#errorLabel").getText());
        assertTrue(robot.lookup("#confirmBtn").tryQuery().isEmpty(), "No warning should open");
        assertFalse(robot.lookup("#runBtn").query().isDisabled(), "The button should work again");
        assertFalse(robot.lookup("#sizeField").query().getStyleClass().contains("field-error"),
                "The class size was fine, so no red border");
    }

    // Uses the local XAMPP enrollment_db, only to read. Its open school year must have sections.
    // The last-run check ran before the database was on, so it found nothing, as when it fails.
    // The database is turned off again before the warning is answered, so no run can reach it.
    @Test
    void whenTheOpenYearHasSectionsTheWarningShowsEvenWithNoLastRunFound(FxRobot robot) throws Exception {
        String openYear = openSchoolYearWithSections();
        waitForTheDatabaseWork();
        assertEquals("", label(robot, "#lastRunLabel").getText(), "No last run should be found");

        openTheWarning(robot);

        assertEquals("Run batch sectioning again for " + openYear + "?", label(robot, "#titleLabel").getText());
        assertEquals("This year's sections will be deleted, with any names or rooms changed in Manage Sections. "
                + "Every enrolled student is then placed in new sections, with room TBA.", label(robot, "#messageLabel").getText());
        Button confirmBtn = robot.lookup("#confirmBtn").queryButton();
        assertEquals("Run again", confirmBtn.getText());
        assertTrue(confirmBtn.getStyleClass().contains("serious-btn"), "Run again should be red");

        robot.clickOn("Cancel");
        waitForTheDatabaseWork();

        // A started run would fail with no database and show an error
        assertFalse(label(robot, "#errorLabel").isVisible(), "Cancel should not start a run");
        assertFalse(isShown(robot, "Process failed. No changes were saved."), "Cancel should not start a run");
    }

    @Test
    void confirmingTheWarningStartsTheRun(FxRobot robot) throws Exception {
        openSchoolYearWithSections();
        waitForTheDatabaseWork();

        openTheWarning(robot);
        robot.clickOn("#confirmBtn");
        waitForTheDatabaseWork();

        // The database is off, so the started run fails before it can change anything
        assertTrue(isShown(robot, "Process failed. No changes were saved."), "The run should have started");
    }

    // Types a fine class size, turns the database on, presses Run and turns it off again
    private void openTheWarning(FxRobot robot) throws Exception {
        robot.clickOn("#sizeField").write("30");

        DatabaseConnection.validate();
        try {
            robot.clickOn("#runBtn");
            waitForTheDatabaseWork();
        } finally {
            // Other tests expect no database connection, so this one is closed and removed again
            Field pool = DatabaseConnection.class.getDeclaredField("pool");
            pool.setAccessible(true);
            ((HikariDataSource) pool.get(null)).close();
            pool.set(null, null);
        }
    }

    // Read on its own connection, not through the code under test
    private String openSchoolYearWithSections() throws IOException, SQLException {
        Properties properties = new Properties();
        try (FileInputStream file = new FileInputStream("database.properties")) {
            properties.load(file);
        }

        String query = "SELECT sy.start_year, sy.end_year, COUNT(s.section_id) AS sections "
                + "FROM school_year sy LEFT JOIN sections s ON s.school_year_id = sy.school_year_id "
                + "WHERE sy.status = 'Open' GROUP BY sy.school_year_id";

        try (Connection conn = DriverManager.getConnection(
                properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password"));
             PreparedStatement statement = conn.prepareStatement(query);
             ResultSet rs = statement.executeQuery()) {
            assertTrue(rs.next(), "The local database needs an open school year");
            assertTrue(rs.getInt("sections") > 0, "The local open school year needs sections");
            String openYear = "S.Y. " + rs.getInt("start_year") + "-" + rs.getInt("end_year");
            // With two open years, the app could pick one without sections and really run
            assertFalse(rs.next(), "The local database needs exactly one open school year");
            return openYear;
        }
    }

    private Label label(FxRobot robot, String id) {
        Node label = robot.lookup(id).tryQuery()
                .orElseThrow(() -> new AssertionError(id + " should be on the screen"));
        return (Label) label;
    }

    private boolean isShown(FxRobot robot, String words) {
        return robot.lookup(words).match(node -> node.isVisible()).tryQuery().isPresent();
    }

    private Bounds placeOnScreen(FxRobot robot, String id) {
        Node node = robot.lookup(id).query();
        return node.localToScene(node.getBoundsInLocal());
    }

    // Waits for the background work, then for what it sends back to the screen.
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
