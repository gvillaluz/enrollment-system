package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.viewmodels.admin.user.UserViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kordamp.ikonli.javafx.FontIcon;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Add/Edit user popup. Nothing is saved and no database is needed.
@ExtendWith(ApplicationExtension.class)
class UserFormScreenTest {
    private Region popup;
    private UserFormController controller;

    @Start
    void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/admin/UserForm.fxml"));
        popup = loader.load();
        controller = loader.getController();
        stage.setScene(new Scene(popup));
        stage.show();
    }

    @Test
    void addUserHasThePopupLook(FxRobot robot) {
        robot.interact(() -> controller.setEditUser(null));

        assertTrue(popup.getStyleClass().contains("dialog"), "Popup should use the shared popup style");
        assertEquals(440, popup.getWidth(), "Popups are 440 px wide");
        assertEquals("Add user", robot.lookup("#titleLabel").queryAs(Label.class).getText());
        assertEquals(List.of("Last name", "First name", "Middle name (optional)", "Username", "Password", "Role"),
                shownFieldLabels(robot));
        assertEquals(List.of("Cancel", "Add user"), footButtons(robot));
    }

    @Test
    void passwordStartsAsDotsAndTheEyeRevealsWhatWasTyped(FxRobot robot) {
        robot.interact(() -> controller.setEditUser(null));
        Node dots = robot.lookup("#passwordField").query();
        assertTrue(dots instanceof PasswordField, "The password should show as dots");
        assertTrue(dots.isVisible());

        Button eye = robot.lookup("#showPasswordBtn").queryAs(Button.class);
        FontIcon eyeIcon = robot.lookup("#showPasswordIcon").queryAs(FontIcon.class);
        assertEquals("", eye.getText(), "The button should show only the eye, no word");
        assertEquals("fas-eye", eyeIcon.getIconLiteral());

        robot.clickOn(dots).write("made-up-1");
        robot.clickOn(eye);

        TextField plain = robot.lookup("#passwordTextField").queryAs(TextField.class);
        assertTrue(plain.isVisible(), "Show should reveal the password");
        assertFalse(dots.isVisible(), "The dots should be gone while it is shown");
        assertEquals("made-up-1", plain.getText());
        assertEquals("fas-eye-slash", eyeIcon.getIconLiteral(), "The eye should be crossed out while shown");

        robot.interact(() -> plain.setText("made-up-22"));
        robot.clickOn(eye);

        assertTrue(dots.isVisible(), "Hide should bring the dots back");
        assertFalse(plain.isVisible());
        assertEquals("made-up-22", ((PasswordField) dots).getText(), "What was typed while shown should be kept");
        assertEquals("fas-eye", eyeIcon.getIconLiteral(), "The eye should be plain again");
        assertEquals("", eye.getText(), "Still no word on the button");
    }

    @Test
    void editUserHasNoPasswordField(FxRobot robot) {
        robot.interact(() -> controller.setEditUser(new UserViewModel(
                new UserDTO(7, "Reyes", "Ana", "Cruz", "areyes", null, Role.ENROLLMENT_STAFF, UserStatus.ACTIVE))));

        assertEquals("Edit user", robot.lookup("#titleLabel").queryAs(Label.class).getText());
        assertEquals(List.of("Last name", "First name", "Middle name (optional)", "Username", "Role"),
                shownFieldLabels(robot));
        assertEquals(List.of("Cancel", "Save"), footButtons(robot));
        assertEquals("areyes", robot.lookup("#usernameField").queryAs(TextField.class).getText());
    }

    private List<String> shownFieldLabels(FxRobot robot) {
        List<String> labels = new ArrayList<>();
        for (VBox field : robot.lookup(".field").queryAllAs(VBox.class)) {
            if (field.isVisible()) {
                labels.add(((Label) field.getChildren().get(0)).getText());
            }
        }
        return labels;
    }

    private List<String> footButtons(FxRobot robot) {
        List<String> words = new ArrayList<>();
        for (Button button : robot.lookup(".dialog-foot .button").queryAllAs(Button.class)) {
            words.add(button.getText());
        }
        return words;
    }
}
