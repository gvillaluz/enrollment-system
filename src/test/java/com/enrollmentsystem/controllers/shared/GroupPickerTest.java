package com.enrollmentsystem.controllers.shared;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Shows the picker beside nothing else, with made-up strands under two tracks. No database.
@ExtendWith(ApplicationExtension.class)
class GroupPickerTest {

    record Strand(String code, String track) { }

    private final ObservableList<Strand> strands = FXCollections.observableArrayList(
            new Strand("STEM", "ACAD"),
            new Strand("ICT", "TVL"),
            new Strand("ABM", "ACAD"),
            new Strand("HUMSS", "ACAD"));

    private VBox box;
    private GroupPicker<Strand> picker;

    @Start
    void start(Stage stage) {
        box = new VBox();
        picker = new GroupPicker<>(box, "All tracks", strands, Strand::track);
        stage.setScene(new Scene(box, 240, 300));
        stage.show();
    }

    @Test
    void listsAllFirstThenEachTrackWithItsCount() {
        // 4 strands in all: STEM, ABM and HUMSS under ACAD, ICT under TVL
        assertEquals(List.of("All tracks 4", "ACAD 3", "TVL 1"), rowTexts());
        assertEquals("All tracks", picker.getPickedName());
        assertEquals(4, picker.getShownRows().size());
        assertTrue(row("All tracks").getStyleClass().contains("picked"), "All tracks should start picked");
    }

    @Test
    void pickingATrackShowsOnlyItsStrands(FxRobot robot) {
        robot.clickOn(row("TVL"));

        assertEquals(List.of("ICT"), shownCodes());
        assertEquals("TVL", picker.getPickedName());
        assertTrue(row("TVL").getStyleClass().contains("picked"), "TVL should look picked");
        assertFalse(row("All tracks").getStyleClass().contains("picked"), "All tracks should no longer look picked");
    }

    @Test
    void pickingWithTheKeyboardKeepsFocusOnThePickedRow(FxRobot robot) {
        robot.interact(() -> row("ACAD").requestFocus());
        robot.type(KeyCode.SPACE);

        assertEquals("ACAD", picker.getPickedName());
        Node focused = box.getScene().getFocusOwner();
        assertTrue(focused == row("ACAD"), "Focus should stay on the ACAD row after picking it with Space");
    }

    @Test
    void reloadKeepsThePickedTrackWhenItIsStillThere(FxRobot robot) {
        robot.clickOn(row("ACAD"));

        robot.interact(() -> strands.setAll(
                new Strand("STEM", "ACAD"),
                new Strand("GAS", "ACAD"),
                new Strand("ICT", "TVL")));

        assertEquals("ACAD", picker.getPickedName());
        assertEquals(List.of("STEM", "GAS"), shownCodes());
        assertEquals(List.of("All tracks 3", "ACAD 2", "TVL 1"), rowTexts());
    }

    @Test
    void reloadWithoutThePickedTrackGoesBackToAll(FxRobot robot) {
        robot.clickOn(row("TVL"));

        // TVL was archived, so its strands are gone from the new list
        robot.interact(() -> strands.setAll(
                new Strand("STEM", "ACAD"),
                new Strand("ABM", "ACAD")));

        assertEquals("All tracks", picker.getPickedName());
        assertEquals(List.of("STEM", "ABM"), shownCodes());
        assertEquals(List.of("All tracks 2", "ACAD 2"), rowTexts());
    }

    // Each picker row as "name count", top to bottom
    private List<String> rowTexts() {
        List<String> texts = new ArrayList<>();
        for (Node row : box.getChildren()) {
            String name = ((Label) row.lookup(".picker-name")).getText();
            String count = ((Label) row.lookup(".picker-count")).getText();
            texts.add(name + " " + count);
        }
        return texts;
    }

    private Button row(String name) {
        for (Node row : box.getChildren()) {
            if (name.equals(((Label) row.lookup(".picker-name")).getText())) {
                return (Button) row;
            }
        }
        throw new AssertionError("No picker row named " + name);
    }

    private List<String> shownCodes() {
        List<String> codes = new ArrayList<>();
        for (Strand strand : picker.getShownRows()) {
            codes.add(strand.code());
        }
        return codes;
    }
}
