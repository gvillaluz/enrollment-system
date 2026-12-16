# Run Batch Sectioning bug fixes (2026-12-17)

Ticket: #58 (part of #44). Plan approved. **Implemented and automated checks passed. The check in the running app is not done yet.**

## What was done

- Batch sectioning counts a student once per school year. A student enrolled in both semesters is one person when the number of sections is worked out.
- When sections are saved, every Enrolled enrollment of that student (same school year, grade and strand) gets the same section.
- A class size of 25 is now accepted. 24 and 41 are still refused; 40 is accepted.

## Checks

- `mvnw clean test`: 126 tests, no failures.
- New database tests (local `enrollment_db`, made-up rows rolled back), in `BatchSectioningRepositoryTest`:
  - `savingASectionLeavesOtherStudentsAndDroppedEnrollmentsAlone`: another student's enrollment and a Dropped enrollment of the same student keep no section.
  - `theStudentListCountsAStudentEnrolledInBothSemestersOnce`: expected 2 (two students, three enrollments). With the old query it failed on its own check: expected 2, got 3. With the grouping removed on purpose it failed the same way.
  - `savingASectionGivesBothSemestersOfAStudentTheSameSection`: with the save limited to the first semester on purpose, it failed on its own check (second semester had no section).
- New screen-logic tests, in `BatchSectioningViewModelTest`: 24 refused; 25 and 40 accepted; 41 refused. Each of four deliberate breaks (25 refused, 40 refused, no lower limit, no upper limit) failed on its own check.

## Not checked in the running app

The ticket asks for a check in the running app. It was not done:

- Entering 25 passes the check and starts a real sectioning run. That deletes and recreates the sections of the open school year in the local `enrollment_db`. The approval given was only for trying 24 and 25 without a real run, which cannot be done for 25.
- Needs the Admin login, which only the user has.

To check: log in as Admin, open Run Batch Sectioning, enter 24 and see "Invalid Target Capacity (25-40)." Then (on a local database you accept being re-sectioned) enter 25, run it, and open Classlist Generator for a student enrolled in both semesters: that student must be in one section only.

## Limits

- Tests cover the student list and the saving. The step that works out how many sections to make runs inside the service and saves permanently, so it has no automated test.
- The class size tests call `isValidClassSize` directly. Nothing automated proves the screen uses it, so putting the old check back inside `activateSectioning` would not fail a test. Check by entering 24 and 25 in the running app.
- When a student has two enrollments in the same school year with a different strand or grade, they are treated as two students and may land in two sections.

## Data contract

No tables or columns changed.

- `BatchSectioningRepository.getAllEnrolledStudents(schoolYearId)`: same input; the list now has one row per student per school year, grade and strand. The row carries the first semester's enrollment id and semester.
- `BatchSectioningRepository.saveUpdatedRecords(records)`: same input; each record's section is saved on all that student's Enrolled enrollments in the same school year, grade and strand.
- `BatchSectioningViewModel.isValidClassSize(classSize)`: new; true from 25 to 40.
- Screens affected: Run Batch Sectioning. Classlist Generator and Student Records show the result.
- Errors: a class size outside 25-40 shows "Invalid Target Capacity (25-40)."

## Found, not fixed

- Sections are sized by `students / class size`, and a leftover of 9 or fewer students is added to the existing sections, so a section can end up above 40.
- The viewmodel prints the entered class size to the console.
