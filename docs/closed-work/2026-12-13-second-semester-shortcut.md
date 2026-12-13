# Add Student: "Enroll for 2nd semester" shortcut (2026-12-13)

Ticket: #34 (parent #27). Plan approved. **Status: implemented; successful save checked in the app, refusal message not yet confirmed.**

## Database

No change.

## What was done

- `controllers/dashboard/enrollment/EnrollmentController.java`: 1st semester rows have a fourth action icon, "Enroll for 2nd semester". On 2nd semester rows its spot stays empty. Edit and the shortcut open the popup through the same method (`openFromRow`).
- `controllers/dashboard/enrollment/EnrollmentFormController.java`: `fillForSecondSemester` titles the popup "<name> · 2nd semester" and locks the semester and the LRN. The LRN lookup is skipped, the saved track, strand and section are selected, and "Clear this step" keeps 2nd semester.
- `viewmodels/enrollment/addstudent/EnrollmentFormViewModel.java`: fills the form from the 1st semester enrollment with the semester set to 2nd. Save goes through Add, so it creates a new enrollment and refuses a duplicate (#29).
- `Enrollment.fxml`: the Actions column is at least 148 wide (was 114).
- Also fixed (approved): if staff changed the strand and picked no section, the section box was empty but the old section was still saved. This affected Edit too.

## Tests

| Test (`EnrollmentFormScreenTest`) | Proves | Seen failing |
|---|---|---|
| `titleNamesTheStudentAndTheSecondSemester` | the popup says whose 2nd semester it is | before the title was set |
| `secondSemesterIsChosenAndLocked` | 2nd semester is chosen; it and the LRN can't be changed | before the locks |
| `clearThisStepKeepsTheSecondSemester` | clearing step 2 keeps the locked semester | before the semester was put back |

The section-box fix was checked with a temporary test (deleted): before the fix the box was empty and section 5 would still be saved; after it, no section.

## Evidence (JDK 25, `mvnw.cmd`)

`clean test`: `Tests run: 71, Failures: 0, Errors: 0`, BUILD SUCCESS.

## In-app check

A temporary TestFX screen test (deleted, `target/` cleaned) ran against the local `enrollment_db`, read only; enrollment and audit row counts were the same before and after.

- Grade 11 and Grade 12 lists: the icon showed on every 1st semester row on screen and on no 2nd semester row.
- Popup from a Grade 11 row: title, locked LRN and semester, sex, track, strand and section filled in, still so after 4 seconds; Next reached step 3 with a Save button.
- Look: the new icon matches the other three. At an 1100 wide test window some narrow columns are cut off, as they already were before; the wider minimum makes this slightly more so. Above about 1480 table width the column is sized by its share as before.

Save check, done by the user on a made-up Grade 12 student; rows read before and after:

- One 2nd semester enrollment was added (enrollments 2003 → 2004), with the same track and strand and the section picked in the popup.
- The 1st semester enrollment is still 1st, Enrolled, with no section.
- The activity log has one "Update" (the student) and one "Add" (the enrollment).
- The user reported the repeat try done. There is still only one 2nd semester enrollment. The message and the popup staying open are not yet confirmed.

## Limits and found while reading (not changed)

- For a student already on record, the previous-school fields are not saved (also noted for #33).
- `EnrollmentController` prints the student's LRN to the console when Edit is clicked. The new shortcut does not.
- A saved section that is not in the list for its strand and grade shows as "Select section" but is still saved. Affects Edit too.
- Student details and requirement ticks belong to the student, not to one semester, so changing them in this popup also changes what the 1st semester enrollment shows.

## Design check

AI-slop check (impeccable): the new icon comes from the same icon set, size and hover style as the other three row actions, has a tooltip that names the action, and adds no decoration.

## Code review

Standards: the console print of the LRN on Edit is against the "no student data in logs" rule (older line, left for the user to decide). The new flag was renamed to `isSecondSemesterShortcut`. Spec: nothing missing in the code and no extra behaviour.

## Data contract

- Tables and columns: none changed.
- Repository methods: none changed. Save uses the Add path: it updates the student and requirement ticks, then adds one enrollment in the active school year.
- Screens affected: the Grade 11 and Grade 12 enrolled lists and the student popup.
- Error cases: the student already has a 2nd semester enrollment this school year → the #29 message, nothing written, popup stays open.
