package com.enrollmentsystem.controllers.shared;

import com.enrollmentsystem.utils.filters.ModalConfig;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class ConfirmationModalController {
    @FXML private Label titleLabel, messageLabel;
    @FXML private Button confirmBtn;

    private Runnable onConfirmAction;

    @FXML
    public void onConfirmAction(ActionEvent event) {
        if (onConfirmAction != null) onConfirmAction.run();
        close(event);
    }

    @FXML
    public void onCancelClick(ActionEvent event) {
        close(event);
    }

    public void setup(ModalConfig config) {
        this.onConfirmAction = config.getOnConfirm();
        titleLabel.setText(config.getTitle());
        messageLabel.setText(config.getMessage());

        confirmBtn.getStyleClass().removeAll("serious-btn", "main-btn");
        confirmBtn.getStyleClass().add(config.isSerious() ? "serious-btn" : "main-btn");
        confirmBtn.setText(config.getConfirmText());
    }

    private void close(ActionEvent event) {
        ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
    }
}
