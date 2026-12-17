package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.controllers.shared.ConfirmationModalController;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.viewmodels.admin.user.UserViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Opens the real confirm popup with the Activate and Deactivate words. No database needed.
@ExtendWith(ApplicationExtension.class)
class UserStatusPromptScreenTest {
    private ConfirmationModalController controller;

    @Start
    void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/shared/ConfirmModal.fxml"));
        Parent popup = loader.load();
        controller = loader.getController();
        stage.setScene(new Scene(popup));
        stage.show();
    }

    @Test
    void activatePromptSaysTheyCanLogInAgain(FxRobot robot) {
        showPrompt(robot, UserStatus.INACTIVE);

        assertEquals("Activate User Account?", words(robot, "#titleLabel"));
        assertEquals("Set anareyes to Active? They will be able to log in again.", words(robot, "#messageLabel"));
    }

    @Test
    void deactivatePromptSaysTheyCannotLogIn(FxRobot robot) {
        showPrompt(robot, UserStatus.ACTIVE);

        assertEquals("Deactivate User Account?", words(robot, "#titleLabel"));
        assertEquals("Set anareyes to Inactive? This will disable their login access.", words(robot, "#messageLabel"));
    }

    private void showPrompt(FxRobot robot, UserStatus currentStatus) {
        UserViewModel user = new UserViewModel(
                new UserDTO(7, "Reyes", "Ana", "Cruz", "anareyes", null, Role.ENROLLMENT_STAFF, currentStatus));

        robot.interact(() -> controller.setup(UserManagementController.statusConfirmConfig(user, () -> {})));
    }

    private String words(FxRobot robot, String labelId) {
        return robot.lookup(labelId).queryAs(Label.class).getText();
    }
}
