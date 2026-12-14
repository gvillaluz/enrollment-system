package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.RequirementSummaryDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.enrollment.requirements.RequirementsSummaryViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Requirements Checklist screen. No database connection exists here, so every load fails.
@ExtendWith(ApplicationExtension.class)
class RequirementsScreenTest {

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/enrollment/RequirementsChecklist.fxml"));
        Parent screen = loader.load();
        screen.getStylesheets().add(App.class.getResource("styles/enrollment/requirementschecklist.css").toExternalForm());
        // Short on purpose, so 13 rows do not fit and the table scrolls
        stage.setScene(new Scene(screen, 1280, 500));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void aFailedLoadSaysSoAndUnlocksThePageButtons(FxRobot robot) {
        waitForTheDatabaseWork();

        Label placeholder = (Label) table(robot).getPlaceholder();
        assertEquals("Couldn't load the list. Press Refresh to try again.", placeholder.getText());
        assertFalse(robot.lookup(".pagination").queryAs(Pagination.class).isDisabled());
        assertTrue(robot.lookup(".notification-bar").tryQuery().isPresent(), "A pop-up message should be shown");
    }

    @Test
    void notesThatFailToLoadShowAMessage(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> table(robot).getItems().setAll(madeUpRows(1)));

        robot.clickOn(".table-cell .ikonli-font-icon");
        waitForTheDatabaseWork();

        assertTrue(robot.lookup("Couldn't load the notes. Try again.").tryQuery().isPresent(), "A message should be shown");
    }

    // Scrolling makes the table reuse a row for another student.
    @Test
    void eachRowShowsItsOwnNoteCountAfterScrolling(FxRobot robot) {
        waitForTheDatabaseWork();
        TableView<RequirementsSummaryViewModel> table = table(robot);
        robot.interact(() -> table.getItems().setAll(madeUpRows(13)));
        redraw(robot, table);
        robot.interact(() -> table.scrollTo(12));
        redraw(robot, table);
        robot.interact(() -> table.scrollTo(0));
        redraw(robot, table);

        // As after notes are added for one student after another
        for (int i = 0; i < 13; i++) {
            RequirementsSummaryViewModel student = table.getItems().get(i);
            robot.interact(() -> student.noteCountProperty().set(student.noteCountProperty().get() + 20));
            WaitForAsyncUtils.waitForFxEvents();

            assertEveryBadgeMatchesItsRow(table);
        }
    }

    // Redraws now, as the app does between two clicks, so no row is left half updated.
    private void redraw(FxRobot robot, TableView<RequirementsSummaryViewModel> table) {
        robot.interact(() -> {
            table.applyCss();
            table.layout();
        });
    }

    private void assertEveryBadgeMatchesItsRow(TableView<RequirementsSummaryViewModel> table) {
        for (Node node : table.lookupAll(".table-row-cell")) {
            TableRow<?> row = (TableRow<?>) node;
            if (row.isVisible() && row.getItem() instanceof RequirementsSummaryViewModel student) {
                Label badge = (Label) row.lookup(".badge-count");
                assertEquals(String.valueOf(student.noteCountProperty().get()), badge.getText(),
                        "Badge of " + student.lrnProperty().get());
            }
        }
    }

    @SuppressWarnings("unchecked")
    private TableView<RequirementsSummaryViewModel> table(FxRobot robot) {
        return robot.lookup("#requirementsTable").queryAs(TableView.class);
    }

    // Made-up students. The first has 1 note, the second 2, and so on.
    private List<RequirementsSummaryViewModel> madeUpRows(int howMany) {
        List<RequirementsSummaryViewModel> rows = new ArrayList<>();
        for (int i = 1; i <= howMany; i++) {
            rows.add(new RequirementsSummaryViewModel(new RequirementSummaryDTO(i, "TEST-" + i, "Dela Prueba", "Juan", "Santos",
                    false, false, false, false, false, false, false, i)));
        }
        return rows;
    }

    // Waits for the background work, then for what it sends back to the screen.
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
