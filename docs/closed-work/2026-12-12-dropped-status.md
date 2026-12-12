# Dropped status: mark as dropped, and Dropped records in Archived Records (2026-12-12)

Ticket: #16 (parent #14). Plan approved, with "Mark as dropped" saved in the Audit Trail as the existing "Update" action.

## Database

No change was needed. A read-only check of local `enrollment_db` showed `enrollments.enrollment_status` and `audit_log.action_type` are both `varchar(255)`, so `'Dropped'` is accepted as it is.

## What was done

- `enums/EnrollmentStatus.java`: new `DROPPED("Dropped")`.
- `repositories/EnrollmentRepository.java`: `markEnrollmentAsDropped` changes one enrollment to Dropped, only if it is Enrolled.
- `services/EnrollmentService.java`: `markEnrollmentAsDropped` with the same login check as Archive; saves "Marked enrollment as dropped: <LRN>" (action Update, module Enrollment) when a row changed.
- `viewmodels/enrollment/addstudent/EnrollmentViewModel.java`, `controllers/dashboard/enrollment/EnrollmentController.java`: a "Mark as dropped" icon (third action on each row), a confirmation box, then the table reloads.
- `utils/filters/ArchiveFilter.java`: new `status` (empty means both).
- `repositories/ArchiveRepository.java`: the list and the count include Archived and Dropped, with an optional status filter. `deleteRecord` returns how many rows it removed; its query still removes only Archived rows.
- `services/ArchiveService.java`: the delete Audit Trail entry is saved only when a row was really removed.
- `viewmodels/admin/archive/ArchiveRecordsViewModel.java`, `controllers/dashboard/admin/ArchiveController.java`, `views/dashboard/admin/ArchivedRecords.fxml`: a Status dropdown (All Statuses / Dropped / Archived); Delete is hidden on Dropped rows; the STATUS column was given a real width (it was set to -1 and never showed).
- Restore was not changed: it already turns any record into Enrolled and saves an Audit Trail entry.
- The Enrollment table, Student Records, Requirements Checklist and Batch Sectioning were not changed: they already list only Enrolled rows.

## Tests (local XAMPP `enrollment_db`, rolled back)

| Test | Proves | Broken on purpose | Result when broken |
|---|---|---|---|
| `EnrollmentRepositoryTest.markAsDroppedChangesOnlyThatEnrollment` | the other semester stays Enrolled | `enrollment_id = ?` changed to `>= ?` | `expected: <1> but was: <2>` |
| `EnrollmentRepositoryTest.markAsDroppedLeavesAnArchivedEnrollmentUnchanged` | only Enrolled can be marked | "only Enrolled" rule removed | `expected: <0> but was: <1>` |
| `ArchiveRepositoryTest.restoreTurnsDroppedIntoEnrolled` | Restore works for Dropped | Restore stops setting Enrolled | `expected: <Enrolled> but was: <Dropped>` |
| `ArchiveRepositoryTest.deleteRemovesAnArchivedRowButLeavesADroppedRow` | Dropped can never be deleted | "only Archived" delete rule removed | `expected: <0> but was: <1>` |
| `ArchiveRepositoryTest.statusFilterReturnsTheRightRows` | filter gives both / only Dropped / only Archived, and the page count matches | filter ignores the chosen status | `expected: <1> but was: <2>` |

The two "mark as dropped" tests and the filter test were also seen failing before the code existed (test-first).

## Evidence (JDK 25, `mvnw.cmd`)

| Check | Result |
|---|---|
| `clean test` | `Tests run: 6, Failures: 0`, BUILD SUCCESS |
| `compile` | BUILD SUCCESS |
| Made-up rows left after tests | 0 |

## In-app check (done by Claude with screen control, test Admin login)

1. Enrollment table (Grade 11): new icon on every row. Marked LRN 202600000690 (1st sem) as dropped: confirmation box, toast "Enrollment marked as dropped", row left the table. Database: enrollment 1031 = Dropped.
2. Gone from Student Records (LRN search) and Requirements Checklist (name search). Dashboard Grade 11 count went 904 → 903.
3. Archived Records: record listed with STATUS "Dropped", only RESTORE offered. Filter Archived hides it, Dropped shows it.
4. Restore: toast "Enrollment record successfully restored", back in the Enrollment table.
5. Archived the same enrollment: Archived Records shows STATUS "Archived" with RESTORE and DELETE. Restored it (not deleted).
6. Audit Trail: 333 Update "Marked enrollment as dropped", 335 Update restore, 336 Archive, 337 Update restore.
7. Final state: enrollment 1031 Enrolled; 0 Dropped rows in the database.

Found and fixed during the check: the confirmation text was cut off (shortened), and the STATUS column had no width (fixed).

## Limits

- Batch Sectioning was not run in the app (it would re-section real students). Its query lists only Enrolled rows, so Dropped rows are left out.
- The test needs XAMPP MySQL running.

## Data contract

- Tables and columns: `enrollments.enrollment_status` now also holds `'Dropped'`; `audit_log` gets new descriptions only.
- Repository methods:
  - `EnrollmentRepository.markEnrollmentAsDropped(conn, enrollmentId)` → rows changed (1, or 0 if not Enrolled or not found).
  - `ArchiveRepository.getArchiveEnrollments(conn, filter)` / `getTotalRows(conn, filter)` → Archived and Dropped rows; `filter.status` null = both.
  - `ArchiveRepository.deleteRecord(conn, id)` → rows removed (0 for Dropped).
- Screens affected: Enrollment table (Grade 11 / 12), Archived Records. Lists that hide Dropped rows without changes: Student Records, Requirements Checklist, Batch Sectioning, Dashboard counts.
- Error cases: not Enrolled → "Failed to mark enrollment as dropped."; database error → error toast; deleting a Dropped row → "Failed to delete record." and no Audit Trail entry.
