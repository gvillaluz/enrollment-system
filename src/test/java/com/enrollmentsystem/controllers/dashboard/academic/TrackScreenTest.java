package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.TrackDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.track.TrackViewModel;
import javafx.fxml.FXMLLoader;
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

import java.util.List;
import java.util.Set;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Manage Tracks screen. The database may or may not answer,
// so each test waits for that work to finish, then sets the rows it checks.
@ExtendWith(ApplicationExtension.class)
class TrackScreenTest {

    private Parent screen;
    private TrackManagementController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/ManageTracks.fxml"));
        screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/academic/managetracks.css").toExternalForm());
        // The content area of a 1366x768 laptop beside the sidebar
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void screenUsesTheSharedStyleWithNoIdColumn(FxRobot robot) {
        waitForTheDatabaseWork();

        assertTrue(screen.getStyleClass().contains("screen"), "Root should use the shared screen style");
        assertTrue(screen.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "FXML should load shared/screen.css");
        assertTrue(robot.lookup("Manage Tracks").tryQuery().isPresent(), "Page title should be shown");
        assertTrue(robot.lookup("SHS Tracks Record").tryQuery().isEmpty(), "Old card title should be gone");

        Button addBtn = button(robot, "Add track");
        assertEquals(Set.of(addBtn), Set.copyOf(robot.lookup(".main-btn").queryAllAs(Button.class)),
                "Add track should be the only main (orange) button");
        assertTrue(button(robot, "Refresh").getStyleClass().contains("quiet-btn"), "Refresh should be quiet");

        List<String> headers = table(robot).getColumns().stream().map(column -> column.getText()).toList();
        assertEquals(List.of("Track code", "Description", "Actions"), headers);
    }

    @Test
    void lineAboveTheListCountsTheTracks(FxRobot robot) {
        waitForTheDatabaseWork();

        robot.interact(() -> controller.viewModel.getTracks().setAll(
                madeUpTrack(1, "ACAD", "Academic Track"),
                madeUpTrack(2, "TVL", "Technical-Vocational-Livelihood Track"),
                madeUpTrack(3, "SPORTS", "Sports Track")));
        assertEquals("3 tracks", summaryLabel(robot).getText());

        robot.interact(() -> controller.viewModel.getTracks().setAll(madeUpTrack(1, "ACAD", "Academic Track")));
        assertEquals("1 track", summaryLabel(robot).getText());
    }

    @Test
    void moreMenuArchiveAsksFirstAndSaysHowToBringItBack(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.getTracks().setAll(madeUpTrack(1, "ACAD", "Academic Track"));
        });

        assertTrue(robot.lookup(".table-row-cell .button").match(node -> "Edit".equals(((Button) node).getText()))
                        .tryQuery().isPresent(),
                "Each row should have an Edit button");
        robot.clickOn(robot.lookup(".table-row-cell .button").match(node -> "More actions".equals(node.getAccessibleText()))
                .queryButton());
        robot.clickOn("Archive");

        assertEquals("Archive the ACAD track?", robot.lookup(".dialog-title").queryAs(Label.class).getText());
        assertEquals("ACAD (Academic Track) and its strands will be hidden from the track and strand lists. "
                        + "Students already enrolled keep them. To bring it back, add a track with the code ACAD again.",
                robot.lookup("#messageLabel").queryAs(Label.class).getText());
        Button confirmBtn = robot.lookup("#confirmBtn").queryButton();
        assertEquals("Archive", confirmBtn.getText());
        assertTrue(confirmBtn.getStyleClass().contains("serious-btn"), "Archive should be the red button");

        robot.clickOn("Cancel");
    }

    @Test
    void emptyListSaysHowToAddTheFirstTrack(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.getTracks().clear();
        });

        Node placeholder = table(robot).getPlaceholder();
        assertEquals("No tracks yet", stateTitle(placeholder));
        assertEquals("Press Add track to add the first one.", stateText(placeholder));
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
    }

    private TrackViewModel madeUpTrack(int id, String code, String description) {
        return new TrackViewModel(new TrackDTO(id, code, description, false));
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

    private TableView<TrackViewModel> table(FxRobot robot) {
        return robot.lookup("#trackTable").queryAs(TableView.class);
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
