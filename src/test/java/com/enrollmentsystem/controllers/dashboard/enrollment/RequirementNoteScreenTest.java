package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.ViewNavigator;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real notes window and clicks it like a user would. No database.
@ExtendWith(ApplicationExtension.class)
class RequirementNoteScreenTest {

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());

        // The main window behind the notes window, styled the way the app styles it
        Scene mainScene = new Scene(new StackPane(), 900, 600);
        mainScene.getStylesheets().add(App.class.getResource("styles/core/main.css").toExternalForm());
        stage.setScene(mainScene);
        stage.show();

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/enrollment/RequirementNoteModal.fxml"));
        Parent popup = loader.load();
        popup.getStylesheets().add(App.class.getResource("styles/enrollment/requirementnote.css").toExternalForm());

        // Opened the way the app opens it. showModal waits for the window to close, so it runs later
        Platform.runLater(() -> ViewNavigator.showModal(popup, stage));
    }

    @AfterEach
    void closeAndSignOut(FxRobot robot) {
        robot.interact(() -> robot.lookup("#addNote").query().getScene().getWindow().hide());
        UserSession.logout();
    }

    @Test
    void addingABlankNoteShowsARedMessage(FxRobot robot) {
        robot.sleep(500); // the notes window pops in
        robot.clickOn("#addNote");

        assertTrue(robot.lookup("Type a note before saving.").tryQuery().isPresent(), "A message should be shown");

        Region bar = robot.lookup(".notification-bar > .pane").queryAs(Region.class);
        assertEquals(Color.web("#C53434"), bar.getBackground().getFills().get(0).getFill(), "The message should be red");
    }
}
