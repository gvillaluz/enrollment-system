package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.StrandDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.strand.StrandViewModel;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
import java.util.Set;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Manage Strands screen. The database may or may not answer,
// so each test waits for that work to finish, then sets the rows it checks.
@ExtendWith(ApplicationExtension.class)
class StrandScreenTest {

    private Parent screen;
    private StrandManagementController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/ManageStrands.fxml"));
        screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/academic/managestrands.css").toExternalForm());
        // The content area of a 1366x768 laptop beside the sidebar
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void screenUsesTheSharedStyleWithThePickerLeftOfTheTable(FxRobot robot) {
        waitForTheDatabaseWork();

        assertTrue(screen.getStyleClass().contains("screen"), "Root should use the shared screen style");
        assertTrue(screen.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "FXML should load shared/screen.css");
        assertTrue(robot.lookup("Manage Strands").tryQuery().isPresent(), "Page title should be shown");
        assertTrue(robot.lookup("SHS Tracks Record").tryQuery().isEmpty(), "Wrong card title should be gone");

        Button addBtn = button(robot, "Add strand");
        assertEquals(Set.of(addBtn), Set.copyOf(robot.lookup(".main-btn").queryAllAs(Button.class)),
                "Add strand should be the only main (orange) button");
        assertTrue(button(robot, "Refresh").getStyleClass().contains("quiet-btn"), "Refresh should be quiet");

        List<String> headers = table(robot).getColumns().stream().map(column -> column.getText()).toList();
        assertEquals(List.of("Strand code", "Description", "Track", "Actions"), headers);

        Node picker = robot.lookup(".group-picker").tryQuery()
                .orElseThrow(() -> new AssertionError("The track picker should be shown"));
        Bounds pickerBounds = picker.localToScene(picker.getBoundsInLocal());
        Bounds tableBounds = table(robot).localToScene(table(robot).getBoundsInLocal());
        assertTrue(pickerBounds.getMaxX() < tableBounds.getMinX(), "The picker should be on the left of the table");
    }

