package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.controllers.shared.GroupPicker;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.academic.section.SectionManagementViewModel;
import com.enrollmentsystem.viewmodels.academic.section.SectionViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;

public class SectionManagementController {
    final SectionManagementViewModel viewModel = new SectionManagementViewModel();

    @FXML TableView<SectionViewModel> sectionsTable;
    @FXML TableColumn<SectionViewModel, String> nameCol, strandCol, roomCol;
    @FXML TableColumn<SectionViewModel, Void> actionCol;

    @FXML private VBox strandPicker;
    @FXML private Label subtitleLabel, summaryLabel;
    @FXML private Button refreshBtn;

    private static final String SUBTITLE = "Sections are made by Run Batch Sectioning. "
            + "Here you rename a section, change its strand or set its room.";

    private GroupPicker<SectionViewModel> picker;
    private RotateTransition rotateTransition;

    @FXML
    private void initialize() {
        setupTable();
        setupActionColumn();
        setupLoadingState();
        setupRefreshButton();

        viewModel.loadSections();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        viewModel.loadSections();
    }

    private void setupTable() {
        nameCol.setCellValueFactory(cell -> cell.getValue().sectionNameProperty());
        strandCol.setCellValueFactory(cell -> cell.getValue().strandCodeProperty());
        roomCol.setCellValueFactory(cell -> cell.getValue().roomAssignmentProperty());

        // A room still TBA is shown gray, like other missing values
        roomCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String room, boolean empty) {
                super.updateItem(room, empty);
                getStyleClass().remove("unassigned");
                if (empty) {
                    setText(null);
                } else {
                    setText(room);
                    if ("TBA".equals(room)) {
                        getStyleClass().add("unassigned");
                    }
                }
            }
        });

        // Picking a strand only narrows the sections already loaded
        picker = new GroupPicker<>(strandPicker, "All strands", viewModel.getSections(),
                section -> section.strandCodeProperty().get());

        sectionsTable.setFocusTraversable(false);
        sectionsTable.setFocusModel(null);
        sectionsTable.setItems(picker.getShownRows());

        picker.getShownRows().addListener((ListChangeListener<SectionViewModel>) change -> updateSummary());
        viewModel.getSections().addListener((ListChangeListener<SectionViewModel>) change -> updateSubtitle());
        updateSummary();
        updateSubtitle();
        // After a failed load the list is empty, so the counts would be wrong
        summaryLabel.visibleProperty().bind(viewModel.loadFailedProperty().not());
        strandPicker.visibleProperty().bind(viewModel.loadFailedProperty().not());
    }

    private void updateSummary() {
        summaryLabel.setText(SectionManagementViewModel.summaryFor(picker.getPickedName(), picker.getShownRows()));
    }

    // Every section is in the open school year, so the line under the title names it once
    private void updateSubtitle() {
        if (viewModel.getSections().isEmpty()) {
            subtitleLabel.setText(SUBTITLE);
        } else {
            subtitleLabel.setText(viewModel.getSections().get(0).schoolYearProperty().get() + " · " + SUBTITLE);
        }
    }

    // Each row: a small Edit button. Sections can't be archived, so there is no "…" menu.
    private void setupActionColumn() {
        actionCol.setCellFactory(column -> new TableCell<>() {
            private final Button editBtn = new Button("Edit", new FontIcon("fas-pen"));

            {
                editBtn.getStyleClass().addAll("second-btn", "small-btn");
                editBtn.setOnAction(event -> loadModal(getTableRow().getItem()));
                setAlignment(Pos.CENTER_RIGHT);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(editBtn);
                }
            }
        });
    }

    private void loadModal(SectionViewModel section) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/academic/SectionForm.fxml"));
            Parent modalContent = loader.load();
            Stage owner = (Stage) sectionsTable.getScene().getWindow();

            SectionFormController controller = loader.getController();
            controller.setOnSaveSuccess(viewModel::loadSections);
            controller.setOriginalSection(section);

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
                new Label("No sections yet"), new Label("Run Batch Sectioning makes this year's sections."));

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
            if (isNowFailed && sectionsTable.getScene() != null) {
                NotificationHelper.showToast(sectionsTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        sectionsTable.placeholderProperty().bind(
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
