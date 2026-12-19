package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.viewmodels.enrollment.requirements.NoteViewModel;
import com.enrollmentsystem.viewmodels.enrollment.requirements.RequirementNoteViewModel;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.format.DateTimeFormatter;

public class NoteListCell extends ListCell<NoteViewModel> {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy h:mm a");

    private final VBox noteItemContainer = new VBox();
    private final HBox headerRow = new HBox(4);
    private final Label authorLabel = new Label();
    private final Label metaLabel = new Label();
    private final Label noteLabel = new Label();
    private final Label resolvedLabel = new Label("Resolved");
    private final HBox btnContainer = new HBox(8);

    private final Button undoBtn = new Button("Undo");
    private final Button editBtn = new Button("Edit");
    private final Button resolvedBtn = new Button("Mark as resolved");

    private final RequirementNoteViewModel viewModel;
    private final ChangeListener<Boolean> resolvedListener = (obs, oldVal, newVal) ->
            applyResolutionUI(Boolean.TRUE.equals(newVal));
    private NoteViewModel currentNote;

    public NoteListCell(RequirementNoteViewModel viewModel) {
        this.viewModel = viewModel;
        setupHierarchy();
        setupStyles();
        setupIcons();

        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        setMaxWidth(Double.MAX_VALUE);
        noteLabel.setWrapText(true);
        noteLabel.setMaxWidth(490);
    }

    private void setupHierarchy() {
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.getChildren().addAll(authorLabel, metaLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        btnContainer.setAlignment(Pos.CENTER_LEFT);
        btnContainer.getChildren().addAll(resolvedLabel, spacer, undoBtn, editBtn, resolvedBtn);

        noteItemContainer.getChildren().addAll(headerRow, noteLabel, btnContainer);
        noteItemContainer.setMaxWidth(Double.MAX_VALUE);
    }

    private void setupStyles() {
        noteItemContainer.getStyleClass().add("note-item-container");
        authorLabel.getStyleClass().add("note-author");
        metaLabel.getStyleClass().add("note-meta");
        noteLabel.getStyleClass().add("note-text");
        resolvedLabel.getStyleClass().add("resolved-lbl");

        undoBtn.getStyleClass().addAll("quiet-btn", "small-btn", "note-undo-btn");
        editBtn.getStyleClass().addAll("second-btn", "small-btn", "note-edit-btn");
        resolvedBtn.getStyleClass().addAll("second-btn", "small-btn", "note-resolve-btn");
    }

    private void setupIcons() {
        undoBtn.setGraphic(new FontIcon("fas-undo"));
        editBtn.setGraphic(new FontIcon("fas-edit"));
        resolvedBtn.setGraphic(new FontIcon("fas-check"));
        resolvedLabel.setGraphic(new FontIcon("fas-check-circle"));
    }

    @Override
    protected void updateItem(NoteViewModel note, boolean empty) {
        super.updateItem(note, empty);

        if (currentNote != null) {
            currentNote.resolvedProperty().removeListener(resolvedListener);
            currentNote = null;
        }

        authorLabel.textProperty().unbind();
        metaLabel.textProperty().unbind();
        noteLabel.textProperty().unbind();

        undoBtn.visibleProperty().unbind();
        undoBtn.managedProperty().unbind();
        resolvedLabel.visibleProperty().unbind();
        resolvedLabel.managedProperty().unbind();
        editBtn.visibleProperty().unbind();
        editBtn.managedProperty().unbind();
        resolvedBtn.visibleProperty().unbind();
        resolvedBtn.managedProperty().unbind();

        if (empty || note == null) {
            setGraphic(null);
            return;
        }

        currentNote = note;
        note.resolvedProperty().addListener(resolvedListener);

        authorLabel.textProperty().bind(Bindings.createStringBinding(
                () -> note.usernameProperty().get() != null ? note.usernameProperty().get() : "Unknown",
                note.usernameProperty()
        ));

        metaLabel.textProperty().bind(Bindings.createStringBinding(() -> {
            String role = note.userRoleProperty().get() != null
                    ? note.userRoleProperty().get().getLabel()
                    : "No Role";
            String date = note.updatedAtProperty().get() != null
                    ? note.updatedAtProperty().get().format(DATE_FORMATTER)
                    : "No Date";
            return "(" + role + ") · " + date;
        }, note.userRoleProperty(), note.updatedAtProperty()));

        noteLabel.textProperty().bind(note.noteProperty());
        applyResolutionUI(note.resolvedProperty().get());

        undoBtn.visibleProperty().bind(note.resolvedProperty());
        undoBtn.managedProperty().bind(note.resolvedProperty());

        resolvedLabel.visibleProperty().bind(note.resolvedProperty());
        resolvedLabel.managedProperty().bind(note.resolvedProperty());

        editBtn.visibleProperty().bind(note.resolvedProperty().not());
        editBtn.managedProperty().bind(note.resolvedProperty().not());

        resolvedBtn.visibleProperty().bind(note.resolvedProperty().not());
        resolvedBtn.managedProperty().bind(note.resolvedProperty().not());

        editBtn.setOnAction(e -> viewModel.setEditNote(note));
        resolvedBtn.setOnAction(e -> viewModel.markAsResolved(note));
        undoBtn.setOnAction(e -> viewModel.undoResolved(note));

        setGraphic(noteItemContainer);
    }

    private void applyResolutionUI(boolean isResolved) {
        if (isResolved) {
            if (!noteItemContainer.getStyleClass().contains("resolved")) {
                noteItemContainer.getStyleClass().add("resolved");
            }
        } else {
            noteItemContainer.getStyleClass().remove("resolved");
        }
    }
}
