package com.enrollmentsystem.utils;

import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Shows real pop-up messages over a small test window. No database.
@ExtendWith(ApplicationExtension.class)
class NotificationHelperTest {

    private Stage stage;

    @Start
    void start(Stage stage) {
        this.stage = stage;
        stage.setScene(new Scene(new StackPane(), 300, 200));
        stage.show();
    }

    @Test
    void successMessageShowsTheTick(FxRobot robot) {
        robot.interact(() -> NotificationHelper.showToast(stage, "Student saved.", "success"));

        assertTrue(robot.lookup("Student saved.").tryQuery().isPresent(), "The message should be shown");
        assertEquals(0.0, iconColour(robot, 10, 16).getOpacity(), "The bottom of the tick should be cut out");
        assertEquals(Color.web("#FAFAFA"), iconColour(robot, 12, 7), "Above the tick the circle should be solid");
    }

    @Test
    void errorMessageShowsTheRedAlert(FxRobot robot) {
        robot.interact(() -> NotificationHelper.showToast(stage, "Couldn't save.", "error"));

        assertTrue(robot.lookup("Couldn't save.").tryQuery().isPresent(), "The message should be shown");
        assertEquals(Color.web("#B42318"), iconColour(robot, 6, 12), "An error should show the red alert icon");
    }

    @Test
    void infoMessageShowsNoIcon(FxRobot robot) {
        robot.interact(() -> NotificationHelper.showToast(stage, "No changes detected.", "info"));

        assertTrue(robot.lookup("No changes detected.").tryQuery().isPresent(), "The message should be shown");
        assertTrue(robot.lookup(".notification-bar .image-view").tryQuery().isEmpty(), "Info should have no icon");
    }

    // The colour of one dot of the 25x25 icon picture.
    private Color iconColour(FxRobot robot, int x, int y) {
        assertTrue(robot.lookup(".notification-bar .image-view").tryQuery().isPresent(), "There should be an icon");
        ImageView icon = robot.lookup(".notification-bar .image-view").queryAs(ImageView.class);
        return icon.getImage().getPixelReader().getColor(x, y);
    }
}
