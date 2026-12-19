package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.academic.track.TrackManagementViewModel;
import com.enrollmentsystem.viewmodels.academic.track.TrackViewModel;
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

public class TrackManagementController {
    @FXML private TableView<TrackViewModel> trackTable;
    @FXML private TableColumn<TrackViewModel, String> codeCol;
    @FXML private TableColumn<TrackViewModel, String> descriptionCol;
    @FXML private TableColumn<TrackViewModel, Void> actionCol;

    @FXML private Label summaryLabel;
    @FXML private Button refreshBtn;

    final TrackManagementViewModel viewModel = new TrackManagementViewModel();
    private RotateTransition rotateTransition;

    @FXML
    private void initialize() {
        setupTable();
        setupActionColumn();
        setupRefreshButton();
        setupLoadingState();

        viewModel.loadTracks();
    }

    @FXML
    private void openAddModal() {
        loadModal(null);
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        viewModel.loadTracks();
    }

    private void setupTable() {
        codeCol.setCellValueFactory(cell -> cell.getValue().trackCodeProperty());
        descriptionCol.setCellValueFactory(cell -> cell.getValue().descriptionProperty());

        trackTable.setFocusTraversable(false);
        trackTable.setFocusModel(null);
        trackTable.setItems(viewModel.getTracks());

        viewModel.getTracks().addListener((ListChangeListener<TrackViewModel>) change -> updateSummary());
        updateSummary();
        // After a failed load the list is empty, so a count would be wrong
        summaryLabel.visibleProperty().bind(viewModel.loadFailedProperty().not());
    }

    // The line above the list, such as "3 tracks"
    private void updateSummary() {
        int count = viewModel.getTracks().size();
        if (count == 1) {
            summaryLabel.setText("1 track");
        } else {
            summaryLabel.setText(count + " tracks");
        }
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

    private void loadModal(TrackViewModel track) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/academic/TrackForm.fxml"));
            Parent modalContent = loader.load();
            Stage owner = (Stage) trackTable.getScene().getWindow();

            TrackFormController controller = loader.getController();
            controller.setOnSaveSuccess(viewModel::loadTracks);
            controller.setEditTrack(track);

            ViewNavigator.showModal(modalContent, owner);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void handleArchive(TrackViewModel track) {
        Window currentStage = trackTable.getScene().getWindow();
        String code = track.trackCodeProperty().get();
        String description = track.descriptionProperty().get();

        Runnable onConfirmArchive = () -> {
            viewModel.deleteTrack(track)
                    .thenAccept(success -> {
                        Platform.runLater(() -> {
                            if (success) {
                                NotificationHelper.showToast(currentStage, code + " track archived.", "success");
                            } else {
                                NotificationHelper.showToast(currentStage,
                                        "Couldn't archive the track. Try again. If it keeps failing, ask an Administrator.",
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
                        "Archive the " + code + " track?",
                        code + " (" + description + ") and its strands will be hidden from the track and strand lists. "
                                + "Students already enrolled keep them. To bring it back, add a track with the code "
                                + code + " again.",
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
                new Label("No tracks yet"), new Label("Press Add track to add the first one."));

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
            if (isNowFailed && trackTable.getScene() != null) {
                NotificationHelper.showToast(trackTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        trackTable.placeholderProperty().bind(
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
