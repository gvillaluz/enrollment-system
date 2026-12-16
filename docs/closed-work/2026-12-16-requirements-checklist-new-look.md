# Requirements Checklist and Notes popup new look

[Ticket #56](https://github.com/gvillaluz/enrollment-system/issues/56) is part of #44. The implementation, automated checks, and screenshot review are complete. The user's check in the running app is pending.

## Changes

- The checklist uses the shared screen style and Layout A. All 12 columns remain. Each requirement code has its document name underneath, replacing the legend. Search names LRN and student name, and the toolbar explains that a tick saves on click. A failed list load offers Refresh.
- Each Notes button shows the number of open notes. The count updates when a note is added, resolved, or reopened, including when the save finishes after the popup closes.
- The Notes popup uses Layout C at 860 px. The student name and LRN appear above the notes list and editor. Add, edit, resolve, and undo remain available.
- The subtitle uses the existing active school year lookup when the checklist opens or staff press Refresh. Search and paging use the existing checklist queries. The database schema and stored data formats are unchanged.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db` passed all 111 tests on December 16, 2026. Checklist and Notes coverage includes the document headings, note counts on reused rows, a resolution that finishes after closing, blank-note validation, failed loads, and failed-tick rollback.
- The impeccable screenshot review covered the populated and failed checklist at the content width of a 1366×768 laptop, plus empty and populated Notes. The checklist column widths were adjusted during the screenshot review. The final screen tests also check the accessible column names and that the document captions are smaller than their codes.
- The code review found unnecessary database work for the school year subtitle, inconsistent search feedback for pasted spaces, unnamed tick headers for screen readers, and a stale Notes count when saving outlasted the popup. The implementation addresses each finding.

## Running app check

Sign in to the worktree build and open **Requirements Checklist** from the sidebar. Confirm the headings and Notes counts are readable, then open **Notes** on a test student. Check the name and LRN, the side-by-side layout, and the updated count after using a note action. Check search, paging, and ticking on a test student.