    @Test
    void pickingATrackShowsOnlyItsStrandsWithoutLoadingAgain(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.getStrands().setAll(
                    madeUpStrand(1, "STEM", "Science, Technology, Engineering and Mathematics", "ACAD"),
                    madeUpStrand(2, "ICT", "Information and Communications Technology", "TVL"),
                    madeUpStrand(3, "ABM", "Accountancy, Business and Management", "ACAD"));
        });
        assertEquals("All tracks · 3 strands", summaryLabel(robot).getText());

        robot.clickOn(pickerRow(robot, "ACAD"));

        assertEquals(List.of("STEM", "ABM"), shownCodes(robot));
        assertEquals("ACAD · 2 strands", summaryLabel(robot).getText());
        assertFalse(controller.viewModel.loadingProperty().get(), "Picking a track should not load the list again");
        assertEquals(3, controller.viewModel.getStrands().size(), "The loaded list should stay as it was");

        robot.clickOn(pickerRow(robot, "TVL"));
        assertEquals("TVL · 1 strand", summaryLabel(robot).getText());
    }

    @Test
    void moreMenuArchiveAsksFirstAndSaysHowToBringItBack(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.getStrands().setAll(
                    madeUpStrand(2, "ICT", "Information and Communications Technology", "TVL"));
        });

        assertTrue(robot.lookup(".table-row-cell .button").match(node -> "Edit".equals(((Button) node).getText()))
                        .tryQuery().isPresent(),
                "Each row should have an Edit button");
        robot.clickOn(robot.lookup(".table-row-cell .button").match(node -> "More actions".equals(node.getAccessibleText()))
                .queryButton());
        robot.clickOn("Archive");

        assertEquals("Archive the ICT strand?", robot.lookup(".dialog-title").queryAs(Label.class).getText());
        assertEquals("ICT (Information and Communications Technology) will be hidden from the strand lists. "
                        + "Students already enrolled in ICT keep it. To bring it back, add a strand with the code ICT again.",
                robot.lookup("#messageLabel").queryAs(Label.class).getText());
        Button confirmBtn = robot.lookup("#confirmBtn").queryButton();
        assertEquals("Archive", confirmBtn.getText());
        assertTrue(confirmBtn.getStyleClass().contains("serious-btn"), "Archive should be the red button");

        robot.clickOn("Cancel");
    }

    @Test
    void emptyListSaysHowToAddTheFirstStrand(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.getStrands().clear();
        });

        Node placeholder = table(robot).getPlaceholder();
        assertEquals("No strands yet", stateTitle(placeholder));
        assertEquals("Press Add strand to add the first one.", stateText(placeholder));
    }

    @Test
    void failedLoadShowsTheMessageAndARefreshButton(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.loadFailedProperty().set(true);
        });

        Node placeholder = table(robot).getPlaceholder();
        assertTrue(placeholder.getStyleClass().contains("failed"), "Failed state should be marked as failed");
        assertEquals("Couldn't load the list.", stateTitle(placeholder));
        assertEquals("Press Refresh to try again.", stateText(placeholder));
        Button retryBtn = (Button) placeholder.lookup(".second-btn");
        assertEquals("Refresh", retryBtn.getText(), "Failed state should offer a Refresh button");
        assertTrue(robot.lookup(".notification-bar").tryQuery().isPresent(), "A pop-up message should be shown");
        assertFalse(robot.lookup(".group-picker").query().isVisible(), "The picker should not show counts after a failed load");
        assertFalse(summaryLabel(robot).isVisible(), "The line above the list should not show a count after a failed load");
    }

    private StrandViewModel madeUpStrand(int id, String code, String description, String trackCode) {
        int trackId = trackCode.equals("ACAD") ? 1 : 2;
        return new StrandViewModel(new StrandDTO(id, code, description, trackId, trackCode, false));
    }

    private Node pickerRow(FxRobot robot, String trackCode) {
        return robot.lookup(".picker-row").match(node -> node.getAccessibleText().startsWith(trackCode + ","))
                .tryQuery()
                .orElseThrow(() -> new AssertionError("No picker row for " + trackCode));
    }

    private List<String> shownCodes(FxRobot robot) {
        List<String> codes = new ArrayList<>();
        for (StrandViewModel strand : table(robot).getItems()) {
            codes.add(strand.strandCodeProperty().get());
        }
        return codes;
    }

    // Finds a button on the screen by its words, leaving out buttons inside the table
    private Button button(FxRobot robot, String text) {
        for (Button button : robot.lookup(".button").queryAllAs(Button.class)) {
            if (text.equals(button.getText()) && !isInside(button, table(robot))) {
                return button;
            }
        }
        throw new AssertionError("No button named " + text);
    }

    private Label summaryLabel(FxRobot robot) {
        Node label = robot.lookup("#summaryLabel").tryQuery()
                .orElseThrow(() -> new AssertionError("The line above the list should be shown"));
        return (Label) label;
    }

    private String stateTitle(Node placeholder) {
        Node title = placeholder.lookup(".state-title");
        assertNotNull(title, "The table message should have a bold line");
        return ((Label) title).getText();
    }

    private String stateText(Node placeholder) {
        Node text = placeholder.lookup(".state-text");
        assertNotNull(text, "The table message should say what to do");
        return ((Label) text).getText();
    }

    private TableView<StrandViewModel> table(FxRobot robot) {
        return robot.lookup("#strandTable").queryAs(TableView.class);
    }

    private boolean isInside(Node node, Node container) {
        Node parent = node.getParent();
        while (parent != null) {
            if (parent == container) {
                return true;
            }
            parent = parent.getParent();
        }
        return false;
    }

    // Waits for the background work, then for what it sends back to the screen.
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
