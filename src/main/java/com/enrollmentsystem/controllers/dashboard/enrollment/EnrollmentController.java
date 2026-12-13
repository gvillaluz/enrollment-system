    package com.enrollmentsystem.controllers.dashboard.enrollment;

    import com.enrollmentsystem.App;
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
    import javafx.stage.Stage;
    import javafx.stage.Window;
    import javafx.util.Callback;
    import javafx.util.Duration;
    import org.controlsfx.control.textfield.CustomTextField;
    import org.kordamp.ikonli.javafx.FontIcon;

    import java.io.IOException;
    import java.util.Objects;

    public class EnrollmentController {
        @FXML private Label gradeChip, studentCountLabel;
        @FXML private HBox searchbarContainer;
        @FXML private TableView<EnrollmentSummaryViewModel> enrollmentTable;
        @FXML private TableColumn<EnrollmentSummaryViewModel, String> lrnCol, lastnameCol, firstnameCol, middlenameCol, ayCol, trackCol, strandCol, sectionCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Semester> termCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Integer> gradeCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, EnrollmentStatus> statusCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Void> actionCol;

        @FXML private Button refreshBtn;

        @FXML private Pagination pagination;

        private final EnrollmentViewModel viewModel = new EnrollmentViewModel();
        private int gradeLevel;
        private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(300));

        @FXML
        public void initialize() {
            this.gradeLevel = BaseController.getCurrentGradeLevel();
            System.out.println("Grade Level: " + gradeLevel);

            gradeChip.textProperty().bind(viewModel.gradeAndYearProperty());
            studentCountLabel.textProperty().bind(viewModel.studentCountProperty());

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

            Button addStudentBtn = new Button("+ Add student");
            addStudentBtn.getStyleClass().add("addStudentBtn");

            addStudentBtn.setOnAction(this::addStudent);

            searchbarContainer.getChildren().addAll(searchField, addStudentBtn);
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
            statusCol.setCellFactory(col -> new TableCell<>() {
                private final Label badge = new Label();

                {
                    badge.getStyleClass().add("status-badge");
                }

                @Override
                protected void updateItem(EnrollmentStatus status, boolean empty) {
                    super.updateItem(status, empty);

                    if (empty || status == null) {
                        setGraphic(null);
                    } else {
                        badge.setText(status.getStatus());
                        setGraphic(badge);
                    }
                }
            });

            lastnameCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.13));
            firstnameCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.13));
            middlenameCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.11));
            lrnCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.10));
            trackCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.09));
            strandCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.09));
            sectionCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.08));
            statusCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.08));
            ayCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.08));
            gradeCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.06));
            termCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.06));
            actionCol.prefWidthProperty().bind(enrollmentTable.widthProperty().multiply(0.10));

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
                                            "Failed to archive record.",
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
                    new ModalConfig(
                            "Archive",
                            "are you sure you want to archive this record?",
                            onConfirmDelete
                    )
            );

            currentStage.getScene().setCursor(Cursor.DEFAULT);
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
                                            "Failed to mark enrollment as dropped.",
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
                    new ModalConfig(
                            "Mark as Dropped",
                            "Mark this semester's enrollment as dropped?",
                            onConfirmDrop
                    )
            );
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

            pagination.setPageFactory(pageIndex -> {
                viewModel.loadData(pageIndex);
                return enrollmentTable;
            });
        }

        private void setupLoadingState() {
            ProgressIndicator progressIndicator = new ProgressIndicator();
            progressIndicator.setMaxSize(50, 50);
            progressIndicator.getStyleClass().add("progress-indicator");

            String failedMessage = "Couldn't load the list. Press Refresh to try again.";
            Label emptyLabel = new Label();
            emptyLabel.textProperty().bind(
                    Bindings.when(viewModel.loadFailedProperty())
                            .then(failedMessage)
                            .otherwise("No records found.")
            );

            viewModel.loadFailedProperty().addListener((obs, wasFailed, isNowFailed) -> {
                // No scene means the user has already left this screen
                if (isNowFailed && enrollmentTable.getScene() != null) {
                    NotificationHelper.showToast(enrollmentTable.getScene().getWindow(), failedMessage, "error");
                }
            });

            enrollmentTable.placeholderProperty().bind(
                    Bindings.when(viewModel.loadingProperty())
                            .then((Node) progressIndicator)
                            .otherwise((Node) emptyLabel)
            );

            pagination.disableProperty().bind(viewModel.loadingProperty());
        }

        private void setupRefreshButton() {
            FontIcon refreshIcon = new FontIcon("fas-redo");
            refreshIcon.getStyleClass().add("refresh-icon");

            refreshBtn.setGraphic(refreshIcon);
            refreshBtn.setGraphicTextGap(8);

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
