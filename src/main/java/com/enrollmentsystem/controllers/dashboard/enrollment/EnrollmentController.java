    package com.enrollmentsystem.controllers.dashboard.enrollment;

    import com.enrollmentsystem.App;
    import com.enrollmentsystem.controllers.base.BaseController;
    import com.enrollmentsystem.dtos.EnrollmentFormDTO;
    import com.enrollmentsystem.dtos.SectionDTO;
    import com.enrollmentsystem.dtos.StrandDTO;
    import com.enrollmentsystem.dtos.TrackDTO;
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
    import javafx.collections.FXCollections;
    import javafx.event.ActionEvent;
    import javafx.fxml.FXML;
    import javafx.fxml.FXMLLoader;
    import javafx.geometry.Bounds;
    import javafx.geometry.Pos;
    import javafx.scene.Cursor;
    import javafx.scene.Node;
    import javafx.scene.Parent;
    import javafx.scene.Scene;
    import javafx.scene.control.*;
    import javafx.scene.image.Image;
    import javafx.scene.image.ImageView;
    import javafx.scene.layout.GridPane;
    import javafx.scene.layout.HBox;
    import javafx.scene.layout.Region;
    import javafx.scene.layout.StackPane;
    import javafx.scene.layout.VBox;
    import javafx.stage.PopupWindow;
    import javafx.stage.Stage;
    import javafx.stage.Window;
    import javafx.util.Duration;
    import org.controlsfx.control.textfield.CustomTextField;
    import org.kordamp.ikonli.javafx.FontIcon;

    import java.io.IOException;
    import java.util.Objects;
    import java.util.function.Function;

    public class EnrollmentController {
        @FXML private Label headingLabel, subtitleLabel;
        @FXML private HBox toolbar;
        @FXML private TableView<EnrollmentSummaryViewModel> enrollmentTable;
        @FXML private TableColumn<EnrollmentSummaryViewModel, String> lrnCol, lastnameCol, firstnameCol, middlenameCol, ayCol, trackCol, strandCol, sectionCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Semester> termCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Integer> gradeCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, EnrollmentStatus> statusCol;
        @FXML private TableColumn<EnrollmentSummaryViewModel, Void> actionCol;

        @FXML private Button filtersBtn, refreshBtn, addStudentBtn;

        @FXML private GridPane filterPanel;
        @FXML private ComboBox<Semester> semesterDropdown;
        @FXML private ComboBox<TrackDTO> trackDropdown;
        @FXML private ComboBox<StrandDTO> strandDropdown;
        @FXML private ComboBox<SectionDTO> sectionDropdown;
        private FontIcon filtersChevron;

        @FXML private Label pageRangeLabel;
        @FXML private HBox pageBar, pageButtons;

        final EnrollmentViewModel viewModel = new EnrollmentViewModel();
        private int gradeLevel;
        private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(300));

        @FXML
        public void initialize() {
            this.gradeLevel = BaseController.getCurrentGradeLevel();
            System.out.println("Grade Level: " + gradeLevel);

            headingLabel.textProperty().bind(viewModel.headingProperty());
            subtitleLabel.textProperty().bind(viewModel.subtitleProperty());

            setSearchBar();
            setupFilters();
            setTableColumns();
            setupActionColumn();
            setupPageBar();
            setupLoadingState();
            setupRefreshButton();

            viewModel.setGradeLevel(gradeLevel);
            viewModel.initializeDropDowns();
            viewModel.loadData(0);
        }

        // Opens or closes the row of filter dropdowns, the same as on Student Records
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
        public void clearFilters(ActionEvent event) {
            viewModel.clearFilters();
        }

        @FXML
        public void onRefresh(ActionEvent event) {
            viewModel.loadData(0);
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
                viewModel.loadData(0);

                Platform.runLater(searchField::requestFocus);
            });

            viewModel.searchValueProperty().addListener((obs, oldVal, newVal) -> {
                searchDebounce.playFromStart();
            });

            addStudentBtn.setGraphic(new FontIcon("fas-plus"));
            toolbar.getChildren().add(0, searchField);
        }

        // The Filters button (icon, "Filters", "N on" badge, chevron) and its four dropdowns, copied from Student Records
        private void setupFilters() {
            FontIcon filterIcon = new FontIcon("fas-filter");
            filterIcon.setIconSize(12);

            Label filtersText = new Label("Filters");
            filtersText.getStyleClass().add("filters-btn-text");

            Label filterCountBadge = new Label();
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

            semesterDropdown.setItems(FXCollections.observableArrayList(Semester.values()));
            semesterDropdown.setCellFactory(lv -> dropdownListCell(Semester::getSem));
            semesterDropdown.setButtonCell(dropdownButtonCell(Semester::getSem));
            semesterDropdown.valueProperty().bindBidirectional(viewModel.semesterProperty());

            trackDropdown.setItems(viewModel.getTrackList());
            trackDropdown.setCellFactory(lv -> dropdownListCell(TrackDTO::getTrackCode));
            trackDropdown.setButtonCell(dropdownButtonCell(TrackDTO::getTrackCode));
            trackDropdown.valueProperty().bindBidirectional(viewModel.trackProperty());

            strandDropdown.setItems(viewModel.getStrandList());
            strandDropdown.setCellFactory(lv -> dropdownListCell(StrandDTO::getStrandCode));
            strandDropdown.setButtonCell(dropdownButtonCell(StrandDTO::getStrandCode));
            strandDropdown.valueProperty().bindBidirectional(viewModel.strandProperty());

            sectionDropdown.setItems(viewModel.getSectionList());
            sectionDropdown.disableProperty().bind(Bindings.isEmpty(viewModel.getSectionList()));
            sectionDropdown.setCellFactory(lv -> dropdownListCell(SectionDTO::getSectionName));
            sectionDropdown.setButtonCell(dropdownButtonCell(SectionDTO::getSectionName));
            sectionDropdown.valueProperty().bindBidirectional(viewModel.sectionProperty());
        }

        private <T> ListCell<T> dropdownListCell(Function<T, String> labelFor) {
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

        // The closed dropdown shows "Any" when nothing is chosen
        private <T> ListCell<T> dropdownButtonCell(Function<T, String> labelFor) {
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

        // Each row: a small Edit button, then "…" with the rarer actions in a menu
        private void setupActionColumn() {
            actionCol.setCellFactory(column -> new TableCell<>() {
                private final Button editBtn = new Button("Edit", new FontIcon("fas-pen"));
                private final Button moreBtn = new Button("", new FontIcon("fas-ellipsis-h"));
                private final MenuItem archiveItem = new MenuItem("Archive", new FontIcon("fas-inbox"));
                private final MenuItem dropItem = new MenuItem("Mark as dropped", new FontIcon("fas-user-minus"));
                private final MenuItem secondSemItem = new MenuItem("Enroll for 2nd semester", new FontIcon("fas-calendar-plus"));
                private final ContextMenu moreMenu = new ContextMenu(archiveItem, dropItem, secondSemItem);
                private final HBox buttons = new HBox(6, editBtn, moreBtn);

                {
                    editBtn.getStyleClass().addAll("second-btn", "small-btn");
                    moreBtn.getStyleClass().addAll("second-btn", "small-btn");
                    moreBtn.setTooltip(new Tooltip("More actions"));
                    moreBtn.setAccessibleText("More actions");
                    moreMenu.getStyleClass().add("more-menu");
                    dropItem.getStyleClass().add("serious-item");
                    buttons.setAlignment(Pos.CENTER_RIGHT);

                    editBtn.setOnAction(event -> openFromRow(getTableRow().getItem(), false));
                    // The menu's right edge lines up with the button's, so it never hangs off the window's right side
                    moreMenu.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_RIGHT);
                    moreBtn.setOnAction(event -> {
                        // Only a 1st semester enrollment can be enrolled for the 2nd semester
                        secondSemItem.setVisible(getTableRow().getItem().termProperty().get() == Semester.FIRST);

                        Bounds buttonBounds = moreBtn.localToScreen(moreBtn.getBoundsInLocal());
                        moreMenu.show(moreBtn, buttonBounds.getMaxX(), buttonBounds.getMaxY() + 4);
                    });
                    archiveItem.setOnAction(event -> handleArchive(getTableRow().getItem()));
                    dropItem.setOnAction(event -> handleMarkAsDropped(getTableRow().getItem()));
                    secondSemItem.setOnAction(event -> openFromRow(getTableRow().getItem(), true));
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
                viewModel.archiveEnrollment(enrollment, viewModel.currentPageProperty().get())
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
                                            "Couldn't archive the enrollment. Try again. If it keeps failing, ask an Administrator.",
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
                viewModel.markAsDropped(enrollment, viewModel.currentPageProperty().get())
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
                                            "Couldn't mark the student as dropped. Try again. If it keeps failing, ask an Administrator.",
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

        // The page bar: "Showing 1–17 of 904" on the left, page buttons on the right
        private void setupPageBar() {
            pageRangeLabel.textProperty().bind(viewModel.pageRangeProperty());
            // Nothing to count while loading, after a failed load or on an empty list, so the bar takes no space
            pageBar.visibleProperty().bind(viewModel.pageRangeProperty().isNotEmpty());
            pageBar.managedProperty().bind(pageBar.visibleProperty());
            pageButtons.disableProperty().bind(viewModel.loadingProperty());

            viewModel.currentPageProperty().addListener((obs, oldPage, newPage) -> showPageButtons());
            viewModel.totalPagesProperty().addListener((obs, oldCount, newCount) -> showPageButtons());
        }

        private void showPageButtons() {
            pageButtons.getChildren().clear();

            int currentPage = viewModel.currentPageProperty().get();
            int totalPages = viewModel.totalPagesProperty().get();
            // One page needs no page buttons
            if (totalPages <= 1) {
                return;
            }

            Button previousBtn = pageButton("", currentPage - 1);
            previousBtn.setGraphic(new FontIcon("fas-chevron-left"));
            previousBtn.setTooltip(new Tooltip("Previous page"));
            previousBtn.setAccessibleText("Previous page");
            previousBtn.setDisable(currentPage == 0);
            pageButtons.getChildren().add(previousBtn);

            for (String slot : EnrollmentViewModel.pageSlots(currentPage, totalPages)) {
                if (slot.equals("…")) {
                    Label gap = new Label("…");
                    gap.getStyleClass().add("page-gap");
                    pageButtons.getChildren().add(gap);
                } else {
                    int pageIndex = Integer.parseInt(slot) - 1;
                    Button numberBtn = pageButton(slot, pageIndex);
                    if (pageIndex == currentPage) {
                        numberBtn.getStyleClass().add("current");
                    }
                    pageButtons.getChildren().add(numberBtn);
                }
            }

            Button nextBtn = pageButton("", currentPage + 1);
            nextBtn.setGraphic(new FontIcon("fas-chevron-right"));
            nextBtn.setTooltip(new Tooltip("Next page"));
            nextBtn.setAccessibleText("Next page");
            nextBtn.setDisable(currentPage == totalPages - 1);
            pageButtons.getChildren().add(nextBtn);
        }

        private Button pageButton(String words, int pageIndex) {
            Button button = new Button(words);
            button.getStyleClass().add("page-btn");
            button.setOnAction(event -> viewModel.loadData(pageIndex));
            return button;
        }

        private void setupLoadingState() {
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
                            .then((Node) loadingRows())
                            .otherwise(Bindings.when(viewModel.loadFailedProperty())
                                    .then((Node) failedBox)
                                    .otherwise((Node) emptyBox))
            );
        }

        // Gray bars shaped like table rows, shown while the list loads
        private VBox loadingRows() {
            double[] barWidths = {96, 120, 120, 96, 72, 48, 64};
            VBox rows = new VBox();
            rows.getStyleClass().add("loading-rows");
            rows.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

            for (int rowNumber = 0; rowNumber < 8; rowNumber++) {
                HBox row = new HBox(32);
                row.getStyleClass().add("loading-row");
                for (double width : barWidths) {
                    Region bar = new Region();
                    bar.getStyleClass().add("loading-bar");
                    // Every other row a little shorter, so the rows don't look stamped out
                    if (rowNumber % 2 == 1) {
                        bar.setPrefWidth(width - 16);
                    } else {
                        bar.setPrefWidth(width);
                    }
                    row.getChildren().add(bar);
                }
                rows.getChildren().add(row);
            }
            return rows;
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
