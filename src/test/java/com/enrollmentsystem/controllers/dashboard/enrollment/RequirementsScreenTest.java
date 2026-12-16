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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.controlsfx.control.textfield.CustomTextField;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Requirements Checklist screen. No database connection exists here, so every load fails.
@ExtendWith(ApplicationExtension.class)
class RequirementsScreenTest {

    private Parent screen;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/enrollment/RequirementsChecklist.fxml"));
        screen = loader.load();
        screen.getStylesheets().add(App.class.getResource("styles/enrollment/requirementschecklist.css").toExternalForm());
        // Short on purpose, so 13 rows do not fit and the table scrolls
        stage.setScene(new Scene(screen, 1116, 500));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void checklistMatchesLayoutAWithDocumentNamesAndNoLegend(FxRobot robot) {
        waitForTheDatabaseWork();

        assertTrue(screen.getStyleClass().contains("screen"), "Root should use shared screen style");
        assertTrue(screen.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "FXML should load shared/screen.css");
        assertTrue(robot.lookup(".legend").tryQuery().isEmpty(), "The old legend should be gone");
        assertTrue(robot.lookup("LEGEND").tryQuery().isEmpty(), "The old LEGEND heading should be gone");

        CustomTextField searchField = robot.lookup(".searchbar").queryAs(CustomTextField.class);
        assertEquals("Search by LRN or name", searchField.getPromptText());
        assertTrue(robot.lookup("A tick saves as soon as you click it.").tryQuery().isPresent(),
                "The instant-save hint should be shown in the toolbar");

        assertColumnHeader(table(robot), 4, "BEEF", "Enrollment form");
        assertColumnHeader(table(robot), 5, "SF9", "Report card");
        assertColumnHeader(table(robot), 6, "PSA", "Birth cert.");
        assertColumnHeader(table(robot), 7, "GMC", "Good moral");
        assertColumnHeader(table(robot), 8, "AU", "Affidavit");
        assertColumnHeader(table(robot), 9, "FORMS", "ALS Form 5");
        assertColumnHeader(table(robot), 10, "ALS COC", "Completion");
    }

    @Test
    void aFailedLoadSaysSoAndUnlocksThePageButtons(FxRobot robot) {
        waitForTheDatabaseWork();

        Node placeholder = table(robot).getPlaceholder();
        assertTrue(placeholder instanceof VBox, "Failed placeholder should be a state-box VBox");
        assertTrue(placeholder.getStyleClass().contains("state-box"));
        assertTrue(placeholder.getStyleClass().contains("failed"));

        Label title = (Label) placeholder.lookup(".state-title");
        Label text = (Label) placeholder.lookup(".state-text");
        Button retryBtn = (Button) placeholder.lookup(".second-btn");
        assertNotNull(title);
        assertNotNull(text);
        assertNotNull(retryBtn);
        assertEquals("Couldn't load the list.", title.getText());
        assertEquals("Press Refresh to try again.", text.getText());
        assertEquals("Refresh", retryBtn.getText());

        assertFalse(robot.lookup(".pagination").queryAs(Pagination.class).isDisabled());
        assertTrue(robot.lookup(".notification-bar").tryQuery().isPresent(), "A pop-up message should be shown");
    }

    @Test
    void notesThatFailToLoadShowAMessage(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> table(robot).getItems().setAll(madeUpRows(1)));
        redraw(robot, table(robot));

        robot.clickOn(".notes-btn");
        waitForTheDatabaseWork();

        assertTrue(robot.lookup("Couldn't load the notes. Try again.").tryQuery().isPresent(), "A message should be shown");
    }

    @Test
    void studentNameFormatsWithAndWithoutMiddleName() {
        assertEquals("Dela Cruz, Juan Santos", RequirementsController.formatStudentName("Dela Cruz", "Juan", "Santos"));
        assertEquals("Bautista, Carlo", RequirementsController.formatStudentName("Bautista", "Carlo", ""));
        assertEquals("Bautista, Carlo", RequirementsController.formatStudentName("Bautista", "Carlo", null));
    }

    // Scrolling makes the table reuse a row for another student.
    @Test
    void eachRowShowsItsOwnNoteCountAfterScrolling(FxRobot robot) {
        waitForTheDatabaseWork();
        TableView<RequirementsSummaryViewModel> table = table(robot);
        List<RequirementsSummaryViewModel> rows = madeUpRows(13);
        rows.get(0).noteCountProperty().set(0);
        robot.interact(() -> table.getItems().setAll(rows));
        redraw(robot, table);
        assertEveryNotesButtonMatchesItsRow(table);

        robot.interact(() -> table.scrollTo(12));
        redraw(robot, table);
        robot.interact(() -> table.scrollTo(0));
        redraw(robot, table);

        // As after notes are added or resolved for one student after another
        for (int i = 0; i < 13; i++) {
            RequirementsSummaryViewModel student = table.getItems().get(i);
            int nextCount = (i == 1) ? 0 : student.noteCountProperty().get() + 20;
            robot.interact(() -> student.noteCountProperty().set(nextCount));
            WaitForAsyncUtils.waitForFxEvents();

            assertEveryNotesButtonMatchesItsRow(table);
        }
    }

    private void assertColumnHeader(TableView<RequirementsSummaryViewModel> table, int colIndex, String code, String fullName) {
        TableColumn<RequirementsSummaryViewModel, ?> column = table.getColumns().get(colIndex);
        assertEquals(code + ", " + fullName, column.getText());
        Node graphic = column.getGraphic();
        assertNotNull(graphic, "Tick column " + code + " should have a two-line header graphic");
        Label codeLabel = (Label) graphic.lookup(".tick-col-code");
        Label nameLabel = (Label) graphic.lookup(".tick-col-name");
        assertNotNull(codeLabel, "Missing code label for " + code);
        assertNotNull(nameLabel, "Missing name label for " + code);
        assertEquals(code, codeLabel.getText());
        assertEquals(fullName, nameLabel.getText());
        assertTrue(nameLabel.getFont().getSize() < codeLabel.getFont().getSize());
        Text caption = (Text) nameLabel.lookup(".text");
        assertNotNull(caption);
        assertEquals(fullName, caption.getText(), "The document name should fit at laptop width");
    }

    // Redraws now, as the app does between two clicks, so no row is left half updated.
    private void redraw(FxRobot robot, TableView<RequirementsSummaryViewModel> table) {
        robot.interact(() -> {
            table.applyCss();
            table.layout();
        });
    }

    private void assertEveryNotesButtonMatchesItsRow(TableView<RequirementsSummaryViewModel> table) {
        for (Node node : table.lookupAll(".table-row-cell")) {
            TableRow<?> row = (TableRow<?>) node;
            if (row.isVisible() && row.getItem() instanceof RequirementsSummaryViewModel student) {
                Button notesBtn = (Button) row.lookup(".notes-btn");
                assertNotNull(notesBtn, "Notes button should exist for " + student.lrnProperty().get());
                int count = student.noteCountProperty().get();
                String expected = count > 0 ? "Notes · " + count + " open" : "Notes";
                assertEquals(expected, notesBtn.getText(), "Notes button of " + student.lrnProperty().get());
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
