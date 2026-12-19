package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.controllers.shared.GroupPicker;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.academic.strand.StrandManagementViewModel;
import com.enrollmentsystem.viewmodels.academic.strand.StrandViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;

public class StrandManagementController {
    @FXML private TableView<StrandViewModel> strandTable;
    @FXML private TableColumn<StrandViewModel, String> strandCodeCol, descriptionCol, trackCodeCol;
    @FXML private TableColumn<StrandViewModel, Void> actionCol;

    @FXML private VBox trackPicker;
    @FXML private Label summaryLabel;
    @FXML private Button refreshBtn;

    final StrandManagementViewModel viewModel = new StrandManagementViewModel();
    private GroupPicker<StrandViewModel> picker;
    private RotateTransition rotateTransition;

    @FXML
    private void initialize() {
        setupTable();
        setupActionColumn();
        setupRefreshButton();
        setupLoadingState();

        viewModel.loadStrands();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        viewModel.loadStrands();
    }

    @FXML
    private void openAddModal() { loadModal(null); }

    private void setupTable() {
        strandCodeCol.setCellValueFactory(cell -> cell.getValue().strandCodeProperty());
        descriptionCol.setCellValueFactory(cell -> cell.getValue().descriptionProperty());
        trackCodeCol.setCellValueFactory(cell -> cell.getValue().trackCodeProperty());

        // Picking a track only narrows the strands already loaded
        picker = new GroupPicker<>(trackPicker, "All tracks", viewModel.getStrands(),
                strand -> strand.trackCodeProperty().get());

        strandTable.setFocusTraversable(false);
        strandTable.setFocusModel(null);
        strandTable.setItems(picker.getShownRows());

        picker.getShownRows().addListener((ListChangeListener<StrandViewModel>) change -> updateSummary());
        updateSummary();
        // After a failed load the list is empty, so the counts would be wrong
        summaryLabel.visibleProperty().bind(viewModel.loadFailedProperty().not());
        trackPicker.visibleProperty().bind(viewModel.loadFailedProperty().not());
    }

    private void updateSummary() {
        summaryLabel.setText(StrandManagementViewModel.summaryFor(picker.getPickedName(), picker.getShownRows().size()));
    }

    // Each row: a small Edit button, then "…" with a menu holding Archive
    private void setupActionColumn() {
        actionCol.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = new Button("Edit", new FontIcon("fas-pen"));
            private final Button moreBtn = new Button("", new FontIcon("fas-ellipsis-h"));
            private final MenuItem archiveItem = new MenuItem("Archive", new FontIcon("fas-archive"));
            private final ContextMenu moreMenu = new ContextMenu(archiveItem);
            private final HBox buttons = new HBox(6, editBtn, moreBtn);

            {
                editBtn.getStyleClass().addAll("second-btn", "small-btn");
                moreBtn.getStyleClass().addAll("second-btn", "small-btn");
                moreBtn.setTooltip(new Tooltip("More actions"));
                moreBtn.setAccessibleText("More actions");
                moreMenu.getStyleClass().add("more-menu");
                buttons.setAlignment(Pos.CENTER_RIGHT);

                editBtn.setOnAction(event -> loadModal(getTableRow().getItem()));
                // The menu's right edge lines up with the button's, so it never hangs off the window's right side
                moreMenu.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_RIGHT);
                moreBtn.setOnAction(event -> {
                    Bounds buttonBounds = moreBtn.localToScreen(moreBtn.getBoundsInLocal());
                    moreMenu.show(moreBtn, buttonBounds.getMaxX(), buttonBounds.getMaxY() + 4);
                });
                archiveItem.setOnAction(event -> handleArchive(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);
                }
            }
        });
    }

    private void loadModal(StrandViewModel strand) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/academic/StrandForm.fxml"));
            Parent modalContent = loader.load();
            Stage owner = (Stage) strandTable.getScene().getWindow();

            StrandFormController controller = loader.getController();
            controller.setOnSaveSuccess(viewModel::loadStrands);
            controller.setEditStrand(strand);

            ViewNavigator.showModal(modalContent, owner);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void handleArchive(StrandViewModel strand) {
        Window currentStage = strandTable.getScene().getWindow();
        String code = strand.strandCodeProperty().get();
        String description = strand.descriptionProperty().get();

        Runnable onConfirmArchive = () -> {
            viewModel.deleteStrand(strand)
                    .thenAccept(success -> {
                        Platform.runLater(() -> {
                            if (success) {
                                NotificationHelper.showToast(currentStage, code + " strand archived.", "success");
                            } else {
                                NotificationHelper.showToast(currentStage,
                                        "Couldn't archive the strand. Try again. If it keeps failing, ask an Administrator.",
                                        "error");
                            }
                        });
                    })
                    .exceptionally(ex -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                        Platform.runLater(() -> {
                            NotificationHelper.showToast(currentStage, cause.getMessage(), "error");
                        });

                        return null;
                    });
        };

        ViewNavigator.showConfirmModal(
                (Stage) currentStage,
                new ModalConfig(
                        "Archive the " + code + " strand?",
                        code + " (" + description + ") will be hidden from the strand lists. "
                                + "Students already enrolled in " + code + " keep it. "
                                + "To bring it back, add a strand with the code " + code + " again.",
                        "Archive",
                        true,
                        onConfirmArchive
                )
        );
    }

    private void setupLoadingState() {
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(50, 50);
        progressIndicator.getStyleClass().add("progress-indicator");

        VBox emptyBox = stateBox("fas-layer-group",
                new Label("No strands yet"), new Label("Press Add strand to add the first one."));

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
            if (isNowFailed && strandTable.getScene() != null) {
                NotificationHelper.showToast(strandTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        strandTable.placeholderProperty().bind(
                Bindings.when(viewModel.loadingProperty())
                        .then((Node) progressIndicator)
                        .otherwise(Bindings.when(viewModel.loadFailedProperty())
                                .then((Node) failedBox)
                                .otherwise((Node) emptyBox))
        );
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

        rotateTransition = new RotateTransition(Duration.seconds(2), refreshIcon);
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
