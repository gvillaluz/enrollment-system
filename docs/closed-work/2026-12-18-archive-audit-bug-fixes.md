# Archived Records and Audit Trail bug fixes (2026-12-18)

Ticket: #67 (part of #44). Plan approved. **Implemented, and checked by automated tests, code review and by the user in the running app (2026-12-18).**

## What was done

- **Restore is logged as "Restore".** It was saved as "Update". Entries saved before this change stay as "Update".
- **No duplicate on restore.** A restore is refused when the student has another enrollment for the same semester and school year, with the same message as Add and Edit. The enrollment being restored is left out of the check. If the check or the status change fails, nothing is saved.
- **All school years.** It is the first choice in the School Year dropdown of Archived Records.
- **Module names.** The Audit Trail shows "Login" and "Section Management" in the table and the Module dropdown. The stored words are unchanged.
- **Failed loads on both screens.** Red pop-up, old rows removed, spinner stopped, page buttons unlocked, and "Couldn't load the list. Press Refresh to try again." in the table. "No records found." shows only after a load that worked.
- **Refresh on Archived Records** also loads the School Year dropdown when it is empty. Not in the ticket; approved with the plan.

## Checks

- Full suite from clean: 230 tests, 0 failures.
- 15 new tests. 13 were written with the fixes. Before the fixes, 10 of them failed, each on its own check. The other 3 passed already: the restore for a student enrolled only in the other semester, and the two that find old "Login" and "Section Management" entries.
- Those 3 failed on their own checks when the code was broken on purpose: the duplicate check no longer left out the enrollment being restored, and the stored module words were changed.
- Also broken on purpose, on both screens: the pop-up removed, and the spinner left running. The failed-load tests caught each one. The code was then restored and compared: no difference.
- The code review led to 2 more tests (a good but empty load shows "No records found." after a failed one) and a stricter check that the pop-up is red. All failed on their own checks when the failed state was never cleared and the pop-up was made green.
- The tests use made-up rows in the local database. None were left behind.

## Checked in the running app

The user was given these checks, to do signed in as Admin with XAMPP running, and reported them done on 2026-12-18 with no problems raised:

1. Archived Records: pick a school year, then "All school years". Every year's records come back.
2. Restore a test record. It leaves the list. In the Audit Trail, filter Action by "Restore". The entry is there.
3. Audit Trail: the Module dropdown and column say "Login" and "Section Management". Filter by each one. Old entries show.
4. Stop MySQL and press Refresh on each screen. The pop-up and the table message show, the spinner stops and the page buttons unlock. Start MySQL and press Refresh. The list comes back.
5. With MySQL stopped, leave Archived Records and open it again. Start MySQL and press Refresh. The School Year dropdown has its choices.

## Limits

- The duplicate check also counts Archived and Dropped enrollments, as on Add and Edit. A student with two Dropped enrollments for the same semester and school year could have neither restored. Add and Edit refuse to make such a pair, and the local database had none.
- Two people restoring or adding at the same moment could still make a duplicate. Only a database rule can stop that.
- If two loads overlap and the older one fails last, the failed-load message replaces the newer rows. Refresh brings them back (same as Manage Users).
- The undo of a restore that fails partway has no automated test.
- A refused restore cannot be tried in the app, because Add and Edit already refuse to make the duplicate. The refusal and its message are tested below the screen. That the pop-up shows the message was only read in the code.
- If only the Audit Trail entry fails to save, the restore is still saved without it. Every screen that uses the shared logging code works this way.

## Data contract

No tables or columns changed. No repository method changed.

- `ArchiveService.restoreRecord` now uses `EnrollmentRepository.getEnrollmentEditData` and `EnrollmentRepository.checkEnrollmentExists`.
- Screens affected: Archived Records, Audit Trail.
- Errors: "This student already has a 1st (or 2nd) semester enrollment for this school year. Check the list and Archived Records."; "Failed to restore record." when the database fails or the record is gone; a failed load shows the message above.
