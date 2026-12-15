package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.controllers.shared.ConfirmationModalController;
import com.enrollmentsystem.dtos.EnrollmentDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.viewmodels.enrollment.addstudent.EnrollmentSummaryViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real confirm popup and checks how it shows the student's name and buttons. No database needed.
@ExtendWith(ApplicationExtension.class)
class ConfirmModalScreenTest {

    private Stage stage;
    private ConfirmationModalController controller;
    private Parent popup;

    @Start
    void start(Stage stage) throws Exception {
        this.stage = stage;
        loadPopup();
        stage.show();
    }

    private void loadPopup() throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/shared/ConfirmModal.fxml"));
        popup = loader.load();
        controller = loader.getController();
        stage.setScene(new Scene(popup));
    }

    private EnrollmentSummaryViewModel madeUpEnrollment() {
        EnrollmentDTO dto = new EnrollmentDTO(
                1,
                "999900000032",
                "Dela Cruz",
                "Juan",
                "Santos",
                1,
                "2026-2027",
                11,
                Semester.FIRST,
                1,
                "ACAD",
                1,
                "STEM",
                0,
                null,
                EnrollmentStatus.ENROLLED
        );
        return new EnrollmentSummaryViewModel(dto);
    }

    @Test
    void markAsDroppedConfirmNamesTheStudentAndUsesTheSeriousButton(FxRobot robot) {
        ModalConfig config = EnrollmentController.dropConfirmConfig(madeUpEnrollment(), () -> {});

        robot.interact(() -> controller.setup(config));

        Label title = robot.lookup("#titleLabel").queryAs(Label.class);
        Label message = robot.lookup("#messageLabel").queryAs(Label.class);
        Button confirmBtn = robot.lookup("#confirmBtn").queryAs(Button.class);
        Button cancelBtn = robot.lookup("#cancelBtn").tryQueryAs(Button.class).orElse(null);

        assertEquals("Mark Juan Dela Cruz as dropped?", title.getText());
        assertEquals(
                "Juan Dela Cruz's 1st semester enrollment for S.Y. 2026-2027 will be marked Dropped. Only this enrollment changes.",
                message.getText()
        );
        assertEquals("Mark as dropped", confirmBtn.getText());
        assertTrue(confirmBtn.getStyleClass().contains("serious-btn"), "Mark as dropped is a red serious button");
        assertNotNull(cancelBtn, "Cancel button should exist");
        assertTrue(cancelBtn.getStyleClass().contains("second-btn"), "Cancel is a bordered second button");
        assertTrue(popup.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "Confirm popup loads the shared style file");
    }

    @Test
    void archiveConfirmNamesTheStudentAndUsesTheSeriousButton(FxRobot robot) {
        ModalConfig config = EnrollmentController.archiveConfirmConfig(madeUpEnrollment(), () -> {});

        robot.interact(() -> controller.setup(config));

        Label title = robot.lookup("#titleLabel").queryAs(Label.class);
        Label message = robot.lookup("#messageLabel").queryAs(Label.class);
        Button confirmBtn = robot.lookup("#confirmBtn").queryAs(Button.class);

        assertEquals("Archive Juan Dela Cruz's enrollment?", title.getText());
        assertEquals(
                "Juan Dela Cruz's 1st semester enrollment for S.Y. 2026-2027 will move to Archived Records. Only this enrollment changes.",
                message.getText()
        );
        assertEquals("Archive", confirmBtn.getText());
        assertTrue(confirmBtn.getStyleClass().contains("serious-btn"), "Archive confirm uses the serious button");
    }

    @Test
    void existingThreeArgumentConfigStillWorksForOtherScreens(FxRobot robot) {
        robot.interact(() -> controller.setup(new ModalConfig("Delete", "are you sure you want to delete this record?", () -> {})));
        Button confirmBtn = robot.lookup("#confirmBtn").queryAs(Button.class);
        assertEquals("Delete", confirmBtn.getText());
        assertTrue(confirmBtn.getStyleClass().contains("serious-btn"));

        robot.interact(() -> {
            try {
                loadPopup();
                controller.setup(new ModalConfig("Restore Record", "are you sure you want to restore this record?", () -> {}));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        Button restoreConfirmBtn = robot.lookup("#confirmBtn").queryAs(Button.class);
        assertEquals("Continue", restoreConfirmBtn.getText());
        assertTrue(restoreConfirmBtn.getStyleClass().contains("main-btn"));
    }
}
