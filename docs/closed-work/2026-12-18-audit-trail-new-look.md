# Audit Trail new look

[Ticket #70](https://github.com/gvillaluz/enrollment-system/issues/70) is part of #44. Plan approved. **Implemented. Automated tests and the look check passed. The check in the running app is waiting for the user.**

## Changes

- **Audit Trail** uses layout B in the shared screen style. "Audit Logs" is now "Audit Trail", with the line "Who did what, newest first." under it.
- **Filters** stack in a card on the left: User, Action, Module, From and To. **Clear filters** and **Apply filters** sit under them. Apply filters is the only orange button, and **Refresh** is quiet.
- **"Any"** is the first choice in Action and Module, shown in gray when picked. It clears only that filter. Clear filters still clears all five and reloads page 1.
- **Columns:** When (was Timestamp), User, Action, Module and What happened (was Description). The Log ID column is gone. The old screen had no User ID column.
- **The line above the table** names the count and the filters of the load that ran, such as "6 entries · User Management · from Dec 1, 2026". A user filter shows as `user "registrar01"`. The line is blank after a failed load (approved).
- **Empty list:** "No entries match these filters" / "Change a filter, or press Clear filters." (approved).
- **Failed load:** "Couldn't load the list." / "Press Refresh to try again." with a **Refresh** button in the table (approved), plus the red pop-up message as before.
- Filtering and paging (15 per page) work as before. Their code is unchanged.
- Apply filters, Clear filters and Refresh are locked while a list loads, like the page buttons. Before, a second load could start, and if the older one finished last it replaced the newer list (fixed on request after review).
- Removed because nothing uses them: the `logId` and `userId` values in `AuditViewModel`.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db`: 260 tests, no failures (December 18, 2026), before and after the review fixes. After the button lock: 261 tests, no failures.
- One run had an Archive test error ("Duplicate entry 'TEST-67-ARCHIVE'"), because the Archived Records worktree was running its tests against the same database at the same time. Once that run ended, the full suite passed.
- `AuditScreenTest` (9 tests) and `AuditTrailViewModelTest` (4) are the Audit Trail checks. Every new test failed on its own check against the old screen first.
- The review fixes were broken on purpose, and each new check caught its break: the line above the table not shown, and Clear filters in the wrong style.
- impeccable AI-slop check at 1116×650: the list, an open Action list and the failed load. Fixed: the When column cut off "PM", and the search icon sat badly in the User field.

## Check in the running app

Waiting for the user. Steps: each filter and Apply, "Any" in Action and Module (with the mouse and with the keyboard), Clear filters, the line above the table, paging past 15 entries, Refresh, the date pickers, the empty list, and the failed load with MySQL stopped.

## Limits

- No automatic test filters or pages through real entries on the screen. That code is unchanged, and `AuditRepositoryTest` covers the database side.
- Long "What happened" text is still cut off with "…".
- The whole line above the table is bold, as on the other new-look screens. The prototype bolds only the count.
- The empty-list message says "Change a filter" even when no filter is set (the approved wording).
- While loading, the screen shows a spinner, not the gray placeholder rows DESIGN.md describes. The page bar has no "Showing 1–15 of N". Neither is part of this ticket.

## Data contract

- Tables and columns: none changed.
- Repository methods: none changed.
- Screens affected: Audit Trail only.
- Error cases: a failed load shows the message with Refresh and a red pop-up. The line above the table is blank.

## Found, not fixed

- A failed load is only printed to the console (`System.out.println`), not logged properly. About ten other screens do the same, and the project has no logging set up, so fixing it is its own task.
- The stored Module value "Section Manangement" in `AuditModule` is misspelled. The screen already shows "Section Management". Correcting it would hide the entries already saved with that spelling, unless those saved rows are updated too.
- Two tests share made-up rows in the one local database, so test runs from two worktrees at once can collide.
- The filter-panel styles are now copied in three screen style files (Classlist Generator, Student Records, Audit Trail). Moving them to the shared style would change shared code.
