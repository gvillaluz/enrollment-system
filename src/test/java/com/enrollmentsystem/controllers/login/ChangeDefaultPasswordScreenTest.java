package com.enrollmentsystem.controllers.login;

import com.enrollmentsystem.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Change Default Password screen and presses Save like a user would.
// Every password here is refused before saving, so no database is needed.
@ExtendWith(ApplicationExtension.class)
class ChangeDefaultPasswordScreenTest {

    @Start
    void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/login/ChangeDefaultPassword.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }

    @Test
    void tooShortPasswordIsExplainedUnderNewPassword(FxRobot robot) {
        save(robot, "Short1", "Short1");

        assertEquals("Use at least 8 characters.", text(robot, "#newPasswordError"));
        assertEquals("", text(robot, "#confirmPasswordError"));
        assertTrue(hasRedBorder(robot, "#newPasswordField"), "New password should turn red");
    }

    @Test
    void passwordWithoutCapitalOrNumberIsExplainedUnderNewPassword(FxRobot robot) {
        save(robot, "longpassword", "longpassword");

        assertEquals("Add at least one capital letter and one number.", text(robot, "#newPasswordError"));
        assertEquals("", text(robot, "#confirmPasswordError"));
        assertTrue(hasRedBorder(robot, "#newPasswordField"), "New password should turn red");
    }

    @Test
    void passwordsThatDoNotMatchAreExplainedUnderConfirm(FxRobot robot) {
        save(robot, "Password1", "Password2");

        assertEquals("", text(robot, "#newPasswordError"));
        assertEquals("The two passwords don't match.", text(robot, "#confirmPasswordError"));
        assertTrue(hasRedBorder(robot, "#confirmNewPassword"), "Confirm password should turn red");
    }

    private void save(FxRobot robot, String newPassword, String confirmPassword) {
        robot.clickOn("#newPasswordField").write(newPassword);
        robot.clickOn("#confirmNewPassword").write(confirmPassword);
        robot.clickOn("#saveBtn");
    }

    private String text(FxRobot robot, String id) {
        return robot.lookup(id).queryAs(Label.class).getText();
    }

    private boolean hasRedBorder(FxRobot robot, String id) {
        return robot.lookup(id).query().getStyleClass().contains("field-error");
    }
}
