# Add Student: a known LRN adds a new enrollment (2026-12-13)

Ticket: #33 (parent #27). Plan approved.

## Database

No change.

## What was done

- `repositories/EnrollmentRepository.java`: the LRN lookup (`getEnrollmentDataByLRN`) now returns the student's most recent enrollment: newest school year first, then 2nd semester before 1st. Before, it returned whichever row the database gave first. All statuses count (Enrolled, Dropped, Archived).
- `viewmodels/enrollment/addstudent/EnrollmentFormViewModel.java`: typing a known LRN in "+ Add student" no longer switches the popup into Edit for that old enrollment. It fills in the student's details, requirements, track and strand, and leaves semester and section empty. Save then goes through Add, which creates a new enrollment in the active school year and refuses a duplicate semester (#29). The lines that fill the form are now shared by Edit and the LRN fill-in.

## Tests

| Test | Proves | Broken on purpose |
|---|---|---|
| `EnrollmentRepositoryTest.theLookupByLrnGivesTheMostRecentEnrollment` (local XAMPP `enrollment_db`, rolled back) | with enrollments in two school years and both semesters, the newest school year's 2nd semester is returned | failed before the change; failed with the order reversed, with the semester part removed, with the school year part removed, and with no order at all |

The rows are added out of order, so neither the first nor the last row added is the answer.

## Evidence (JDK 25, `mvnw.cmd`)

`clean test` (after the review fixes): `Tests run: 60, Failures: 0, Errors: 0`, BUILD SUCCESS.

## In-app check

There were no screen-control tools in this session, so the popup was checked with a temporary TestFX screen test (deleted afterwards, `target/` cleaned). It opened the real Add popup for Grade 11 against the local database and read only:

1. Known LRN (a local student whose enrollment has a section): first name, track, strand and the 5 ticked requirements were filled in; semester and section were empty. With the old popup code put back, the same check failed: "2nd Sem" was pre-selected.
2. Unknown LRN: the form stayed empty.

Not checked in the app (needs a save, which a screen test must not do): Save adds a second enrollment, both semesters show in the list, a duplicate semester is refused, Edit still updates. These are for the user to try (manual steps in the task report).

## Limits

- No local student had more than one enrollment, so "most recent" was checked by the automated test only.
- The screen test needed `--add-opens javafx.graphics/javafx.scene=org.controlsfx.controls` (passed through `JDK_JAVA_OPTIONS` for that run only). `javafx:run` already passes it; the Surefire settings in `pom.xml` do not, so screen tests of popups with warning marks need it too.
- Found while reading, not changed (listed for later):
  - Requirement ticks changed in the popup are never saved for an existing student, on Add or Edit: the popup never keeps the saved requirement row ids, so the update matches no row.
  - Previous-school fields (last grade level, last school) are never saved on Edit (same cause), and on Add for a known student they are not saved at all.
  - A student with no enrollment rows: typing their LRN fails quietly in the background instead of showing an empty form.
  - Changing a known LRN to an unknown one leaves the first student's details in the form.
- Edge case from the code review, fixed after approval in `EnrollmentFormController.java`: if staff picked a track, strand and section first and then typed a known LRN with the same track and strand, the section stayed shown on screen while the form had cleared it, so Save would store no section. The section dropdown now empties whenever the form clears the section. Checked by build and the full test suite only (60 pass); not yet tried in the app.

## Code review

Standards: no rule broken. The test now checks that a row was found before comparing ids (so an empty result fails on a check, not a crash), and one code comment was reworded. Spec: Add always creates a new enrollment and Edit is unchanged. It also found the section edge case above, now fixed.

## Data contract

- Tables and columns: none changed.
- Repository method: `EnrollmentRepository.getEnrollmentDataByLRN(conn, lrn)` → the student's most recent enrollment (newest school year, then 2nd before 1st), or `null` when none.
- Screens affected: the student popup ("+ Add student") on the Grade 11 / 12 enrolled lists.
- Error cases: unknown LRN → empty form; duplicate semester on Save → the #29 message, nothing written, popup stays open.
