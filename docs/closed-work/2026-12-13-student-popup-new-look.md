# Add Student: new look for the student popup (2026-12-13)

Ticket: #32 (parent #27). Plan approved, with the two fixes below added by the user. **Implemented; the in-app check is still to be done.**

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

## Limits

- White text on the app's orange (the Next and Save button) is below the usual readability contrast. It is the app's approved colour, also used by "+ Add student".
- One add, one edit and the opening time were not yet checked in the running app.

## Data contract

No stored data or tables changed.
