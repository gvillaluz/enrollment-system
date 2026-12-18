package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.controllers.base.BaseController;
import com.enrollmentsystem.dtos.EnrollmentDTO;
import com.enrollmentsystem.dtos.TrackDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.DatabaseConnection;
import com.zaxxer.hikari.HikariDataSource;
import com.enrollmentsystem.viewmodels.enrollment.addstudent.EnrollmentSummaryViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Grade 11 Enrolled students list. The database may or may not answer,
// so each row test waits for that work to finish, then puts made-up rows in the table.
@ExtendWith(ApplicationExtension.class)
class EnrollmentScreenTest {

    private Node placeholderWhileLoading;
    private EnrollmentController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        BaseController.setCurrentGradeLevel(11);
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/enrollment/Enrollment.fxml"));
        Parent screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/enrollment/enrollment.css").toExternalForm());
        // Still on the JavaFX thread, so the first load can't have finished yet
        placeholderWhileLoading = ((TableView<?>) screen.lookup("#enrollmentTable")).getPlaceholder();

        // The content area of a 1366x768 laptop beside the sidebar
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void loadingShowsGrayPlaceholderRows() {
        assertTrue(placeholderWhileLoading.getStyleClass().contains("loading-rows"),
                "While the list loads, the table should show gray placeholder rows, not a spinner");
    }

    @Test
    void eachRowHasEditAndAMoreMenuWithTheRestOfTheActions(FxRobot robot) {
        showMadeUpRows(robot);

        for (String lrn : List.of("999900000041", "999900000042")) {
            Node row = row(robot, lrn);
            assertEquals(1, robot.from(row).lookup(".button").match(node -> "Edit".equals(((Button) node).getText()))
                    .queryAll().size(), "Each row should have one Edit button");
            assertEquals(1, robot.from(row).lookup(".button").match(node -> "More actions".equals(node.getAccessibleText()))
                    .queryAll().size(), "Each row should have one \"…\" button");
        }

        openMoreMenu(robot, "999900000041");
        assertEquals(List.of("Archive", "Mark as dropped", "Enroll for 2nd semester"), shownMenuItems());
        assertTrue(menuItem("Mark as dropped").getStyleClass().contains("serious-item"), "Mark as dropped should be red");
        robot.interact(() -> shownMenu().hide());

        // A 2nd semester enrollment can't be enrolled for the 2nd semester again
        openMoreMenu(robot, "999900000042");
        assertEquals(List.of("Archive", "Mark as dropped"), shownMenuItems());
        robot.interact(() -> shownMenu().hide());
    }

    @Test
    void archiveAndMarkAsDroppedStillAskFirst(FxRobot robot) {
        showMadeUpRows(robot);

        openMoreMenu(robot, "999900000041");
        robot.clickOn("Archive");
        assertEquals("Archive Juan Dela Cruz's enrollment?", robot.lookup(".dialog-title").queryAs(Label.class).getText());
        robot.clickOn("Cancel");

        openMoreMenu(robot, "999900000041");
        robot.clickOn("Mark as dropped");
        assertEquals("Mark Juan Dela Cruz as dropped?", robot.lookup(".dialog-title").queryAs(Label.class).getText());
        robot.clickOn("Cancel");
    }

    @Test
    void onePageShowsNoPageButtonsAndKeepsTheList(FxRobot robot) {
        showMadeUpRows(robot);
        HBox pageButtons = robot.lookup("#pageButtons").queryAs(HBox.class);

        robot.interact(() -> controller.viewModel.totalPagesProperty().set(2));
        assertFalse(pageButtons.getChildren().isEmpty(), "Two pages need page buttons");

        robot.interact(() -> controller.viewModel.totalPagesProperty().set(1));
        assertTrue(pageButtons.getChildren().isEmpty(), "One page needs no page buttons");
        TableView<?> table = robot.lookup("#enrollmentTable").queryTableView();
        assertTrue(table.isVisible() && table.getHeight() > 100, "The list itself should stay");
    }

    @Test
    void filtersButtonOpensAndClosesTheFourDropdowns(FxRobot robot) {
        List<String> dropdowns = List.of("#semesterDropdown", "#trackDropdown", "#strandDropdown", "#sectionDropdown");
        for (String dropdown : dropdowns) {
            assertFalse(isShown(robot.lookup(dropdown).query()), dropdown + " should start hidden");
        }

        robot.clickOn("#filtersBtn");
        for (String dropdown : dropdowns) {
            assertTrue(isShown(robot.lookup(dropdown).query()), dropdown + " should show after pressing Filters");
        }

        robot.clickOn("#filtersBtn");
        for (String dropdown : dropdowns) {
            assertFalse(isShown(robot.lookup(dropdown).query()), dropdown + " should hide after pressing Filters again");
        }
    }

