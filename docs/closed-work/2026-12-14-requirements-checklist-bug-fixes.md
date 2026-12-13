# Requirements Checklist bug fixes (2026-12-14)

Ticket: #53 (part of #44). Plan approved. **Implemented and automated checks passed. The checks in the running app are not done yet.**

## What was done

- The page count now counts only "Enrolled" students, like the list, so there are no empty pages at the end.
- A tick that fails to save puts itself back and shows "Couldn't save the tick. Try again." A save that changes no row in the database also counts as failed.
- A failed load shows the red pop-up and, in the table, "Couldn't load the list. Press Refresh to try again." The spinner stops and the page buttons unlock.
- The notes window now shows a message when the notes can't be loaded, saved, resolved or undone.
- A blank or spaces-only note is refused with "Type a note before saving."
- **Note badge: the suspected bug was real and is fixed.** After the table reused a row, that row could show another student's note count. The Notes column also no longer sorts when its heading is clicked.

## Checks

- `mvnw clean test`: 95 tests, no failures.
- Each new test failed before its fix. Two checks that could not fail that way (two quick clicks, and the failed-load pop-up) were shown to fail by breaking the code on purpose.
- The database tests use the local `enrollment_db` with made-up students. The page count test rolls its rows back. The missing-row test changes nothing, because its student does not exist.
- impeccable's AI-slop check on a picture of the failed-load screen: passed (one plain sentence).
- Code review (standards and spec): fixed a tick that could disagree with the database after mixed results from quick clicks, a pop-up check that an older pop-up could satisfy, and a repeated block of code.

## To check in the running app

1. Requirements Checklist: the last page has students.
2. Tick and untick a box, press Refresh, and see that the last choice stayed.
3. Open a student's notes. Add, edit, resolve and undo a note. Try to add a note that is only spaces.
4. Close the notes window and see that the badge on that row is right.
5. Stop MySQL in XAMPP. Then: tick a box, save a note in an open notes window, click a notes icon, and press Refresh. Each should show its red message (after about 5 seconds).
6. Start MySQL again and press Refresh.

## Limits

- The badge test failed twice during development with a correct-looking fix: once before the test was made to redraw the table after scrolling, and once after. The second time was 1 run in about 420. The cause was not found, so the test may fail now and then. It has not been seen in the running app.
- No automated test covers a tick that saves successfully, or the page count shrinking while you are on the last page.
- If two loads overlap and the older one fails after the newer one worked, the message replaces the newer rows. Refresh brings them back. The Enrolled students list behaves the same way (#48).
- With no open school year the list also shows the failed-load message, as before this change the app treated it as a failed load.
- The message is plain text. The icon, bold first line and extra Refresh button in `DESIGN.md` come with the shared style (#50).

## Data contract

No tables or columns changed.

- `student_requirements`: `RequirementService.updateStudentRequirement` (LRN, requirement number, ticked or not) now fails when no row was changed. The Audit Trail entry is written only after a real save, as before.
- `enrollments`: `RequirementRepository.getRequirementRowCount` keeps its inputs and output; it now counts only "Enrolled" rows.
- `requirement_notes`: blank notes are no longer sent to the database.
- Screens affected: Requirements Checklist and its notes window.
- Error cases: database unreachable, missing requirement row, blank note.

## Found, not fixed

- The notes box has no length limit, but the database column holds 255 characters (read in the code, not tried).
- Unused code already in the checklist: `RequirementRepository.searchRequirementsByStudentName` and `RequirementsSummaryViewModel.onChangeCheckbox`.
