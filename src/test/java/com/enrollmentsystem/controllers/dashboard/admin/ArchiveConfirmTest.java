package com.enrollmentsystem.controllers.dashboard.admin;

import com.enrollmentsystem.dtos.ArchiveDTO;
import com.enrollmentsystem.enums.EnrollmentStatus;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.utils.filters.ModalConfig;
import com.enrollmentsystem.viewmodels.admin.archive.ArchiveViewModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// The words of the Restore and Delete for good confirm popups. No database is needed.
class ArchiveConfirmTest {

    @Test
    void restoringADroppedEnrollmentSaysItNoLongerCountsAsDropped() {
        ArchiveViewModel record = record("Dela Cruz", "Juan", 11, Semester.FIRST, EnrollmentStatus.DROPPED);

        ModalConfig config = ArchiveController.restoreConfirmConfig(record, () -> {});

        assertEquals("Restore Juan Dela Cruz's enrollment?", config.getTitle());
        assertEquals("Juan Dela Cruz's Grade 11, 1st semester enrollment for S.Y. 2025-2026 goes back to Enrolled. "
                + "It no longer counts as dropped.", config.getMessage());
        assertEquals("Restore", config.getConfirmText());
        assertFalse(config.isSerious(), "Restore is not a red button");
    }

    @Test
    void restoringAnArchivedEnrollmentSaysItGoesBackToEnrolled() {
        ArchiveViewModel record = record("Dela Rosa", "Liza", 12, Semester.SECOND, EnrollmentStatus.ARCHIVED);

        ModalConfig config = ArchiveController.restoreConfirmConfig(record, () -> {});

        assertEquals("Restore Liza Dela Rosa's enrollment?", config.getTitle());
        assertEquals("Liza Dela Rosa's Grade 12, 2nd semester enrollment for S.Y. 2025-2026 goes back to Enrolled.",
                config.getMessage());
        assertEquals("Restore", config.getConfirmText());
        assertFalse(config.isSerious(), "Restore is not a red button");
    }

    @Test
    void deleteForGoodNamesThePersonAndSaysWhatStays() {
        ArchiveViewModel record = record("Dela Rosa", "Liza", 12, Semester.FIRST, EnrollmentStatus.ARCHIVED);

        ModalConfig config = ArchiveController.deleteConfirmConfig(record, () -> {});

        assertEquals("Delete Liza Dela Rosa's enrollment for good?", config.getTitle());
        assertEquals("This archived Grade 12, 1st semester enrollment for S.Y. 2025-2026 is removed and can't be restored. "
                + "Liza Dela Rosa's student record and other enrollments stay.", config.getMessage());
        assertEquals("Delete for good", config.getConfirmText());
        assertTrue(config.isSerious(), "Delete for good is a red button");
    }

    // A made-up enrollment for S.Y. 2025-2026
    private ArchiveViewModel record(String lastName, String firstName, int grade, Semester semester, EnrollmentStatus status) {
        return new ArchiveViewModel(new ArchiveDTO(1, "TEST-0000000001", lastName, firstName, "Santos",
                1, "2025-2026", grade, semester, 1, "ACAD", 1, "STEM", status));
    }
}
