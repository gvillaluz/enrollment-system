package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.AuditDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.AuditAction;
import com.enrollmentsystem.enums.AuditModule;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.DatabaseConnection;
import com.enrollmentsystem.viewmodels.admin.audit.AuditViewModel;
import com.zaxxer.hikari.HikariDataSource;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Audit Trail screen as an Admin. No database connection exists when it opens, so the first load fails.
@ExtendWith(ApplicationExtension.class)
class AuditScreenTest {

    private AuditController controller;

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

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/admin/AuditTrail.fxml"));
        Parent screen = loader.load();
        controller = loader.getController();
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void theButtonsThatLoadAreLockedWhileAListLoads(FxRobot robot) {
        waitForTheLoad();
        robot.interact(() -> controller.viewModel.loadingProperty().set(true));

        assertTrue(robot.lookup("#applyFilterBtn").queryButton().isDisabled(), "Apply filters should be locked");
        assertTrue(robot.lookup("#clearFilterBtn").queryButton().isDisabled(), "Clear filters should be locked");
        assertTrue(robot.lookup("#refreshBtn").queryButton().isDisabled(), "Refresh should be locked");

        robot.interact(() -> controller.viewModel.loadingProperty().set(false));

        assertFalse(robot.lookup("#applyFilterBtn").queryButton().isDisabled(), "Apply filters should unlock");
        assertFalse(robot.lookup("#clearFilterBtn").queryButton().isDisabled(), "Clear filters should unlock");
        assertFalse(robot.lookup("#refreshBtn").queryButton().isDisabled(), "Refresh should unlock");
    }

    @Test
    void aFailedLoadSaysSoAndUnlocksThePageButtons(FxRobot robot) {
        waitForTheLoad();

        String message = "Couldn't load the list. Press Refresh to try again.";
        assertEquals(List.of("Couldn't load the list.", "Press Refresh to try again."), placeholderWords(robot));
        assertTrue(table(robot).getPlaceholder().getStyleClass().contains("failed"), "The message should show the failed look");
        assertTrue(placeholderHasRefreshButton(robot), "The message should have a Refresh button");
        assertFalse(robot.lookup("#pagination").queryAs(Pagination.class).isDisabled(), "Page buttons should be unlocked");

        long popUps = robot.lookup(".notification-bar.error .label").queryAllAs(Label.class).stream()
                .filter(popUp -> message.equals(popUp.getText()))
                .count();
        assertEquals(1, popUps, "One red pop-up message should show");
    }

    @Test
    void aFailedLoadRemovesTheOldRows(FxRobot robot) {
        waitForTheLoad();
        robot.interact(() -> table(robot).getItems().add(entry(AuditModule.ENROLLMENT)));

        robot.interact(() -> robot.lookup("#refreshBtn").queryButton().fire());
        waitForTheLoad();

        assertEquals(0, table(robot).getItems().size());
    }

    // Only reads from the local database
    @Test
    void aGoodLoadWithNoEntriesReplacesTheFailedMessage(FxRobot robot) throws Exception {
        waitForTheLoad();
        TextField usernameField = robot.lookup("#userFilterContainer .text-field").queryAs(TextField.class);
        robot.interact(() -> usernameField.setText("no-such-user-67"));

        DatabaseConnection.validate();
        try {
            robot.interact(() -> robot.lookup("#refreshBtn").queryButton().fire());
            waitForTheLoad();

            assertEquals(List.of("No entries match these filters", "Change a filter, or press Clear filters."),
                    placeholderWords(robot));
            assertEquals("0 entries · user \"no-such-user-67\"",
                    robot.lookup("#summaryLabel").queryAs(Label.class).getText());
        } finally {
            // Other tests expect no database connection, so this one is closed and removed again
            Field pool = DatabaseConnection.class.getDeclaredField("pool");
            pool.setAccessible(true);
            ((HikariDataSource) pool.get(null)).close();
            pool.set(null, null);
        }
    }

    @Test
    void theTableShowsReadableModuleNames(FxRobot robot) {
        waitForTheLoad();
        robot.interact(() -> table(robot).getItems().setAll(List.of(
                entry(AuditModule.AUTH_MANAGEMENT), entry(AuditModule.SECTION_MANAGEMENT))));
        WaitForAsyncUtils.waitForFxEvents();

        List<String> cells = new ArrayList<>();
        for (TableCell<?, ?> cell : robot.lookup(".table-cell").queryAllAs(TableCell.class)) {
            cells.add(cell.getText());
        }
        assertTrue(cells.contains("Login"), "Expected Login in " + cells);
        assertTrue(cells.contains("Section Management"), "Expected Section Management in " + cells);
    }

    @Test
    void theModuleDropdownShowsReadableNames(FxRobot robot) {
        ComboBox<AuditModule> moduleSelect = robot.lookup("#moduleSelect").queryComboBox();

        assertEquals("Login", moduleSelect.getConverter().toString(AuditModule.AUTH_MANAGEMENT));
        assertEquals("Section Management", moduleSelect.getConverter().toString(AuditModule.SECTION_MANAGEMENT));

        robot.interact(() -> moduleSelect.setValue(AuditModule.AUTH_MANAGEMENT));
        assertEquals("Login", moduleSelect.getButtonCell().getText());
    }

