package com.enrollmentsystem.viewmodels.enrollment.batchsectioning;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests the class size rule (25 to 40, both included) and the last-run words. No database.
class BatchSectioningViewModelTest {

    @Test
    void aClassSizeBelow25IsRefused() {
        assertFalse(BatchSectioningViewModel.isValidClassSize(24));
    }

    @Test
    void classSizes25And40AreAccepted() {
        assertTrue(BatchSectioningViewModel.isValidClassSize(25));
        assertTrue(BatchSectioningViewModel.isValidClassSize(40));
    }

    @Test
    void aClassSizeAbove40IsRefused() {
        assertFalse(BatchSectioningViewModel.isValidClassSize(41));
    }

    @Test
    void lastRunLineSaysWhoWhichYearAndWhen() {
        assertEquals("Last run by Jose Ramirez for S.Y. 2026-2027 on June 10, 2026, 9:14 AM.",
                BatchSectioningViewModel.lastRunText("Jose Ramirez", "S.Y. 2026-2027", LocalDateTime.of(2026, 6, 10, 9, 14)));
    }
}
