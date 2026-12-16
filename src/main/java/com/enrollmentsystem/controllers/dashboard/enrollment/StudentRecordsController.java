package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.dtos.StrandDTO;
import com.enrollmentsystem.dtos.TrackDTO;
import com.enrollmentsystem.enums.Gender;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.viewmodels.enrollment.student.RecordViewModel;
import com.enrollmentsystem.viewmodels.enrollment.student.StudentRecordViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;

public class StudentRecordsController {
    @FXML private Label subtitleLabel;
    @FXML private TextField lrnField, lastNameField, firstNameField;
    @FXML private ComboBox<StrandDTO> strandDropdown;
    @FXML private ComboBox<TrackDTO> trackDropdown;
    @FXML private ComboBox<SectionDTO> sectionDropdown;
    @FXML private ComboBox<Gender> genderDropdown;
    @FXML private ComboBox<Semester> semesterDropdown;
    @FXML private ComboBox<Integer> gradeDropdown;

    @FXML private GridPane filterPanel;
    @FXML private TextFlow summaryFlow;

    @FXML private TableView<RecordViewModel> recordsTable;
    @FXML private TableColumn<RecordViewModel, String> lrnCol, lastnameCol, firstnameCol, middlenameCol, trackCol, strandCol, sectionCol;
    @FXML private TableColumn<RecordViewModel, Integer> gradeCol;
    @FXML private TableColumn<RecordViewModel, Gender> genderCol;
    @FXML private TableColumn<RecordViewModel, Semester> termCol;

    @FXML private Button filtersBtn, refreshBtn, showRecordsBtn, clearFiltersBtn, exportBtn;

    @FXML private Pagination pagination;

    private final StudentRecordViewModel viewModel = new StudentRecordViewModel();
    private final BooleanProperty isExporting = new SimpleBooleanProperty(false);

    private Label filterCountBadge;
    private FontIcon filtersChevron;

    @FXML
    private void initialize() {
        subtitleLabel.textProperty().bind(viewModel.subtitleProperty());

        setupButtons();
        bindFields();
        setupSummaryLine();
        bindColumns();
        setupPagination();
        setupLoadingState();
        setupRefreshButton();

        viewModel.loadInitialData();
    }

    @FXML
    public void toggleFilters(ActionEvent event) {
        boolean open = !filterPanel.isVisible();
        filterPanel.setVisible(open);
        filterPanel.setManaged(open);
        filtersChevron.setIconLiteral(open ? "fas-chevron-up" : "fas-chevron-down");

        if (open) {
            if (!filtersBtn.getStyleClass().contains("filters-open")) {
                filtersBtn.getStyleClass().add("filters-open");
            }
        } else {
            filtersBtn.getStyleClass().remove("filters-open");
        }
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        if (pagination.getCurrentPageIndex() == 0) {
            viewModel.loadStudentRecords(0);
        } else {
            pagination.setCurrentPageIndex(0);
        }
    }

    @FXML
    public void loadData() {
        if (pagination.getCurrentPageIndex() == 0) {
            viewModel.loadStudentRecords(0);
        } else {
            pagination.setCurrentPageIndex(0);
        }
    }

    @FXML
    public void clearFilter() {
        viewModel.clearFields();

        lrnField.setText(null);
        lastNameField.setText(null);
        firstNameField.setText(null);
        genderDropdown.setValue(null);
        gradeDropdown.setValue(null);
        semesterDropdown.setValue(null);
        trackDropdown.setValue(null);
        strandDropdown.setValue(null);
        sectionDropdown.setValue(null);
    }

    @FXML
    public void onExport(ActionEvent event) {
        Window currentStage = recordsTable.getScene().getWindow();
        Scene scene = currentStage.getScene();

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Student Records");
        fileChooser.setInitialFileName(viewModel.getSuggestedExportFileName());
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files (*.xlsx)", "*.xlsx")
        );

        File selectedFile = fileChooser.showSaveDialog(currentStage);
        if (selectedFile == null) {
            return;
        }

        isExporting.set(true);
        scene.setCursor(Cursor.WAIT);

