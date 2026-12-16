package com.enrollmentsystem.viewmodels.enrollment.batchsectioning;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests the class size rule (25 to 40, both included). No database.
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
}
