package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.EnrollmentFormDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Gender;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.models.UserSession;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kordamp.ikonli.javafx.FontIcon;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real student popup and clicks it like a user would. No database needed.
@ExtendWith(ApplicationExtension.class)
class EnrollmentFormScreenTest {

    private EnrollmentFormController controller;

    @Start
    void start(Stage stage) throws Exception {
        // The popup only loads for a signed-in user
        UserSession.login(new UserDTO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/enrollment/EnrollmentForm.fxml"));
        Parent popup = loader.load();
        popup.getStylesheets().add(App.class.getResource("styles/enrollment/enrollmentform.css").toExternalForm());
        controller = loader.getController();
        stage.setScene(new Scene(popup));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    // A made-up student with a 1st semester enrollment
    private EnrollmentFormDTO madeUpStudent() {
        EnrollmentFormDTO student = new EnrollmentFormDTO();
        student.setLrn("999900000032");
        student.setFirstName("Ana");
        student.setLastName("Reyes");
        student.setExtensionName("Jr.");
        student.setBirthDate(LocalDate.of(2009, 1, 15));
        student.setAge(17);
        student.setSex(Gender.FEMALE);
        student.setSemester(Semester.FIRST);
        student.setSectionId(0); // 0 is "no section", as the database gives it
        return student;
    }

    // Opens the popup the way Edit does
    private void openAsEdit(FxRobot robot) {
        EnrollmentFormDTO student = madeUpStudent();

        robot.interact(() -> {
            controller.updateEnrollmentData(student);
            controller.applyEditMode();
            controller.setGradeLevel(11);
        });
    }

    // Opens the popup the way the "Enroll for 2nd semester" icon does
    private void openForSecondSemester(FxRobot robot) {
        EnrollmentFormDTO student = madeUpStudent();

        robot.interact(() -> {
            controller.fillForSecondSemester(student);
            controller.setGradeLevel(11);
        });
    }

    private String textOf(FxRobot robot, String id) {
        return robot.lookup(id).queryAs(TextField.class).getText();
    }

    private void openAsNew(FxRobot robot, int gradeLevel) {
        robot.interact(() -> {
            controller.updateEnrollmentData(null);
            controller.setGradeLevel(gradeLevel);
        });
    }

    private void fillStepOne(FxRobot robot) {
        robot.interact(() -> {
            robot.lookup("#lrnField").queryAs(TextField.class).setText("999900000032");
            robot.lookup("#lastnameField").queryAs(TextField.class).setText("Reyes");
            robot.lookup("#firstnameField").queryAs(TextField.class).setText("Ana");
            robot.lookup("#dateField").queryAs(DatePicker.class).setValue(LocalDate.of(2009, 1, 15));
            @SuppressWarnings("unchecked")
            ComboBox<Gender> sex = robot.lookup("#sexDropdown").queryAs(ComboBox.class);
            sex.setValue(Gender.FEMALE);
        });
    }

    private boolean isShown(FxRobot robot, String id) {
        return robot.lookup(id).query().isVisible();
    }

    private String titleOf(FxRobot robot) {
        return robot.lookup("#titleLabel").queryAs(Label.class).getText();
    }

    @Test
    void titleNamesTheGradeWhenAdding(FxRobot robot) {
        openAsNew(robot, 12);

        assertEquals("New student \u00B7 Grade 12", titleOf(robot));
    }

    @Test
    void titleNamesTheStudentWhenEditing(FxRobot robot) {
        openAsEdit(robot);

        assertEquals("Ana Reyes Jr.", titleOf(robot));
    }

    @Test
    void nextStaysOnTheFirstStepWhileDetailsAreMissing(FxRobot robot) {
        openAsNew(robot, 11);

        robot.clickOn("#nextBtn");

        assertTrue(isShown(robot, "#learnerStep"), "The first step stays on screen");
        assertFalse(isShown(robot, "#academicStep"), "The second step stays hidden");
    }

    @Test
    void nextAndBackMoveBetweenTheSteps(FxRobot robot) {
        openAsNew(robot, 11);
        fillStepOne(robot);

        robot.clickOn("#nextBtn");

        assertTrue(isShown(robot, "#academicStep"), "A filled first step moves on");
        assertFalse(isShown(robot, "#learnerStep"), "The first step is put away");

        robot.clickOn("#backBtn");

        assertTrue(isShown(robot, "#learnerStep"), "Back returns to the first step");
        assertFalse(isShown(robot, "#academicStep"), "The second step is put away");
    }

    @Test
    void clearThisStepOnStepTwoLeavesStepOneAlone(FxRobot robot) {
        openAsNew(robot, 11);
        fillStepOne(robot);
        robot.clickOn("#nextBtn");
        robot.clickOn("#lastSchoolNameField").write("Sample High School");

        robot.clickOn("#clearBtn");

        assertEquals("", textOf(robot, "#lastSchoolNameField"), "The step on screen is emptied");
        assertEquals("Reyes", textOf(robot, "#lastnameField"), "The first step keeps what was typed");
    }

    @Test
    void clearThisStepKeepsTheLockedLrnWhenEditing(FxRobot robot) {
        openAsEdit(robot);

        robot.clickOn("#clearBtn");

        assertEquals("999900000032", textOf(robot, "#lrnField"), "The locked LRN can't be typed back, so it must stay");
        assertEquals("", textOf(robot, "#lastnameField"), "The rest of the step is emptied");
    }

    @Test
    void titleNamesTheStudentAndTheSecondSemester(FxRobot robot) {
        openForSecondSemester(robot);

        assertEquals("Ana Reyes Jr. \u00B7 2nd semester", titleOf(robot));
    }

    @Test
    void secondSemesterIsChosenAndLocked(FxRobot robot) {
        openForSecondSemester(robot);

        assertTrue(robot.lookup("#secondRadio").queryAs(RadioButton.class).isSelected(), "2nd semester is chosen");
        assertTrue(robot.lookup("#firstRadio").query().isDisabled(), "1st semester can't be picked");
        assertTrue(robot.lookup("#secondRadio").query().isDisabled(), "2nd semester can't be changed");
        assertTrue(robot.lookup("#lrnField").query().isDisabled(), "The LRN can't be changed to another student's");
    }

    @Test
    void clearThisStepKeepsTheSecondSemester(FxRobot robot) {
        openForSecondSemester(robot);
        robot.clickOn("#nextBtn");
        robot.clickOn("#lastSchoolNameField").write("Sample High School");

        robot.clickOn("#clearBtn");

        assertEquals("", textOf(robot, "#lastSchoolNameField"), "The step on screen is emptied");
        assertTrue(robot.lookup("#secondRadio").queryAs(RadioButton.class).isSelected(),
                "The locked semester can't be picked again, so it must stay");
    }

    @Test
    void footerButtonsUseTheSharedStyles(FxRobot robot) {
        openAsNew(robot, 11);

        Button clearBtn = robot.lookup("#clearBtn").queryAs(Button.class);
        Button backBtn = robot.lookup("#backBtn").queryAs(Button.class);
        Button nextBtn = robot.lookup("#nextBtn").queryAs(Button.class);

        assertTrue(clearBtn.getStyleClass().contains("second-btn"), "Clear this step is a bordered second button");
        assertTrue(backBtn.getStyleClass().contains("second-btn"), "Back is a bordered second button");
        assertTrue(nextBtn.getStyleClass().contains("main-btn"), "Next is the orange main button");
        assertTrue(clearBtn.getScene().getRoot().getStylesheets().stream()
                .anyMatch(s -> s.endsWith("styles/shared/screen.css")), "The popup loads the shared style file");
    }

    private void assertFieldErrorShown(FxRobot robot, String fieldId, String errorId, String expectedMessage) {
        if (fieldId != null) {
            assertTrue(robot.lookup(fieldId).query().getStyleClass().contains("field-error"),
                    fieldId + " should have a red error border");
        }
        Label errorLabel = robot.lookup(errorId).tryQueryAs(Label.class).orElse(null);
        assertNotNull(errorLabel, errorId + " should exist under the field");
        assertTrue(errorLabel.isVisible(), errorId + " should be visible");
        assertTrue(errorLabel.getStyleClass().contains("error-text"), errorId + " should use the red error style");
        assertEquals(expectedMessage, errorLabel.getText());
        assertTrue(errorLabel.getGraphic() instanceof FontIcon icon
                && "fas-exclamation-circle".equals(icon.getIconLiteral()),
                errorId + " should show the alert icon");
    }

    @Test
    void missingStepOneFieldsShowRedErrorsWithAlertIconAndClearWhenFilled(FxRobot robot) {
        openAsNew(robot, 11);

        robot.clickOn("#nextBtn");

        assertFieldErrorShown(robot, "#lrnField", "#lrnError", "Enter the student's 12-digit LRN.");
        assertFieldErrorShown(robot, "#lastnameField", "#lastnameError", "Enter the student's last name.");
        assertFieldErrorShown(robot, "#firstnameField", "#firstnameError", "Enter the student's first name.");
        assertFieldErrorShown(robot, "#dateField", "#dateError", "Pick or enter the student's birthdate.");
        assertFieldErrorShown(robot, "#ageField", "#ageError", "Enter the student's age.");
        assertFieldErrorShown(robot, "#sexDropdown", "#sexError", "Select the student's sex.");
        assertFalse(isShown(robot, "#lrnHint"), "The LRN hint gives way while the LRN error is shown");

        robot.interact(() -> robot.lookup("#lrnField").queryAs(TextField.class).setText("12345"));
        robot.clickOn("#nextBtn");
        assertFieldErrorShown(robot, "#lrnField", "#lrnError", "Enter a 12-digit LRN using numbers only.");

        robot.interact(() -> robot.lookup("#lrnField").queryAs(TextField.class).setText("999900000032"));
        assertFalse(isShown(robot, "#lrnError"), "Typing a 12-digit LRN clears the LRN error");
        assertFalse(robot.lookup("#lrnField").query().getStyleClass().contains("field-error"));
        assertTrue(isShown(robot, "#lrnHint"), "The LRN hint comes back once the error is cleared");
    }

    @Test
    void missingStepTwoFieldsShowRedErrorsWithAlertIconAndClearOnClearStep(FxRobot robot) {
        openAsNew(robot, 11);
        fillStepOne(robot);
        robot.clickOn("#nextBtn");

        robot.clickOn("#nextBtn");

        assertFieldErrorShown(robot, null, "#semErrorLabel", "Choose 1st or 2nd semester.");
        assertFieldErrorShown(robot, "#trackDropdown", "#trackError", "Select a track.");
        assertFieldErrorShown(robot, "#strandDropdown", "#strandError", "Select a strand.");

        robot.clickOn("#clearBtn");

        assertFalse(isShown(robot, "#semErrorLabel"), "Clear this step hides the semester error");
        assertFalse(isShown(robot, "#trackError"), "Clear this step hides the track error");
        assertFalse(isShown(robot, "#strandError"), "Clear this step hides the strand error");
        assertFalse(robot.lookup("#trackDropdown").query().getStyleClass().contains("field-error"));
        assertFalse(robot.lookup("#strandDropdown").query().getStyleClass().contains("field-error"));
    }
}
