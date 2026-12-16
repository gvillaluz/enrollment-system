package com.enrollmentsystem.viewmodels.enrollment.student;

import com.enrollmentsystem.enums.Gender;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.utils.filters.StudentFilter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests the filter count, summary line, empty-list wording, and export file name. No database.
class StudentRecordViewModelTest {

    @Test
    void filterCountCountsOnlyDropdownsAndResetsWhenCleared() {
        StudentRecordViewModel viewModel = new StudentRecordViewModel();

        assertEquals(0, viewModel.activeFilterCountProperty().get());

        // Typing in the three search boxes does not change the Filters button count
        viewModel.lrnProperty().set("999900001201");
        viewModel.lastNameProperty().set("Dela");
        viewModel.firstNameProperty().set("Juan");
        assertEquals(0, viewModel.activeFilterCountProperty().get());

        // Choosing dropdowns raises the count one by one
        viewModel.gradeLevelProperty().set(11);
        viewModel.trackIdProperty().set(2);
        assertEquals(2, viewModel.activeFilterCountProperty().get());

        viewModel.genderProperty().set(Gender.FEMALE);
        viewModel.semesterProperty().set(Semester.FIRST);
        viewModel.strandIdProperty().set(5);
        viewModel.sectionIdProperty().set(9);
        assertEquals(6, viewModel.activeFilterCountProperty().get());

        // Clearing resets the count back to 0
        viewModel.clearFields();
        assertEquals(0, viewModel.activeFilterCountProperty().get());
    }

    @Test
    void defaultSummaryShowsAllEnrolledStudents() {
        StudentRecordViewModel viewModel = new StudentRecordViewModel();

        assertEquals("Showing all enrolled students", viewModel.summaryTextProperty().get());
        assertEquals(
                List.of(new StudentRecordViewModel.SummarySegment("Showing all enrolled students", false)),
                List.copyOf(viewModel.getSummarySegments())
        );
    }

    @Test
    void summaryDescribesDropdownsAndSearchTextTogether() {
        StudentRecordViewModel viewModel = new StudentRecordViewModel();
        StudentFilter filter = new StudentFilter(null, "Dela", null, null, 11, null, 1, 0, 0, 0);

        viewModel.updateAppliedSummary(filter, "ACAD", null, null);

        assertEquals(
                "Showing Grade 11 · ACAD students whose last name contains \"Dela\"",
                viewModel.summaryTextProperty().get()
        );
        assertEquals(
                List.of(
                        new StudentRecordViewModel.SummarySegment("Showing ", false),
                        new StudentRecordViewModel.SummarySegment("Grade 11 · ACAD", true),
                        new StudentRecordViewModel.SummarySegment(" students", false),
                        new StudentRecordViewModel.SummarySegment(" whose ", false),
                        new StudentRecordViewModel.SummarySegment("last name contains ", false),
                        new StudentRecordViewModel.SummarySegment("\"Dela\"", true)
                ),
                List.copyOf(viewModel.getSummarySegments())
        );
    }

    @Test
    void summaryJoinsMultipleSearchTermsCleanly() {
        StudentRecordViewModel viewModel = new StudentRecordViewModel();

        StudentFilter twoTerms = new StudentFilter("999900001201", "Dela", null, null, 0, null, 0, 0, 0, 0);
        viewModel.updateAppliedSummary(twoTerms, null, null, null);
        assertEquals(
                "Showing students whose LRN is \"999900001201\" and last name contains \"Dela\"",
                viewModel.summaryTextProperty().get()
        );

        StudentFilter threeTerms = new StudentFilter("999900001201", "Dela", "Juan", Gender.MALE, 12, Semester.SECOND, 1, 2, 3, 0);
        viewModel.updateAppliedSummary(threeTerms, "ACAD", "STEM", "STEM 12-A");
        assertEquals(
                "Showing Male · Grade 12 · 2nd semester · ACAD · STEM · STEM 12-A students whose LRN is \"999900001201\", last name contains \"Dela\", and first name contains \"Juan\"",
                viewModel.summaryTextProperty().get()
        );
    }

    @Test
    void emptyMessageChangesWhenFiltersAreActive() {
        StudentRecordViewModel viewModel = new StudentRecordViewModel();

        assertEquals("No enrolled students yet", viewModel.emptyTitleProperty().get());
        assertEquals("Students enrolled in the active school year appear here.", viewModel.emptyTextProperty().get());

        StudentFilter filtered = new StudentFilter(null, "Dela", null, null, 0, null, 0, 0, 0, 0);
        viewModel.updateAppliedSummary(filtered, null, null, null);

        assertEquals("No students match these filters", viewModel.emptyTitleProperty().get());
        assertEquals("Change a filter, or press Clear filters.", viewModel.emptyTextProperty().get());

        StudentFilter unfiltered = new StudentFilter(null, null, null, null, 0, null, 0, 0, 0, 0);
        viewModel.updateAppliedSummary(unfiltered, null, null, null);

        assertEquals("No enrolled students yet", viewModel.emptyTitleProperty().get());
        assertEquals("Students enrolled in the active school year appear here.", viewModel.emptyTextProperty().get());
    }

    @Test
    void exportFileNameUsesActiveSchoolYearWhenAvailable() {
        StudentRecordViewModel viewModel = new StudentRecordViewModel();

        assertEquals("Student Records.xlsx", viewModel.getSuggestedExportFileName());

        viewModel.schoolYearProperty().set("S.Y. 2026-2027");
        assertEquals("Student Records - S.Y. 2026-2027.xlsx", viewModel.getSuggestedExportFileName());
    }
}
