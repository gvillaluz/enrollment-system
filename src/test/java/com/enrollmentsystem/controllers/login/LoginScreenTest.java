package com.enrollmentsystem.controllers.login;

import com.enrollmentsystem.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real login screen and clicks it like a user would. No database.
@ExtendWith(ApplicationExtension.class)
class LoginScreenTest {

    @Start
    void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/login/Login.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }

    @Test
    void eyeButtonShowsThePasswordAndHidesItAgain(FxRobot robot) {
        robot.clickOn("#passwordField").write("Secret123");
        PasswordField hidden = robot.lookup("#passwordField").queryAs(PasswordField.class);
        TextField shown = robot.lookup("#passwordTextField").queryAs(TextField.class);

        robot.clickOn("#eyeBtn");

        assertTrue(shown.isVisible(), "After one click the password should be readable");
        assertFalse(hidden.isVisible(), "After one click the dots should be hidden");
        assertEquals("Secret123", shown.getText());

        robot.clickOn("#eyeBtn");

        assertTrue(hidden.isVisible(), "After a second click the dots should be back");
        assertFalse(shown.isVisible(), "After a second click the readable password should be hidden");
    }
}
