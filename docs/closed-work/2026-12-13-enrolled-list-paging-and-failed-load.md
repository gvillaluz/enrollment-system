# Enrolled students list: page count and failed load (2026-12-13)

Ticket: #48 (part of #44). Plan approved. **Done: automated checks passed, and the user did the checks in the running app.**

## What was done

- The page count now counts only "Enrolled" enrollments, like the list, so there are no empty pages at the end.
- A failed load shows the red pop-up and, in the table, "Couldn't load the list. Press Refresh to try again." The spinner stops and the page buttons unlock.
- "No records found." now appears only after a load that worked.
- If Refresh or a page change fails, the rows on screen are removed, because the table shows its message only when it has no rows.

## Checks

- `mvnw clean test`: 75 tests, no failures.
- New test `thePageCountMatchesTheEnrolledList` (local `enrollment_db`, made-up rows rolled back). Before the fix it failed on its own check: expected 2, got 4.
- A temporary screen test opened the list with no database connection: the message, one pop-up, unlocked page buttons and a still Refresh icon. After connecting, a search that matches nobody showed "No records found.". It was deleted afterwards.
- impeccable's AI-slop check on a picture of the failed state: passed (one plain sentence).
- Code review (standards and spec): two faults fixed. A successful load now clears the failed flag, and the page count is set last, so losing the last page does not flash "No records found.". A temporary test confirmed that JavaFX starts the new load at once; the reordering itself was not run on a real shrinking list.

A second temporary screen test opened the real list against the local database, read-only, after the review fixes. Both grades showed 54 pages (59 before). The last page held 3 rows for Grade 11 (904 students) and 14 for Grade 12 (915).

## Checked in the running app

The user reported these done on 2026-12-14, with no problems:

- Page 54 of Grade 11 and Grade 12 has students.
- With MySQL stopped in XAMPP, Refresh shows the pop-up and the message.
- With MySQL started again, Refresh brings the list back.

## Limits

- No automated test for the failed load: the spec (#44) says to check it in the running app.
- With no open school year the list also shows this message, because the app already treats that as a failed load.
- If two loads overlap and the older one fails after the newer one worked, the message replaces the newer rows. Refresh brings them back.
- The message is plain text. The icon, bold first line and extra Refresh button in `DESIGN.md` come with the shared style (#50).

## Data contract

No tables or columns changed. `EnrollmentRepository.getRowsCount` keeps its inputs and output; it now counts only "Enrolled" rows. Screen affected: the Enrolled students list (Grade 11 and Grade 12). A failed count or list load shows the message above.

## Found, not fixed

- In a 1280-wide test window, without the sidebar, the "School year" and "Semester" headings are cut off.
- After saving a student from page 2 or later, the list loads page 1's rows but the page buttons can stay on the old page (read in the code, not run).
