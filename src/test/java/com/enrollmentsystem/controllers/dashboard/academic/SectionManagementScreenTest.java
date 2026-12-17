package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.section.SectionViewModel;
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
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Manage Sections screen. No database connection exists here, so the load fails;
// tests that need rows set made-up sections after that.
@ExtendWith(ApplicationExtension.class)
class SectionManagementScreenTest {
    private Parent screen;
    private SectionManagementController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/ManageSections.fxml"));
        screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/academic/managesections.css").toExternalForm());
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
        showMadeUpSections(robot);

        assertTrue(screen.getStyleClass().contains("screen"), "Root should use the shared screen style");
        assertTrue(screen.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "FXML should load shared/screen.css");
        assertTrue(robot.lookup("Manage Sections").tryQuery().isPresent(), "Page title should be shown");
        assertTrue(robot.lookup("Sections Record").tryQuery().isEmpty(), "Old card title should be gone");
        assertEquals("SY 2026-2027 · Sections are made by Run Batch Sectioning. "
                        + "Here you rename a section, change its strand or set its room.",
                robot.lookup("#subtitleLabel").queryAs(Label.class).getText());

        assertTrue(robot.lookup(".main-btn").tryQuery().isEmpty(), "Sections can't be added here, so no main button");
        assertTrue(robot.lookup("#refreshBtn").queryButton().getStyleClass().contains("quiet-btn"), "Refresh should be quiet");

        List<String> headers = table(robot).getColumns().stream().map(column -> column.getText()).toList();
        assertEquals(List.of("Section", "Strand", "Room", "Actions"), headers);

        Node picker = robot.lookup(".group-picker").tryQuery()
                .orElseThrow(() -> new AssertionError("The strand picker should be shown"));
        Bounds pickerBounds = picker.localToScene(picker.getBoundsInLocal());
        Bounds tableBounds = table(robot).localToScene(table(robot).getBoundsInLocal());
        assertTrue(pickerBounds.getMaxX() < tableBounds.getMinX(), "The picker should be on the left of the table");

        assertTrue(robot.lookup(".table-row-cell .button").match(node -> "Edit".equals(((Button) node).getText()))
                        .tryQuery().isPresent(),
                "Each row should have an Edit button");
    }

    @Test
    void pickerCountsEachStrandAndPickingDoesNotLoadAgain(FxRobot robot) {
        waitForTheDatabaseWork();
        showMadeUpSections(robot);

        assertEquals("All strands, 3", pickerRow(robot, "All strands").getAccessibleText());
        assertEquals("HUMSS, 1", pickerRow(robot, "HUMSS").getAccessibleText());
        assertEquals("STEM, 2", pickerRow(robot, "STEM").getAccessibleText());
        assertEquals("All strands · 3 sections · 1 with room TBA", summaryLabel(robot).getText());

        robot.clickOn(pickerRow(robot, "STEM"));

        assertEquals(List.of("STEM 11-1", "STEM 11-2"), shownNames(robot));
        assertEquals("STEM · 2 sections", summaryLabel(robot).getText());
        assertFalse(controller.viewModel.loadingProperty().get(), "Picking a strand should not load the list again");
        assertEquals(3, controller.viewModel.getSections().size(), "The loaded list should stay as it was");

        robot.clickOn(pickerRow(robot, "HUMSS"));
        assertEquals("HUMSS · 1 section · 1 with room TBA", summaryLabel(robot).getText());
    }

    @Test
    void emptyListSaysWhereSectionsComeFrom(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.getSections().clear();
        });

        Node placeholder = table(robot).getPlaceholder();
        assertEquals("No sections yet", stateTitle(placeholder));
        assertEquals("Run Batch Sectioning makes this year's sections.", stateText(placeholder));
    }

    @Test
    void aFailedLoadSaysSoInsteadOfNoSections(FxRobot robot) {
        waitForTheDatabaseWork();

        Node placeholder = table(robot).getPlaceholder();
        assertTrue(placeholder.getStyleClass().contains("failed"), "The spinner should have stopped on the failed message");
        assertEquals("Couldn't load the list.", stateTitle(placeholder));
        assertEquals("Press Refresh to try again.", stateText(placeholder));
        Button retryBtn = (Button) placeholder.lookup(".second-btn");
        assertEquals("Refresh", retryBtn.getText(), "Failed state should offer a Refresh button");
        assertTrue(robot.lookup(".notification-bar").tryQuery().isPresent(), "A pop-up message should be shown");
        assertFalse(robot.lookup(".group-picker").query().isVisible(), "The picker should not show counts after a failed load");
        assertFalse(summaryLabel(robot).isVisible(), "The line above the list should not show a count after a failed load");
    }

    @Test
    void aFailedRefreshReplacesTheRowsWithTheMessage(FxRobot robot) {
        waitForTheDatabaseWork();
        showMadeUpSections(robot);

        robot.interact(() -> controller.onRefresh(null));
        waitForTheDatabaseWork();

        assertTrue(table(robot).getItems().isEmpty(), "The old rows should be gone so the message can show");
        assertEquals("Couldn't load the list.", stateTitle(table(robot).getPlaceholder()));
    }

    // Made-up sections for SY 2026-2027: two STEM, one HUMSS with no room yet
    private void showMadeUpSections(FxRobot robot) {
        robot.interact(() -> {
            controller.viewModel.loadingProperty().set(false);
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.getSections().setAll(
                    madeUpSection(1, "STEM 11-1", 3, "STEM", "Room 204"),
                    madeUpSection(2, "HUMSS 11-1", 5, "HUMSS", "TBA"),
                    madeUpSection(3, "STEM 11-2", 3, "STEM", "Room 205"));
        });
    }

    private SectionViewModel madeUpSection(int id, String name, int strandId, String strandCode, String room) {
        return new SectionViewModel(new SectionDTO(id, name, 1, "SY 2026-2027", strandId, strandCode, room));
    }

    private Node pickerRow(FxRobot robot, String name) {
        return robot.lookup(".picker-row").match(node -> node.getAccessibleText().startsWith(name + ","))
                .tryQuery()
                .orElseThrow(() -> new AssertionError("No picker row for " + name));
    }

    private List<String> shownNames(FxRobot robot) {
        List<String> names = new ArrayList<>();
        for (SectionViewModel section : table(robot).getItems()) {
            names.add(section.sectionNameProperty().get());
        }
        return names;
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

    private TableView<SectionViewModel> table(FxRobot robot) {
        return robot.lookup("#sectionsTable").queryAs(TableView.class);
    }

    // Waits for the background work, then for what it sends back to the screen.
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
