package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.controllers.shared.PageButtons;
import com.enrollmentsystem.dtos.SchoolYearDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.viewmodels.admin.archive.ArchiveRecordsViewModel;
import com.enrollmentsystem.viewmodels.admin.archive.ArchiveViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;

public class ArchiveController {
    private static final String DROPPED_LINE =
            "Enrollments for the semester a student left school. Restore one if it was marked as dropped by mistake.";
    private static final String ARCHIVED_LINE =
            "Enrollments put away because they were entered by mistake or twice. Restore one if it was archived by mistake.";

    @FXML private ToggleGroup tabGroup;
    @FXML private ToggleButton droppedTab, archivedTab;
    @FXML private Label tabLine;
    @FXML private TextField searchField;

    @FXML private TableView<ArchiveViewModel> archiveTable;
    @FXML private TableColumn<ArchiveViewModel, String> lrnCol, nameCol, schoolYearCol, trackCol, strandCol;
    @FXML private TableColumn<ArchiveViewModel, Semester> semesterCol;
    @FXML private TableColumn<ArchiveViewModel, Integer> gradeCol;
    @FXML private TableColumn<ArchiveViewModel, Void> actionCol;

    @FXML private ComboBox<SchoolYearDTO> schoolYearSelect;
    @FXML private ComboBox<Integer> gradeLevelSelect;
    @FXML private Pagination pagination;

    @FXML private Button refreshBtn;

