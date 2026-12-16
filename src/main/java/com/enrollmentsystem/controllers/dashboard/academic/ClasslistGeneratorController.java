package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.viewmodels.academic.classlist.ClasslistGeneratorViewModel;
import com.enrollmentsystem.viewmodels.academic.classlist.ClasslistRecordViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;

public class ClasslistGeneratorController {
    @FXML private ComboBox<Integer> gradeLevelDropdown;
    @FXML private ComboBox<SectionDTO> sectionDropdown;
    @FXML private Button showClasslistBtn, exportBtn, refreshBtn;
    @FXML private Label subtitleLabel, summaryLabel;

    @FXML private TableView<ClasslistRecordViewModel> classlistTable;
    @FXML private TableColumn<ClasslistRecordViewModel, String> lrnCol, lastNameCol, firstNameCol, middleNameCol, sectionCol;
    @FXML private TableColumn<ClasslistRecordViewModel, Integer> gradeLevelCol;

    // Package-private so the screen test can set the state it checks
    final ClasslistGeneratorViewModel viewModel = new ClasslistGeneratorViewModel();

    private RotateTransition rotateTransition;

    @FXML
    public void initialize() {
        setupDropdown();
        setupTable();
        setupLoadingState();
        setupRefreshButton();

        subtitleLabel.textProperty().bind(viewModel.schoolYearProperty());
        summaryLabel.textProperty().bind(viewModel.summaryProperty());

        showClasslistBtn.setGraphic(new FontIcon("fas-search"));

        FontIcon exportIcon = new FontIcon("fas-file-excel");
        exportIcon.setIconSize(13);
        exportBtn.setGraphic(exportIcon);
        exportBtn.disableProperty().bind(
                Bindings.isEmpty(viewModel.getClasslist())
        );
    }

    @FXML
    public void onClear(ActionEvent event) {
        gradeLevelDropdown.getSelectionModel().clearSelection();
        sectionDropdown.getSelectionModel().clearSelection();
        viewModel.clearFields();
    }

    @FXML
    public void onLoad(ActionEvent event) {
        Window currentStage = classlistTable.getScene().getWindow();

        viewModel.loadClasslist()
                .thenAccept(success -> {
                    // A failed load already shows its own message
                    if (success) {
                        Platform.runLater(() -> NotificationHelper.showToast(
                                currentStage,
                                "Classlist loaded successfully!",
                                "success"
                        ));
                    }
                })
                .exceptionally(ex -> {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                    Platform.runLater(() -> {
                        NotificationHelper.showToast(currentStage, cause.getMessage(), "error");
                    });
                    return null;
                });
    }

    @FXML
    public void onExport(ActionEvent event) {
        Window currentStage = classlistTable.getScene().getWindow();
        Scene scene = currentStage.getScene();
        Button btn = (Button) event.getSource();

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Classlist Record");
        fileChooser.setInitialFileName(sectionDropdown.getValue().getSectionName() + " - " + viewModel.schoolYearProperty().get() + ".xlsx");
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
                "Excel Files (*.xlsx)",
                "*.xlsx"
        );

        fileChooser.getExtensionFilters().add(extFilter);

        File selectedFile = fileChooser.showSaveDialog(btn.getScene().getWindow());

