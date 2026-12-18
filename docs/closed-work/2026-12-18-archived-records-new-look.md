# Archived Records new look

[Ticket #69](https://github.com/gvillaluz/enrollment-system/issues/69) is part of #44. Plan approved. **Implemented. Automated tests and the look check passed. The check in the running app is still to do.**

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
- What Restore and Delete for good do, the #67 fixes, their Audit Trail entries and their pop-up messages are unchanged.
- Removed, because nothing uses it now: the "both statuses" option in the archive filter. Each tab asks for one status.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db` (December 18, 2026): 257 tests, 1 failure and 2 errors, all in tests this work does not touch (see Found, not fixed). Those 3 pass when run alone, on this branch and on `main`. A second full run: 257 tests, no failures. After the review fix: 258 tests, no failures.
- `ArchiveConfirmTest` (3 new tests, no database): the restore popup for a Dropped and an Archived row, and the Delete for good popup. All 3 failed on their own checks against the old wording.
- `ArchiveScreenTest` (no database): the columns are exactly the ones above, with no Status column and only 2 dropdowns. The name search has its magnifier. The failed load shows its message.
- `ArchiveSchoolYearScreenTest` (made-up rows in the database, deleted after each test) has one new test: each tab shows its count, its line and only its own rows. "…" shows only on Archived rows.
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

Still to do by the user. Steps:

1. Open Archived Records. Dropped is picked, both tabs show a count, and the Dropped line shows under the tabs.
2. Click Archived. The line changes and only archived enrollments are listed.
3. Type part of a name, then pick a school year and a grade. The list and both counts change. Pick "All school years" again.
4. On the Dropped tab, the rows have Restore and no "…". On the Archived tab, "…" opens **Delete for good**.
5. Restore one record from each tab. The popup names the person, and the record leaves the list.
6. Use Delete for good on an archived record. The popup names the person, and the record leaves the list.
7. Check Audit Trail for the restore and delete entries.
8. Stop MySQL, press Refresh: "Couldn't load the list." shows, and the tabs show only their names. Start MySQL and press Refresh again.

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
- An older load can overwrite a newer one. If you click Dropped and then Archived quickly, and the Dropped list arrives last, the Archived tab shows Dropped rows until the next load. This could already happen with the search and filters; the tabs make it easier. Nothing wrong can be deleted, because "…" follows each row's own status. Student Records already guards against this (`latestLoad` in `StudentRecordViewModel`); that guard has no test yet.
- The empty list always says "Try another name, school year or grade.", even when no filter is set and the tab is simply empty.
