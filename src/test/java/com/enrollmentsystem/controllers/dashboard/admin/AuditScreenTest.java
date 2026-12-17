package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.AuditDTO;
import com.enrollmentsystem.dtos.UserDTO;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Audit Trail screen as an Admin. No database connection exists when it opens, so the first load fails.
@ExtendWith(ApplicationExtension.class)
class AuditScreenTest {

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

        Parent screen = new FXMLLoader(App.class.getResource("views/dashboard/admin/AuditTrail.fxml")).load();
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void aFailedLoadSaysSoAndUnlocksThePageButtons(FxRobot robot) {
        waitForTheLoad();

        String message = "Couldn't load the list. Press Refresh to try again.";
        Node placeholder = table(robot).getPlaceholder();
        Label label = assertInstanceOf(Label.class, placeholder, "The table should show words, not a spinner");
        assertEquals(message, label.getText());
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

            Label label = assertInstanceOf(Label.class, table(robot).getPlaceholder());
            assertEquals("No records found.", label.getText());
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
