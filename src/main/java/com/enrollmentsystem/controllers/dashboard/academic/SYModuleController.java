package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.enums.SchoolYearStatus;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.viewmodels.academic.schoolyear.SchoolYearModuleViewModel;
import com.enrollmentsystem.viewmodels.academic.schoolyear.SchoolYearViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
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

public class SYModuleController {
    final SchoolYearModuleViewModel viewModel = new SchoolYearModuleViewModel();

    @FXML private TableView<SchoolYearViewModel> schoolYearTable;
    @FXML private TableColumn<SchoolYearViewModel, String> academicYearCol;
    @FXML private TableColumn<SchoolYearViewModel, SchoolYearStatus> statusCol, actionCol;

    @FXML private Label summaryLabel;
    @FXML private Button refreshBtn;

    private RotateTransition rotateTransition;

    @FXML
    private void initialize() {
        setupTable();
        setupStatusColumn();
        setupActionColumn();
        setupLoadingState();
        setupRefreshButton();

        viewModel.loadSchoolYears();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        viewModel.loadSchoolYears();
    }

    @FXML
    public void openAddModal() {
        loadModal(null);
    }

    private void setupTable() {
        academicYearCol.setCellValueFactory(cell -> cell.getValue().academicYearProperty());

        schoolYearTable.setFocusModel(null);
        schoolYearTable.setFocusTraversable(false);
        // Newest school year first
        schoolYearTable.setItems(viewModel.getSchoolYears().sorted((first, second) ->
                Integer.compare(second.startYearProperty().get(), first.startYearProperty().get())));

        viewModel.getSchoolYears().addListener((ListChangeListener<SchoolYearViewModel>) change -> updateSummary());
        updateSummary();
        // After a failed load the list is empty, so a count would be wrong
        summaryLabel.visibleProperty().bind(viewModel.loadFailedProperty().not());
    }

    // The line above the list, such as "3 school years"
    private void updateSummary() {
        int count = viewModel.getSchoolYears().size();
        if (count == 1) {
            summaryLabel.setText("1 school year");
        } else {
            summaryLabel.setText(count + " school years");
        }
    }

    // Open has a green square and green word. Closed is plain text.
    private void setupStatusColumn() {
        statusCol.setCellValueFactory(cell -> cell.getValue().statusProperty());
        statusCol.setCellFactory(column -> new TableCell<>() {
            private final Region square = new Region();
            private final Label openLabel = new Label("Open", square);

            {
                square.getStyleClass().add("status-square");
                openLabel.getStyleClass().addAll("status-badge", "good");
            }

            @Override
            protected void updateItem(SchoolYearStatus status, boolean empty) {
                super.updateItem(status, empty);
                setText(null);
                setGraphic(null);

                if (!empty && status == SchoolYearStatus.OPEN) {
                    setGraphic(openLabel);
                } else if (!empty) {
                    setText("Closed");
                }
            }
        });
    }

    // Each row: a small Edit button. A closed year also has "…" with a menu to make it the open year.
    private void setupActionColumn() {
        actionCol.setCellValueFactory(cell -> cell.getValue().statusProperty());
        actionCol.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = new Button("Edit", new FontIcon("fas-pen"));
            private final Button moreBtn = new Button("", new FontIcon("fas-ellipsis-h"));
            private final MenuItem openItem = new MenuItem("Make this the open year", new FontIcon("fas-play-circle"));
            private final ContextMenu moreMenu = new ContextMenu(openItem);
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
                openItem.setOnAction(event -> askBeforeOpening(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(SchoolYearStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    // Hidden, not removed, so every Edit button stays in one line
                    moreBtn.setVisible(status == SchoolYearStatus.CLOSED);
                    setGraphic(buttons);
                }
            }
        });
    }

    private void askBeforeOpening(SchoolYearViewModel schoolYear) {
        String name = schoolYear.academicYearProperty().get();

        ViewNavigator.showConfirmModal(
                (Stage) schoolYearTable.getScene().getWindow(),
                new ModalConfig(
                        "Make " + name + " the open year?",
                        SYFormController.openYearChangeMessage(viewModel.getOpenYear(), name),
                        "Make it the open year",
                        true,
                        () -> openSchoolYear(schoolYear)
                )
        );
    }

    private void openSchoolYear(SchoolYearViewModel schoolYear) {
        Window currentStage = schoolYearTable.getScene().getWindow();

        viewModel.openSchoolYear(schoolYear)
                .thenAccept(success -> {
                    Platform.runLater(() -> {
                        NotificationHelper.showToast(currentStage, schoolYear.academicYearProperty().get() + " is now the open year.", "success");
                    });
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        NotificationHelper.showToast(currentStage, cause.getMessage(), "error");
                    });
                    return null;
                });
    }

    private void loadModal(SchoolYearViewModel schoolYear) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/academic/SchoolYearForm.fxml"));
            Parent modalContent = loader.load();
            Stage owner = (Stage) schoolYearTable.getScene().getWindow();

            SYFormController controller = loader.getController();
            controller.setOnSaveSuccess(viewModel::loadSchoolYears);
            controller.setOpenYear(viewModel.getOpenYear());
            controller.setOriginalSy(schoolYear);

            ViewNavigator.showModal(modalContent, owner);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void setupLoadingState() {
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(50, 50);
        progressIndicator.getStyleClass().add("progress-indicator");

        VBox emptyBox = stateBox("fas-layer-group",
                new Label("No school years yet"), new Label("Press Add school year to add the first one."));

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
            if (isNowFailed && schoolYearTable.getScene() != null) {
                NotificationHelper.showToast(schoolYearTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        schoolYearTable.placeholderProperty().bind(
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
