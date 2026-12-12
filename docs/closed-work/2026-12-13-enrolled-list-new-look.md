# Add Student: new look for the Enrolled students list (2026-12-13)

Ticket: #31 (parent #27). Plan approved. **Implemented; the screen was checked by the user. Edit, Archive and Mark as dropped were not run on the new look (see Limits).**

## What was done

- The list screen for Grade 11 and Grade 12 matches prototype layout A in the Dashboard's colours.
- The count beside "Enrolled students" is the Dashboard's enrolled count for that grade. A failed count shows nothing and does not stop the list.
- "+ Add student" button; columns "School year" and "Semester"; all columns kept.
- Page buttons stay as before in the new colours (approved). Refresh stays orange-outlined, like the Dashboard.
- `DashboardService.getEnrolledTotals()` added to read the counts. No database change and no new packages.

## Tests

No new tests (look and wording only). `clean test`: 58 tests, 0 failures.

## Checks in the running app (as Admin, S.Y. 2025-2026, local `enrollment_db`)

Run before the branch was updated with the latest `main`:

| Checked | Seen |
|---|---|
| Grade 11 list | Matches layout A; no heading cut off |
| Count, Grade 11 and 12 | 904 and 913, same as the database |
| Search by LRN, page 2, Refresh | Work |
| "+ Add student" (made-up student) | Added; Grade 12 count went to 914; "Unassigned" shown gray |
| Edit on that student (no section) | Popup opened; Save failed. Already fixed on `main` (#36), now part of this branch |

After the update the user checked the screen themself and approved it.

The made-up student (LRN 999900000031, one Grade 12 enrollment) stays in the local database. The check added Audit Trail rows 369 and 370, plus sign-ins.

## Limits

- Edit (save), Archive and Mark as dropped were not run on the new look: the Audit Trail has no row for them after the update. Their click code is unchanged.
- The count is the Dashboard's number, so searching does not change it and it can differ from the number of rows listed.
- Search by name and the button tooltips were not checked by the agent.

## Data contract

No stored data or tables changed.

## Found, not fixed

- The page count includes students who are not enrolled, so there are empty pages at the end (Grade 11 shows 59 pages; 54 would be right).
