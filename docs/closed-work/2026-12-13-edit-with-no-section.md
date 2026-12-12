# Edit can save an enrollment that has no section

Closed 2026-12-13, branch `fix/edit-no-section`, from main after pull request #35.

## The problem

Editing an enrollment with no section always failed with "Failed to edit enrollment". The popup sends
`0` for "no section", Edit saved that `0`, and the database refused it because there is no section `0`.
Add already stored an empty section.

## What changed

- `EnrollmentMapper.toExistingModel`: section `0` from the popup becomes empty, as Add does.
- `EnrollmentRepository.updateEnrollment`: stores an empty section, as `addEnrollment` does.

## Tests

`clean test`: 58 tests, 0 failures. Both "no section" tests failed before the fix.

| Test | Proves | Seen failing before the fix |
|---|---|---|
| `anEditWithNoSectionKeepsTheSectionEmpty` | Edit no longer sends section 0 | `expected: <null> but was: <0>` |
| `anEditKeepsTheChosenSection` | A real section is not wiped | No, it guards existing behaviour |
| `anEnrollmentWithNoSectionCanBeUpdated` | The save accepts an empty section | `Unexpected exception thrown: NullPointerException` |

## Checked in the app

One made-up student in the local `enrollment_db`, confirmed with `SELECT` after each save.

| Did | Seen |
|---|---|
| Before the fix: Edit, Save | "Failed to edit enrollment" (foreign key on `section_id`) |
| After: changed the middle name, Save | Saved, section still empty |
| Chose STEM 11-1, Save | Saved with that section |
| Changed the middle name again, Save | Saved, section kept |

The student was deleted afterwards. Audit log rows 358 to 362 came from these checks (two logins,
three updates) and remain.

## Data

No table or column changes.

- Column: `enrollments.section_id`, which already allows empty.
- `updateEnrollment(connection, enrollment)`: an enrollment with no section id now writes empty.
- Screen: Add Student popup (Grade 11 and 12), Edit.
- Errors: any other database failure still shows "Failed to edit enrollment".

## Seen, not changed

`updateEnrollment` still prints the strand id and enrollment id to the console.
