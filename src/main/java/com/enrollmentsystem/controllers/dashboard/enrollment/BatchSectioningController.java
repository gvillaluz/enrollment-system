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
        String currentSY = viewModel.schoolYearProperty().get();

        if (currentSY == null || currentSY.trim().isEmpty()) {
            runBatchSectioning();
        } else {
            openReRunConfirmationModal();
        }
    }

    private void bindField() {
        TextFormatter<Integer> sizeFormatter = StringFormatter.formatStringToInteger(0);
        sizeField.setTextFormatter(sizeFormatter);
        sizeFormatter.valueProperty().bindBidirectional(viewModel.maxCapProperty());

        runBtn.disableProperty().bind(viewModel.isProcessingProperty());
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

    public void runBatchSectioning() {
        sizeField.getStyleClass().remove("field-error");

        Window currentStage = content.getScene().getWindow();

        viewModel.activateSectioning()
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
                })
                .exceptionally(ex -> {
                    // Only a refused class size ends here; a failed run comes back as false
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                    Platform.runLater(() -> {
                        sizeField.getStyleClass().add("field-error");
                        NotificationHelper.showToast(currentStage, cause.getMessage(), "error");
                    });
                    return null;
                });
    }

    private void openReRunConfirmationModal() {
        ViewNavigator.showConfirmModal(
                (Stage) content.getScene().getWindow(),
                new ModalConfig(
                        "Run batch sectioning again for " + viewModel.schoolYearProperty().get() + "?",
                        "This year's sections will be deleted, with any names or rooms changed in Manage Sections. "
                                + "Every enrolled student is then placed in new sections, with room TBA.",
                        "Run again",
                        true,
                        this::runBatchSectioning
                )
        );
    }
}
