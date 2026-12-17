package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.StringFormatter;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.viewmodels.academic.schoolyear.SchoolYearFormViewModel;
import com.enrollmentsystem.viewmodels.academic.schoolyear.SchoolYearViewModel;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.Window;

public class SYFormController {
    @FXML private BorderPane modal;
    @FXML private Label titleLabel;

    @FXML private TextField startField, endField;

    private final SchoolYearFormViewModel viewModel = new SchoolYearFormViewModel();
    private String openYear;

    @FXML
    public void initialize() {
        Platform.runLater(() -> modal.requestFocus());

        TextFormatter<Integer> startFormatter = StringFormatter.formatStringToInteger(null);
        TextFormatter<Integer> endFormatter = StringFormatter.formatStringToInteger(null);

        startField.setTextFormatter(startFormatter);
        endField.setTextFormatter(endFormatter);

        startField.textProperty().addListener((obs, oldText, newText) -> {
            if (newText != null && !newText.isEmpty()) {
                try {
                    startFormatter.setValue(Integer.parseInt(newText));
                } catch (NumberFormatException ignored) {}
            }
        });

        startFormatter.valueProperty().bindBidirectional(viewModel.startYearProperty());
        endFormatter.valueProperty().bindBidirectional(viewModel.endYearProperty());
    }

    @FXML
    public void onCancel(ActionEvent event) {
        closeModal(event);
    }

    @FXML
    public void onSave(ActionEvent event) {
        boolean hasEmptyField = viewModel.startYearProperty().get() == null || viewModel.endYearProperty().get() == null;

        // Empty fields go straight to saving, which shows the error. There is no year to ask about yet.
        if (viewModel.originalSy == null && !hasEmptyField) {
            askBeforeAdding();
        } else {
            handleSave();
        }
    }

    private void askBeforeAdding() {
        String newYear = "S.Y. " + viewModel.startYearProperty().get() + "-" + viewModel.endYearProperty().get();

        ViewNavigator.showConfirmModal(
                (Stage) modal.getScene().getWindow(),
                new ModalConfig(
                        "Add " + newYear + " and open it?",
                        openYearChangeMessage(openYear, newYear),
                        "Add and open",
                        true,
                        this::handleSave
                )
        );
    }

    // What opening a year changes. The open year is null when no year is open or the list didn't load.
    static String openYearChangeMessage(String openYear, String newYear) {
        String closedYear = "Any open school year";
        if (openYear != null) {
            closedYear = openYear;
        }
        return closedYear + " will be closed. From now on, enrollments, sections and classlists use " + newYear + ".";
    }

    private void handleSave() {
        Stage currentStage = (Stage) modal.getScene().getWindow();
        Window mainDashboard = currentStage.getOwner();

        String successMessage = viewModel.originalSy != null ? "School year successfully updated." : "School year successfully added.";
        String errorMessage = viewModel.originalSy != null ? "Failed to update school year." : "Failed to add school year.";

        viewModel.saveSchoolYear()
                .thenAccept(success -> {
                    Platform.runLater(() -> {
                        if (success) {
                            currentStage.close();
                            NotificationHelper.showToast(mainDashboard, successMessage, "success");
                        } else {
                            NotificationHelper.showToast(mainDashboard, errorMessage, "error");
                        }
                    });
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        NotificationHelper.showToast(mainDashboard, cause.getMessage(), "error");
                    });
                    return null;
                });
    }

    private void closeModal(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

    public void setOnSaveSuccess(Runnable onSaveSuccess) { viewModel.setOnSaveSuccess(onSaveSuccess); }
    public void setOpenYear(String openYear) { this.openYear = openYear; }
    public void setOriginalSy(SchoolYearViewModel sy) {
        viewModel.setOriginalSy(sy);

        String label = sy != null ? "Edit school year" : "Add school year";
        titleLabel.setText(label);
    }
}
