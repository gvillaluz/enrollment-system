# Status names match the database: Archived (2026-12-12)

Ticket: #15 (parent #14). Option A+ approved: the Archived Records list carries each row's status, and its STATUS column shows it.

## What was done

- `enums/EnrollmentStatus.java`: `ARCHIVE("Archive")` became `ARCHIVED("Archived")`, the same text the database stores. Before, an "Archived" row was read as Enrolled.
- `dtos/ArchiveDTO.java`: new `status` field.
- `repositories/ArchiveRepository.java`: `getArchiveEnrollments` fills `status` from `enrollment_status`.
- `viewmodels/admin/archive/ArchiveViewModel.java` and `controllers/dashboard/admin/ArchiveController.java`: the STATUS column in Archived Records (always empty before) now shows the status, the same way the Enrollment table does.
- `src/test/.../repositories/ArchiveRepositoryTest.java`: the project's first database test (see pattern below).
- The archive, restore and delete queries were not changed; they already used `'Archived'`.

## Database test pattern

- Connects to the local XAMPP `enrollment_db` using `database.properties`.
- Turns off auto-saving, adds made-up rows (school year 1990-1991, track, strand, user, student `TEST-0000000001`, one Archived enrollment), calls the repository with that connection, checks the result, then rolls back.

## Evidence (JDK 25, `mvnw.cmd`)

| Check | Result |
|---|---|
| Test before the text fix | `expected: <ARCHIVED> but was: <ENROLLED>`, BUILD FAILURE |
| Test after the fix | `Tests run: 1, Failures: 0`, BUILD SUCCESS |
| Old text "Archive" put back on purpose | fails again with the same message |
| `clean test` after restoring the fix | `Tests run: 1, Failures: 0`, BUILD SUCCESS |
| `compile` | BUILD SUCCESS |
| Made-up rows left in the database after the tests | 0 |

## Limits

- Rolled-back inserts still move the tables' auto-number counters forward (normal MySQL behaviour). No rows are saved.
- The test needs XAMPP MySQL running; if it is off, the test fails with a connection error.
- Manual check in the app not yet done (see below).

## Manual check

1. Run the app, open the Enrollment table, archive a record.
2. Open Archived Records: the record is listed and STATUS shows "Archived".
3. Restore it: it leaves Archived Records and is back in the Enrollment table.