    @Test
    void screenMatchesLayoutBWithTheSharedStyle(FxRobot robot) {
        assertTrue(robot.lookup(".screen").tryQuery().isPresent(), "The screen should be in the new look");
        Parent root = robot.lookup(".screen").queryAs(Parent.class);
        assertTrue(root.getStylesheets().stream().anyMatch(sheet -> sheet.endsWith("styles/shared/screen.css")),
                "The screen should use the shared style");
        assertEquals("Audit Trail", robot.lookup(".page-title").queryAs(Label.class).getText());
        assertEquals("Who did what, newest first.", robot.lookup(".soft-text").queryAs(Label.class).getText());

        // The filters panel, top to bottom
        List<String> panel = new ArrayList<>();
        for (Node child : robot.lookup(".side-panel").queryAs(VBox.class).getChildren()) {
            if (child instanceof Label label) {
                panel.add(label.getText());
            } else if (child.getStyleClass().contains("field")) {
                panel.add(((Label) ((VBox) child).getChildren().get(0)).getText());
            } else if (child instanceof HBox buttons) {
                for (Node button : buttons.getChildren()) {
                    panel.add(((Button) button).getText());
                }
            }
        }
        assertEquals(List.of("Filters", "User", "Action", "Module", "From", "To", "Clear filters", "Apply filters"), panel);

        Set<Node> orangeButtons = robot.lookup(".main-btn").queryAll();
        assertEquals(1, orangeButtons.size(), "Only one orange button");
        assertEquals("Apply filters", ((Button) orangeButtons.iterator().next()).getText());
        assertTrue(robot.lookup("#refreshBtn").queryButton().getStyleClass().contains("quiet-btn"));
        assertTrue(robot.lookup("#clearFilterBtn").queryButton().getStyleClass().contains("second-btn"));
    }

    @Test
    void theTableShowsTheNewColumns(FxRobot robot) {
        List<String> headings = new ArrayList<>();
        for (TableColumn<AuditViewModel, ?> column : table(robot).getColumns()) {
            headings.add(column.getText());
        }
        assertEquals(List.of("When", "User", "Action", "Module", "What happened"), headings);
    }

    @Test
    void pickingAnyClearsOnlyThatFilter(FxRobot robot) {
        waitForTheLoad();
        ComboBox<AuditAction> actionSelect = robot.lookup("#actionSelect").queryComboBox();
        ComboBox<AuditModule> moduleSelect = robot.lookup("#moduleSelect").queryComboBox();
        robot.interact(() -> {
            actionSelect.setValue(AuditAction.UPDATE);
            moduleSelect.setValue(AuditModule.USER_MANAGEMENT);
        });

        robot.clickOn(actionSelect);
        Optional<ListCell> anyChoice = robot.lookup(".combo-box-popup .list-cell")
                .match((ListCell<?> cell) -> "Any".equals(cell.getText()))
                .tryQueryAs(ListCell.class);
        assertTrue(anyChoice.isPresent(), "The Action list should offer Any");
        robot.clickOn(anyChoice.get());
        WaitForAsyncUtils.waitForFxEvents();

        assertNull(actionSelect.getValue(), "Action should be cleared");
        assertEquals("Any", actionSelect.getButtonCell().getText());
        assertEquals(AuditModule.USER_MANAGEMENT, moduleSelect.getValue(), "Module should stay as it was");
    }

    @Test
    void clearFiltersClearsAllFive(FxRobot robot) {
        waitForTheLoad();
        ComboBox<AuditAction> actionSelect = robot.lookup("#actionSelect").queryComboBox();
        ComboBox<AuditModule> moduleSelect = robot.lookup("#moduleSelect").queryComboBox();
        DatePicker fromPicker = robot.lookup("#dateFromPicker").queryAs(DatePicker.class);
        DatePicker toPicker = robot.lookup("#dateToPicker").queryAs(DatePicker.class);
        TextField usernameField = robot.lookup("#userFilterContainer .text-field").queryAs(TextField.class);
        robot.interact(() -> {
            usernameField.setText("registrar01");
            actionSelect.setValue(AuditAction.ADD);
            moduleSelect.setValue(AuditModule.ENROLLMENT);
            fromPicker.setValue(LocalDate.of(2026, 12, 1));
            toPicker.setValue(LocalDate.of(2026, 12, 18));
        });

        robot.interact(() -> robot.lookup("#clearFilterBtn").queryButton().fire());
        waitForTheLoad();

        assertEquals("", usernameField.getText());
        assertNull(actionSelect.getValue());
        assertNull(moduleSelect.getValue());
        assertEquals("Any", actionSelect.getButtonCell().getText());
        assertEquals("Any", moduleSelect.getButtonCell().getText());
        assertNull(fromPicker.getValue());
        assertNull(toPicker.getValue());
    }

    // The words of the table's message, top to bottom; empty while the spinner shows
    private List<String> placeholderWords(FxRobot robot) {
        List<String> words = new ArrayList<>();
        if (table(robot).getPlaceholder() instanceof VBox box) {
            for (Node child : box.getChildren()) {
                if (child instanceof Label label) {
                    words.add(label.getText());
                }
            }
        }
        return words;
    }

    private boolean placeholderHasRefreshButton(FxRobot robot) {
        if (table(robot).getPlaceholder() instanceof VBox box) {
            for (Node child : box.getChildren()) {
                if (child instanceof Button button && "Refresh".equals(button.getText())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void waitForTheLoad() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private TableView<AuditViewModel> table(FxRobot robot) {
        return robot.lookup("#auditTable").queryTableView();
    }

    private AuditViewModel entry(AuditModule module) {
        AuditDTO dto = new AuditDTO();
        dto.setModule(module);
        return new AuditViewModel(dto);
    }
}
