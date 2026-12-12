# Steps to change old Archived records to Dropped (2026-12-12)

Ticket: #17 (parent #14). Plan approved, accepting that the change is not saved in the Audit Trail.

## What was done

- `docs/dropout-conversion.md`: steps for the owner: back up, list Archived records (read-only), change only the listed ones to Dropped, check the counts (read-only), and load the backup if something went wrong.
- No application code and no database structure changed.

## Why database commands and not the app

"Mark as dropped" is on the Enrollment table, which lists only the active school year (`EnrollmentService` gets the open school year before reading the table). Records of older school years cannot be marked in the app.

## Checks

| Check | Result |
|---|---|
| Table and column names against `docs/schema.sql` | all found |
| Change query limited to the typed numbers and to Archived | yes |
| Change query left unfilled | the placeholder is not a column name, so MySQL would refuse the query (not run) |
| Student data in the guide | none |

## Limits

- The guide's backup, change and restore commands were never run.
- After the guide was written, the owner asked the agent to count the records (read-only, local `enrollment_db`): every school year had 0 Archived and 0 Dropped, so there was nothing to convert and no backup was made.
- The change writes no Audit Trail entry.
- The counts in step 4 are records (one per semester), not students.

## Data contract

- Tables and columns: the guide changes only `enrollments.enrollment_status`, from `'Archived'` to `'Dropped'`. It reads `enrollments`, `student`, `school_year` and `shs_strand`.
- Repository methods: none changed.
- Screens affected: no screen changed. Converted records show as Dropped in Archived Records, with Restore and no Delete.
- Error cases: unfilled placeholder gives an error and changes nothing; a number that is not Archived is not changed; a mistyped number that hits another Archived record would be changed, so step 3 first shows the chosen records by name.
