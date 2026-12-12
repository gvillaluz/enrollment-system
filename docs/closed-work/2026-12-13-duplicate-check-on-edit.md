# Duplicate check on Edit (2026-12-13)

Ticket: #29 (parent #27). Plan approved. Two fixes found during the in-app check were approved as part of this ticket.

## Database

No change.

## What was done

- `repositories/EnrollmentRepository.java`: `checkEnrollmentExists` can leave out one enrollment (the one being edited).
- `services/EnrollmentService.java`: Edit now refuses a second enrollment for the same semester and school year, before anything is written. The school year is read from the saved enrollment. Add and Edit show the same message.
- `controllers/dashboard/enrollment/EnrollmentFormController.java`: choosing "2nd Sem" saved 1st, because the button text did not match the semester name. The button itself now decides the semester.
- `viewmodels/enrollment/addstudent/EnrollmentFormViewModel.java`: Edit could open the student's first enrollment instead of the clicked one, because the LRN auto-fill meant for Add also ran. The popup is now marked as editing before the fields are filled.

## Tests (local XAMPP `enrollment_db`, rolled back)

All in `EnrollmentRepositoryTest`.

| Test | Proves | Broken on purpose |
|---|---|---|
| `theEnrollmentBeingEditedIsNotCounted` | an edit is not refused because of itself | edited row not left out |
| `anotherEnrollmentForTheSameSemesterAndSchoolYearIsFound` | the real duplicate is found | nothing is ever found |
| `theSameSemesterInAnotherSchoolYearIsNotCounted` | another school year does not block | school year ignored |
| `theOtherSemesterIsNotCounted` | the other semester does not block | semester ignored |
| `archivedAndDroppedEnrollmentsAreStillFound` | Archived and Dropped count too | only Enrolled counted |
| `withNothingLeftOutAnEnrollmentIsFound` | Add's use of the check still works | nothing is ever found |

Each broken version failed on the test's assertion. `theEnrollmentBeingEditedIsNotCounted` was also seen failing before the code existed.

The two fixes in the popup have no automated test. They were checked in the app.

## Evidence (JDK 25, `mvnw.cmd`)

`clean test`: `Tests run: 55, Failures: 0, Errors: 0`, BUILD SUCCESS.

## In-app check (done by Claude with screen control, test Admin login, made-up students)

1. Edit on a 2nd semester row opens that enrollment, with track, strand and section filled in.
2. Refused edit (2nd changed to 1st): the message names the 1st semester, the popup stays open with the typed name and the chosen semester, database unchanged.
3. Allowed edit (1st changed to 2nd, no other 2nd semester): saved.
4. Save without changing the semester: saved.
5. Refused add (Add New, known LRN, the other semester): the message names the 2nd semester, the popup stays open with the typed name, database unchanged.
6. The made-up students were deleted afterwards.

## Limits

- Add New with an LRN the system already knows: the auto-fill makes Save change the old enrollment instead of adding one. So the refused add in step 5 went through the Edit check. Not changed here; this is #33.
- Ticked requirement boxes staying after a refused save were not checked.
- Archived, Dropped and other-school-year cases were checked by tests only, not in the app.
- So "Add is still refused" is only partly met: keeping the auto-filled semester updates the old enrollment instead of refusing (#33).
- From reading the code, an enrollment with no section cannot be saved from Edit: Add stores an empty section, Edit writes `0`, and the database refuses it. This was so before this change. Not tried in the app.
- If two enrollments for the same semester and school year already exist, any edit to either one is refused, even a name correction. None existed in the local database.
- The tests need XAMPP MySQL running.

## Data contract

- Tables and columns: none changed.
- Repository method: `EnrollmentRepository.checkEnrollmentExists(conn, lrn, semester, schoolYearId, excludedEnrollmentId)` → true when another enrollment exists. Add passes `0`, so nothing is left out.
- Screens affected: the student popup (Add New and Edit) on the Grade 11 / 12 enrolled lists.
- Error cases: duplicate → message, nothing written.
