package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.enrollment.requirements.NoteViewModel;
import com.enrollmentsystem.viewmodels.enrollment.requirements.RequirementNoteViewModel;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;
import java.util.function.Consumer;

public class RequirementNoteController {
    @FXML private BorderPane modal;
    @FXML private Label titleLabel, lrnLabel, noteFieldLabel;
    @FXML private TextArea addNoteField;
    @FXML private ListView<NoteViewModel> noteList;
    @FXML private Button addNote;

    private final RequirementNoteViewModel viewModel = new RequirementNoteViewModel();
    private final FontIcon addIcon = new FontIcon("fas-plus");
    private final FontIcon saveIcon = new FontIcon("fas-save");

    @FXML
    public void initialize() {
        modal.setOnMouseClicked(event -> Platform.runLater(() -> modal.requestFocus()));

        setupButtons();
        setupList();
        setupErrorMessages();

        addNoteField.textProperty().bindBidirectional(viewModel.noteProperty());

        viewModel.editingNoteIdProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.intValue() != 0) {
                noteFieldLabel.setText("Edit note");
                addNote.setText("Save note");
                addNote.setGraphic(saveIcon);
            } else {
                noteFieldLabel.setText("New note");
                addNote.setText("Add note");
                addNote.setGraphic(addIcon);
            }
        });
    }

    @FXML
    public void exitPopup(ActionEvent event) {
        Button exitBtn = (Button) event.getSource();
        ViewNavigator.exitAddPopup(exitBtn);
    }

    @FXML
    public void saveNote(ActionEvent event) {
        viewModel.saveNote();
    }

    @FXML
    public void clearField(ActionEvent event) {
        viewModel.clearField();
    }

    private void setupErrorMessages() {
        viewModel.setOnError(message -> {
            // The main window has the red message style, and stays open if the popup is closed while saving
            Stage popup = (Stage) modal.getScene().getWindow();
            NotificationHelper.showToast(popup.getOwner(), message, "error");
        });
    }

    private void setupButtons() {
        addNote.setGraphic(addIcon);
    }

    public void setNotes(List<NoteViewModel> notes, String lrn, String studentName) {
        viewModel.setNotes(notes, lrn);

        if (studentName != null && !studentName.isBlank()) {
            titleLabel.setText("Notes · " + studentName);
        } else {
            titleLabel.setText("Notes");
        }

        if (lrn != null && !lrn.isBlank()) {
            lrnLabel.setText("LRN " + lrn);
        } else {
            lrnLabel.setText("");
        }
    }

    public void onOpenNoteCountChanged(Consumer<Integer> updateCount) {
        viewModel.getNotes().addListener((InvalidationListener) notes ->
                updateCount.accept(viewModel.getUnresolvedCount()));
        updateCount.accept(viewModel.getUnresolvedCount());
    }

    private void setupList() {
        noteList.setItems(viewModel.getNotes());
        noteList.setCellFactory(listView -> new NoteListCell(viewModel));

        Label emptyTitle = new Label("No notes for this student yet");
        emptyTitle.getStyleClass().add("state-title");

        Label emptyText = new Label("Type one in New note and press Add note.");
        emptyText.getStyleClass().add("state-text");

        VBox emptyBox = new VBox(8, new FontIcon("fas-comment-alt"), emptyTitle, emptyText);
        emptyBox.getStyleClass().add("state-box");
        emptyBox.setAlignment(Pos.CENTER);

        noteList.setPlaceholder(emptyBox);
    }
}
