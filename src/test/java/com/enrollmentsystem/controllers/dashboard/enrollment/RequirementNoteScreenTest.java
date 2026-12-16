package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.RequirementNoteDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.enrollment.requirements.NoteViewModel;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens the real notes window and clicks it like a user would. No database.
@ExtendWith(ApplicationExtension.class)
class RequirementNoteScreenTest {

    private Parent popup;
    private RequirementNoteController controller;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());
        Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow)
                .toList()
                .forEach(Window::hide);

        // The main window behind the notes window, styled the way the app styles it
        Scene mainScene = new Scene(new StackPane(), 1100, 650);
        mainScene.getStylesheets().add(App.class.getResource("styles/core/main.css").toExternalForm());
        stage.setScene(mainScene);
        stage.show();

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/enrollment/RequirementNoteModal.fxml"));
        popup = loader.load();
        controller = loader.getController();
        popup.getStylesheets().add(App.class.getResource("styles/enrollment/requirementnote.css").toExternalForm());

        // Opened the way the app opens it. showModal waits for the window to close, so it runs later
        Platform.runLater(() -> ViewNavigator.showModal(popup, stage));
    }

    @AfterEach
    void closeAndSignOut(FxRobot robot) {
        robot.interact(() -> popup.getScene().getWindow().hide());
        UserSession.logout();
    }

    @Test
    void popupMatchesLayoutCAndNamesTheStudent(FxRobot robot) {
        robot.sleep(500);
        NoteViewModel openNote = madeUpNote(1, "PSA copy is blurred.", false);
        robot.interact(() -> controller.setNotes(List.of(openNote), "999900001201", "Dela Cruz, Juan Santos"));
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(popup.getStylesheets().stream().anyMatch(s -> s.endsWith("styles/shared/screen.css")),
                "Notes popup should load shared/screen.css");

        BorderPane modal = robot.lookup("#modal").queryAs(BorderPane.class);
        assertEquals(860.0, modal.getPrefWidth(), 1.0);
        assertEquals(860.0, modal.getWidth(), 1.0);

        assertEquals("Notes · Dela Cruz, Juan Santos", robot.lookup("#titleLabel").queryAs(Label.class).getText());
        assertEquals("LRN 999900001201", robot.lookup("#lrnLabel").queryAs(Label.class).getText());
        assertEquals("New note", robot.lookup("#noteFieldLabel").queryAs(Label.class).getText());

        Button addBtn = robot.lookup("#addNote").queryAs(Button.class);
        Button clearBtn = robot.lookup("#clearBtn").queryAs(Button.class);
        assertEquals("Add note", addBtn.getText());
        assertTrue(addBtn.getStyleClass().contains("main-btn"));
        assertTrue(clearBtn.getStyleClass().contains("second-btn"));

        robot.clickOn("Edit");
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Save note", addBtn.getText());
        assertEquals("Edit note", robot.lookup("#noteFieldLabel").queryAs(Label.class).getText());
        assertEquals("PSA copy is blurred.", robot.lookup("#addNoteField").queryAs(TextArea.class).getText());

        robot.clickOn("#clearBtn");
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Add note", addBtn.getText());
        assertEquals("New note", robot.lookup("#noteFieldLabel").queryAs(Label.class).getText());
    }

    @Test
    void emptyNotesListShowsFriendlyPlaceholder(FxRobot robot) {
        robot.sleep(500);
        robot.interact(() -> controller.setNotes(List.of(), "999900001201", "Dela Cruz, Juan Santos"));
        WaitForAsyncUtils.waitForFxEvents();

        ListView<?> noteList = robot.lookup("#noteList").queryAs(ListView.class);
        Node placeholder = noteList.getPlaceholder();
        assertTrue(placeholder instanceof VBox);
        assertTrue(placeholder.getStyleClass().contains("state-box"));
        assertEquals("No notes for this student yet", ((Label) placeholder.lookup(".state-title")).getText());
        assertEquals("Type one in New note and press Add note.", ((Label) placeholder.lookup(".state-text")).getText());
    }

    @Test
    void openAndResolvedNotesShowTheRightActions(FxRobot robot) {
        robot.sleep(500);
        NoteViewModel openNote = madeUpNote(1, "PSA copy is blurred.", false);
        NoteViewModel resolvedNote = madeUpNote(2, "Good Moral signed.", true);
        robot.interact(() -> controller.setNotes(List.of(openNote, resolvedNote), "999900001201", "Dela Cruz, Juan Santos"));
        WaitForAsyncUtils.waitForFxEvents();

        ListView<?> noteList = robot.lookup("#noteList").queryAs(ListView.class);
        int checkedCells = 0;
        for (Node node : noteList.lookupAll(".list-cell")) {
            ListCell<?> cell = (ListCell<?>) node;
            if (cell.getItem() instanceof NoteViewModel note) {
                checkedCells++;
                Button editBtn = (Button) cell.lookup(".note-edit-btn");
                Button resolveBtn = (Button) cell.lookup(".note-resolve-btn");
                Button undoBtn = (Button) cell.lookup(".note-undo-btn");
                Label resolvedLbl = (Label) cell.lookup(".resolved-lbl");
                Node itemBox = cell.lookup(".note-item-container");
                assertNotNull(editBtn);
                assertNotNull(resolveBtn);
                assertNotNull(undoBtn);
                assertNotNull(resolvedLbl);
                assertNotNull(itemBox);

                if (note.resolvedProperty().get()) {
                    assertTrue(itemBox.getStyleClass().contains("resolved"));
                    assertTrue(resolvedLbl.isVisible());
                    assertTrue(undoBtn.isVisible());
                    assertFalse(editBtn.isVisible());
                    assertFalse(resolveBtn.isVisible());
                } else {
                    assertFalse(itemBox.getStyleClass().contains("resolved"));
                    assertFalse(resolvedLbl.isVisible());
                    assertFalse(undoBtn.isVisible());
                    assertTrue(editBtn.isVisible());
                    assertTrue(resolveBtn.isVisible());
                    assertEquals("Mark as resolved", resolveBtn.getText());
                }
            }
        }
        assertEquals(2, checkedCells);
    }

    @Test
    void addingABlankNoteShowsARedMessage(FxRobot robot) {
        robot.sleep(500); // the notes window pops in
        robot.clickOn("#addNote");

        assertTrue(robot.lookup("Type a note before saving.").tryQuery().isPresent(), "A message should be shown");

        Region bar = robot.lookup(".notification-bar > .pane").queryAs(Region.class);
        assertEquals(Color.web("#C53434"), bar.getBackground().getFills().get(0).getFill(), "The message should be red");
    }

    @Test
    void openNoteCountUpdatesWhenResolutionFinishesAfterClosing(FxRobot robot) {
        NoteViewModel note = madeUpNote(1, "PSA copy is blurred.", false);
        List<Integer> counts = new ArrayList<>();
        robot.interact(() -> {
            controller.setNotes(List.of(note), "999900001201", "Dela Cruz, Juan Santos");
            controller.onOpenNoteCountChanged(counts::add);
            popup.getScene().getWindow().hide();
            note.resolvedProperty().set(true);
        });

        assertEquals(List.of(1, 0), counts);
    }

    private NoteViewModel madeUpNote(int id, String text, boolean resolved) {
        RequirementNoteDTO dto = new RequirementNoteDTO();
        dto.setRequirementNoteId(id);
        dto.setNote(text);
        dto.setResolved(resolved);
        dto.setLrn("999900001201");
        dto.setUsername("mreyes");
        dto.setUserRole(Role.ENROLLMENT_STAFF);
        dto.setDateAdded(LocalDateTime.of(2026, 12, 12, 14, 40));
        dto.setUpdatedAt(LocalDateTime.of(2026, 12, 12, 14, 40));
        return new NoteViewModel(dto);
    }
}
