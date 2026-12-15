package com.enrollmentsystem.viewmodels.enrollment.requirements;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.DashboardDTO;
import com.enrollmentsystem.dtos.RequirementSummaryDTO;
import com.enrollmentsystem.services.DashboardService;
import com.enrollmentsystem.services.RequirementService;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class RequirementsChecklistViewModel {
    private final StringProperty searchValue = new SimpleStringProperty("");
    private final IntegerProperty totalPages = new SimpleIntegerProperty(1);
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);
    private final StringProperty subtitle = new SimpleStringProperty("");
    private final StringProperty emptyTitle = new SimpleStringProperty("No students yet");
    private final StringProperty emptyText = new SimpleStringProperty("Enrolled students will appear here.");
    private Consumer<String> onError;
    private boolean puttingTickBack = false;

    private final RequirementService _service = AppContext.getRequirementService();
    private final DashboardService _dashboardService = AppContext.getDashboardService();
    private final ObservableList<RequirementsSummaryViewModel> checklist = FXCollections.observableArrayList();

    public void setOnError(Consumer<String> onError) { this.onError = onError; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }
    public StringProperty searchValueProperty() { return searchValue; }
    public BooleanProperty loadingProperty() { return isLoading; }
    public IntegerProperty totalPagesProperty() { return totalPages; }
    public StringProperty subtitleProperty() { return subtitle; }
    public StringProperty emptyTitleProperty() { return emptyTitle; }
    public StringProperty emptyTextProperty() { return emptyText; }

    public ObservableList<RequirementsSummaryViewModel> getChecklist() { return checklist; }

    private final int PAGE_LIMIT = 13;

    public void loadChecklist(int pageIndex) {
        isLoading.set(true);
        loadFailed.set(false);

        int offset = pageIndex * PAGE_LIMIT;
        String search = searchValue.get();

        CompletableFuture<List<RequirementSummaryDTO>> listTask = _service.getRequirementsChecklist(search, offset);
        CompletableFuture<Integer> countTask = _service.getRowCount(search);

        loadSchoolYear();

        CompletableFuture.allOf(countTask, listTask).thenAccept(v -> {
            int totalRows = countTask.join();
            List<RequirementSummaryDTO> DTOs = listTask.join();

            Platform.runLater(() -> {
                showEmptyMessage(search);
                List<RequirementsSummaryViewModel> newItems = DTOs.stream()
                        .map(dto -> {
                            RequirementsSummaryViewModel vm = new RequirementsSummaryViewModel(dto);
                            attachListeners(vm);
                            return vm;
                        })
                        .toList();

                checklist.setAll(newItems);

                // An older load may have failed while this one was running
                loadFailed.set(false);
                isLoading.set(false);

                // Last, because losing the current page starts a new load at once
                int pages = (int) Math.ceil((double) totalRows / PAGE_LIMIT);
                totalPages.set(Math.max(pages, 1));
            });
        })
        .exceptionally(ex -> {
            System.out.println(ex.getMessage());
            Platform.runLater(() -> {
                // The table only shows its message when it has no rows
                checklist.clear();
                loadFailed.set(true);
                isLoading.set(false);
            });
            return null;
        });
    }

    // Loaded apart from the list, so a failed school year lookup never stops the list from updating
    private void loadSchoolYear() {
        _dashboardService.getEnrolledTotals()
                .thenAccept(totals -> Platform.runLater(() -> showSchoolYear(totals)))
                .exceptionally(ex -> {
                    Platform.runLater(() -> subtitle.set(""));
                    return null;
                });
    }

    private void showSchoolYear(DashboardDTO totals) {
        if (totals == null || totals.getSchoolYear() == null || totals.getSchoolYear().isBlank()) {
            subtitle.set("");
        } else {
            subtitle.set(totals.getSchoolYear() + " · Enrolled students");
        }
    }

    void showEmptyMessage(String search) {
        String trimmed = search == null ? "" : search.trim();
        if (trimmed.isEmpty()) {
            emptyTitle.set("No students yet");
            emptyText.set("Enrolled students will appear here.");
        } else {
            emptyTitle.set("No students match \"" + trimmed + "\"");
            emptyText.set("Check the spelling, or clear the search.");
        }
    }

    public CompletableFuture<List<NoteViewModel>> getRequirementNotes(String lrn) {
        if (lrn != null) {
            return _service.getRequirementNotes(lrn)
                    .thenApply(requirementNoteDTOS -> {
                            return requirementNoteDTOS.stream()
                                    .map(NoteViewModel::new)
                                    .toList();
                    });
        } else {
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Invalid Record.")
            );
        }
    }

    void attachListeners(RequirementsSummaryViewModel row) {
        String lrn = row.lrnProperty().get();
        saveOnChange(row.beefProperty(), lrn, 1);
        saveOnChange(row.sf9Property(), lrn, 2);
        saveOnChange(row.psaProperty(), lrn, 3);
        saveOnChange(row.gmcProperty(), lrn, 4);
        saveOnChange(row.auProperty(), lrn, 5);
        saveOnChange(row.form5Property(), lrn, 6);
        saveOnChange(row.alsCocProperty(), lrn, 7);
    }

    private void showWithoutSaving(BooleanProperty tick, boolean value) {
        puttingTickBack = true;
        tick.set(value);
        puttingTickBack = false;
    }

    private void saveOnChange(BooleanProperty tick, String lrn, int refId) {
        // What the database holds, so a failed save can go back to it
        BooleanProperty saved = new SimpleBooleanProperty(tick.get());

        tick.addListener((obs, oldValue, newValue) -> {
            // Setting the box from the code below must not start another save
            if (puttingTickBack) return;

            _service.updateStudentRequirement(lrn, refId, newValue)
                    .thenRun(() -> Platform.runLater(() -> {
                        saved.set(newValue);
                        // Another click that failed may have moved the box since this one
                        showWithoutSaving(tick, newValue);
                    }))
                    .exceptionally(ex -> {
                        System.out.println(ex.getMessage());
                        Platform.runLater(() -> {
                            showWithoutSaving(tick, saved.get());
                            onError.accept("Couldn't save the tick. Try again.");
                        });
                        return null;
                    });
        });
    }
}
