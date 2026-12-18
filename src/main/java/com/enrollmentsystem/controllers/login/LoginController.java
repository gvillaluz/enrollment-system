package com.enrollmentsystem.controllers.login;

import com.enrollmentsystem.App;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.login.LoginViewModel;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.util.Objects;

public class LoginController {
    @FXML private StackPane root;
    @FXML private HBox messageBox;
    @FXML private TextField usernameField, passwordTextField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginBtn, eyeBtn;
    @FXML private FontIcon eyeIcon, loginIcon;
    @FXML private Label errorLabel;

    private final LoginViewModel viewModel = new LoginViewModel();
    private final ProgressIndicator indicator = new ProgressIndicator();

    @FXML
    public void initialize() {
        Platform.runLater(() -> root.requestFocus());
        root.setFocusTraversable(true);
        root.setOnMouseClicked(event -> root.requestFocus());

        setupBindings();
    }

    @FXML
    public void handleLogin() {
        viewModel.login()
            .thenAccept(userDTO -> {
                Platform.runLater(() -> {
                    if (userDTO != null) {
                        UserSession.login(userDTO);

                        if (viewModel.isDefaultPassword()) {
                            goToChangePassword();
                        } else {
                            goToDashboard();
                        }
                    }
                });
            });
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
            System.out.println(e.getMessage());
        }
    }

    private void goToChangePassword() {
        try {
            FXMLLoader dashboardLoader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/login/ChangeDefaultPassword.fxml"));
            Parent dashboardRoot = dashboardLoader.load();

            Scene currentScene = root.getScene();
            Stage stage = (Stage) currentScene.getWindow();

            currentScene.getStylesheets().clear();
            currentScene.getStylesheets().add(
                    Objects.requireNonNull(App.class.getResource("/com/enrollmentsystem/styles/login/login.css")).toExternalForm()
            );

            currentScene.setRoot(dashboardRoot);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void setupBindings() {
        usernameField.textProperty().bindBidirectional(viewModel.usernameProperty());
        passwordField.textProperty().bindBidirectional(viewModel.passwordProperty());
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());
        errorLabel.textProperty().bind(viewModel.errorMessageProperty());
        messageBox.visibleProperty().bind(viewModel.errorMessageProperty().isNotEmpty());
        messageBox.managedProperty().bind(viewModel.errorMessageProperty().isNotEmpty());

        loginBtn.disableProperty().bind(viewModel.isLoadingProperty());

        // While logging in, the button shows only the spinner
        viewModel.isLoadingProperty().addListener((obs, oldVal, isLoading) -> {
            if (isLoading){
                loginBtn.setGraphic(indicator);
                loginBtn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            } else {
                loginBtn.setGraphic(loginIcon);
                loginBtn.setContentDisplay(ContentDisplay.LEFT);
            }
        });
    }

    // Swaps the dots for the plain password, and back. Both fields hold the same text.
    @FXML
    public void onShowPassword() {
        boolean show = passwordField.isVisible();
        passwordField.setVisible(!show);
        passwordTextField.setVisible(show);

        if (show) {
            eyeBtn.setText("Hide");
            eyeIcon.setIconLiteral("fas-eye-slash");
            passwordTextField.requestFocus();
            passwordTextField.selectEnd();
        } else {
            eyeBtn.setText("Show");
            eyeIcon.setIconLiteral("fas-eye");
            passwordField.requestFocus();
            passwordField.selectEnd();
        }
    }
}
