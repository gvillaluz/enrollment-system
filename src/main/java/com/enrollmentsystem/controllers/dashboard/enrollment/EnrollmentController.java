    package com.enrollmentsystem.controllers.dashboard.enrollment;

    import com.enrollmentsystem.App;
    import com.enrollmentsystem.controllers.shared.PageButtons;
    import com.enrollmentsystem.controllers.base.BaseController;
    import com.enrollmentsystem.dtos.EnrollmentFormDTO;
    import com.enrollmentsystem.enums.EnrollmentStatus;
    import com.enrollmentsystem.enums.Semester;
    import com.enrollmentsystem.utils.filters.ModalConfig;
    import com.enrollmentsystem.utils.NotificationHelper;
    import com.enrollmentsystem.utils.ViewNavigator;
    import com.enrollmentsystem.viewmodels.enrollment.addstudent.EnrollmentSummaryViewModel;
    import com.enrollmentsystem.viewmodels.enrollment.addstudent.EnrollmentViewModel;
    import javafx.animation.Animation;
    import javafx.animation.Interpolator;
    import javafx.animation.PauseTransition;
    import javafx.animation.RotateTransition;
    import javafx.application.Platform;
    import javafx.beans.binding.Bindings;
    import javafx.event.ActionEvent;
    import javafx.fxml.FXML;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.Cursor;
    import javafx.scene.Node;
    import javafx.scene.Parent;
    import javafx.scene.Scene;
    import javafx.scene.control.*;
    import javafx.scene.image.Image;
    import javafx.scene.image.ImageView;
    import javafx.scene.layout.HBox;
    import javafx.scene.layout.StackPane;
    import javafx.scene.layout.VBox;
    import javafx.stage.Stage;
    import javafx.stage.Window;
    import javafx.util.Callback;
    import javafx.util.Duration;
    import org.controlsfx.control.textfield.CustomTextField;
    import org.kordamp.ikonli.javafx.FontIcon;

    import java.io.IOException;
    import java.util.Objects;

    public class EnrollmentController {
        @FXML private Label headingLabel, subtitleLabel;
        @FXML private HBox toolbar;
        @FXML private TableView<EnrollmentSummaryViewModel> enrollmentTable;
        @FXML private TableColumn<EnrollmentSummaryViewModel, String> lrnCol, lastnameCol, firstnameCol, middlenameCol, ayCol, trackCol, strandCol, sectionCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Semester> termCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Integer> gradeCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, EnrollmentStatus> statusCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Void> actionCol;

        @FXML private Button refreshBtn, addStudentBtn;

        @FXML private Pagination pagination;

        private final EnrollmentViewModel viewModel = new EnrollmentViewModel();
        private int gradeLevel;
        private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(300));

        @FXML
        public void initialize() {
            this.gradeLevel = BaseController.getCurrentGradeLevel();
            System.out.println("Grade Level: " + gradeLevel);

            headingLabel.textProperty().bind(viewModel.headingProperty());
            subtitleLabel.textProperty().bind(viewModel.subtitleProperty());

            setSearchBar();
            setTableColumns();
            setupActionColumn();
            setupPagination();
            setupLoadingState();
            setupRefreshButton();

            viewModel.setGradeLevel(gradeLevel);

        }

        @FXML
        public void onRefresh(ActionEvent event) {
            if (pagination.getCurrentPageIndex() == 0) {
                viewModel.loadData(0);
            } else {
                pagination.setCurrentPageIndex(0);
            }
        }

        private void setSearchBar() {
            CustomTextField searchField = new CustomTextField();
            searchField.setPromptText("Search by name or LRN");
            searchField.getStyleClass().add("searchbar");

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
            searchField.textProperty().bindBidirectional(viewModel.searchValueProperty());

            searchDebounce.setOnFinished(event -> {
                if (pagination.getCurrentPageIndex() == 0) {
                    viewModel.loadData(0);
                } else {
                    pagination.setCurrentPageIndex(0);
                }

                Platform.runLater(searchField::requestFocus);
            });

            viewModel.searchValueProperty().addListener((obs, oldVal, newVal) -> {
                searchDebounce.playFromStart();
            });

            addStudentBtn.setGraphic(new FontIcon("fas-plus"));
            toolbar.getChildren().add(0, searchField);
        }

        private void setTableColumns() {
            lrnCol.setCellValueFactory(cell -> cell.getValue().lrnProperty());
            lastnameCol.setCellValueFactory(cell -> cell.getValue().lastNameProperty());
            firstnameCol.setCellValueFactory(cell -> cell.getValue().firstNameProperty());
            middlenameCol.setCellValueFactory(cell -> cell.getValue().middleNameProperty());
            ayCol.setCellValueFactory(cell -> cell.getValue().academicYearProperty());
            gradeCol.setCellValueFactory(cell -> cell.getValue().gradeProperty().asObject());
            termCol.setCellValueFactory(cell -> cell.getValue().termProperty());

            termCol.setCellFactory(col -> new TableCell<>() {
                @Override
                protected void updateItem(Semester sem, boolean empty) {
                    super.updateItem(sem, empty);

                    if (empty || sem == null) {
                        setText(null);
                    } else {
                        setText(sem.getSem() + " Sem");
                    }
                }
            });

            trackCol.setCellValueFactory(cell -> cell.getValue().trackProperty());
            strandCol.setCellValueFactory(cell -> cell.getValue().strandProperty());
            sectionCol.setCellFactory(col -> new TableCell<>() {
                @Override
                protected void updateItem(String name, boolean empty) {
                    super.updateItem(name, empty);

                    getStyleClass().remove("unassigned");

                    if (empty) {
                        setText(null);
                    } else if (name == null) {
                        setText("Unassigned");
                        getStyleClass().add("unassigned");
                    } else {
                        setText(name);
                    }
                }
            });
            sectionCol.setCellValueFactory(cell -> cell.getValue().sectionProperty());
            statusCol.setCellValueFactory(cell -> cell.getValue().statusProperty());
            // This list shows only one status, so it is a plain word with no colour
            statusCol.setCellFactory(col -> new TableCell<>() {
                @Override
                protected void updateItem(EnrollmentStatus status, boolean empty) {
                    super.updateItem(status, empty);

                    if (empty || status == null) {
                        setText(null);
                    } else {
                        setText(status.getStatus());
                    }
                }
            });

            enrollmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
            enrollmentTable.setFocusTraversable(false);
            enrollmentTable.setItems(viewModel.getEnrollmentList());
            enrollmentTable.setFocusModel(null);
        }

        private void setupActionColumn() {
            Callback<TableColumn<EnrollmentSummaryViewModel, Void>, TableCell<EnrollmentSummaryViewModel, Void>> cellFactory =
                    new Callback<>() {
                        @Override
                        public TableCell<EnrollmentSummaryViewModel, Void> call(final TableColumn<EnrollmentSummaryViewModel, Void> param) {
                            return new TableCell<>() {
                                private final FontIcon editIcon = new FontIcon("fas-edit");
                                private final FontIcon archiveIcon = new FontIcon("fas-inbox");
                                private final FontIcon dropIcon = new FontIcon("fas-user-minus");
                                private final FontIcon secondSemIcon = new FontIcon("fas-calendar-plus");

                                private final HBox editBox = new HBox(editIcon);
                                private final HBox archiveBox = new HBox(archiveIcon);
                                private final HBox dropBox = new HBox(dropIcon);
                                private final HBox secondSemBox = new HBox(secondSemIcon);
                                private final HBox pane = new HBox(4, editBox, archiveBox, dropBox, secondSemBox);

                                private final Tooltip editTooltip = new Tooltip("Edit");
                                private final Tooltip archiveTooltip = new Tooltip("Archive");
                                private final Tooltip dropTooltip = new Tooltip("Mark as dropped");
                                private final Tooltip secondSemTooltip = new Tooltip("Enroll for 2nd semester");

                                {
                                    editBox.getStyleClass().add("action-button");
                                    archiveBox.getStyleClass().add("action-button");
                                    dropBox.getStyleClass().addAll("action-button", "drop");
                                    secondSemBox.getStyleClass().add("action-button");
                                    pane.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

                                    Tooltip.install(editBox, editTooltip);
                                    Tooltip.install(archiveBox, archiveTooltip);
                                    Tooltip.install(dropBox, dropTooltip);
                                    Tooltip.install(secondSemBox, secondSemTooltip);

                                    editBox.setOnMouseClicked(event -> {
                                        EnrollmentSummaryViewModel student = getTableView().getItems().get(getIndex());
                                        openFromRow(student, false);
                                    });

                                    archiveBox.setOnMouseClicked(event -> {
                                        EnrollmentSummaryViewModel student = getTableView().getItems().get(getIndex());
                                        handleArchive(student);
                                    });

                                    dropBox.setOnMouseClicked(event -> {
                                        EnrollmentSummaryViewModel student = getTableView().getItems().get(getIndex());
                                        handleMarkAsDropped(student);
                                    });

                                    secondSemBox.setOnMouseClicked(event -> {
                                        EnrollmentSummaryViewModel student = getTableView().getItems().get(getIndex());
                                        openFromRow(student, true);
                                    });
                                }

                                @Override
                                protected void updateItem(Void item, boolean empty) {
                                    super.updateItem(item, empty);
                                    if (empty) {
                                        setGraphic(null);
                                    } else {
                                        // Hidden but still taking its space, so the other icons stay lined up
                                        EnrollmentSummaryViewModel student = getTableView().getItems().get(getIndex());
                                        secondSemBox.setVisible(student.termProperty().get() == Semester.FIRST);
                                        setGraphic(pane);
                                    }
                                }
                            };
                        }
                    };

            actionCol.setCellFactory(cellFactory);
        }

        @FXML
        private void addStudent(ActionEvent event) {
            Button btn = (Button) event.getSource();
            Scene rootScene = btn.getScene();
            Stage rootWindow = (Stage) btn.getScene().getWindow();

            rootScene.setCursor(Cursor.WAIT);

            ViewNavigator.showModal(loadModal(null, false), rootWindow);

            rootScene.setCursor(Cursor.DEFAULT);
        }

        // Opens the popup with a row's enrollment, to edit it or to enroll the student for the 2nd semester
        private void openFromRow(EnrollmentSummaryViewModel student, boolean forSecondSemester) {
            Stage rootWindow = (Stage) enrollmentTable.getScene().getWindow();
            Scene rootScene = (Scene) enrollmentTable.getScene();

            rootScene.setCursor(Cursor.WAIT);

            viewModel.getEditData(student.enrollmentIdProperty().get())
                    .thenAccept(dto ->  {
                        Platform.runLater(() -> {
                            rootScene.setCursor(Cursor.DEFAULT);
                            ViewNavigator.showModal(loadModal(dto, forSecondSemester), rootWindow);
                        });
                    })
                    .exceptionally(ex -> {
                        Platform.runLater(() -> {
                            rootScene.setCursor(Cursor.DEFAULT);
                            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                            NotificationHelper.showToast(rootWindow, cause.getMessage(), "error");
                            System.out.println(ex.getMessage());
                        });
                        return null;
                    });
        }

        private void handleArchive(EnrollmentSummaryViewModel enrollment) {
            Window currentStage = enrollmentTable.getScene().getWindow();
            currentStage.getScene().setCursor(Cursor.WAIT);

            Runnable onConfirmDelete = () -> {
                viewModel.archiveEnrollment(enrollment, pagination.getCurrentPageIndex())
                        .thenAccept(success -> {
                            Platform.runLater(() -> {
                                if (success) {
                                    NotificationHelper.showToast(
                                            currentStage,
                                            "Enrollment record successfully archived",
                                            "success"
                                    );
                                } else {
                                    NotificationHelper.showToast(
                                            currentStage,
                                            "Couldn't archive the enrollment. Try again. If it keeps failing, ask an Admin.",
                                            "error"
                                    );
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
                    archiveConfirmConfig(enrollment, onConfirmDelete)
            );

            currentStage.getScene().setCursor(Cursor.DEFAULT);
        }

        static ModalConfig archiveConfirmConfig(EnrollmentSummaryViewModel enrollment, Runnable onConfirm) {
            String name = studentName(enrollment);

            return new ModalConfig(
                    "Archive " + name + "'s enrollment?",
                    enrollmentLabel(name, enrollment) + " will move to Archived Records. Only this enrollment changes.",
                    "Archive",
                    true,
                    onConfirm
            );
        }

        private void handleMarkAsDropped(EnrollmentSummaryViewModel enrollment) {
            Window currentStage = enrollmentTable.getScene().getWindow();

            Runnable onConfirmDrop = () -> {
                viewModel.markAsDropped(enrollment, pagination.getCurrentPageIndex())
                        .thenAccept(success -> {
                            Platform.runLater(() -> {
                                if (success) {
                                    NotificationHelper.showToast(
                                            currentStage,
                                            "Enrollment marked as dropped",
                                            "success"
                                    );
                                } else {
                                    NotificationHelper.showToast(
                                            currentStage,
                                            "Couldn't mark the student as dropped. Try again. If it keeps failing, ask an Admin.",
                                            "error"
                                    );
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
                    dropConfirmConfig(enrollment, onConfirmDrop)
            );
        }

        static ModalConfig dropConfirmConfig(EnrollmentSummaryViewModel enrollment, Runnable onConfirm) {
            String name = studentName(enrollment);

            return new ModalConfig(
                    "Mark " + name + " as dropped?",
                    enrollmentLabel(name, enrollment) + " will be marked Dropped. Only this enrollment changes.",
                    "Mark as dropped",
                    true,
                    onConfirm
            );
        }

        private static String enrollmentLabel(String name, EnrollmentSummaryViewModel enrollment) {
            Semester term = enrollment.termProperty().get();
            String schoolYear = enrollment.academicYearProperty().get();
            if (term == null) {
                return name + "'s enrollment for S.Y. " + schoolYear;
            }
            return name + "'s " + term.getSem() + " semester enrollment for S.Y. " + schoolYear;
        }

        private static String studentName(EnrollmentSummaryViewModel enrollment) {
            return enrollment.firstNameProperty().get() + " " + enrollment.lastNameProperty().get();
        }

        private Parent loadModal(EnrollmentFormDTO dto, boolean forSecondSemester) {
            try {
                FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/enrollmentsystem/views/dashboard/enrollment/EnrollmentForm.fxml"));
                Parent content = loader.load();

                Runnable refreshTable = () -> {
                    Platform.runLater(() -> viewModel.loadData(0));
                };

                EnrollmentFormController controller = loader.getController();
                controller.setOnSaveSuccess(refreshTable);
                if (forSecondSemester) {
                    controller.fillForSecondSemester(dto);
                } else {
                    controller.updateEnrollmentData(dto);
                    controller.applyEditMode();
                }
                controller.setGradeLevel(gradeLevel);

                content.getStylesheets().add(
                        Objects.requireNonNull(App.class.getResource(
                                "/com/enrollmentsystem/styles/enrollment/enrollmentform.css"
                        )).toExternalForm()
                );

                return content;
            } catch (IOException e) {
                System.out.println(e.getMessage());
                return null;
            }
        }

        private void setupPagination() {
            pagination.pageCountProperty().bind(viewModel.totalPagesProperty());
            PageButtons.hideOnOnePage(pagination);

            pagination.setPageFactory(pageIndex -> {
                viewModel.loadData(pageIndex);
                return enrollmentTable;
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
                if (isNowFailed && enrollmentTable.getScene() != null) {
                    NotificationHelper.showToast(enrollmentTable.getScene().getWindow(), failedMessage, "error");
                }
            });

            enrollmentTable.placeholderProperty().bind(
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
            box.setAlignment(javafx.geometry.Pos.CENTER);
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
