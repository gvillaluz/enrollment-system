package com.enrollmentsystem.controllers.login;

import com.enrollmentsystem.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.Optional;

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
    void messageShowsInTheRedBoxAboveTheFields(FxRobot robot) {
        Optional<Node> found = robot.lookup("#messageBox").tryQuery();
        assertTrue(found.isPresent(), "The screen should have a message box");
        Node box = found.get();
        assertFalse(box.isVisible(), "With no message, the box should be hidden");

        robot.clickOn("#loginBtn");

        assertTrue(box.isVisible(), "After a message, the box should show");
        assertEquals("Enter your username and password.", robot.lookup("#errorLabel").queryAs(Label.class).getText());
        assertTrue(robot.lookup("#messageBox #errorLabel").tryQuery().isPresent(), "The message should be inside the box");

        Node username = robot.lookup("#usernameField").query();
        double boxBottom = box.localToScene(box.getBoundsInLocal()).getMaxY();
        double usernameTop = username.localToScene(username.getBoundsInLocal()).getMinY();
        assertTrue(boxBottom < usernameTop, "The box should sit above the Username field");
    }

    @Test
    void loginButtonSaysLogIn(FxRobot robot) {
        assertEquals("Log in", robot.lookup("#loginBtn").queryAs(Button.class).getText());
    }

    @Test
    void showButtonShowsThePasswordAndHidesItAgain(FxRobot robot) {
        robot.clickOn("#passwordField").write("Secret123");
        PasswordField hidden = robot.lookup("#passwordField").queryAs(PasswordField.class);
        TextField shown = robot.lookup("#passwordTextField").queryAs(TextField.class);
        Button showButton = robot.lookup("#eyeBtn").queryAs(Button.class);
        FontIcon eye = robot.lookup("#eyeIcon").queryAs(FontIcon.class);
        assertEquals("", showButton.getText(), "The button should show only the eye, no word");
        assertEquals("fas-eye", eye.getIconLiteral());

        robot.clickOn("#eyeBtn");

        assertTrue(shown.isVisible(), "After one click the password should be readable");
        assertFalse(hidden.isVisible(), "After one click the dots should be hidden");
        assertEquals("Secret123", shown.getText());
        assertEquals("fas-eye-slash", eye.getIconLiteral());

        robot.clickOn("#eyeBtn");

        assertTrue(hidden.isVisible(), "After a second click the dots should be back");
        assertFalse(shown.isVisible(), "After a second click the readable password should be hidden");
        assertEquals("fas-eye", eye.getIconLiteral());
        assertEquals("", showButton.getText(), "The button should still show only the eye");
    }
}
