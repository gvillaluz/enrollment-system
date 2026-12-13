package com.enrollmentsystem.controllers.dashboard.core;

import com.enrollmentsystem.App;
import com.enrollmentsystem.models.UserSession;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Dashboard with a load that fails and checks what the user would see. No database.
@ExtendWith(ApplicationExtension.class)
class DashboardScreenTest {

    @Start
    void start(Stage stage) throws Exception {
        // With nobody logged in, the service refuses the load.
        UserSession.logout();

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/core/Dashboard.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }

    @Test
    void aFailedLoadShowsTheRedPopUp(FxRobot robot) {
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(robot.lookup(".notification-bar.error").tryQuery().isPresent(), "A red pop-up should show");
        assertTrue(robot.lookup("Couldn't load the dashboard. Press Refresh to try again.").tryQuery().isPresent(),
                "The pop-up should say what happened and what to do");
    }
}
