# Add Student: new look for the student popup (2026-12-13)

Ticket: #32 (parent #27). Plan approved, with the two fixes below added by the user. **Implemented and checked with TestFX on the real list screen, at the user's request. Not looked at in the running app (see Limits).**

## What was done

- The popup matches prototype layout A in the Dashboard's colours: labels above the fields in two columns.
- The three tabs are now three pages with numbered steps 1, 2, 3 on top. The numbers are labels only; Next and Back move between pages.
- Title: "New student · Grade 11" or "Grade 12" when adding, the student's name when editing.
- "Clear this step", "1st semester", "2nd semester", "Returning learner (Balik-Aral) or transferee only", and "(if any)" or "(optional)" marks.
- Left out of the prototype because they would change behaviour: the "ALS graduate" switch (now a heading) and a locked Age box.
- No Edit loading screen: it was skipped in #30 and is in `backlog.md`.

## Fixes added to the ticket

- On Edit, "Clear this step" on page 1 also emptied the locked LRN, which could not be typed back. The LRN now stays.
- The "failed save" line that used the green success style could never run, because a save either succeeds or raises an error. The line was removed. A failed save shows the red message, as before.

## Tests

- New `EnrollmentFormScreenTest` (6 tests): Next stays on an empty page, Next and Back, both titles, "Clear this step" on page 2, and the LRN kept on Edit. Each failed on its own check when the code was broken on purpose.
- `pom.xml`: one Java option added to the test settings (approved), the same one `javafx:run` has, so ControlsFX can draw the required marks in tests.
- `clean test` with JDK 25 and the local XAMPP database: 65 tests, 0 failures, 0 errors.

## Screen check

Pictures of each step were taken with a temporary screen test (made-up student, then deleted) and checked for impeccable's generic-design signs. The faint hint text in empty fields was darkened.

## Check on the real list screen (TestFX, no window)

A temporary test drove the Enrolled students list against the local XAMPP `enrollment_db` (S.Y. of the active school year), signed in as staff account 8, with a made-up student (LRN 999900000032). It was deleted afterwards.

| Checked | Seen |
|---|---|
| Add, Grade 11 | Title "New student · Grade 11", age filled from birthdate, saved, popup closed; one Enrolled 1st semester row with section |
| Edit | Title is the student's name; LRN locked, hint hidden; track, strand, section and semester filled in |
| "Clear this step" on Edit | LRN kept, last name emptied |
| Edit, save | Popup closed; Audit Trail row "Updated enrollment". **The requirement ticked during Edit was not saved** (see below) |
| Grade 12 | Title "New student · Grade 12" |
| Archive | Status Archived |

The made-up student stays in the local database, archived. The check added Audit Trail rows 372 to 375 under staff account 8.

Opening times in milliseconds, click to first drawn layout, software drawing with no window. They compare old and new only; they are not the times staff will see.

| | First | Later Add | Later Edit |
|---|---|---|---|
| New popup | 1386 | 337, 282, 469 | 344, 153, 125 (first 481) |
| Old popup (`main`) | 1623 | 558, 551, 422 | 241, 231, 237 (first 502) |

## Found, not fixed

- **Requirement ticks changed in the popup are not saved** when the student already exists (Edit, and Add for a returning student). The popup never passes each requirement's saved row number to the save, so the update matches nothing. The same code is on `main`. The Requirements Checklist screen saves ticks another way.
- On Add, typing an existing LRN switches the popup to editing that enrollment (ticket #33).

## Limits

- White text on the app's orange (the Next and Save button) is below the usual readability contrast. It is the app's approved colour, also used by "+ Add student".
- The running app was not used: the dimmed background, the pop-in movement, the success messages and the half-second opening goal were not seen or timed there.

## Data contract

No stored data or tables changed.
