package com.enrollmentsystem.controllers.login;

import com.enrollmentsystem.App;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.login.ChangeDefaultViewModel;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.application.Platform;
import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.util.Objects;

public class ChangeDefaultController {
    @FXML private StackPane root;
    @FXML private HBox messageBox;
    @FXML private Text usernameText;
    @FXML private TextField newTextField, confirmTextField;
    @FXML private PasswordField newPasswordField, confirmNewPassword;
    @FXML private Button saveBtn, newEyeBtn, reEnterEyeBtn;
    @FXML private FontIcon newEyeIcon, reEnterEyeIcon, saveIcon;
    @FXML private Label errorLabel, newPasswordError, confirmPasswordError;

    private final ChangeDefaultViewModel viewModel = new ChangeDefaultViewModel();
    private final ProgressIndicator indicator = new ProgressIndicator();

    @FXML
    public void initialize() {
        Platform.runLater(() -> root.requestFocus());
        root.setFocusTraversable(true);
        root.setOnMouseClicked(event -> root.requestFocus());

        // On a shared computer, this says whose password is being changed
        usernameText.setText(UserSession.getInstance().getUser().getUsername());

        setupBindings();
    }

    @FXML
    public void handleUpdatePass() {
        viewModel.updatePassword()
                .thenAccept(success -> {
                    if (success) {
                        // The password is saved on a background thread; screen changes must run on the screen thread
                        Platform.runLater(() -> goToDashboard());
                    }
                });
    }

    @FXML
    public void onShowNewPassword() {
        showOrHide(newPasswordField, newTextField, newEyeBtn, newEyeIcon);
    }

    @FXML
    public void onShowConfirmPassword() {
        showOrHide(confirmNewPassword, confirmTextField, reEnterEyeBtn, reEnterEyeIcon);
    }

    private void goToDashboard() {
        try {
            FXMLLoader dashboardLoader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/core/Main.fxml"));
            Parent dashboardRoot = dashboardLoader.load();

            Scene currentScene = root.getScene();
            Stage stage = (Stage) currentScene.getWindow();

            currentScene.getStylesheets().clear();
            currentScene.getStylesheets().add(
                    Objects.requireNonNull(App.class.getResource("/com/enrollmentsystem/styles/core/main.css")).toExternalForm()
            );

            currentScene.setRoot(dashboardRoot);

            FadeTransition fade = new FadeTransition(Duration.millis(200), dashboardRoot);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setInterpolator(Interpolator.EASE_OUT);
            fade.play();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupBindings() {
        newPasswordField.textProperty().bindBidirectional(viewModel.newPasswordProperty());
        newTextField.textProperty().bindBidirectional(newPasswordField.textProperty());

        confirmNewPassword.textProperty().bindBidirectional(viewModel.confirmNewPassword());
        confirmTextField.textProperty().bindBidirectional(confirmNewPassword.textProperty());

        errorLabel.textProperty().bind(viewModel.errorLabelProperty());
        messageBox.visibleProperty().bind(viewModel.errorLabelProperty().isNotEmpty());
        messageBox.managedProperty().bind(viewModel.errorLabelProperty().isNotEmpty());

        bindFieldError(newPasswordError, viewModel.newPasswordErrorProperty(), newPasswordField, newTextField);
        bindFieldError(confirmPasswordError, viewModel.confirmPasswordErrorProperty(), confirmNewPassword, confirmTextField);

        // While saving, the button shows only the spinner
        viewModel.loadingProperty().addListener((obs, oldVal, isLoading) -> {
            if (isLoading){
                saveBtn.setDisable(true);
                saveBtn.setGraphic(indicator);
                saveBtn.setText(null);
            } else {
                saveBtn.setDisable(false);
                saveBtn.setGraphic(saveIcon);
                saveBtn.setText("Save new password");
            }
        });
    }

    // Swaps the dots for the plain password, and back. Both fields hold the same text.
    private void showOrHide(PasswordField maskedField, TextField plainField, Button button, FontIcon icon) {
        boolean show = maskedField.isVisible();
        maskedField.setVisible(!show);
        plainField.setVisible(show);

        if (show) {
            button.setText("Hide");
            icon.setIconLiteral("fas-eye-slash");
            plainField.requestFocus();
            plainField.selectEnd();
        } else {
            button.setText("Show");
            icon.setIconLiteral("fas-eye");
            maskedField.requestFocus();
            maskedField.selectEnd();
        }
    }

    // Shows the message under its field and turns both versions of the field (dots and plain text) red while there is one
    private void bindFieldError(Label message, StringProperty error, TextField maskedField, TextField plainField) {
        message.textProperty().bind(error);
        message.visibleProperty().bind(error.isNotEmpty());
        message.managedProperty().bind(error.isNotEmpty());

        error.addListener((obs, oldVal, newVal) -> {
            maskedField.getStyleClass().remove("field-error");
            plainField.getStyleClass().remove("field-error");

            if (!newVal.isEmpty()) {
                maskedField.getStyleClass().add("field-error");
                plainField.getStyleClass().add("field-error");
            }
        });
    }
}
