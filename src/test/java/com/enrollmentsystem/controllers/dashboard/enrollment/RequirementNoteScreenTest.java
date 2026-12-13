package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real notes window and clicks it like a user would. No database.
@ExtendWith(ApplicationExtension.class)
class RequirementNoteScreenTest {

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/enrollment/RequirementNoteModal.fxml"));
        Parent popup = loader.load();
        popup.getStylesheets().add(App.class.getResource("styles/enrollment/requirementnote.css").toExternalForm());
        stage.setScene(new Scene(popup));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void addingABlankNoteShowsAMessage(FxRobot robot) {
        robot.clickOn("#addNote");

        assertTrue(robot.lookup("Type a note before saving.").tryQuery().isPresent(), "A message should be shown");
    }
}
