package com.enrollmentsystem.viewmodels.admin.user;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.services.UserService;
import javafx.application.Platform;
import javafx.beans.Observable;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class UserManagementViewModel {
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);

    private final UserService _service = AppContext.getUserService();
    // Also tells the screen when a user's status changes, so the inactive count stays right
    private final ObservableList<UserViewModel> userList =
            FXCollections.observableArrayList(user -> new Observable[]{user.statusProperty()});

    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }

    public ObservableList<UserViewModel> getUserList() { return userList; }

    // The line above the list, such as "Enrollment Staff · 5 users · 2 inactive" or "Admins · 1 user"
    public static String summaryFor(String shownName, List<UserViewModel> shown) {
        String summary;
        if (shown.size() == 1) {
            summary = shownName + " · 1 user";
        } else {
            summary = shownName + " · " + shown.size() + " users";
        }

        int inactiveCount = 0;
        for (UserViewModel user : shown) {
            if (user.statusProperty().get() == UserStatus.INACTIVE) {
                inactiveCount++;
            }
        }
        if (inactiveCount > 0) {
            summary = summary + " · " + inactiveCount + " inactive";
        }
        return summary;
    }

    public void loadUsers() {
        isLoading.set(true);
        loadFailed.set(false);

        _service.getUsers()
                .thenAccept(userDTOS -> {
                    Platform.runLater(() -> {
                        userList.setAll(userDTOS.stream()
                                .map(UserViewModel::new)
                                .toList());

                        // An older load may have failed while this one was running
                        loadFailed.set(false);
                        isLoading.set(false);
                    });
                })
                .exceptionally(ex -> {
                    System.out.println(ex.getMessage());
                    Platform.runLater(() -> {
                        // The table only shows its message when it has no rows
                        userList.clear();
                        loadFailed.set(true);
                        isLoading.set(false);
                    });
                    return null;
                });
    }

    public CompletableFuture<Boolean> updateUserStatus(int userId, UserStatus status) {
        return _service.updateUserStatus(userId, status)
                .thenApply(newStatus -> {
                    if (newStatus != null) {
                        Platform.runLater(() -> {
                            userList.stream()
                                    .filter(u -> u.userIdProperty().get() == userId)
                                    .findFirst()
                                    .ifPresent(u -> u.statusProperty().set(newStatus));
                        });
                    }
                    return true;
                });
    }

    public CompletableFuture<Boolean> resetPassword(int userId) {
        if (userId <= 0)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Invalid user.")
            );

        return _service.resetPasswordToDefault(userId);
    }
}
