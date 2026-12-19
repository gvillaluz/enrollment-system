package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.ClasslistRecordDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Gender;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.classlist.ClasslistGeneratorViewModel;
import com.enrollmentsystem.viewmodels.academic.classlist.ClasslistRecordViewModel;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Classlist Generator screen. The database may or may not answer,
// so each test waits for that work to finish, then sets the state it checks.
@ExtendWith(ApplicationExtension.class)
class ClasslistScreenTest {

    private Parent screen;
    private ClasslistGeneratorController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        // A pop-up message left over from an earlier test must not count for this one
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/ClasslistGenerator.fxml"));
        screen = loader.load();
        controller = loader.getController();
        screen.getStylesheets().add(App.class.getResource("styles/academic/classlistgenerator.css").toExternalForm());
        // The content area of a 1366x768 laptop beside the sidebar
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void screenMatchesLayoutBWithTheSharedStyle(FxRobot robot) {
        waitForTheDatabaseWork();

        assertTrue(screen.getStyleClass().contains("screen"), "Root should use the shared screen style");
        assertTrue(screen.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "FXML should load shared/screen.css");
        assertTrue(robot.lookup("Classlist Generator").tryQuery().isPresent(), "Page title should be shown");

        // Grade level sits above Section, both inside the left panel
        Node panel = robot.lookup(".side-panel").query();
        Node gradeLevel = robot.lookup("#gradeLevelDropdown").query();
        Node section = robot.lookup("#sectionDropdown").query();
        assertTrue(isInside(gradeLevel, panel), "Grade level should be in the left panel");
        assertTrue(isInside(section, panel), "Section should be in the left panel");
        assertTrue(top(gradeLevel) < top(section), "Grade level should be above Section");
        assertTrue(right(panel) < left(table(robot)), "The panel should be on the left of the table");

        Button showBtn = button(robot, "Show classlist");
        Button clearBtn = button(robot, "Clear filters");
        Button exportBtn = button(robot, "Export to Excel");
        Button refreshBtn = button(robot, "Refresh");
        assertTrue(isInside(showBtn, panel), "Show classlist should be in the left panel");
        assertTrue(isInside(clearBtn, panel), "Clear filters should be in the left panel");
        assertTrue(top(exportBtn) < top(table(robot)), "Export to Excel should be above the list");
        assertEquals(Set.of(exportBtn), Set.copyOf(robot.lookup(".main-btn").queryAllAs(Button.class)),
                "Export to Excel should be the only main (orange) button");
        assertTrue(refreshBtn.getStyleClass().contains("quiet-btn"), "Refresh should be quiet");

        assertTrue(robot.lookup("Load Data").tryQuery().isEmpty(), "Old wording should be gone");
        assertTrue(robot.lookup("Export Record").tryQuery().isEmpty(), "Old wording should be gone");
        assertTrue(robot.lookup("Clear Fields").tryQuery().isEmpty(), "Old wording should be gone");

        List<String> headers = table(robot).getColumns().stream().map(column -> column.getText()).toList();
        assertEquals(List.of("LRN", "Last name", "First name", "Middle name", "Grade level", "Section"), headers);
    }

    @Test
    void gradeDropdownShowsGradeWords(FxRobot robot) {
        waitForTheDatabaseWork();
        ComboBox<Integer> gradeLevel = robot.lookup("#gradeLevelDropdown").queryComboBox();

        robot.interact(() -> gradeLevel.setValue(11));

        assertEquals("Grade 11", gradeLevel.getButtonCell().getText());
    }

    @Test
    void lineAboveTheListNamesTheShownSectionAndExportUnlocks(FxRobot robot) {
        waitForTheDatabaseWork();
        ClasslistGeneratorViewModel viewModel = controller.viewModel;
        Button exportBtn = button(robot, "Export to Excel");

        assertTrue(exportBtn.isDisabled(), "Export should be locked while no list is shown");
        assertEquals("", summaryLabel(robot).getText());

        robot.interact(() -> {
            viewModel.getClasslist().setAll(madeUpRows(2));
            viewModel.summaryProperty().set(ClasslistGeneratorViewModel.summaryFor("STEM 11-A", 2));
        });

        assertEquals("STEM 11-A · 2 students", summaryLabel(robot).getText());
        assertFalse(exportBtn.isDisabled(), "Export should unlock once a list is shown");
    }

