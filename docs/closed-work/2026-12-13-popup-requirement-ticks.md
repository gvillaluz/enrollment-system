# Requirement ticks in the student popup are now saved

## What was wrong

A requirement ticked or unticked in the student popup was lost on Save, with no error. It affected
Edit, and Add for a student already on record. The popup never loads the saved row's number, so the
update asked for row 0, which does not exist.

## What changed

`RequirementRepository.updateStudentRequirements` now finds the row by the student's LRN and the
requirement, as the Requirements Checklist already does. No table changes.

- Table and columns: `student_requirements.is_submitted`, found by `student_lrn` and `requirement_ref_id`.
- Method: takes each requirement's LRN, requirement number and ticked state; returns nothing.
- Screens: student popup (Edit, and Add for a student already on record).
- Errors: unchanged. A database error rolls back the whole save.

## Checks

- `RequirementRepositoryTest` (2 tests, local `enrollment_db`, rows rolled back): a tick and an untick
  sent without a row number are saved; another student's requirement is not changed. The first failed
  on the old query; the second failed when the student condition was removed on purpose.
- All tests: 61 run, 0 failures, 0 errors.
- Not checked in the running app.

## Limits

- Ticks lost before this fix are not recovered. Staff need to tick them again.
- A box ticked on a later save gets no submission date, the same as on the Checklist screen.
- If a returning student's details failed to fill in and staff typed them by hand, Add would now save
  the blank boxes over that student's ticks. Noted on #33.
- The saved row's number is still loaded and passed along but no longer used by any save.
