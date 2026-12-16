package com.enrollmentsystem.viewmodels.enrollment.student;

import com.enrollmentsystem.config.AppContext;
import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.dtos.StrandDTO;
import com.enrollmentsystem.dtos.StudentRecordDTO;
import com.enrollmentsystem.dtos.TrackDTO;
import com.enrollmentsystem.enums.Gender;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.services.SectionService;
import com.enrollmentsystem.services.StrandService;
import com.enrollmentsystem.services.StudentService;
import com.enrollmentsystem.services.TrackService;
import com.enrollmentsystem.utils.filters.StudentFilter;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class StudentRecordViewModel {
    /** One piece of the summary line above the table, either normal or bold text. */
    public record SummarySegment(String text, boolean bold) {}

    private static final String DEFAULT_SUBTITLE = "Enrolled students";
    private static final String DEFAULT_SUMMARY = "Showing all enrolled students";
    private static final String EMPTY_DEFAULT_TITLE = "No enrolled students yet";
    private static final String EMPTY_DEFAULT_TEXT = "Students enrolled in the active school year appear here.";
    private static final String EMPTY_FILTERED_TITLE = "No students match these filters";
    private static final String EMPTY_FILTERED_TEXT = "Change a filter, or press Clear filters.";

    private final StringProperty lrn = new SimpleStringProperty();
    private final StringProperty lastName = new SimpleStringProperty();
    private final StringProperty firstName = new SimpleStringProperty();
    private final ObjectProperty<Gender> gender = new SimpleObjectProperty<>();
    private final IntegerProperty gradeLevel = new SimpleIntegerProperty();
    private final ObjectProperty<Semester> semester = new SimpleObjectProperty<>();
    private final IntegerProperty trackId = new SimpleIntegerProperty();
    private final StringProperty trackCode = new SimpleStringProperty();
    private final IntegerProperty strandId = new SimpleIntegerProperty();
    private final StringProperty strandCode = new SimpleStringProperty();
    private final IntegerProperty sectionId = new SimpleIntegerProperty();
    private final StringProperty sectionName = new SimpleStringProperty();

    private final BooleanProperty isLoading = new SimpleBooleanProperty(true);
    private final BooleanProperty loadFailed = new SimpleBooleanProperty(false);
    private final IntegerProperty totalPages = new SimpleIntegerProperty(1);
    private final IntegerProperty activeFilterCount = new SimpleIntegerProperty(0);
    private final StringProperty schoolYear = new SimpleStringProperty("");
    private final StringProperty subtitle = new SimpleStringProperty(DEFAULT_SUBTITLE);
    private final StringProperty summaryText = new SimpleStringProperty(DEFAULT_SUMMARY);
    private final StringProperty emptyTitle = new SimpleStringProperty(EMPTY_DEFAULT_TITLE);
    private final StringProperty emptyText = new SimpleStringProperty(EMPTY_DEFAULT_TEXT);

    private final ObservableList<SummarySegment> summarySegments = FXCollections.observableArrayList(
            new SummarySegment(DEFAULT_SUMMARY, false)
    );
    private final ObservableList<TrackDTO> tracks = FXCollections.observableArrayList();
    private final ObservableList<StrandDTO> strands = FXCollections.observableArrayList();
    private final ObservableList<SectionDTO> sections = FXCollections.observableArrayList();
    private final ObservableList<RecordViewModel> records = FXCollections.observableArrayList();

    private final StudentService _service = AppContext.getStudentService();
    private final TrackService _trackService = AppContext.getTrackService();
    private final StrandService _strandService = AppContext.getStrandService();
    private final SectionService _sectionService = AppContext.getSectionService();

    private final int PAGE_LIMIT = 16;

    private StudentFilter appliedFilter = new StudentFilter(null, null, null, null, 0, null, 0, 0, 0, 0);

    public StudentRecordViewModel() {
        setupFilterCountListeners();
    }

    public StringProperty lrnProperty() { return lrn; }
    public StringProperty lastNameProperty() { return lastName; }
    public StringProperty firstNameProperty() { return firstName; }
    public ObjectProperty<Gender> genderProperty() { return gender; }
    public IntegerProperty gradeLevelProperty() { return gradeLevel; }
    public ObjectProperty<Semester> semesterProperty() { return semester; }
    public IntegerProperty trackIdProperty() { return trackId; }
    public StringProperty trackCodeProperty() { return trackCode; }
    public IntegerProperty strandIdProperty() { return strandId; }
    public StringProperty strandCodeProperty() { return strandCode; }
    public IntegerProperty sectionIdProperty() { return sectionId; }
    public StringProperty sectionNameProperty() { return sectionName; }

    public BooleanProperty loadingProperty() { return isLoading; }
    public BooleanProperty loadFailedProperty() { return loadFailed; }
    public IntegerProperty totalPagesProperty() { return totalPages; }
    public IntegerProperty activeFilterCountProperty() { return activeFilterCount; }
    public StringProperty schoolYearProperty() { return schoolYear; }
    public StringProperty subtitleProperty() { return subtitle; }
    public StringProperty summaryTextProperty() { return summaryText; }
    public StringProperty emptyTitleProperty() { return emptyTitle; }
    public StringProperty emptyTextProperty() { return emptyText; }

    public ObservableList<SummarySegment> getSummarySegments() { return summarySegments; }
    public ObservableList<RecordViewModel> getRecords() { return records; }
    public ObservableList<TrackDTO> getTrackList() { return tracks; }
    public ObservableList<StrandDTO> getStrandList() { return strands; }
    public ObservableList<SectionDTO> getSectionList() { return sections; }

    public void loadInitialData() {
        initializeDropDowns();
        loadActiveSchoolYear();
    }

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

    private void loadActiveSchoolYear() {
        _service.getActiveSchoolYear()
                .thenAccept(year -> Platform.runLater(() -> {
                    schoolYear.set(year);
                    subtitle.set(year + " · " + DEFAULT_SUBTITLE);
                }))
                .exceptionally(ex -> null);
    }

    public void loadStudentRecords(int pageIndex) {
        isLoading.set(true);
        loadFailed.set(false);

        int offset = pageIndex * PAGE_LIMIT;

        var filter = new StudentFilter(
                lrn.get(),
                lastName.get(),
                firstName.get(),
                gender.get(),
                gradeLevel.get(),
                semester.get(),
                trackId.get(),
                strandId.get(),
                sectionId.get(),
                offset
        );

        String appliedTrackCode = trackCode.get();
        String appliedStrandCode = strandCode.get();
        String appliedSectionName = sectionName.get();

        if (!hasText(schoolYear.get())) {
            loadActiveSchoolYear();
        }

        CompletableFuture<Integer> countTask = _service.getRecordCount(filter);
        CompletableFuture<List<StudentRecordDTO>> listTask = _service.getLatest20Records(filter);

        CompletableFuture.allOf(countTask, listTask).thenAccept(v -> {
            Integer totalRows = countTask.join();
            List<StudentRecordDTO> loaded = listTask.join();

            Platform.runLater(() -> {
                appliedFilter = filter;
                updateAppliedSummary(filter, appliedTrackCode, appliedStrandCode, appliedSectionName);
                this.records.setAll(loaded.stream()
                        .map(RecordViewModel::new)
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
                records.clear();
                loadFailed.set(true);
                isLoading.set(false);
            });
            System.out.println(ex.getMessage());
            return null;
        });
    }

    public CompletableFuture<Boolean> exportRecords(File file) {
        return _service.exportRecords(appliedFilter, file, schoolYear.get(), summaryText.get());
    }

    public String getSuggestedExportFileName() {
        String year = schoolYear.get();
        if (hasText(year)) {
            return "Student Records - " + year.trim() + ".xlsx";
        }
        return "Student Records.xlsx";
    }

    void updateAppliedSummary(StudentFilter filter,
                              String appliedTrackCode,
                              String appliedStrandCode,
                              String appliedSectionName) {
        List<String> dropdownParts = buildDropdownParts(filter, appliedTrackCode, appliedStrandCode, appliedSectionName);
        List<List<SummarySegment>> searchParts = buildSearchParts(filter);
        boolean hasFilter = hasAnyFilter(filter);

        if (hasFilter) {
            emptyTitle.set(EMPTY_FILTERED_TITLE);
            emptyText.set(EMPTY_FILTERED_TEXT);
        } else {
            emptyTitle.set(EMPTY_DEFAULT_TITLE);
            emptyText.set(EMPTY_DEFAULT_TEXT);
        }

        List<SummarySegment> segments = new ArrayList<>();
        if (dropdownParts.isEmpty() && searchParts.isEmpty()) {
            segments.add(new SummarySegment(DEFAULT_SUMMARY, false));
        } else {
            if (!dropdownParts.isEmpty()) {
                segments.add(new SummarySegment("Showing ", false));
                segments.add(new SummarySegment(String.join(" · ", dropdownParts), true));
                segments.add(new SummarySegment(" students", false));
            } else {
                segments.add(new SummarySegment("Showing students", false));
            }

            if (!searchParts.isEmpty()) {
                segments.add(new SummarySegment(" whose ", false));
                appendJoinedSearchParts(segments, searchParts);
            }
        }

        summarySegments.setAll(segments);

        StringBuilder fullText = new StringBuilder();
        for (SummarySegment segment : segments) {
            fullText.append(segment.text());
        }
        summaryText.set(fullText.toString());
    }

    private void setupFilterCountListeners() {
        gender.addListener((obs, oldVal, newVal) -> updateActiveFilterCount());
        gradeLevel.addListener((obs, oldVal, newVal) -> updateActiveFilterCount());
        semester.addListener((obs, oldVal, newVal) -> updateActiveFilterCount());
        trackId.addListener((obs, oldVal, newVal) -> updateActiveFilterCount());
        strandId.addListener((obs, oldVal, newVal) -> updateActiveFilterCount());
        sectionId.addListener((obs, oldVal, newVal) -> updateActiveFilterCount());
    }

    private void updateActiveFilterCount() {
        int count = 0;
        if (gender.get() != null) count++;
        if (gradeLevel.get() > 0) count++;
        if (semester.get() != null) count++;
        if (trackId.get() > 0) count++;
        if (strandId.get() > 0) count++;
        if (sectionId.get() > 0) count++;
        activeFilterCount.set(count);
    }

    private List<String> buildDropdownParts(StudentFilter filter,
                                            String appliedTrackCode,
                                            String appliedStrandCode,
                                            String appliedSectionName) {
        List<String> parts = new ArrayList<>();
        if (filter.getGender() != null) {
            parts.add(filter.getGender().getGender());
        }
        if (filter.getGradeLevel() > 0) {
            parts.add("Grade " + filter.getGradeLevel());
        }
        if (filter.getSemester() != null) {
            parts.add(filter.getSemester().getSem() + " semester");
        }
        if (filter.getTrackId() > 0 && hasText(appliedTrackCode)) {
            parts.add(appliedTrackCode);
        }
        if (filter.getStrandId() > 0 && hasText(appliedStrandCode)) {
            parts.add(appliedStrandCode);
        }
        if (filter.getSectionId() > 0 && hasText(appliedSectionName)) {
            parts.add(appliedSectionName);
        }
        return parts;
    }

    private List<List<SummarySegment>> buildSearchParts(StudentFilter filter) {
        List<List<SummarySegment>> parts = new ArrayList<>();
        if (hasText(filter.getLrn())) {
            parts.add(List.of(
                    new SummarySegment("LRN is ", false),
                    new SummarySegment("\"" + filter.getLrn().trim() + "\"", true)
            ));
        }
        if (hasText(filter.getLastName())) {
            parts.add(List.of(
                    new SummarySegment("last name contains ", false),
                    new SummarySegment("\"" + filter.getLastName().trim() + "\"", true)
            ));
        }
        if (hasText(filter.getFirstName())) {
            parts.add(List.of(
                    new SummarySegment("first name contains ", false),
                    new SummarySegment("\"" + filter.getFirstName().trim() + "\"", true)
            ));
        }
        return parts;
    }

    private void appendJoinedSearchParts(List<SummarySegment> target, List<List<SummarySegment>> searchParts) {
        int count = searchParts.size();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                if (count == 2) {
                    target.add(new SummarySegment(" and ", false));
                } else if (i == count - 1) {
                    target.add(new SummarySegment(", and ", false));
                } else {
                    target.add(new SummarySegment(", ", false));
                }
            }
            target.addAll(searchParts.get(i));
        }
    }

    private boolean hasAnyFilter(StudentFilter filter) {
        return hasText(filter.getLrn())
                || hasText(filter.getLastName())
                || hasText(filter.getFirstName())
                || filter.getGender() != null
                || filter.getGradeLevel() > 0
                || filter.getSemester() != null
                || filter.getTrackId() > 0
                || filter.getStrandId() > 0
                || filter.getSectionId() > 0;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public void clearFields() {
        lrn.set(null);
        lastName.set(null);
        firstName.set(null);
        gender.set(null);
        gradeLevel.set(0);
        semester.set(null);
        trackId.set(0);
        trackCode.set(null);
        strandId.set(0);
        strandCode.set(null);
        sectionId.set(0);
        sectionName.set(null);
    }
}
