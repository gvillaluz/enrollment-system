package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.StringFormatter;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.viewmodels.enrollment.batchsectioning.BatchSectioningViewModel;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

public class BatchSectioningController {
    @FXML private TextField sizeField;
    @FXML private VBox content;
    @FXML private Label errorLabel;
    @FXML private Label processingLabel;
    @FXML private Label lastRunLabel;
    @FXML private Button runBtn;

    final BatchSectioningViewModel viewModel = new BatchSectioningViewModel();

    @FXML
    public void initialize() {
        bindField();
        bindMessages();

        viewModel.checkSections();

        content.setOnMouseClicked(event -> Platform.runLater(() -> content.requestFocus()));
    }

    @FXML
    public void onRun(ActionEvent event) {
        sizeField.getStyleClass().remove("field-error");

        if (!viewModel.checkClassSize()) {
            sizeField.getStyleClass().add("field-error");
            NotificationHelper.showToast(content.getScene().getWindow(), viewModel.errorMessageProperty().get(), "error");
            return;
        }

        // Kept here, so a change to the field during the check cannot change the run
        int classSize = viewModel.maxCapProperty().get();

        viewModel.findSchoolYearWithSections()
                .thenAccept(schoolYearWithSections -> {
                    Platform.runLater(() -> {
                        if (schoolYearWithSections == null) {
                            runBatchSectioning(classSize);
                        } else {
                            openReRunConfirmationModal(classSize);
                        }
                    });
                });
    }

    private void bindField() {
        TextFormatter<Integer> sizeFormatter = StringFormatter.formatStringToInteger(0);
        sizeField.setTextFormatter(sizeFormatter);
        sizeFormatter.valueProperty().bindBidirectional(viewModel.maxCapProperty());

        runBtn.disableProperty().bind(viewModel.isProcessingProperty().or(viewModel.isCheckingProperty()));
    }

    // Each line takes no space while it has nothing to say
    private void bindMessages() {
        errorLabel.textProperty().bind(viewModel.errorMessageProperty());
        errorLabel.visibleProperty().bind(viewModel.errorMessageProperty().isNotEmpty());
        errorLabel.managedProperty().bind(errorLabel.visibleProperty());

        processingLabel.visibleProperty().bind(viewModel.isProcessingProperty());
        processingLabel.managedProperty().bind(processingLabel.visibleProperty());

        lastRunLabel.textProperty().bind(viewModel.lastRunProperty());
        lastRunLabel.visibleProperty().bind(viewModel.lastRunProperty().isNotEmpty());
        lastRunLabel.managedProperty().bind(lastRunLabel.visibleProperty());
    }

    public void runBatchSectioning(int classSize) {
        Window currentStage = content.getScene().getWindow();

        viewModel.activateSectioning(classSize)
                .thenAccept(success -> {
                    Platform.runLater(() -> {
                        if (success) {
                            NotificationHelper.showToast(
                                    currentStage,
                                    "Sections made for " + viewModel.schoolYearProperty().get() + ".",
                                    "success"
                            );
                        } else {
                            NotificationHelper.showToast(
                                    currentStage,
                                    "Process failed. No changes were saved.",
                                    "error"
                            );
                        }
                    });
                });
    }

    private void openReRunConfirmationModal(int classSize) {
        ViewNavigator.showConfirmModal(
                (Stage) content.getScene().getWindow(),
                new ModalConfig(
                        "Run batch sectioning again for " + viewModel.schoolYearProperty().get() + "?",
                        "This year's sections will be deleted, with any names or rooms changed in Manage Sections. "
                                + "Every enrolled student is then placed in new sections, with room TBA.",
                        "Run again",
                        true,
                        () -> runBatchSectioning(classSize)
                )
        );
    }
}