    @Test
    void exportFileNameUsesTheShownSectionNotTheDropdown(FxRobot robot) {
        waitForTheDatabaseWork();
        ClasslistGeneratorViewModel viewModel = controller.viewModel;
        robot.interact(() -> {
            viewModel.loadedSectionNameProperty().set("STEM 11-A");
            viewModel.schoolYearProperty().set("S.Y. 2026-2027");
            // The dropdown now holds nothing, as after picking another grade
            robot.lookup("#sectionDropdown").queryComboBox().getSelectionModel().clearSelection();
        });

        assertEquals("STEM 11-A - S.Y. 2026-2027.xlsx", viewModel.getSuggestedExportFileName());
    }

    @Test
    void emptyTableAsksToChooseASection(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.noSectionsProperty().set(false);
        });

        Node placeholder = table(robot).getPlaceholder();
        assertEquals("Choose a grade level and a section", stateTitle(placeholder));
        assertEquals("Then press Show classlist.", stateText(placeholder));
    }

    @Test
    void noSectionsMessageShowsInTheTable(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> {
            controller.viewModel.loadFailedProperty().set(false);
            controller.viewModel.noSectionsProperty().set(true);
        });

        Node placeholder = table(robot).getPlaceholder();
        assertEquals("No sections yet for this school year.", stateTitle(placeholder));
        assertEquals("Grade level unlocks once an Administrator makes sections in Manage Sections or Run Batch Sectioning.",
                stateText(placeholder));
    }

    @Test
    void failedLoadShowsTheMessageAndARefreshButton(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> controller.viewModel.loadFailedProperty().set(true));

        Node placeholder = table(robot).getPlaceholder();
        assertTrue(placeholder.getStyleClass().contains("failed"), "Failed state should be marked as failed");
        assertEquals("Couldn't load the list.", stateTitle(placeholder));
        assertEquals("Press Refresh to try again.", stateText(placeholder));
        Button retryBtn = (Button) placeholder.lookup(".second-btn");
        assertEquals("Refresh", retryBtn.getText(), "Failed state should offer a Refresh button");
        assertTrue(robot.lookup(".notification-bar").tryQuery().isPresent(), "A pop-up message should be shown");
    }

    // Finds a button on the screen by its words, leaving out the Refresh button inside the table's message
    private Button button(FxRobot robot, String text) {
        for (Button button : robot.lookup(".button").queryAllAs(Button.class)) {
            boolean sameWords = text.equals(button.getText());
            boolean inTableMessage = isInside(button, table(robot));
            if (sameWords && !inTableMessage) {
                return button;
            }
        }
        throw new AssertionError("No button named " + text);
    }

    private Label summaryLabel(FxRobot robot) {
        return robot.lookup("#summaryLabel").queryAs(Label.class);
    }

    private String stateTitle(Node placeholder) {
        return ((Label) placeholder.lookup(".state-title")).getText();
    }

    private String stateText(Node placeholder) {
        return ((Label) placeholder.lookup(".state-text")).getText();
    }

    private TableView<ClasslistRecordViewModel> table(FxRobot robot) {
        return robot.lookup("#classlistTable").queryAs(TableView.class);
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

    private double top(Node node) {
        return screenBounds(node).getMinY();
    }

    private double left(Node node) {
        return screenBounds(node).getMinX();
    }

    private double right(Node node) {
        return screenBounds(node).getMaxX();
    }

    private Bounds screenBounds(Node node) {
        return node.localToScene(node.getBoundsInLocal());
    }

    // Made-up students
    private List<ClasslistRecordViewModel> madeUpRows(int howMany) {
        List<ClasslistRecordViewModel> rows = new ArrayList<>();
        for (int i = 1; i <= howMany; i++) {
            rows.add(new ClasslistRecordViewModel(new ClasslistRecordDTO(
                    "TEST-" + i, "Dela Prueba", "Juan", "Santos", Gender.MALE, 11, 1, "STEM 11-A")));
        }
        return rows;
    }

    // Waits for the background work, then for what it sends back to the screen.
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
