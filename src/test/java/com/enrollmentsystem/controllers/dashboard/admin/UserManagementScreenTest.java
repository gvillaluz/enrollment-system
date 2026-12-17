package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.models.UserSession;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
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

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

// Opens the real Manage Users screen as an Admin. No database connection exists here, so every load fails.
@ExtendWith(ApplicationExtension.class)
class UserManagementScreenTest {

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

        Parent screen = new FXMLLoader(App.class.getResource("views/dashboard/admin/ManageUsers.fxml")).load();
        stage.setScene(new Scene(screen, 1116, 620));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void aFailedLoadSaysSoAndUnlocksThePageButtons(FxRobot robot) {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();

        String message = "Couldn't load the list. Press Refresh to try again.";
        Node placeholder = robot.lookup("#userTable").queryAs(TableView.class).getPlaceholder();
        Label label = assertInstanceOf(Label.class, placeholder, "The table should show words, not a spinner");
        assertEquals(message, label.getText());
        assertFalse(robot.lookup("#pagination").queryAs(Pagination.class).isDisabled(), "Page buttons should be unlocked");

        long popUps = robot.lookup(".notification-bar .label").queryAllAs(Label.class).stream()
                .filter(popUp -> message.equals(popUp.getText()))
                .count();
        assertEquals(1, popUps, "One red pop-up message should show");
    }
}
