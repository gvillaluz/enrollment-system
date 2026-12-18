package com.enrollmentsystem.viewmodels.admin.audit;

import com.enrollmentsystem.enums.AuditAction;
import com.enrollmentsystem.enums.AuditModule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests the line above the Audit Trail table that counts the entries and names the filters used. No database.
class AuditTrailViewModelTest {

    @Test
    void summarySaysEntryForExactlyOneWithNoFilters() {
        assertEquals("1 entry", AuditTrailViewModel.summaryFor(1, "", null, null, null, null));
    }

    @Test
    void summaryNamesTheModuleAndTheStartDate() {
        assertEquals("6 entries · User Management · from Dec 1, 2026",
                AuditTrailViewModel.summaryFor(6, "", null, AuditModule.USER_MANAGEMENT, LocalDate.of(2026, 12, 1), null));
    }

    @Test
    void summaryNamesTheUserTheActionAndTheEndDate() {
        assertEquals("0 entries · user \"registrar01\" · Add · to Dec 18, 2026",
                AuditTrailViewModel.summaryFor(0, "registrar01", AuditAction.ADD, null, null, LocalDate.of(2026, 12, 18)));
    }

    @Test
    void summaryUsesTheReadableModuleName() {
        assertEquals("40 entries · Login",
                AuditTrailViewModel.summaryFor(40, null, null, AuditModule.AUTH_MANAGEMENT, null, null));
    }
}
