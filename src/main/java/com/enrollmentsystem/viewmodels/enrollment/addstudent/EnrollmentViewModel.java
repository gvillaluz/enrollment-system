package com.enrollmentsystem.viewmodels.enrollment.addstudent;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.*;
import com.enrollmentsystem.services.DashboardService;
import com.enrollmentsystem.services.EnrollmentService;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class EnrollmentViewModel {
    private final IntegerProperty totalPages = new SimpleIntegerProperty(1);
    private final StringProperty searchValue = new SimpleStringProperty("");
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);
    private final StringProperty gradeAndYear = new SimpleStringProperty("");
    private final StringProperty studentCount = new SimpleStringProperty("");

    private int gradeLevel;
    private final int PAGE_LIMIT = 17;

    private final EnrollmentService _service = AppContext.getEnrollmentService();
    private final DashboardService _dashboardService = AppContext.getDashboardService();
    private final ObservableList<EnrollmentSummaryViewModel> enrollmentList = FXCollections.observableArrayList();

    public void setGradeLevel(int gradeLevel) {
        this.gradeLevel = gradeLevel;
        gradeAndYear.set("Grade " + gradeLevel);
    }

    public IntegerProperty totalPagesProperty() { return totalPages; }
    public StringProperty searchValueProperty() { return searchValue; }
    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }
    public StringProperty gradeAndYearProperty() { return gradeAndYear; }
    public StringProperty studentCountProperty() { return studentCount; }

    public ObservableList<EnrollmentSummaryViewModel> getEnrollmentList() {
        return enrollmentList;
    }

    public void loadData(int pageIndex) {
        isLoading.set(true);
        loadFailed.set(false);

        int offset = pageIndex * PAGE_LIMIT;

        CompletableFuture<Integer> countTask = _service.countRows(gradeLevel, searchValue.get());
        CompletableFuture<List<EnrollmentDTO>> enrollmentTask = _service.loadLatest20Enrollments(gradeLevel, searchValue.get(), offset);

        loadTotals();

        CompletableFuture.allOf(countTask, enrollmentTask).thenAccept(v -> {
            Integer totalRows = countTask.join();
            List<EnrollmentDTO> enrollmentDTOS = enrollmentTask.join();

            Platform.runLater(() -> {
                enrollmentList.setAll(enrollmentDTOS.stream()
                        .map(EnrollmentSummaryViewModel::new)
                        .toList());

                // An older load may have failed while this one was running
                loadFailed.set(false);
                isLoading.set(false);

                // Last, because losing the current page starts a new load at once
                int pages = (int) Math.ceil((double) totalRows / PAGE_LIMIT);
                totalPages.set(Math.max(pages, 1));
            });
        })
        .exceptionally(ex -> {
            Platform.runLater(() -> {
                // The table only shows its message when it has no rows
                enrollmentList.clear();
                loadFailed.set(true);
                isLoading.set(false);
            });
            return null;
        });
    }

    // Loaded apart from the list, so a failed count never stops the list from updating
    private void loadTotals() {
        _dashboardService.getEnrolledTotals()
                .thenAccept(totals -> Platform.runLater(() -> showTotals(totals)))
                .exceptionally(ex -> {
                    // No count is better than an old one
                    Platform.runLater(() -> studentCount.set(""));
                    return null;
                });
    }

    private void showTotals(DashboardDTO totals) {
        int students = gradeLevel == 11 ? totals.getTotalGrade11() : totals.getTotalGrade12();

        gradeAndYear.set("Grade " + gradeLevel + " · " + totals.getSchoolYear());

        if (students == 1) {
            studentCount.set("1 student");
        } else {
            studentCount.set(students + " students");
        }
    }

    public CompletableFuture<EnrollmentFormDTO> getEditData(int enrollmentId) {
        return _service.loadEnrollmentData(enrollmentId);
    }

    public CompletableFuture<Boolean> archiveEnrollment(EnrollmentSummaryViewModel enrollment, int pageIndex) {
        int enrollmentId = enrollment.enrollmentIdProperty().get();
        String lrn = enrollment.lrnProperty().get();

        if (enrollmentId <= 0)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("No enrollment record selected.")
            );

        return _service.archiveEnrollmentRecord(enrollmentId, lrn)
                .thenApply(success -> {
                    if (success) {
                        Platform.runLater(() -> loadData(pageIndex));
                    }
                    return success;
                });
    }

    public CompletableFuture<Boolean> markAsDropped(EnrollmentSummaryViewModel enrollment, int pageIndex) {
        int enrollmentId = enrollment.enrollmentIdProperty().get();
        String lrn = enrollment.lrnProperty().get();

        if (enrollmentId <= 0)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("No enrollment record selected.")
            );

        return _service.markEnrollmentAsDropped(enrollmentId, lrn)
                .thenApply(success -> {
                    if (success) {
                        Platform.runLater(() -> loadData(pageIndex));
                    }
                    return success;
                });
    }
}
