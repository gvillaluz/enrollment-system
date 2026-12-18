package com.enrollmentsystem.viewmodels.enrollment.addstudent;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// The page bar's rules. Page indexes start at 0, so index 9 is page 10.
class EnrollmentViewModelTest {

    @Test
    void aShortListShowsEveryPage() {
        assertEquals(List.of("1", "2", "3", "4", "5"), EnrollmentViewModel.pageSlots(0, 5));
        assertEquals(List.of("1", "2", "3", "4", "5", "6", "7"), EnrollmentViewModel.pageSlots(6, 7));
    }

    @Test
    void aLongListShortensWithDotsAndKeepsTheLastPage() {
        assertEquals(List.of("1", "2", "3", "4", "5", "…", "54"), EnrollmentViewModel.pageSlots(0, 54));
        assertEquals(List.of("1", "…", "9", "10", "11", "…", "54"), EnrollmentViewModel.pageSlots(9, 54));
        assertEquals(List.of("1", "…", "50", "51", "52", "53", "54"), EnrollmentViewModel.pageSlots(53, 54));
    }

    @Test
    void theCountLineSaysWhichStudentsAreShown() {
        // 17 per page: the last page, index 53, starts at student 53 × 17 + 1 = 902
        assertEquals("Showing 1–17 of 904", EnrollmentViewModel.rangeText(0, 17, 904));
        assertEquals("Showing 902–904 of 904", EnrollmentViewModel.rangeText(53, 3, 904));
        assertEquals("", EnrollmentViewModel.rangeText(0, 0, 0));
    }
}