    private final ArchiveRecordsViewModel viewModel = new ArchiveRecordsViewModel();
    private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(300));

    @FXML
    private void initialize() {
        setupTabs();
        setupTable();
        setupActionColumn();
        setupSearchField();
        setupDropdownSelect();
        setupPagination();
        setupLoadingState();
        setupRefreshButton();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        // Empty means the school years failed to load when the screen opened
        if (viewModel.getSchoolYearList().isEmpty()) {
            viewModel.loadSchoolYears();
        }

        loadFirstPage();
    }

    private void loadFirstPage() {
        if (pagination.getCurrentPageIndex() == 0) {
            viewModel.loadArchives(0);
        } else {
            pagination.setCurrentPageIndex(0);
        }
    }

    // Dropped and Archived tabs, each with its count. Dropped is picked when the screen opens.
    private void setupTabs() {
        // After a failed load the counts would be wrong, so only the names show
        droppedTab.textProperty().bind(Bindings.when(viewModel.loadFailedProperty())
                .then("Dropped")
                .otherwise(Bindings.concat("Dropped · ", viewModel.droppedCountProperty())));
        archivedTab.textProperty().bind(Bindings.when(viewModel.loadFailedProperty())
                .then("Archived")
                .otherwise(Bindings.concat("Archived · ", viewModel.archivedCountProperty())));
        tabLine.setText(DROPPED_LINE);

        tabGroup.selectedToggleProperty().addListener((obs, oldTab, newTab) -> {
            // Clicking the picked tab again would leave no tab picked
            if (newTab == null) {
                oldTab.setSelected(true);
                return;
            }

            EnrollmentStatus picked = EnrollmentStatus.DROPPED;
            String line = DROPPED_LINE;
            if (newTab == archivedTab) {
                picked = EnrollmentStatus.ARCHIVED;
                line = ARCHIVED_LINE;
            }

            // Picking the tab back after the click above changes nothing
            if (picked == viewModel.statusProperty().get()) {
                return;
            }

            viewModel.statusProperty().set(picked);
            tabLine.setText(line);
            loadFirstPage();
        });
    }

    private void setupSearchField() {
        searchField.textProperty().bindBidirectional(viewModel.searchValueProperty());
        searchDebounce.setOnFinished(event -> {
            loadFirstPage();
            Platform.runLater(searchField::requestFocus);
        });

        viewModel.searchValueProperty().addListener((obs, oldVal, newVal) -> {
            searchDebounce.playFromStart();
        });
    }

    private void setupTable() {
        lrnCol.setCellValueFactory(cell -> cell.getValue().lrnProperty());
        nameCol.setCellValueFactory(cell -> new SimpleStringProperty(nameInList(cell.getValue())));
        schoolYearCol.setCellValueFactory(cell -> cell.getValue().schoolYearProperty());
        gradeCol.setCellValueFactory(cell -> cell.getValue().gradeLevelProperty().asObject());
        semesterCol.setCellValueFactory(cell -> cell.getValue().semesterProperty());
        trackCol.setCellValueFactory(cell -> cell.getValue().trackCodeProperty());
        strandCol.setCellValueFactory(cell -> cell.getValue().strandCodeProperty());

        semesterCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Semester sem, boolean empty) {
                super.updateItem(sem, empty);

                if (empty || sem == null) {
                    setText(null);
                } else {
                    setText(sem.getSem());
                }
            }
        });

        archiveTable.setFocusTraversable(false);
        archiveTable.setFocusModel(null);
        archiveTable.setItems(viewModel.getArchiveRecords());
    }

    // Such as "Dela Cruz, Juan Santos"
    private String nameInList(ArchiveViewModel record) {
        String name = record.lastNameProperty().get() + ", " + record.firstNameProperty().get();
        String middleName = record.middleNameProperty().get();
        if (middleName != null && !middleName.isBlank()) {
            name = name + " " + middleName;
        }
        return name;
    }

    // Such as "Juan Dela Cruz"
    private static String fullName(ArchiveViewModel record) {
        return record.firstNameProperty().get() + " " + record.lastNameProperty().get();
    }

    // Such as "Grade 11, 1st semester enrollment for S.Y. 2025-2026"
    private static String enrollmentText(ArchiveViewModel record) {
        return "Grade " + record.gradeLevelProperty().get() + ", "
                + record.semesterProperty().get().getSem() + " semester enrollment for S.Y. "
                + record.schoolYearProperty().get();
    }

    // Each row: a small Restore button. Archived rows also have "…" with Delete for good.
    private void setupActionColumn() {
        actionCol.setCellFactory(column -> new TableCell<>() {
            private final Button restoreBtn = new Button("Restore", new FontIcon("fas-undo"));
            private final Button moreBtn = new Button("", new FontIcon("fas-ellipsis-h"));
            private final MenuItem deleteItem = new MenuItem("Delete for good", new FontIcon("fas-trash"));
            private final ContextMenu moreMenu = new ContextMenu(deleteItem);
            private final HBox buttons = new HBox(6, restoreBtn, moreBtn);

            {
                restoreBtn.getStyleClass().addAll("second-btn", "small-btn");
                moreBtn.getStyleClass().addAll("second-btn", "small-btn");
                moreBtn.setTooltip(new Tooltip("More actions"));
                moreBtn.setAccessibleText("More actions");
                moreMenu.getStyleClass().add("more-menu");
                deleteItem.getStyleClass().add("serious-item");
                buttons.setAlignment(Pos.CENTER_RIGHT);

                restoreBtn.setOnAction(event -> handleRestore(getTableRow().getItem()));
                // The menu's right edge lines up with the button's, so it never hangs off the window's right side
                moreMenu.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_RIGHT);
                moreBtn.setOnAction(event -> {
                    Bounds buttonBounds = moreBtn.localToScreen(moreBtn.getBoundsInLocal());
                    moreMenu.show(moreBtn, buttonBounds.getMaxX(), buttonBounds.getMaxY() + 4);
                });
                deleteItem.setOnAction(event -> handleDelete(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    // Dropped records can never be deleted, so "…" is only shown for Archived ones.
                    // Hidden, not removed, so every Restore button stays in one line.
                    ArchiveViewModel record = getTableView().getItems().get(getIndex());
                    moreBtn.setVisible(record.statusProperty().get() == EnrollmentStatus.ARCHIVED);
                    setGraphic(buttons);
                }
            }
        });
    }

    private void setupDropdownSelect() {
        schoolYearSelect.setItems(viewModel.getSchoolYearList());
        schoolYearSelect.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(SchoolYearDTO sy, boolean empty) {
                super.updateItem(sy, empty);

                // Nothing picked yet means every school year
                if (empty || sy == null) {
                    setText("All school years");
                } else {
                    setText(schoolYearText(sy));
                }
            }
        });

        schoolYearSelect.setConverter(new StringConverter<SchoolYearDTO>() {
            @Override
            public String toString(SchoolYearDTO schoolYearDTO) {
                return (schoolYearDTO == null) ? "" : schoolYearText(schoolYearDTO);
            }

            @Override
            public SchoolYearDTO fromString(String s) {
                return null;
            }
        });

        schoolYearSelect.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                viewModel.schoolYearIdProperty().set(newVal.getSchoolYearId());
                loadFirstPage();
            }
        });

        gradeLevelSelect.setItems(FXCollections.observableArrayList(0, 11, 12));
        gradeLevelSelect.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Integer value, boolean empty) {
                super.updateItem(value, empty);
                setText(gradeText(value));
            }
        });
        gradeLevelSelect.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer value) {
                return gradeText(value);
            }

            @Override
            public Integer fromString(String string) {
                return null;
            }
        });

        gradeLevelSelect.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                viewModel.gradeLevelProperty().set(newVal);
                loadFirstPage();
            }
        });
    }

    private String schoolYearText(SchoolYearDTO schoolYear) {
        if (schoolYear.getSchoolYearId() == 0) return "All school years";
        return schoolYear.getStartYear() + "-" + schoolYear.getEndYear();
    }

    // 0 or nothing picked means every grade
    private String gradeText(Integer value) {
        if (value == null || value == 0) return "All grades";
        return "Grade " + value;
    }

    private void handleRestore(ArchiveViewModel record) {
        Window currentStage = archiveTable.getScene().getWindow();

        Runnable onConfirmAction = () -> {
            currentStage.getScene().setCursor(Cursor.WAIT);
            viewModel.restoreRecord(record.enrollmentIdProperty().get(), record.lrnProperty().get())
                    .thenAccept(success -> {
                        Platform.runLater(() -> {
                            currentStage.getScene().setCursor(Cursor.DEFAULT);
                            if (success) {
                                viewModel.loadArchives(pagination.getCurrentPageIndex());

                                NotificationHelper.showToast(
                                        currentStage,
                                        "Enrollment record successfully restored",
                                        "success"
                                );
                            } else {
                                NotificationHelper.showToast(
                                        currentStage,
                                        "Failed to restore record.",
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

        ViewNavigator.showConfirmModal((Stage) currentStage, restoreConfirmConfig(record, onConfirmAction));
    }

    private void handleDelete(ArchiveViewModel record) {
        Window currentStage = archiveTable.getScene().getWindow();

        Runnable onConfirmAction = () -> {
            currentStage.getScene().setCursor(Cursor.WAIT);
            viewModel.permanentDeleteRecord(record.enrollmentIdProperty().get(), record.lrnProperty().get())
                    .thenAccept(success -> {
                        Platform.runLater(() -> {
                            currentStage.getScene().setCursor(Cursor.DEFAULT);
                            if (success) {
                                viewModel.loadArchives(pagination.getCurrentPageIndex());

                                NotificationHelper.showToast(
                                        currentStage,
                                        "Enrollment record successfully deleted",
                                        "success"
                                );
                            } else {
                                NotificationHelper.showToast(
                                        currentStage,
                                        "Failed to delete record.",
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

        ViewNavigator.showConfirmModal((Stage) currentStage, deleteConfirmConfig(record, onConfirmAction));
    }

    static ModalConfig restoreConfirmConfig(ArchiveViewModel record, Runnable onConfirm) {
        String name = fullName(record);
        String message = name + "'s " + enrollmentText(record) + " goes back to Enrolled.";
        if (record.statusProperty().get() == EnrollmentStatus.DROPPED) {
            message = message + " It no longer counts as dropped.";
        }

        return new ModalConfig("Restore " + name + "'s enrollment?", message, "Restore", false, onConfirm);
    }

    static ModalConfig deleteConfirmConfig(ArchiveViewModel record, Runnable onConfirm) {
        String name = fullName(record);

        return new ModalConfig(
                "Delete " + name + "'s enrollment for good?",
                "This archived " + enrollmentText(record) + " is removed and can't be restored. "
                        + name + "'s student record and other enrollments stay.",
                "Delete for good",
                true,
                onConfirm
        );
    }

    private void setupPagination() {
        pagination.pageCountProperty().bind(viewModel.totalPagesProperty());
        PageButtons.hideOnOnePage(pagination);

        pagination.setPageFactory(pageIndex -> {
            viewModel.loadArchives(pageIndex);
            return archiveTable;
        });
    }

    private void setupLoadingState() {
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(50, 50);
        progressIndicator.getStyleClass().add("progress-indicator");

        VBox emptyBox = stateBox("fas-archive",
                new Label("No records found."), new Label("Try another name, school year or grade."));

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
            if (isNowFailed && archiveTable.getScene() != null) {
                NotificationHelper.showToast(archiveTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        archiveTable.placeholderProperty().bind(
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
