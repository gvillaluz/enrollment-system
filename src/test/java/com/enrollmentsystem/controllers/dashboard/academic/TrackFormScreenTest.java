package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.TrackDTO;
import com.enrollmentsystem.viewmodels.academic.track.TrackViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Add/Edit Track popup. No database: nothing is saved.
@ExtendWith(ApplicationExtension.class)
class TrackFormScreenTest {
    private Region popup;
    private TrackFormController controller;

    @Start
    void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/TrackForm.fxml"));
        popup = loader.load();
        controller = loader.getController();
        stage.setScene(new Scene(popup));
        stage.show();
    }

    @Test
    void addTrackHasLabelsAboveFieldsAndCancelThenAddTrack(FxRobot robot) {
        robot.interact(() -> controller.setEditTrack(null));

        assertTrue(popup.getStyleClass().contains("dialog"), "Popup should use the shared popup style");
        assertEquals(440, popup.getWidth(), "Popups are 440 px wide");
        assertEquals("Add track", title(robot));
        assertEquals(List.of("Track code", "Description"), fieldLabelsAboveTheirBoxes(robot));
        assertEquals(List.of("Cancel", "Add track"), footButtons(robot));
        assertTrue(footButton(robot, "Add track").getStyleClass().contains("main-btn"), "Add track should be orange");
    }

    @Test
    void editTrackShowsItsValuesAndSave(FxRobot robot) {
        TrackViewModel track = new TrackViewModel(new TrackDTO(1, "ACAD", "Academic Track", false));
        robot.interact(() -> controller.setEditTrack(track));

        assertEquals("Edit track", title(robot));
        assertEquals(List.of("Cancel", "Save"), footButtons(robot));
        assertEquals("ACAD", robot.lookup("#codeField").queryAs(TextField.class).getText());
        assertEquals("Academic Track", robot.lookup("#descriptionField").queryAs(TextField.class).getText());
    }

    // The words of each field's label, checking each label sits above its box
    private List<String> fieldLabelsAboveTheirBoxes(FxRobot robot) {
        List<String> labels = new ArrayList<>();
        for (VBox field : robot.lookup(".field").queryAllAs(VBox.class)) {
            Label label = (Label) field.getChildren().get(0);
            Node box = field.getChildren().get(1);
            assertTrue(top(label) < top(box), label.getText() + " should be above its box");
            labels.add(label.getText());
        }
        return labels;
    }

    private String title(FxRobot robot) {
        Node title = robot.lookup(".dialog-title").tryQuery()
                .orElseThrow(() -> new AssertionError("The popup should have a title bar"));
        return ((Label) title).getText();
    }

    private List<String> footButtons(FxRobot robot) {
        List<String> words = new ArrayList<>();
        for (Button button : robot.lookup(".dialog-foot .button").queryAllAs(Button.class)) {
            words.add(button.getText());
        }
        return words;
    }

    private Button footButton(FxRobot robot, String text) {
        return robot.lookup(".dialog-foot .button").match(node -> text.equals(((Button) node).getText())).queryButton();
    }

    private double top(Node node) {
        return node.localToScene(node.getBoundsInLocal()).getMinY();
    }
}