    @Test
    void twoFiltersShowTwoOnAndClearFiltersKeepsTheSearch(FxRobot robot) {
        robot.clickOn("#filtersBtn");
        ComboBox<Semester> semesterDropdown = robot.lookup("#semesterDropdown").query();
        ComboBox<TrackDTO> trackDropdown = robot.lookup("#trackDropdown").query();
        Label badge = robot.lookup(".on-count").queryAs(Label.class);
        assertFalse(badge.isVisible(), "With no filter set, the button should show no badge");

        robot.interact(() -> {
            semesterDropdown.setValue(Semester.SECOND);
            trackDropdown.setValue(new TrackDTO(1, "ACAD", "Academic", false));
        });
        assertTrue(badge.isVisible(), "Two filters set should show the badge");
        assertEquals("2 on", badge.getText());

        TextField searchField = robot.lookup(".searchbar").queryAs(TextField.class);
        robot.interact(() -> searchField.setText("Dela Cruz"));
        robot.clickOn("Clear filters");

        assertNull(semesterDropdown.getValue(), "Clear filters should empty Semester");
        assertNull(trackDropdown.getValue(), "Clear filters should empty Track");
        assertFalse(badge.isVisible(), "Clear filters should hide the badge");
        assertEquals("Dela Cruz", searchField.getText(), "Clear filters should leave the search as it is");
    }

    // Only reads from the local database: the message is chosen when a load succeeds
    @Test
    void aFilterWithNoMatchingRowsSaysNoStudentsMatchTheseFilters(FxRobot robot) throws Exception {
        waitForTheDatabaseWork();
        robot.clickOn("#filtersBtn");
        ComboBox<TrackDTO> trackDropdown = robot.lookup("#trackDropdown").query();

        DatabaseConnection.validate();
        try {
            // No track has this id, so the database itself must return no rows for it
            robot.interact(() -> trackDropdown.setValue(new TrackDTO(999999999, "NONE", "No such track", false)));
            waitForTheDatabaseWork();

            TableView<EnrollmentSummaryViewModel> table = robot.lookup("#enrollmentTable").queryTableView();
            assertTrue(table.getItems().isEmpty(), "A track with no students should leave the list empty");
            assertEquals("", controller.viewModel.pageRangeProperty().get(), "Nothing matches, so there is no \"Showing … of N\" line");

            Node placeholder = table.getPlaceholder();
            assertEquals("No students match these filters", robot.from(placeholder).lookup(".state-title").queryAs(Label.class).getText());
            assertEquals("Change or clear the filters.", robot.from(placeholder).lookup(".state-text").queryAs(Label.class).getText());
        } finally {
            // Other tests expect no database connection, so this one is closed and removed again
            Field pool = DatabaseConnection.class.getDeclaredField("pool");
            pool.setAccessible(true);
            ((HikariDataSource) pool.get(null)).close();
            pool.set(null, null);
        }
    }

    // A node is on screen only when it and every box around it are shown
    private boolean isShown(Node node) {
        Node current = node;
        while (current != null) {
            if (!current.isVisible()) {
                return false;
            }
            current = current.getParent();
        }
        return true;
    }

    private void showMadeUpRows(FxRobot robot) {
        waitForTheDatabaseWork();
        TableView<EnrollmentSummaryViewModel> table = robot.lookup("#enrollmentTable").queryTableView();
        robot.interact(() -> table.getItems().setAll(
                madeUpEnrollment(1, "999900000041", "Dela Cruz", "Juan", Semester.FIRST),
                madeUpEnrollment(2, "999900000042", "Santos", "Maria", Semester.SECOND)));
    }

    private EnrollmentSummaryViewModel madeUpEnrollment(int id, String lrn, String lastName, String firstName, Semester semester) {
        return new EnrollmentSummaryViewModel(new EnrollmentDTO(
                id, lrn, lastName, firstName, "Reyes", 1, "2026-2027", 11, semester,
                1, "ACAD", 1, "STEM", 0, null, EnrollmentStatus.ENROLLED));
    }

    private Node row(FxRobot robot, String lrn) {
        return robot.lookup(".table-row-cell")
                .match(node -> {
                    Object item = ((TableRow<?>) node).getItem();
                    return item != null && lrn.equals(((EnrollmentSummaryViewModel) item).lrnProperty().get());
                })
                .query();
    }

    private void openMoreMenu(FxRobot robot, String lrn) {
        robot.clickOn(robot.from(row(robot, lrn)).lookup(".button")
                .match(node -> "More actions".equals(node.getAccessibleText()))
                .queryButton());
    }

    private ContextMenu shownMenu() {
        return (ContextMenu) Window.getWindows().stream()
                .filter(window -> window instanceof ContextMenu && window.isShowing())
                .findFirst()
                .orElseThrow(() -> new AssertionError("The \"…\" menu should be open"));
    }

    private List<String> shownMenuItems() {
        List<String> words = new ArrayList<>();
        for (MenuItem item : shownMenu().getItems()) {
            if (item.isVisible()) {
                words.add(item.getText());
            }
        }
        return words;
    }

    private MenuItem menuItem(String words) {
        return shownMenu().getItems().stream()
                .filter(item -> words.equals(item.getText()))
                .findFirst()
                .orElseThrow();
    }

    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(10, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
