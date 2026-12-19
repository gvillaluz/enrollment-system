package com.enrollmentsystem.viewmodels.login;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.services.AuthService;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.concurrent.CompletableFuture;

public class ChangeDefaultViewModel {
    private final StringProperty newPassword = new SimpleStringProperty("");
    private final StringProperty reEnterNewPassword = new SimpleStringProperty("");
    private final StringProperty newPasswordError = new SimpleStringProperty("");
    private final StringProperty confirmPasswordError = new SimpleStringProperty("");
    private final StringProperty errorLabel = new SimpleStringProperty("");
    private final BooleanProperty isLoading = new SimpleBooleanProperty(false);

    public StringProperty newPasswordProperty() { return newPassword; }
    public StringProperty confirmNewPassword() { return reEnterNewPassword; }
    public StringProperty newPasswordErrorProperty() { return newPasswordError; }
    public StringProperty confirmPasswordErrorProperty() { return confirmPasswordError; }
    public StringProperty errorLabelProperty() { return errorLabel; }
    public BooleanProperty loadingProperty() { return isLoading; }

    private final AuthService _service = AppContext.getAuthService();

    public CompletableFuture<Boolean> updatePassword() {
        newPasswordError.set("");
        confirmPasswordError.set("");
        errorLabel.set("");

        if (newPassword.get().length() < 8) {
            newPasswordError.set("Use at least 8 characters.");
            return CompletableFuture.completedFuture(false);
        }

        if (!newPassword.get().matches(".*[A-Z].*") || !newPassword.get().matches(".*[0-9].*")) {
            newPasswordError.set("Add at least one capital letter and one number.");
            return CompletableFuture.completedFuture(false);
        }

        if (!reEnterNewPassword.get().equals(newPassword.get())) {
            confirmPasswordError.set("The two passwords don't match.");
            return CompletableFuture.completedFuture(false);
        }

        isLoading.set(true);
        return _service.updateDefaultPassword(newPassword.get())
                .whenComplete((saved, ex) -> {
                    Platform.runLater(() -> isLoading.set(false));
                    if (ex != null || !saved) {
                        Platform.runLater(() -> errorLabel.set(
                                "Couldn't save your new password. Try again. If it keeps failing, ask an Administrator."));
                    }
                });
    }
}
