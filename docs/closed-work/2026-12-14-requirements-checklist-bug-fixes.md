# Requirements Checklist bug fixes (2026-12-14)

Ticket: #53 (part of #44). Plan approved. **Implemented and automated checks passed. The checks in the running app were run, including with MySQL stopped.**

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

## Checked in the running app (2026-12-14)

Done with Orca's screen control, signed in with a local test account, on the made-up student "Testcheck Ticket":

- Page 140 is the last page and holds 11 students, matching the database (1,818 enrolled).
- Ticked and unticked boxes stayed as chosen after Refresh, and the database matched.
- A note was added, edited, resolved and undone, and the database matched each step.
- A spaces-only note was not saved and showed "Type a note before saving."
- After the notes window closed, the row's badge showed 1.

With MySQL stopped in XAMPP:

- Adding a note showed "Couldn't save the note. Try again." and kept the typed text.
- Resolving a note showed "Couldn't resolve the note. Try again."
- Ticking a box showed "Couldn't save the tick. Try again." and the box unticked itself.
- Opening the notes showed "Couldn't load the notes. Try again."
- Refresh showed the red pop-up and "Couldn't load the list. Press Refresh to try again." in the table, and the spinner stopped.
- After MySQL was started again, Refresh brought the list back.

The test student was put back afterwards: all boxes unticked, confirmed in the database. The test note (id 57) stays, marked resolved, because the app cannot delete notes. The check added Audit Trail entries 391 to 401.

Not tried with MySQL stopped: undoing a resolved note and saving an edited note. The page buttons could not be checked, because the search left only one page.

## Red style in the notes window

The checks above found that pop-ups raised inside the notes window were plain grey, because that window does not load the red style. They are now attached to the main window, which has it.

- The screen test failed on the grey colour before the fix and passes after it.
- Checked once with a real window, using the blank-note warning: the pop-up is solid red, in front of the dimmed background, and its X closes it. impeccable's AI-slop check on that picture: passed (the same red bar as the rest of the app).
- Save, resolve and undo use the same code. They were not run again with MySQL stopped after this change.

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

- Searching while on page 2 or later makes the table disappear until the search is cleared. The code before this ticket does the same. Parked in `backlog.md`.
- The notes box has no length limit, but the database column holds 255 characters (read in the code, not tried).
- Unused code already in the checklist: `RequirementRepository.searchRequirementsByStudentName` and `RequirementsSummaryViewModel.onChangeCheckbox`.
