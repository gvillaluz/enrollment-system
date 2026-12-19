package com.enrollmentsystem.controllers.login;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.models.UserSession;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.kordamp.ikonli.javafx.FontIcon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Change Default Password screen and presses Save like a user would.
// No database is connected: most passwords here are refused before saving, and the one good password shows the failed-save message.
// A made-up user "areyes" is logged in, as the Login screen would do before opening this one.
@ExtendWith(ApplicationExtension.class)
class ChangeDefaultPasswordScreenTest {

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO(0, "Reyes", "Ana", null, "areyes", null, Role.ENROLLMENT_STAFF, UserStatus.ACTIVE));
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/login/ChangeDefaultPassword.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }

    @AfterEach
    void logOut() {
        UserSession.logout();
    }

    @Test
    void saysWhichAccountIsLoggedIn(FxRobot robot) {
        assertTrue(robot.lookup("#whoLine").tryQuery().isPresent(), "The screen should have a 'Logged in as' line");
        TextFlow whoLine = robot.lookup("#whoLine").queryAs(TextFlow.class);

        StringBuilder words = new StringBuilder();
        for (Node part : whoLine.getChildren()) {
            words.append(((Text) part).getText());
        }

        assertTrue(words.toString().startsWith("Logged in as areyes."), "Was: " + words);
    }

    @Test
    void passwordRulesShowAsOneLineUnderNewPassword(FxRobot robot) {
        assertTrue(robot.lookup("#newPasswordHelp").tryQuery().isPresent(), "The screen should have a help line");
        Label help = robot.lookup("#newPasswordHelp").queryAs(Label.class);
        assertEquals("At least 8 characters, with a capital letter and a number.", help.getText());

        Node newPassword = robot.lookup("#newPasswordField").query();
        double fieldBottom = newPassword.localToScene(newPassword.getBoundsInLocal()).getMaxY();
        double helpTop = help.localToScene(help.getBoundsInLocal()).getMinY();
        Node confirm = robot.lookup("#confirmNewPassword").query();
        double confirmTop = confirm.localToScene(confirm.getBoundsInLocal()).getMinY();
        assertTrue(fieldBottom <= helpTop && helpTop < confirmTop, "The help line should sit between New password and Type it again");
    }

    @Test
    void newWordingIsInPlace(FxRobot robot) {
        List<String> fieldNames = new ArrayList<>();
        for (Node label : robot.lookup(".field > .label").queryAll()) {
            fieldNames.add(((Label) label).getText());
        }
        assertTrue(fieldNames.contains("New password"), "A field should be labelled 'New password'. Was: " + fieldNames);
        assertTrue(fieldNames.contains("Type it again"), "A field should be labelled 'Type it again'. Was: " + fieldNames);
        assertEquals("Save new password", robot.lookup("#saveBtn").queryAs(Button.class).getText());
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

    // A good password reaches the save step. Tests run with no database connected
    // (tests that connect close it again), so the save fails as if MySQL were stopped.
    @Test
    void failedSaveShowsInTheRedBoxAboveTheFields(FxRobot robot) throws InterruptedException {
        save(robot, "Password1", "Password1");

        Node messageBox = robot.lookup("#messageBox").query();
        // The save runs in the background, so wait up to 5 seconds for the message
        for (int tries = 0; tries < 50 && !messageBox.isVisible(); tries++) {
            Thread.sleep(100);
            WaitForAsyncUtils.waitForFxEvents();
        }

        assertTrue(messageBox.isVisible(), "After a failed save, the red box should show");
        assertEquals("Couldn't save your new password. Try again. If it keeps failing, ask an Administrator.", text(robot, "#errorLabel"));
        Node newPassword = robot.lookup("#newPasswordField").query();
        double boxBottom = messageBox.localToScene(messageBox.getBoundsInLocal()).getMaxY();
        double fieldTop = newPassword.localToScene(newPassword.getBoundsInLocal()).getMinY();
        assertTrue(boxBottom <= fieldTop, "The red box should sit above the fields");
    }

    // Pressing Save and checking the button in one step: the save can't finish in between,
    // so the button must already be locked. Then it unlocks once the (failed) save ends.
    @Test
    void saveButtonLocksWhileSavingSoItCannotBePressedTwice(FxRobot robot) throws InterruptedException {
        robot.clickOn("#newPasswordField").write("Password1");
        robot.clickOn("#confirmNewPassword").write("Password1");
        Button saveButton = robot.lookup("#saveBtn").queryAs(Button.class);

        robot.interact(() -> {
            saveButton.fire();
            assertTrue(saveButton.isDisabled(), "Save should be locked while saving");
        });

        for (int tries = 0; tries < 50 && saveButton.isDisabled(); tries++) {
            Thread.sleep(100);
            WaitForAsyncUtils.waitForFxEvents();
        }
        assertFalse(saveButton.isDisabled(), "Save should unlock after the save ends");
        assertEquals("Save new password", saveButton.getText());
        assertEquals("fas-lock", ((FontIcon) saveButton.getGraphic()).getIconLiteral());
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
