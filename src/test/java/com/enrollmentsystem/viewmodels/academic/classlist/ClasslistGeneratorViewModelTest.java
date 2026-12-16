package com.enrollmentsystem.viewmodels.academic.classlist;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests the line above the classlist that names the section and its number of students. No database.
class ClasslistGeneratorViewModelTest {

    @Test
    void summaryNamesTheSectionAndCountsStudents() {
        assertEquals("STEM 11-A · 38 students", ClasslistGeneratorViewModel.summaryFor("STEM 11-A", 38));
    }

    @Test
    void summarySaysStudentForExactlyOne() {
        assertEquals("ABM 12-B · 1 student", ClasslistGeneratorViewModel.summaryFor("ABM 12-B", 1));
    }

    @Test
    void summaryCountsAnEmptySection() {
        assertEquals("HUMSS 11-C · 0 students", ClasslistGeneratorViewModel.summaryFor("HUMSS 11-C", 0));
    }
}
