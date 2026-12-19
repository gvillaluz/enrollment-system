package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.App;
import com.enrollmentsystem.controllers.shared.GroupPicker;
import com.enrollmentsystem.controllers.shared.PageButtons;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.admin.user.UserManagementViewModel;
import com.enrollmentsystem.viewmodels.admin.user.UserViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;

public class UserManagementController {
    private static final int PAGE_LIMIT = 15;

    @FXML private TableView<UserViewModel> userTable;
    @FXML private TableColumn<UserViewModel, String> nameCol, usernameCol, roleCol;
    @FXML private TableColumn<UserViewModel, UserStatus> statusCol;
    @FXML private TableColumn<UserViewModel, Void> actionCol;

    @FXML private VBox rolePicker;
    @FXML private Label summaryLabel;
    @FXML private Button refreshBtn;
    @FXML private Pagination pagination;

    final UserManagementViewModel viewModel = new UserManagementViewModel();

    // The users on the page being shown
    private final ObservableList<UserViewModel> pageUsers = FXCollections.observableArrayList();
    private GroupPicker<UserViewModel> picker;

    @FXML
    private void initialize() {
        setupTable();
        setupStatusColumn();
        setupActionColumn();
        setupPickerAndPages();
        setupLoadingState();
        setupRefreshButton();

        viewModel.loadUsers();
    }

    @FXML
    public void onRefresh(ActionEvent event) { viewModel.loadUsers(); }

    @FXML
    public void openAddModal() { loadModal(null); }

    private void loadModal(UserViewModel user) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/admin/UserForm.fxml"));
            Parent modalContent = loader.load();
            Stage owner = (Stage) userTable.getScene().getWindow();

            UserFormController controller = loader.getController();
            controller.setOnSaveSuccess(() -> Platform.runLater(viewModel::loadUsers));
            controller.setEditUser(user);