        if (selectedFile != null) {
            scene.setCursor(Cursor.WAIT);
            viewModel.exportClasslist(selectedFile)
                    .thenAccept(success -> {
                        Platform.runLater(() -> {
                            if (success) {
                                NotificationHelper.showToast(
                                        currentStage,
                                        "Classlist exported successfully.",
                                        "success"
                                );
                            } else {
                                NotificationHelper.showToast(
                                        currentStage,
                                        "Failed to export classlist.",
                                        "error"
                                );
                            }
                            scene.setCursor(Cursor.DEFAULT);
                        });
                    })
                    .exceptionally(ex -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                        Platform.runLater(() -> {
                            NotificationHelper.showToast(currentStage, cause.getMessage(), "error");
                        });
                        scene.setCursor(Cursor.DEFAULT);
                        return null;
                    });
        }
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        viewModel.refresh();
    }

    public void setupDropdown() {
        gradeLevelDropdown.disableProperty().bind(Bindings.isEmpty(viewModel.getSections()));
        sectionDropdown.setDisable(true);

        gradeLevelDropdown.setItems(FXCollections.observableArrayList(11, 12));
        gradeLevelDropdown.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Integer grade, boolean empty) {
                super.updateItem(grade, empty);
                getStyleClass().remove("empty-choice");

                if (empty || grade == null || grade <= 0) {
                    setText("Choose a grade");
                    getStyleClass().add("empty-choice");
                } else {
                    setText("Grade " + grade);
                }
            }
        });
        gradeLevelDropdown.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Integer grade, boolean empty) {
                super.updateItem(grade, empty);

                if (empty || grade == null) {
                    setText(null);
                } else {
                    setText("Grade " + grade);
                }
            }
        });

        gradeLevelDropdown.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal > 0) {
                viewModel.gradeLevelProperty().set(newVal);

                var filteredSections = viewModel.getSections().stream()
                        .filter(sec -> sec.getSectionName().contains(newVal.toString()))
                        .toList();

                sectionDropdown.setItems(FXCollections.observableArrayList(filteredSections));
                sectionDropdown.setDisable(false);
            } else {
                sectionDropdown.setDisable(true);
                sectionDropdown.getSelectionModel().clearSelection();
            }
        });

        sectionDropdown.setItems(viewModel.getSections());
        sectionDropdown.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(SectionDTO section, boolean empty) {
                super.updateItem(section, empty);
                getStyleClass().remove("empty-choice");

                if (empty || section == null) {
                    setText("Choose a section");
                    getStyleClass().add("empty-choice");
                } else {
                    setText(section.getSectionName());
                }
            }
        });

        sectionDropdown.setConverter(new StringConverter<SectionDTO>() {
            @Override
            public String toString(SectionDTO sectionDTO) {
                return sectionDTO == null ? "" : sectionDTO.getSectionName();
            }

            @Override
            public SectionDTO fromString(String s) {
                return null;
            }
        });

        sectionDropdown.setCellFactory(col -> new ListCell<>() {
            @Override
            protected void updateItem(SectionDTO section, boolean empty) {
                super.updateItem(section, empty);

                if (empty || section == null) {
                    setText(null);
                } else {
                    setText(section.getSectionName());
                }
            }
        });

        sectionDropdown.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                viewModel.sectionIdProperty().set(newVal.getSectionId());
                viewModel.sectionNameProperty().set(newVal.getSectionName());
            }
        });
    }

    public void setupTable() {
        lrnCol.setCellValueFactory(col -> col.getValue().lrnProperty());
        lastNameCol.setCellValueFactory(col -> col.getValue().lastNameProperty());
        firstNameCol.setCellValueFactory(col -> col.getValue().firstNameProperty());
        middleNameCol.setCellValueFactory(col -> col.getValue().middleNameProperty());
        gradeLevelCol.setCellValueFactory(col -> col.getValue().gradeLevelProperty().asObject());
        sectionCol.setCellValueFactory(col -> col.getValue().sectionNameProperty());

        classlistTable.setItems(viewModel.getClasslist());
        classlistTable.setFocusTraversable(false);
        classlistTable.setFocusModel(null);
    }

    private void setupLoadingState() {
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(50, 50);
        progressIndicator.getStyleClass().add("progress-indicator");

        String failedTitle = "Couldn't load the list.";
        String failedHelp = "Press Refresh to try again.";
        String failedMessage = failedTitle + " " + failedHelp;

        // Before a classlist is shown it asks for a choice; after, an empty section says so
        Label emptyTitle = new Label();
        emptyTitle.textProperty().bind(
                Bindings.when(viewModel.summaryProperty().isEmpty())
                        .then("Choose a grade level and a section")
                        .otherwise("No enrolled students in this section yet")
        );
        Label emptyText = new Label();
        emptyText.textProperty().bind(
                Bindings.when(viewModel.summaryProperty().isEmpty())
                        .then("Then press Show classlist.")
                        .otherwise("Students show here once they are enrolled and placed in this section.")
        );
        VBox emptyBox = stateBox("fas-users", emptyTitle, emptyText);

        VBox noSectionsBox = stateBox("fas-exclamation-circle",
                new Label("No sections yet for this school year."),
                new Label("Grade level unlocks once an Admin makes sections in Manage Sections or Run Batch Sectioning."));

        Button tryAgainBtn = new Button("Refresh", new FontIcon("fas-redo"));
        tryAgainBtn.getStyleClass().add("second-btn");
        tryAgainBtn.setOnAction(this::onRefresh);
        VBox failedBox = stateBox("fas-exclamation-circle",
                new Label(failedTitle), new Label(failedHelp));
        failedBox.getStyleClass().add("failed");
        failedBox.getChildren().add(tryAgainBtn);

        viewModel.loadFailedProperty().addListener((obs, wasFailed, isNowFailed) -> {
            // No scene means the user has already left this screen
            if (isNowFailed && classlistTable.getScene() != null) {
                NotificationHelper.showToast(classlistTable.getScene().getWindow(), failedMessage, "error");
            }
        });

        classlistTable.placeholderProperty().bind(
                Bindings.when(viewModel.loadingProperty())
                        .then((Node) progressIndicator)
                        .otherwise(Bindings.when(viewModel.loadFailedProperty())
                                .then((Node) failedBox)
                                .otherwise(Bindings.when(viewModel.noSectionsProperty())
                                        .then((Node) noSectionsBox)
                                        .otherwise((Node) emptyBox)))
        );

        classlistTable.disableProperty().bind(viewModel.loadingProperty());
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
