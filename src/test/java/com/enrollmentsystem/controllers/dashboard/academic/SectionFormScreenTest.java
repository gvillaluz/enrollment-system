package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.dtos.StrandDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.section.SectionViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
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

// Opens the real Edit Section popup. No database: the strands are handed to the form
// the way the background load hands them over once it is done.
@ExtendWith(ApplicationExtension.class)
class SectionFormScreenTest {
    private Region popup;
    private SectionFormController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/SectionForm.fxml"));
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
    void editSectionShowsItsStrandAndTheListOfStrands(FxRobot robot) {
        showMadeUpSection(robot);

        ComboBox<StrandDTO> dropdown = robot.lookup("#strandDropdown").queryComboBox();
        assertEquals(3, dropdown.getItems().size());
        StrandDTO shown = dropdown.getValue();
        assertNotNull(shown, "The section's strand should be picked");
        assertEquals("STEM", shown.getStrandCode());
        // The words drawn in the closed dropdown
        ListCell<?> shownCell = robot.lookup("#strandDropdown > .list-cell").queryAs(ListCell.class);
        assertEquals("STEM", shownCell.getText());
    }

    @Test
    void editSectionHasLabelsAboveFieldsAndCancelThenSave(FxRobot robot) {
        showMadeUpSection(robot);

        assertTrue(popup.getStyleClass().contains("dialog"), "Popup should use the shared popup style");
        assertEquals(440, popup.getWidth(), "Popups are 440 px wide");
        assertEquals("Edit section", ((Label) robot.lookup(".dialog-title").query()).getText());
        assertEquals(List.of("Section name", "Strand", "Room"), fieldLabelsAboveTheirBoxes(robot));
        assertEquals(List.of("Cancel", "Save"), footButtons(robot));
        Button saveBtn = robot.lookup(".dialog-foot .button").match(node -> "Save".equals(((Button) node).getText())).queryButton();
        assertTrue(saveBtn.getStyleClass().contains("main-btn"), "Save should be orange");
    }

    private void showMadeUpSection(FxRobot robot) {
        // Wait for the popup's own strand load, so it can't replace the strands handed over here
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        // Saved section "STEM 11-1" is in strand 3 (STEM)
        SectionViewModel section = new SectionViewModel(
                new SectionDTO(7, "STEM 11-1", 1, "SY 2026-2027", 3, "STEM", "Room 204"));
        List<StrandDTO> strands = List.of(
                new StrandDTO(2, "ABM", "Accountancy", 1, "ACAD", false),
                new StrandDTO(3, "STEM", "Science", 1, "ACAD", false),
                new StrandDTO(5, "HUMSS", "Humanities", 1, "ACAD", false));

        robot.interact(() -> {
            controller.setOriginalSection(section);
            controller.viewModel.getStrands().setAll(strands);
        });
        WaitForAsyncUtils.waitForFxEvents();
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

    private List<String> footButtons(FxRobot robot) {
        List<String> words = new ArrayList<>();
        for (Button button : robot.lookup(".dialog-foot .button").queryAllAs(Button.class)) {
            words.add(button.getText());
        }
        return words;
    }

    private double top(Node node) {
        return node.localToScene(node.getBoundsInLocal()).getMinY();
    }
}
