package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.App;
import com.enrollmentsystem.controllers.shared.PageButtons;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.enrollment.requirements.NoteViewModel;
import com.enrollmentsystem.viewmodels.enrollment.requirements.RequirementsChecklistViewModel;
import com.enrollmentsystem.viewmodels.enrollment.requirements.RequirementsSummaryViewModel;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;
import org.controlsfx.control.textfield.CustomTextField;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class RequirementsController {
    private final RequirementsChecklistViewModel viewModel = new RequirementsChecklistViewModel();
    private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(300));

    @FXML private Label subtitleLabel;
    @FXML private HBox toolbar;
    @FXML private TableView<RequirementsSummaryViewModel> requirementsTable;
    @FXML private TableColumn<RequirementsSummaryViewModel, String> lrnCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, String> lastnameCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, String> firstnameCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, String> middlenameCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, Boolean> beefCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, Boolean> sf9Col;
    @FXML private TableColumn<RequirementsSummaryViewModel, Boolean> psaCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, Boolean> gmcCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, Boolean> auCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, Boolean> formsCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, Boolean> alsCol;
    @FXML private TableColumn<RequirementsSummaryViewModel, Integer> noteCol;

    @FXML private Button refreshBtn;

    @FXML private Pagination pagination;

    @FXML
    public void initialize() {
        subtitleLabel.textProperty().bind(viewModel.subtitleProperty());

        setupSearchBar();
        setupTable();
        setupPagination();
        setupNoteColumn();
        setupRefreshButton();
        setupLoadingState();
        viewModel.setOnError(this::showError);
        viewModel.loadSchoolYear();
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        viewModel.loadSchoolYear();
        if (pagination.getCurrentPageIndex() == 0) {
            viewModel.loadChecklist(0);
        } else {
            pagination.setCurrentPageIndex(0);
        }
    }

    private void setupSearchBar() {
        CustomTextField searchField = new CustomTextField();
        searchField.setPromptText("Search by LRN or name");
        searchField.getStyleClass().add("searchbar");
        searchField.textProperty().bindBidirectional(viewModel.searchValueProperty());

        searchDebounce.setOnFinished(event -> {
            if (pagination.getCurrentPageIndex() == 0) {
                viewModel.loadChecklist(0);
            } else {
                pagination.setCurrentPageIndex(0);
            }

            Platform.runLater(searchField::requestFocus);
        });

        viewModel.searchValueProperty().addListener((obs, oldVal, newVal) -> {
            searchDebounce.playFromStart();
        });

        ImageView searchIcon = new ImageView(
                new Image(Objects.requireNonNull(
                        getClass().getResourceAsStream("/com/enrollmentsystem/assets/icons/search-icon.png")
                ))
        );
        searchIcon.setFitHeight(15);
        searchIcon.setFitWidth(15);
        StackPane iconContainer = new StackPane(searchIcon);
        iconContainer.setPadding(new javafx.geometry.Insets(0, 5, 0, 5));

        searchField.setLeft(iconContainer);

        toolbar.getChildren().add(0, searchField);
    }

    private void setupTable() {
        lrnCol.setCellValueFactory(cell -> cell.getValue().lrnProperty());
        lastnameCol.setCellValueFactory(cell -> cell.getValue().lastNameProperty());
        firstnameCol.setCellValueFactory(cell -> cell.getValue().firstNameProperty());
        middlenameCol.setCellValueFactory(cell -> cell.getValue().middleNameProperty());

        setTickColumnHeader(beefCol, "BEEF", "Enrollment form");
        beefCol.setCellValueFactory(cell -> cell.getValue().beefProperty());
        beefCol.setCellFactory(CheckBoxTableCell.forTableColumn(beefCol));

        setTickColumnHeader(sf9Col, "SF9", "Report card");
        sf9Col.setCellValueFactory(cell -> cell.getValue().sf9Property());
        sf9Col.setCellFactory(CheckBoxTableCell.forTableColumn(sf9Col));

        setTickColumnHeader(psaCol, "PSA", "Birth cert.");
        psaCol.setCellValueFactory(cell -> cell.getValue().psaProperty());
        psaCol.setCellFactory(CheckBoxTableCell.forTableColumn(psaCol));

        setTickColumnHeader(gmcCol, "GMC", "Good moral");
        gmcCol.setCellValueFactory(cell -> cell.getValue().gmcProperty());
        gmcCol.setCellFactory(CheckBoxTableCell.forTableColumn(gmcCol));

        setTickColumnHeader(auCol, "AU", "Affidavit");
        auCol.setCellValueFactory(cell -> cell.getValue().auProperty());
        auCol.setCellFactory(CheckBoxTableCell.forTableColumn(auCol));

        setTickColumnHeader(formsCol, "FORMS", "ALS Form 5");
        formsCol.setCellValueFactory(cell -> cell.getValue().form5Property());
        formsCol.setCellFactory(CheckBoxTableCell.forTableColumn(formsCol));

        setTickColumnHeader(alsCol, "ALS COC", "Completion");
        alsCol.setCellValueFactory(cell -> cell.getValue().alsCocProperty());
        alsCol.setCellFactory(CheckBoxTableCell.forTableColumn(alsCol));

        requirementsTable.setItems(viewModel.getChecklist());
        requirementsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        requirementsTable.setFocusTraversable(false);
        requirementsTable.setFocusModel(null);
    }

    private void setTickColumnHeader(TableColumn<RequirementsSummaryViewModel, Boolean> column, String code, String documentName) {
        Label codeLabel = new Label(code);
        codeLabel.getStyleClass().add("tick-col-code");

        Label nameLabel = new Label(documentName);
        nameLabel.getStyleClass().add("tick-col-name");

        VBox header = new VBox(codeLabel, nameLabel);
        header.getStyleClass().add("tick-col-header");
        header.setAlignment(Pos.CENTER);

        column.setText(code + ", " + documentName);
        column.setGraphic(header);
    }

    private void setupNoteColumn() {
        // The cell follows the count of the row it shows now, also after it is reused for another student
        noteCol.setCellValueFactory(cell -> cell.getValue().noteCountProperty().asObject());
        noteCol.setSortable(false);

        Callback<TableColumn<RequirementsSummaryViewModel, Integer>, TableCell<RequirementsSummaryViewModel, Integer>> cellFactory =
                new Callback<>() {
                    @Override
                    public TableCell<RequirementsSummaryViewModel, Integer> call(final TableColumn<RequirementsSummaryViewModel, Integer> param) {
                        return new TableCell<>() {
                            private final Button notesBtn = new Button();

                            {
                                notesBtn.setGraphic(new FontIcon("fas-comment-alt"));
                                notesBtn.getStyleClass().addAll("second-btn", "small-btn", "notes-btn");
                                notesBtn.setOnAction(event -> {
                                    RequirementsSummaryViewModel req = getTableView().getItems().get(getIndex());
                                    showNotes(req);
                                });
                            }

                            @Override
                            protected void updateItem(Integer count, boolean empty) {
                                super.updateItem(count, empty);
                                if (empty || count == null) {
                                    setGraphic(null);
                                } else {
                                    if (count > 0) {
                                        notesBtn.setText("Notes · " + count + " open");
                                    } else {
                                        notesBtn.setText("Notes");
                                    }
                                    setGraphic(notesBtn);
                                }
                            }
                        };
                    }
                };

        noteCol.setCellFactory(cellFactory);
    }

    private void showNotes(RequirementsSummaryViewModel req) {
        Stage rootWindow = (Stage) requirementsTable.getScene().getWindow();
        Scene rootScene = requirementsTable.getScene();
        String lrn = req.lrnProperty().get();
        String studentName = formatStudentName(
                req.lastNameProperty().get(),
                req.firstNameProperty().get(),
                req.middleNameProperty().get()
        );

        rootScene.setCursor(Cursor.WAIT);

        viewModel.getRequirementNotes(lrn)
                .thenAccept(notes -> {
                    Platform.runLater(() -> {
                        rootScene.setCursor(Cursor.DEFAULT);
                        ViewNavigator.showModal(loadNoteModal(notes, lrn, studentName), rootWindow);
                    });
                })
                .exceptionally(ex -> {
                    System.out.println(ex.getMessage());
                    Platform.runLater(() -> {
                        rootScene.setCursor(Cursor.DEFAULT);
                        NotificationHelper.showToast(rootWindow, "Couldn't load the notes. Try again.", "error");
                    });
                    return null;
                });
    }

    static String formatStudentName(String lastName, String firstName, String middleName) {
        String last = lastName == null ? "" : lastName.trim();
        String first = firstName == null ? "" : firstName.trim();
        String middle = middleName == null ? "" : middleName.trim();

        String given = middle.isEmpty() ? first : first + " " + middle;
        if (last.isEmpty()) {
            return given;
        }
        if (given.isEmpty()) {
            return last;
        }
        return last + ", " + given;
    }

    private void setupPagination() {
        pagination.pageCountProperty().bind(viewModel.totalPagesProperty());
        PageButtons.hideOnOnePage(pagination);

        pagination.setPageFactory(pageIndex -> {
            viewModel.loadChecklist(pageIndex);
            return requirementsTable;
        });
    }

    public Parent loadNoteModal(List<NoteViewModel> notes, String lrn, String studentName) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/enrollment/RequirementNoteModal.fxml"));
            Parent content = loader.load();

            RequirementNoteController controller = loader.getController();
            controller.setNotes(notes, lrn, studentName);
            controller.onOpenNoteCountChanged(newCount -> {
                requirementsTable.getItems().stream()
                        .filter(n -> n.lrnProperty().get().equals(lrn))
                        .findFirst()
                        .ifPresent(req -> req.noteCountProperty().set(newCount));
            });

            content.getStylesheets().add(
                    Objects.requireNonNull(App.class.getResource(
                            "/com/enrollmentsystem/styles/enrollment/requirementnote.css"
                    )).toExternalForm()
            );

            return content;
        } catch (IOException e) {
            System.out.println(e.getMessage());
            return null;
        }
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
        VBox emptyBox = stateBox("fas-search", emptyTitle, emptyText);

        Button tryAgainBtn = new Button("Refresh", new FontIcon("fas-redo"));
        tryAgainBtn.getStyleClass().add("second-btn");
        tryAgainBtn.setOnAction(this::onRefresh);
        VBox failedBox = stateBox("fas-exclamation-circle",
                new Label(failedTitle), new Label(failedHelp));
        failedBox.getStyleClass().add("failed");
        failedBox.getChildren().add(tryAgainBtn);

        viewModel.loadFailedProperty().addListener((obs, wasFailed, isNowFailed) -> {
            if (isNowFailed) showError(failedMessage);
        });

        requirementsTable.placeholderProperty().bind(
                Bindings.when(viewModel.loadingProperty())
                        .then((Node) progressIndicator)
                        .otherwise(Bindings.when(viewModel.loadFailedProperty())
                                .then((Node) failedBox)
                                .otherwise((Node) emptyBox))
        );

        pagination.disableProperty().bind(viewModel.loadingProperty());
    }

    private VBox stateBox(String iconName, Label title, Label text) {
        title.getStyleClass().add("state-title");
        text.getStyleClass().add("state-text");

        VBox box = new VBox(8, new FontIcon(iconName), title, text);
        box.getStyleClass().add("state-box");
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private void showError(String message) {
        // No scene means the user has already left this screen
        if (requirementsTable.getScene() != null) {
            NotificationHelper.showToast(requirementsTable.getScene().getWindow(), message, "error");
        }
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
