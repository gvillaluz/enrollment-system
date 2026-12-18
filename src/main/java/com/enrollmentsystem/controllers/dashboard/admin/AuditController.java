package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.controllers.shared.PageButtons;
import com.enrollmentsystem.enums.AuditAction;
import com.enrollmentsystem.enums.AuditModule;
import com.enrollmentsystem.utils.DateFormatter;
import com.enrollmentsystem.utils.ModernDatePickerSkin;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.viewmodels.admin.audit.AuditTrailViewModel;
import com.enrollmentsystem.viewmodels.admin.audit.AuditViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.controlsfx.control.textfield.CustomTextField;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.Function;

public class AuditController {
    @FXML private VBox userFilterContainer;
    @FXML private Pagination pagination;

    @FXML private ComboBox<AuditAction> actionSelect;
    @FXML private ComboBox<AuditModule> moduleSelect;
    @FXML private DatePicker dateFromPicker, dateToPicker;

    @FXML private Button clearFilterBtn, applyFilterBtn;

    @FXML private TableView<AuditViewModel> auditTable;
    @FXML private TableColumn<AuditViewModel, LocalDateTime> timestampCol;
    @FXML private TableColumn<AuditViewModel, String> userCol, descriptionCol;
    @FXML private TableColumn<AuditViewModel, AuditModule> moduleCol;
    @FXML private TableColumn<AuditViewModel, AuditAction> actionCol;

    @FXML private Button refreshBtn;
    @FXML private Label summaryLabel;

    final AuditTrailViewModel viewModel = new AuditTrailViewModel();

    @FXML
    private void initialize() {
        setupFilters();
        setupUserSearchbar();
        setupTable();
        setupPagination();
        setupLoadingState();
        setupRefreshButton();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        if (pagination.getCurrentPageIndex() == 0) {
            viewModel.loadAuditList(0);
        } else {
            pagination.setCurrentPageIndex(0);
        }
    }
    @FXML
    public void clearFilters() {
        viewModel.clearFilters();

        if (pagination.getCurrentPageIndex() == 0) {
            viewModel.loadAuditList(0);
        } else {
            pagination.setCurrentPageIndex(0);
        }
    }

    @FXML
    public void applyFilters() {
        if (pagination.getCurrentPageIndex() == 0) {
            viewModel.loadAuditList(0);
        } else {
            pagination.setCurrentPageIndex(0);
        }
    }

    private void setupUserSearchbar() {
        CustomTextField searchField = new CustomTextField();
        searchField.setPromptText("Username");
        searchField.setMaxWidth(Double.MAX_VALUE);

        ImageView searchIcon = new ImageView(
                new Image(Objects.requireNonNull(
                        getClass().getResourceAsStream("/com/enrollmentsystem/assets/icons/search-icon.png")
                ))
        );
        searchIcon.setFitHeight(15);
        searchIcon.setFitWidth(15);
        StackPane iconContainer = new StackPane(searchIcon);
        iconContainer.setPadding(new javafx.geometry.Insets(0, 6, 0, 4));

        searchField.setLeft(iconContainer);

        searchField.textProperty().bindBidirectional(viewModel.usernameFilterProperty());

        userFilterContainer.getChildren().add(searchField);
    }

    private void setupFilters() {
        // "Any" is the empty choice at the top of each list, so picking it clears only that filter
        ObservableList<AuditAction> actions = FXCollections.observableArrayList();
        actions.add(null);
        actions.addAll(AuditAction.values());
        actionSelect.setItems(actions);
        actionSelect.valueProperty().bindBidirectional(viewModel.actionFilterProperty());

        ObservableList<AuditModule> modules = FXCollections.observableArrayList();
        modules.add(null);
        modules.addAll(AuditModule.values());
        moduleSelect.setItems(modules);
        moduleSelect.valueProperty().bindBidirectional(viewModel.moduleFilterProperty());

        actionSelect.setConverter(new StringConverter<AuditAction>() {
            @Override
            public String toString(AuditAction auditAction) {
                return (auditAction == null) ? null : auditAction.getValue();
            }

            @Override
            public AuditAction fromString(String s) {
                return null;
            }
        });
        actionSelect.setCellFactory(list -> dropdownListCell(AuditAction::getValue));
        actionSelect.setButtonCell(dropdownButtonCell(AuditAction::getValue));

        moduleSelect.setConverter(new StringConverter<AuditModule>() {
            @Override
            public String toString(AuditModule auditModule) {
                return (auditModule == null) ? null : auditModule.getDisplayName();
            }

            @Override
            public AuditModule fromString(String s) {
                return null;
            }
        });
        moduleSelect.setCellFactory(list -> dropdownListCell(AuditModule::getDisplayName));
        moduleSelect.setButtonCell(dropdownButtonCell(AuditModule::getDisplayName));

        dateFromPicker.valueProperty().bindBidirectional(viewModel.dateFromFilterProperty());
        dateToPicker.valueProperty().bindBidirectional(viewModel.dateToFilterProperty());

        dateFromPicker.setSkin(new ModernDatePickerSkin(dateFromPicker));
        dateToPicker.setSkin(new ModernDatePickerSkin(dateToPicker));
    }