            ViewNavigator.showModal(modalContent, owner);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void setupTable() {
        nameCol.setCellValueFactory(cell -> new SimpleStringProperty(nameInList(cell.getValue())));
        usernameCol.setCellValueFactory(cell -> cell.getValue().usernameProperty());
        roleCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().roleProperty().get().getLabel()));
        statusCol.setCellValueFactory(cell -> cell.getValue().statusProperty());

        userTable.setFocusModel(null);
        userTable.setFocusTraversable(false);
        userTable.setItems(pageUsers);
    }

    // Such as "Reyes, Ana Cruz", with "· you" on your own row
    private String nameInList(UserViewModel user) {
        String name = user.lastNameProperty().get() + ", " + user.firstNameProperty().get();
        if (!user.middleNameProperty().get().isBlank()) {
            name = name + " " + user.middleNameProperty().get();
        }
        if (isYou(user)) {
            name = name + " · you";
        }
        return name;
    }

    private static String fullName(UserViewModel user) {
        return user.firstNameProperty().get() + " " + user.lastNameProperty().get();
    }

    private boolean isYou(UserViewModel user) {
        return user.userIdProperty().get() == UserSession.getInstance().getUser().getUserId();
    }

    // Active is green and Inactive is gray
    private void setupStatusColumn() {
        statusCol.setCellFactory(column -> new TableCell<>() {
            private final Region square = new Region();
            private final Label statusLabel = new Label("", square);

            {
                square.getStyleClass().add("status-square");
                statusLabel.getStyleClass().add("status-badge");
            }

            @Override
            protected void updateItem(UserStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    statusLabel.setText(status.getStatus());
                    statusLabel.getStyleClass().remove("good");
                    if (status == UserStatus.ACTIVE) {
                        statusLabel.getStyleClass().add("good");
                    }
                    setGraphic(statusLabel);
                }
            }
        });
    }

    // Each row: a small Edit button, then "…" with a menu. Your own row has no "…".
    private void setupActionColumn() {
        actionCol.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = new Button("Edit", new FontIcon("fas-pen"));
            private final Button moreBtn = new Button("", new FontIcon("fas-ellipsis-h"));
            private final MenuItem resetItem = new MenuItem("Reset password", new FontIcon("fas-key"));
            private final MenuItem deactivateItem = new MenuItem("Deactivate", new FontIcon("fas-lock"));
            private final MenuItem activateItem = new MenuItem("Activate", new FontIcon("fas-unlock"));
            private final ContextMenu moreMenu = new ContextMenu(resetItem, deactivateItem, activateItem);
            private final HBox buttons = new HBox(6, editBtn, moreBtn);

            {
                editBtn.getStyleClass().addAll("second-btn", "small-btn");
                moreBtn.getStyleClass().addAll("second-btn", "small-btn");
                moreBtn.setTooltip(new Tooltip("More actions"));
                moreBtn.setAccessibleText("More actions");
                moreMenu.getStyleClass().add("more-menu");
                deactivateItem.getStyleClass().add("serious-item");
                buttons.setAlignment(Pos.CENTER_RIGHT);

                editBtn.setOnAction(event -> loadModal(getTableRow().getItem()));
                // The menu's right edge lines up with the button's, so it never hangs off the window's right side
                moreMenu.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_RIGHT);
                moreBtn.setOnAction(event -> {
                    boolean isActive = getTableRow().getItem().statusProperty().get() == UserStatus.ACTIVE;
                    deactivateItem.setVisible(isActive);
                    activateItem.setVisible(!isActive);

                    Bounds buttonBounds = moreBtn.localToScreen(moreBtn.getBoundsInLocal());
                    moreMenu.show(moreBtn, buttonBounds.getMaxX(), buttonBounds.getMaxY() + 4);
                });
                resetItem.setOnAction(event -> handleResetPassword(getTableRow().getItem()));
                deactivateItem.setOnAction(event -> handleStatusChange(getTableRow().getItem()));
                activateItem.setOnAction(event -> handleStatusChange(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    // Hidden, not removed, so every Edit button stays in one line
                    moreBtn.setVisible(!isYou(getTableView().getItems().get(getIndex())));
                    setGraphic(buttons);
                }
            }
        });
    }

    // Picking a role or a page only narrows the users already loaded
    private void setupPickerAndPages() {
        picker = new GroupPicker<>(rolePicker, "All users", viewModel.getUserList(), this::roleGroup);

        PageButtons.hideOnOnePage(pagination);
        pagination.currentPageIndexProperty().addListener((obs, oldPage, newPage) -> showPage());
        picker.getShownRows().addListener((ListChangeListener<UserViewModel>) change -> {
            updateSummary();
            // After a status change the rows are the same, so the page stays too
            if (change.next() && !change.wasUpdated()) {
                showFirstPage();
            }
        });
        updateSummary();
        showFirstPage();

        // After a failed load the list is empty, so the counts would be wrong
        summaryLabel.visibleProperty().bind(viewModel.loadFailedProperty().not());
        rolePicker.visibleProperty().bind(viewModel.loadFailedProperty().not());
    }

    private String roleGroup(UserViewModel user) {
        if (user.roleProperty().get() == Role.ADMIN) {
            return "Administrators";
        }
        return "Enrollment Staff";
    }

    private void updateSummary() {
        summaryLabel.setText(UserManagementViewModel.summaryFor(picker.getPickedName(), picker.getShownRows()));
    }

    private void showFirstPage() {
        int pages = (int) Math.ceil((double) picker.getShownRows().size() / PAGE_LIMIT);
        pagination.setPageCount(Math.max(pages, 1));
        pagination.setCurrentPageIndex(0);
        showPage();
    }

    private void showPage() {
        int start = pagination.getCurrentPageIndex() * PAGE_LIMIT;
        int end = Math.min(start + PAGE_LIMIT, picker.getShownRows().size());
        pageUsers.setAll(picker.getShownRows().subList(start, end));
    }

    private void handleResetPassword(UserViewModel user) {
        Window currentStage = userTable.getScene().getWindow();
        String name = fullName(user);

        Runnable onConfirmAction = () -> {
            currentStage.getScene().setCursor(Cursor.WAIT);
            viewModel.resetPassword(user.userIdProperty().get())
                    .thenAccept(success -> {
                        Platform.runLater(() -> {
                            currentStage.getScene().setCursor(Cursor.DEFAULT);
                            if (success) {
                                NotificationHelper.showToast(
                                        currentStage,
                                        "Reset password successful.",
                                        "success"
                                );
                            } else {
                                NotificationHelper.showToast(
                                        currentStage,
                                        "Failed to reset password.",
                                        "error"
                                );
                            }
                        });
                    })
                    .exceptionally(ex -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                        Platform.runLater(() -> {
                            currentStage.getScene().setCursor(Cursor.DEFAULT);
                            NotificationHelper.showToast(currentStage, cause.getMessage(), "error");
                        });

                        return null;
                    });
        };

        ViewNavigator.showConfirmModal(
                (Stage) currentStage,
                new ModalConfig(
                        "Reset " + name + "'s password?",
                        name + "'s password goes back to the school's starting password. "
                                + name + " must choose a new one at the next login.",
                        "Reset password",
                        true,
                        onConfirmAction
                )
        );
    }

    private void handleStatusChange(UserViewModel user) {
        Window currentStage = userTable.getScene().getWindow();

        Runnable onConfirmAction = () -> {
            currentStage.getScene().setCursor(Cursor.WAIT);
            viewModel.updateUserStatus(user.userIdProperty().get(), user.statusProperty().get())
                    .thenAccept(success -> {
                        Platform.runLater(() -> {
                            currentStage.getScene().setCursor(Cursor.DEFAULT);
                            if (success) {
                                NotificationHelper.showToast(
                                        currentStage,
                                        "Status successfully updated.",
                                        "success"
                                );
                            } else {
                                NotificationHelper.showToast(
                                        currentStage,
                                        "Failed to update user status.",
                                        "error"
                                );
                            }
                        });
                    })
                    .exceptionally(ex -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                        Platform.runLater(() -> {
                            currentStage.getScene().setCursor(Cursor.DEFAULT);
                            NotificationHelper.showToast(currentStage, cause.getMessage(), "error");
                        });
                        return null;
                    });
        };

        ViewNavigator.showConfirmModal((Stage) currentStage, statusConfirmConfig(user, onConfirmAction));
    }

    static ModalConfig statusConfirmConfig(UserViewModel user, Runnable onConfirm) {
        String name = fullName(user);
        String nameAndUsername = name + " (" + user.usernameProperty().get() + ")";

        if (user.statusProperty().get() == UserStatus.INACTIVE) {
            return new ModalConfig(
                    "Activate " + name + "?",
                    nameAndUsername + " can log in again with the same password as before.",
                    "Activate",
                    false,
                    onConfirm
            );
        }

        return new ModalConfig(
                "Deactivate " + name + "?",
                nameAndUsername + " can't log in until an Administrator activates the account again. "
                        + "Nothing " + name + " entered is changed.",
                "Deactivate",
                true,
                onConfirm
        );
    }

    private void setupLoadingState() {
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(50, 50);
        progressIndicator.getStyleClass().add("progress-indicator");

        VBox emptyBox = stateBox("fas-users",
                new Label("No users yet"), new Label("Press Add user to add the first one."));

        String failedMessage = "Couldn't load the list. Press Refresh to try again.";
        Button tryAgainBtn = new Button("Refresh", new FontIcon("fas-redo"));
        tryAgainBtn.getStyleClass().add("second-btn");
        tryAgainBtn.setOnAction(this::onRefresh);
        VBox failedBox = stateBox("fas-exclamation-circle",
                new Label("Couldn't load the list."), new Label("Press Refresh to try again."));
        failedBox.getStyleClass().add("failed");
        failedBox.getChildren().add(tryAgainBtn);

        viewModel.loadFailedProperty().addListener((obs, wasFailed, isNowFailed) -> {
            // No scene means the user has already left this screen
            if (isNowFailed && userTable.getScene() != null) {
                NotificationHelper.showToast(userTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        userTable.placeholderProperty().bind(
                Bindings.when(viewModel.loadingProperty())
                        .then((Node) progressIndicator)
                        .otherwise(Bindings.when(viewModel.loadFailedProperty())
                                .then((Node) failedBox)
                                .otherwise((Node) emptyBox))
        );

        pagination.disableProperty().bind(viewModel.loadingProperty());
    }

    // The empty-list and failed-load messages: an icon, a bold line, then what to do
    private VBox stateBox(String iconName, Label title, Label text) {
        title.getStyleClass().add("state-title");
        text.getStyleClass().add("state-text");
        text.setWrapText(true);
        text.setTextAlignment(TextAlignment.CENTER);

        VBox box = new VBox(8, new FontIcon(iconName), title, text);
        box.getStyleClass().add("state-box");
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(420);
        return box;
    }

    private void setupRefreshButton() {
        FontIcon refreshIcon = new FontIcon("fas-redo");

        refreshBtn.setGraphic(refreshIcon);

        RotateTransition rotateTransition = new RotateTransition(Duration.seconds(2), refreshIcon);
        rotateTransition.setByAngle(360);
        rotateTransition.setCycleCount(Animation.INDEFINITE);
        rotateTransition.setInterpolator(Interpolator.LINEAR);

        viewModel.loadingProperty().addListener((obs, wasProcessing, isNowProcessing) -> {
            if (isNowProcessing) {
                rotateTransition.play();
            } else {
                rotateTransition.stop();
                refreshIcon.setRotate(0);
            }
        });
    }
}
