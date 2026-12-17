package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.StrandDTO;
import com.enrollmentsystem.dtos.TrackDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.strand.StrandViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real Add/Edit Strand popup. Nothing is saved: the tracks are handed to the form
// the way the background load hands them over once it is done.
@ExtendWith(ApplicationExtension.class)
class StrandFormScreenTest {
    private Region popup;
    private StrandFormController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/StrandForm.fxml"));
        popup = loader.load();
        controller = loader.getController();
        stage.setScene(new Scene(popup));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void addStrandHasLabelsAboveFieldsAndCancelThenAddStrand(FxRobot robot) {
        waitForTheDatabaseWork();
        robot.interact(() -> controller.setEditStrand(null));

        assertTrue(popup.getStyleClass().contains("dialog"), "Popup should use the shared popup style");
        assertEquals(440, popup.getWidth(), "Popups are 440 px wide");
        assertEquals("Add strand", title(robot));
        assertEquals(List.of("Track", "Strand code", "Description"), fieldLabelsAboveTheirBoxes(robot));
        assertEquals(List.of("Cancel", "Add strand"), footButtons(robot));
        assertTrue(footButton(robot, "Add strand").getStyleClass().contains("main-btn"), "Add strand should be orange");
    }

    @Test
    void editStrandShowsItsTrackByCodeAndName(FxRobot robot) {
        waitForTheDatabaseWork();
        // Saved strand ICT is under track 2 (TVL)
        StrandViewModel strand = new StrandViewModel(
                new StrandDTO(4, "ICT", "Information and Communications Technology", 2, "TVL", false));
        robot.interact(() -> {
            controller.setEditStrand(strand);
            controller.formViewModel.getTracks().setAll(
                    new TrackDTO(1, "ACAD", "Academic Track", false),
                    new TrackDTO(2, "TVL", "Technical-Vocational-Livelihood Track", false));
        });
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals("Edit strand", title(robot));
        assertEquals(List.of("Cancel", "Save"), footButtons(robot));
        ComboBox<TrackDTO> trackBox = robot.lookup("#trackCodeBox").queryComboBox();
        assertNotNull(trackBox.getValue(), "The strand's track should be picked");
        assertEquals("TVL", trackBox.getValue().getTrackCode());
        // The words drawn in the closed dropdown
        ListCell<?> shown = robot.lookup("#trackCodeBox > .list-cell").queryAs(ListCell.class);
        assertEquals("TVL · Technical-Vocational-Livelihood Track", shown.getText());
        assertEquals("ICT", robot.lookup("#codeField").queryAs(TextField.class).getText());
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

    // Waits for the popup's own track load, so it can't replace the tracks handed over here
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private double top(Node node) {
        return node.localToScene(node.getBoundsInLocal()).getMinY();
    }
}