    // A choice in an open list; the empty choice at the top reads "Any"
    private <T> ListCell<T> dropdownListCell(Function<T, String> labelFor) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText("Any");
                } else {
                    setText(labelFor.apply(item));
                }
            }
        };
    }

    // The closed dropdown; it reads "Any" in gray when nothing is picked
    private <T> ListCell<T> dropdownButtonCell(Function<T, String> labelFor) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("empty-choice");
                if (empty || item == null) {
                    setText("Any");
                    getStyleClass().add("empty-choice");
                } else {
                    setText(labelFor.apply(item));
                }
            }
        };
    }

    private void setupTable() {
        timestampCol.setCellValueFactory(cell -> cell.getValue().timestampProperty());
        userCol.setCellValueFactory(cell -> cell.getValue().usernameProperty());
        descriptionCol.setCellValueFactory(cell -> cell.getValue().descriptionProperty());

        timestampCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(DateFormatter.formatAuditTimestamp(item));
                }
            }
        });

        actionCol.setCellValueFactory(cell -> cell.getValue().actionProperty());
        actionCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(AuditAction auditAction, boolean empty) {
                super.updateItem(auditAction, empty);

                if (empty || auditAction == null) {
                    setText(null);
                } else {
                    setText(auditAction.getValue());
                }
            }
        });

        moduleCol.setCellValueFactory(cell -> cell.getValue().moduleProperty());
        moduleCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(AuditModule module, boolean empty) {
                super.updateItem(module, empty);

                if (empty || module == null) {
                    setText(null);
                } else {
                    setText(module.getDisplayName());
                }
            }
        });

        summaryLabel.textProperty().bind(viewModel.summaryProperty());
        auditTable.setItems(viewModel.getAuditList());
        auditTable.setFocusTraversable(false);
        auditTable.setFocusModel(null);
    }

    private void setupPagination() {
        pagination.pageCountProperty().bind(viewModel.totalPagesProperty());
        PageButtons.hideOnOnePage(pagination);

        pagination.setPageFactory(pageIndex -> {
            viewModel.loadAuditList(pageIndex);
            return auditTable;
        });
    }

    private void setupLoadingState() {
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(50, 50);
        progressIndicator.getStyleClass().add("progress-indicator");

        VBox emptyBox = stateBox("fas-search",
                new Label("No entries match these filters"),
                new Label("Change a filter, or press Clear filters."));

        String failedTitle = "Couldn't load the list.";
        String failedHelp = "Press Refresh to try again.";
        String failedMessage = failedTitle + " " + failedHelp;

        Button tryAgainBtn = new Button("Refresh", new FontIcon("fas-redo"));
        tryAgainBtn.getStyleClass().add("second-btn");
        tryAgainBtn.setOnAction(this::onRefresh);
        VBox failedBox = stateBox("fas-exclamation-circle", new Label(failedTitle), new Label(failedHelp));
        failedBox.getStyleClass().add("failed");
        failedBox.getChildren().add(tryAgainBtn);

        viewModel.loadFailedProperty().addListener((obs, wasFailed, isNowFailed) -> {
            // No scene means the user has already left this screen
            if (isNowFailed && auditTable.getScene() != null) {
                NotificationHelper.showToast(auditTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        auditTable.placeholderProperty().bind(
                Bindings.when(viewModel.loadingProperty())
                        .then((Node) progressIndicator)
                        .otherwise(Bindings.when(viewModel.loadFailedProperty())
                                .then((Node) failedBox)
                                .otherwise((Node) emptyBox))
        );

        // Only one load runs at a time, so an older load can't finish last and replace a newer list
        pagination.disableProperty().bind(viewModel.loadingProperty());
        applyFilterBtn.disableProperty().bind(viewModel.loadingProperty());
        clearFilterBtn.disableProperty().bind(viewModel.loadingProperty());
        refreshBtn.disableProperty().bind(viewModel.loadingProperty());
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
