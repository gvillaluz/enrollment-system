package com.enrollmentsystem.viewmodels.enrollment.addstudent;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.*;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.services.DashboardService;
import com.enrollmentsystem.services.EnrollmentService;
import com.enrollmentsystem.services.SectionService;
import com.enrollmentsystem.services.StrandService;
import com.enrollmentsystem.services.TrackService;
import com.enrollmentsystem.utils.filters.StudentFilter;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class EnrollmentViewModel {
    private final IntegerProperty totalPages = new SimpleIntegerProperty(1);
    private final IntegerProperty currentPage = new SimpleIntegerProperty(0);
    private final StringProperty pageRange = new SimpleStringProperty("");
    private final StringProperty searchValue = new SimpleStringProperty("");
    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);
    private final StringProperty heading = new SimpleStringProperty("");
    private final StringProperty subtitle = new SimpleStringProperty("");
    private final StringProperty emptyTitle = new SimpleStringProperty("");
    private final StringProperty emptyText = new SimpleStringProperty("");

    // The filter choices. Null means "Any".
    private final ObjectProperty<Semester> semester = new SimpleObjectProperty<>();
    private final ObjectProperty<TrackDTO> track = new SimpleObjectProperty<>();
    private final ObjectProperty<StrandDTO> strand = new SimpleObjectProperty<>();
    private final ObjectProperty<SectionDTO> section = new SimpleObjectProperty<>();
    private final IntegerProperty activeFilterCount = new SimpleIntegerProperty(0);
    // True while Clear filters empties the dropdowns, so the list reloads once, not four times
    private boolean clearingFilters = false;
    // Only the newest load may change the list, so a slow older load never overwrites it
    private int latestLoad;

    private int gradeLevel;
    private static final int PAGE_LIMIT = 17;

    private final EnrollmentService _service = AppContext.getEnrollmentService();
    private final DashboardService _dashboardService = AppContext.getDashboardService();
    private final TrackService _trackService = AppContext.getTrackService();
    private final StrandService _strandService = AppContext.getStrandService();
    private final SectionService _sectionService = AppContext.getSectionService();
    private final ObservableList<EnrollmentSummaryViewModel> enrollmentList = FXCollections.observableArrayList();
    private final ObservableList<TrackDTO> tracks = FXCollections.observableArrayList();
    private final ObservableList<StrandDTO> strands = FXCollections.observableArrayList();
    private final ObservableList<SectionDTO> sections = FXCollections.observableArrayList();

    public EnrollmentViewModel() {
        semester.addListener((obs, oldVal, newVal) -> onFilterChanged());
        track.addListener((obs, oldVal, newVal) -> onFilterChanged());
        strand.addListener((obs, oldVal, newVal) -> onFilterChanged());
        section.addListener((obs, oldVal, newVal) -> onFilterChanged());
    }

    public void setGradeLevel(int gradeLevel) {
        this.gradeLevel = gradeLevel;
        heading.set("Grade " + gradeLevel + " · Enrolled students");
    }

    public IntegerProperty totalPagesProperty() { return totalPages; }
    public IntegerProperty currentPageProperty() { return currentPage; }
    public StringProperty pageRangeProperty() { return pageRange; }
    public StringProperty searchValueProperty() { return searchValue; }
    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }
    public StringProperty headingProperty() { return heading; }
    public StringProperty subtitleProperty() { return subtitle; }
    public StringProperty emptyTitleProperty() { return emptyTitle; }
    public StringProperty emptyTextProperty() { return emptyText; }
    public ObjectProperty<Semester> semesterProperty() { return semester; }
    public ObjectProperty<TrackDTO> trackProperty() { return track; }
    public ObjectProperty<StrandDTO> strandProperty() { return strand; }
    public ObjectProperty<SectionDTO> sectionProperty() { return section; }
    public IntegerProperty activeFilterCountProperty() { return activeFilterCount; }

    public ObservableList<TrackDTO> getTrackList() { return tracks; }
    public ObservableList<StrandDTO> getStrandList() { return strands; }
    public ObservableList<SectionDTO> getSectionList() { return sections; }

    // Every track, strand and section of the active school year, the same lists Student Records shows
    public void initializeDropDowns() {
        _trackService.loadTracks()
                .thenAccept(list -> Platform.runLater(() -> tracks.setAll(list)))
                .exceptionally(ex -> null);
        _strandService.loadStrands()
                .thenAccept(list -> Platform.runLater(() -> strands.setAll(list)))
                .exceptionally(ex -> null);
        _sectionService.getAllSections()
                .thenAccept(list -> Platform.runLater(() -> sections.setAll(list)))
                .exceptionally(ex -> null);
    }

    // Empties every dropdown but leaves the search as it is
    public void clearFilters() {
        clearingFilters = true;
        semester.set(null);
        track.set(null);
        strand.set(null);
        section.set(null);
        clearingFilters = false;
        loadData(0);
    }

    // A changed filter shows the list again from the first page, the same as a search
    private void onFilterChanged() {
        int count = 0;
        if (semester.get() != null) count++;
        if (track.get() != null) count++;
        if (strand.get() != null) count++;
        if (section.get() != null) count++;
        activeFilterCount.set(count);

        if (!clearingFilters) {
            loadData(0);
        }
    }

    public ObservableList<EnrollmentSummaryViewModel> getEnrollmentList() {
        return enrollmentList;
    }

    public void loadData(int pageIndex) {
        int load = ++latestLoad;
        isLoading.set(true);
        loadFailed.set(false);

        int offset = pageIndex * PAGE_LIMIT;
        String search = searchValue.get();
        boolean filtersOn = activeFilterCount.get() > 0;

        // 0 means "Any" for track, strand and section
        int trackId = 0;
        if (track.get() != null) {
            trackId = track.get().getTrackId();
        }
        int strandId = 0;
        if (strand.get() != null) {
            strandId = strand.get().getStrandId();
        }
        int sectionId = 0;
        if (section.get() != null) {
            sectionId = section.get().getSectionId();
        }
        // The name, LRN and gender parts are not used here: the search box covers names and LRNs
        StudentFilter filter = new StudentFilter(null, null, null, null, gradeLevel, semester.get(), trackId, strandId, sectionId, offset);

        CompletableFuture<Integer> countTask = _service.countRows(filter, search);
        CompletableFuture<List<EnrollmentDTO>> enrollmentTask = _service.loadLatest20Enrollments(filter, search);

        loadTotals();

        CompletableFuture.allOf(countTask, enrollmentTask).thenAccept(v -> {
            Integer totalRows = countTask.join();
            List<EnrollmentDTO> enrollmentDTOS = enrollmentTask.join();

            Platform.runLater(() -> {
                if (load != latestLoad) {
                    return;
                }
                int pages = (int) Math.ceil((double) totalRows / PAGE_LIMIT);
                // The page emptied since it was picked, such as after archiving its only row: show the new last page
                if (enrollmentDTOS.isEmpty() && pageIndex > 0 && totalRows > 0) {
                    loadData(pages - 1);
                    return;
                }

                // Set before the rows, and from the words this load searched for
                showEmptyMessage(search, filtersOn);
                enrollmentList.setAll(enrollmentDTOS.stream()
                        .map(EnrollmentSummaryViewModel::new)
                        .toList());

                isLoading.set(false);

                totalPages.set(Math.max(pages, 1));
                pageRange.set(rangeText(pageIndex, enrollmentDTOS.size(), totalRows));
                currentPage.set(pageIndex);
            });
        })
        .exceptionally(ex -> {
            Platform.runLater(() -> {
                if (load != latestLoad) {
                    return;
                }
                // The table only shows its message when it has no rows
                enrollmentList.clear();
                pageRange.set("");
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
                    Platform.runLater(() -> subtitle.set(""));
                    return null;
                });
    }

    private void showTotals(DashboardDTO totals) {
        int students = gradeLevel == 11 ? totals.getTotalGrade11() : totals.getTotalGrade12();

        if (students == 1) {
            subtitle.set(totals.getSchoolYear() + " · 1 student");
        } else {
            subtitle.set(totals.getSchoolYear() + " · " + students + " students");
        }
    }

    private void showEmptyMessage(String search, boolean filtersOn) {
        if (!search.isEmpty()) {
            emptyTitle.set("No students match \"" + search + "\"");
            emptyText.set("Check the spelling, or clear the search.");
        } else if (filtersOn) {
            emptyTitle.set("No students match these filters");
            emptyText.set("Change or clear the filters.");
        } else {
            emptyTitle.set("No students yet");
            emptyText.set("Press Add student to add the first one.");
        }
    }

    // Such as "Showing 1–17 of 904". Blank when there is nothing to show.
    static String rangeText(int pageIndex, int rowsOnPage, int totalRows) {
        if (rowsOnPage == 0) {
            return "";
        }
        int first = pageIndex * PAGE_LIMIT + 1;
        int last = first + rowsOnPage - 1;
        return "Showing " + first + "–" + last + " of " + totalRows;
    }

    // The page buttons to show, such as 1 … 9 10 11 … 54. Always seven or fewer.
    public static List<String> pageSlots(int pageIndex, int totalPages) {
        List<String> slots = new ArrayList<>();
        int page = pageIndex + 1;

        if (totalPages <= 7) {
            for (int number = 1; number <= totalPages; number++) {
                slots.add(String.valueOf(number));
            }
            return slots;
        }

        if (page <= 4) {
            // Near the start: 1 2 3 4 5 … last
            for (int number = 1; number <= 5; number++) {
                slots.add(String.valueOf(number));
            }
            slots.add("…");
            slots.add(String.valueOf(totalPages));
        } else if (page >= totalPages - 3) {
            // Near the end: 1 … and the last five
            slots.add("1");
            slots.add("…");
            for (int number = totalPages - 4; number <= totalPages; number++) {
                slots.add(String.valueOf(number));
            }
        } else {
            // In the middle: 1 … the page and its neighbours … last
            slots.add("1");
            slots.add("…");
            slots.add(String.valueOf(page - 1));
            slots.add(String.valueOf(page));
            slots.add(String.valueOf(page + 1));
            slots.add("…");
            slots.add(String.valueOf(totalPages));
        }
        return slots;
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
