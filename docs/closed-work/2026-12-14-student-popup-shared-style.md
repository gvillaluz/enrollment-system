# Student popup moved onto the shared style (2026-12-14)

Ticket: #52 (part of #44). Plan approved. **Implemented and checked by automated tests and screenshot review. The user's approval of the look in the running app is still to be done.**

## What was done

- Added the shared popup and form field styles to `styles/shared/screen.css` using `DESIGN.md` colours: white popup card with 10 px rounded corners and soft shadow, header bar with bold 16 px title and close button, footer bar, bold field labels above 36 px fields, 2 px deeper-orange focus border with no glow, gray locked fields, and red error borders with red text and the alert icon underneath.
- Moved `EnrollmentForm.fxml` onto `styles/shared/screen.css` and removed all duplicated popup, field and button styles from `enrollmentform.css` so it keeps only what is special to the student popup (its 760×620 size, the 3-step bar, requirement checkboxes, radio buttons and birthdate calendar).
- Updated the student popup buttons and accents: **"Clear this step"** is now a bordered white button (`.second-btn`), **Back** uses `.second-btn`, **Next / Save** uses `.main-btn` (deeper orange with readable white text), and the active step circle, ticked boxes, selected radio dots and calendar highlight use the deeper orange and shared grays. Added a `"Close"` tooltip to the X button.
- Replaced the corner warning triangles in the student popup with red borders and one line of red text with a red alert icon under each missing or invalid required field (LRN, Last name, First name, Birthdate, Age, Sex, Semester, Track, Strand). Each message tells staff what to do, and clears once staff enters a valid value or presses **"Clear this step"**.
- Updated student save, load, archive and drop error messages so each says what failed and what staff can do next (for example, *"Couldn't save the student. Try again. If it keeps failing, ask an Admin."*).
- Moved the shared confirm popup (`ConfirmModal.fxml`, `ConfirmationModalController`, `ModalConfig`, `ViewNavigator`) onto `styles/shared/screen.css` and removed the unused `confirm-modal.css`.
- Updated the Enrolled students list's **Archive** and **Mark as dropped** confirm popups to name the student, semester and school year (never "he" or "she"), with **Cancel** and the red **Archive** / **Mark as dropped** button. The other four screens that share `ConfirmModal.fxml` (Manage Tracks, Manage Strands, Archived Records, Manage Users) now also use the cleaner shared confirm card while keeping their current wording until their own tickets.

## Where it differs from `DESIGN.md`

- The student popup keeps its wider 760 px two-column layout (and 620 px height so all inline errors fit without clipping), instead of the 440 px small-popup width used by single-column popups and confirm popups.

## Checks

- `mvnw clean test` (JDK 25, local XAMPP `enrollment_db`): 104 tests, 0 failures, 0 errors.
  - 9 existing student popup tests in `EnrollmentFormScreenTest` (Add, Edit, step navigation, "Clear this step", 2nd semester shortcut) plus 3 new tests: shared footer button styles and stylesheet, Step 1 inline red errors with alert icons and clearing, Step 2 inline red errors with alert icons and clearing on "Clear this step".
  - 3 new tests in `ConfirmModalScreenTest`: Mark as dropped confirm popup wording and red serious button, Archive confirm popup wording and red serious button, and existing 3-argument confirm configs still working for the other four screens.
  - All 12 `EnrollmentRepositoryTest` database tests (including duplicate checks) passed.
- Visual AI-slop check: screenshots of Step 1 (empty/focused), Step 1 (all errors), Step 2 (all errors), and both student confirm popups were captured with a temporary TestFX test (deleted afterwards) and checked against `DESIGN.md` and impeccable's craft-floor rules. Passed; added top spacing above group headings so each heading sits closer to its own fields.
- Two-axis code review (Standards and Spec) passed after fixing its findings: removed an unlisted darker-red hover shade from `.serious-btn`, added a null check for semester in the confirm popup text, allowed long student names to wrap cleanly in the confirm popup title, cleared the Age error immediately while typing, made the LRN format message accurate for any non-12-digit entry, and chained the underlying SQL exceptions in `EnrollmentService`.

## To check in the running app

1. Start XAMPP MySQL, run `mvnw.cmd javafx:run` (JDK 25), sign in, and open **Grade 11 → Enrolled students**.
2. Click **Add student**: check that **"Clear this step"** is a white bordered button, **Next** is the deeper orange, clicking in a field shows the 2 px deeper-orange border with no glow, and hovering the X shows **"Close"**.
3. Leave Step 1 empty and click **Next**: every required field shows a red border and a red error line with an alert icon below it, with nothing cut off. Type a short LRN, then a valid 12-digit LRN, and confirm the error updates and clears.
4. Fill Step 1, click **Next**, then click **Next** again on empty Step 2: Semester, Track and Strand show red errors with alert icons; press **"Clear this step"** and confirm the errors clear.
5. Verify **Add**, **Edit**, the **duplicate check** and **Enroll for 2nd semester** still work as before.
6. Click **Archive** and **Mark as dropped** on a row (then press **Cancel**): confirm each popup names the student, semester and school year, wraps cleanly, and shows **Cancel** plus the red action button.

## Data contract

No stored data, tables, columns or repository methods changed. Screens affected: Student popup (Add, Edit, 2nd semester shortcut), Enrolled students list confirm popups, and the shared confirm popup style used by Manage Tracks, Manage Strands, Archived Records and Manage Users.

## Found, not fixed

- In `EnrollmentFormViewModel.getStudentInfoByLRN`, a failed LRN auto-fill lookup has no error handler, so a database error during auto-fill stays silent (pre-existing).
