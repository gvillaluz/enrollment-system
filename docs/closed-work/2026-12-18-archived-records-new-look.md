# Archived Records new look

[Ticket #69](https://github.com/gvillaluz/enrollment-system/issues/69) is part of #44. Plan approved. **Implemented. Automated tests, the look check and the check in the running app passed.**

## Changes

- **Archived Records** uses layout B in the shared screen style. The wrong "Section Records" heading is gone. The heading is "Archived Records", with "Newest first." under it, and **Refresh** is a quiet button.
- **Dropped and Archived tabs** replace the Status dropdown and the Status column. Dropped opens first. Each tab shows its count, such as "Dropped · 2". The counts follow the name, school year and grade filters. After a failed load the tabs show only their names.
- **The line under the tabs:**
  - Dropped: "Enrollments for the semester a student left school. Restore one if it was marked as dropped by mistake."
  - Archived: "Enrollments put away because they were entered by mistake or twice. Restore one if it was archived by mistake."
- **Filters:** Student name (with a magnifier inside, as before), School year (with "All school years") and Grade, each with a label above it. The list updates as you type or choose.
- **Columns:** LRN, Name (last, first, middle), School year ("2025-2026"), Grade, Semester, Track, Strand and Actions. The Status column is gone. The last, first and middle name columns are now one Name column. Every other column is kept.
- **Wording:** "A.Y." is now "School year", "Year level" is now "Grade", "Term" is now "Semester" and "Permanent Delete" is now "Delete for good".
- **Row actions:** every row has **Restore**. Only Archived rows have "…" with **Delete for good** (red).
- **Confirm popups** name the person:
  - "Restore Juan Dela Cruz's enrollment?" says which enrollment goes back to Enrolled. On a Dropped row it adds "It no longer counts as dropped."
  - "Delete Liza Dela Rosa's enrollment for good?" says it can't be restored, and that the student record and other enrollments stay.
- **Loading:** an empty list says "No records found." and "Try another name, school year or grade." A failed load says "Couldn't load the list." with a Refresh button, and shows a red pop-up message.
- The wait cursor now stays on until a restore or delete has finished saving.
- **Quick clicks:** when you switch tabs or filters quickly, only the newest load fills the list. An older list or error that arrives late is ignored, so the Archived tab can no longer show Dropped rows. This is the same guard Student Records uses.
- What Restore and Delete for good do, the #67 fixes, their Audit Trail entries and their pop-up messages are unchanged.
- Removed, because nothing uses it now: the "both statuses" option in the archive filter. Each tab asks for one status.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db` (December 18, 2026): 257 tests, 1 failure and 2 errors, all in tests this work does not touch (see Found, not fixed). Those 3 pass when run alone, on this branch and on `main`. A second full run: 257 tests, no failures. After the review fix: 258 tests, no failures. After the quick-click fix: 260 tests, 2 failures and 2 errors in `SchoolYearFormScreenTest` and `ArchiveSchoolYearScreenTest`. Both add made-up school years starting in 1990. Both passed when run alone, and so did a second full run: 260 tests, no failures.
- `ArchiveConfirmTest` (3 new tests, no database): the restore popup for a Dropped and an Archived row, and the Delete for good popup. All 3 failed on their own checks against the old wording.
- `ArchiveScreenTest` (no database): the columns are exactly the ones above, with no Status column and only 2 dropdowns. The name search has its magnifier. The failed load shows its message.
- `ArchiveSchoolYearScreenTest` (made-up rows in the database, deleted after each test) has one new test: each tab shows its count, its line and only its own rows. "…" shows only on Archived rows.
- `ArchiveRecordsViewModelTest` (2 new tests, no database): the user opens Archived, then switches to Dropped, and the Dropped answer comes back first. When the old Archived list arrives late, the list still shows the Dropped row. When the old load fails late, no error is shown. A stand-in archive service holds each answer back, because a real database can't be made to answer in a chosen order; the screen logic under test is real. Both tests failed on their own checks before the guard was added.
- `ArchiveRepositoryTest` and `ArchiveServiceTest` pass. The 2 checks that used the removed "both statuses" option were updated.
- The new code was then broken on purpose in 6 ways, and the tests caught all 6 on their own checks:
  - a column renamed;
  - "It no longer counts as dropped." put on the wrong tab;
  - "…" shown on Dropped rows;
  - the Archived count counting Dropped rows;
  - the list no longer filtering by status;
  - the magnifier swapped for another icon.
- impeccable AI-slop check at 1116×650 with made-up rows: both tabs, the "…" menu, the Delete for good popup, the restore popup and the failed load. One problem was found and fixed: the School year dropdown was blank instead of saying "All school years".
- Code review (coding rules, and ticket #69 against the prototype): no rule broken. One fix: the magnifier in the name search was missing from layout B. It is back, and a second look check confirmed its spacing.

## Check in the running app

The user checked it in the running app and reported it done on December 18, 2026, with no problems raised. The steps given were: the tabs and their counts, the line under the tabs, the filters, "…" only on Archived rows, Restore from each tab and Delete for good with their Audit Trail entries, and the failed load with MySQL stopped.

## Limits

- No automatic test restores or deletes a record from the screen, because that would write to the database. The #67 tests cover what Restore and Delete for good save.
- While the list first loads, the tabs read "Dropped · 0" and "Archived · 0" for a moment, as in Manage Users.
- On the Dropped tab the space for "…" stays empty, so every Restore button lines up, as in the prototype.

## Data contract

- Tables and columns: none changed.
- `ArchiveRepository.getTotalRows(conn, filter)` and `getArchiveEnrollments(conn, filter)`: the filter's status (Dropped or Archived) is now always used. Before, an empty status meant both.
- Screens affected: Archived Records.
- Error cases: unchanged.

## Found, not fixed

- In the first full test run, 3 tests outside this work failed but passed when run alone and in the second full run. They seem to depend on what earlier tests leave behind:
  - `SchoolYearRepositoryTest.editIgnoresTheSchoolYearBeingEdited` found another school year starting in 1990 in the database;
  - `UserManagementScreenTest.pickerCountsEachRoleAndShowsOnlyItsUsersWithoutLoadingAgain` and `UserStatusPromptScreenTest.deactivatePromptSaysTheyCannotLogIn` found no logged-in user.
- If "…" is left open while the list reloads, Delete for good uses whatever record is in that row after the reload. The confirm popup names that person. If the row is now empty, nothing happens on screen and an error is written to the console. Nothing is deleted. Manage Users, Strands, Tracks and School Years use the same menu code.
- `SchoolYearFormScreenTest.editWithTheSameStartYearSaves` and `ArchiveSchoolYearScreenTest` failed once in the full run after the quick-click fix, and passed alone and in the next full run. They also add made-up school years starting in 1990, like the first item.
- The Student Records guard against late loads (`latestLoad` in `StudentRecordViewModel`) has no test yet.
- The empty list always says "Try another name, school year or grade.", even when no filter is set and the tab is simply empty.