        viewModel.exportRecords(selectedFile)
                .thenAccept(success -> Platform.runLater(() -> {
                    isExporting.set(false);
                    scene.setCursor(Cursor.DEFAULT);
                    if (success) {
                        NotificationHelper.showToast(
                                currentStage,
                                "Student records exported successfully.",
                                "success"
                        );
                    } else {
                        NotificationHelper.showToast(
                                currentStage,
                                "Couldn't export student records. Try again. If it keeps failing, ask an Admin.",
                                "error"
                        );
                    }
                }))
                .exceptionally(ex -> {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    Platform.runLater(() -> {
                        isExporting.set(false);
                        scene.setCursor(Cursor.DEFAULT);
                        NotificationHelper.showToast(currentStage, cause.getMessage(), "error");
                    });
                    return null;
                });
    }

    private void setupButtons() {
        FontIcon filterIcon = new FontIcon("fas-filter");
        filterIcon.setIconSize(12);

        Label filtersText = new Label("Filters");
        filtersText.getStyleClass().add("filters-btn-text");

        filterCountBadge = new Label();
        filterCountBadge.getStyleClass().add("on-count");
        filterCountBadge.textProperty().bind(
                Bindings.concat(viewModel.activeFilterCountProperty(), " on")
        );
        filterCountBadge.visibleProperty().bind(viewModel.activeFilterCountProperty().greaterThan(0));
        filterCountBadge.managedProperty().bind(viewModel.activeFilterCountProperty().greaterThan(0));

        filtersChevron = new FontIcon("fas-chevron-down");
        filtersChevron.setIconSize(11);

        HBox filtersContent = new HBox(8, filterIcon, filtersText, filterCountBadge, filtersChevron);
        filtersContent.setAlignment(Pos.CENTER);
        filtersBtn.setGraphic(filtersContent);

        showRecordsBtn.setGraphic(new FontIcon("fas-search"));

        FontIcon exportIcon = new FontIcon("fas-file-excel");
        exportIcon.setIconSize(13);
        exportBtn.setGraphic(exportIcon);
        exportBtn.disableProperty().bind(
                viewModel.loadingProperty()
                        .or(isExporting)
                        .or(Bindings.isEmpty(viewModel.getRecords()))
        );
    }

    private void setupSummaryLine() {
        renderSummarySegments();
        viewModel.getSummarySegments().addListener(
                (ListChangeListener<StudentRecordViewModel.SummarySegment>) change -> renderSummarySegments()
        );
    }

    private void renderSummarySegments() {
        summaryFlow.getChildren().clear();
        for (StudentRecordViewModel.SummarySegment segment : viewModel.getSummarySegments()) {
            Text text = new Text(segment.text());
            text.getStyleClass().add(segment.bold() ? "summary-bold" : "summary-text");
            summaryFlow.getChildren().add(text);
        }
    }

    private void bindFields() {
        lrnField.textProperty().bindBidirectional(viewModel.lrnProperty());
        lastNameField.textProperty().bindBidirectional(viewModel.lastNameProperty());
        firstNameField.textProperty().bindBidirectional(viewModel.firstNameProperty());

        genderDropdown.setItems(FXCollections.observableArrayList(Gender.values()));
        genderDropdown.valueProperty().bindBidirectional(viewModel.genderProperty());
        genderDropdown.setCellFactory(lv -> dropdownListCell(Gender::getGender));
        genderDropdown.setButtonCell(dropdownButtonCell(Gender::getGender));

        semesterDropdown.setItems(FXCollections.observableArrayList(Semester.values()));
        semesterDropdown.valueProperty().bindBidirectional(viewModel.semesterProperty());
        semesterDropdown.setCellFactory(lv -> dropdownListCell(Semester::getSem));
        semesterDropdown.setButtonCell(dropdownButtonCell(Semester::getSem));

        gradeDropdown.setItems(FXCollections.observableArrayList(11, 12));
        gradeDropdown.setCellFactory(lv -> dropdownListCell(grade -> "Grade " + grade));
        gradeDropdown.setButtonCell(dropdownButtonCell(grade -> "Grade " + grade));
        gradeDropdown.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                viewModel.gradeLevelProperty().set(newVal);
            } else {
                viewModel.gradeLevelProperty().set(0);
            }
        });

        trackDropdown.setItems(viewModel.getTrackList());
        trackDropdown.setCellFactory(lv -> dropdownListCell(TrackDTO::getTrackCode));
        trackDropdown.setButtonCell(dropdownButtonCell(TrackDTO::getTrackCode));
        trackDropdown.valueProperty().addListener((obs, oldTrack, newTrack) -> {
            if (newTrack != null) {
                viewModel.trackIdProperty().set(newTrack.getTrackId());
                viewModel.trackCodeProperty().set(newTrack.getTrackCode());
            } else {
                viewModel.trackIdProperty().set(0);
                viewModel.trackCodeProperty().set(null);
            }
        });

        strandDropdown.setItems(viewModel.getStrandList());
        strandDropdown.setCellFactory(lv -> dropdownListCell(StrandDTO::getStrandCode));
        strandDropdown.setButtonCell(dropdownButtonCell(StrandDTO::getStrandCode));
        strandDropdown.valueProperty().addListener((obs, oldStrand, newStrand) -> {
            if (newStrand != null) {
                viewModel.strandIdProperty().set(newStrand.getStrandId());
                viewModel.strandCodeProperty().set(newStrand.getStrandCode());
            } else {
                viewModel.strandIdProperty().set(0);
                viewModel.strandCodeProperty().set(null);
            }
        });

        sectionDropdown.setItems(viewModel.getSectionList());
        sectionDropdown.disableProperty().bind(
                Bindings.isEmpty(viewModel.getSectionList())
        );
        sectionDropdown.setCellFactory(lv -> dropdownListCell(SectionDTO::getSectionName));
        sectionDropdown.setButtonCell(dropdownButtonCell(SectionDTO::getSectionName));
        sectionDropdown.valueProperty().addListener((obs, oldSec, newSec) -> {
            if (newSec != null) {
                viewModel.sectionIdProperty().set(newSec.getSectionId());
                viewModel.sectionNameProperty().set(newSec.getSectionName());
            } else {
                viewModel.sectionIdProperty().set(0);
                viewModel.sectionNameProperty().set(null);
            }
        });
    }

    private <T> ListCell<T> dropdownListCell(java.util.function.Function<T, String> labelFor) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(labelFor.apply(item));
                }
            }
        };
    }

    private <T> ListCell<T> dropdownButtonCell(java.util.function.Function<T, String> labelFor) {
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

    private void bindColumns() {
        lrnCol.setCellValueFactory(cell -> cell.getValue().lrnProperty());
        lastnameCol.setCellValueFactory(cell -> cell.getValue().lastNameProperty());
        firstnameCol.setCellValueFactory(cell -> cell.getValue().firstNameProperty());
        middlenameCol.setCellValueFactory(cell -> cell.getValue().middleNameProperty());
        genderCol.setCellValueFactory(cell -> cell.getValue().genderProperty());
        genderCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Gender gender, boolean empty) {
                super.updateItem(gender, empty);

                if (empty || gender == null) {
                    setText(null);
                } else {
                    setText(gender.getGender());
                }
            }
        });
        gradeCol.setCellValueFactory(cell -> cell.getValue().gradeLevelProperty().asObject());
        termCol.setCellValueFactory(cell -> cell.getValue().semesterProperty());
        termCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Semester semester, boolean empty) {
                super.updateItem(semester, empty);

                if (empty || semester == null) {
                    setText(null);
                } else {
                    setText(semester.getSem());
                }
            }
        });
        trackCol.setCellValueFactory(cell -> cell.getValue().trackCodeProperty());
        strandCol.setCellValueFactory(cell -> cell.getValue().strandCodeProperty());
        sectionCol.setCellValueFactory(cell -> cell.getValue().sectionNameProperty());
        sectionCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                getStyleClass().remove("unassigned");

                if (empty) {
                    setText(null);
                } else if (name == null || name.isBlank()) {
                    setText("Unassigned");
                    getStyleClass().add("unassigned");
                } else {
                    setText(name);
                }
            }
        });

        recordsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        recordsTable.setItems(viewModel.getRecords());
        recordsTable.setFocusModel(null);
        recordsTable.setFocusTraversable(false);
    }

    private void setupPagination() {
        pagination.pageCountProperty().bind(viewModel.totalPagesProperty());

        pagination.setPageFactory(pageIndex -> {
            viewModel.loadStudentRecords(pageIndex);
            return recordsTable;
        });
    }

    private void setupLoadingState() {
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(50, 50);
        progressIndicator.getStyleClass().add("progress-indicator");

        String failedTitle = "Couldn't load the list.";
        String failedHelp = "Press Refresh to try again.";
        String failedMessage = failedTitle + " " + failedHelp;

        Label emptyTitle = new Label();
        emptyTitle.textProperty().bind(viewModel.emptyTitleProperty());
        Label emptyText = new Label();
        emptyText.textProperty().bind(viewModel.emptyTextProperty());
        VBox emptyBox = stateBox("fas-users", emptyTitle, emptyText);

        Button tryAgainBtn = new Button("Refresh", new FontIcon("fas-redo"));
        tryAgainBtn.getStyleClass().add("second-btn");
        tryAgainBtn.setOnAction(this::onRefresh);
        VBox failedBox = stateBox("fas-exclamation-circle",
                new Label(failedTitle), new Label(failedHelp));
        failedBox.getStyleClass().add("failed");
        failedBox.getChildren().add(tryAgainBtn);

        viewModel.loadFailedProperty().addListener((obs, wasFailed, isNowFailed) -> {
            // No scene means the user has already left this screen
            if (isNowFailed && recordsTable.getScene() != null) {
                NotificationHelper.showToast(recordsTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        recordsTable.placeholderProperty().bind(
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

        VBox box = new VBox(8, new FontIcon(iconName), title, text);
        box.getStyleClass().add("state-box");
        box.setAlignment(Pos.CENTER);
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
