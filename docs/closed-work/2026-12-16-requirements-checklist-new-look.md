# Requirements Checklist and Notes popup new look

[Ticket #56](https://github.com/gvillaluz/enrollment-system/issues/56) is part of #44. The implementation, automated checks, screenshot review, and live app checks passed.

## Changes

- The checklist uses the shared screen style and Layout A. All 12 columns remain. Each requirement code has its document name underneath, replacing the legend. Search names LRN and student name, and the toolbar explains that a tick saves on click. A failed list load offers Refresh.
- Each Notes button shows the number of open notes. The count updates when a note is added, resolved, or reopened, including when the save finishes after the popup closes.
- The Notes popup uses Layout C at 860 px. The student name and LRN appear above the notes list and editor. Add, edit, resolve, and undo remain available.
- The subtitle uses the existing active school year lookup when the checklist opens or staff press Refresh. Search and paging use the existing checklist queries. The database schema and stored data formats are unchanged.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db` passed all 111 tests on December 16, 2026. Checklist and Notes coverage includes the document headings, note counts on reused rows, a resolution that finishes after closing, blank-note validation, failed loads, and failed-tick rollback.
- The impeccable screenshot review covered the populated and failed checklist at the content width of a 1366×768 laptop, plus empty and populated Notes. The checklist column widths were adjusted during the screenshot review. The final screen tests also check the accessible column names and that the document captions are smaller than their codes.
- The code review found unnecessary database work for the school year subtitle, inconsistent search feedback for pasted spaces, unnamed tick headers for screen readers, and a stale Notes count when saving outlasted the popup. The implementation addresses each finding.

## Checks in the running app

- Signed in to the worktree build against local XAMPP MySQL and opened **Requirements Checklist** from the sidebar. Checked the active school year, first and second pages, search by surname and LRN, and the empty search message.
- The 1366×768 dashboard capture showed four shortened captions. Adjusted the tick header padding, confirmed that the screen test failed before the fix, and verified all seven captions in the running dashboard after the fix.
- On the synthetic student Testcheck, Ticket, ticked BEEF, used **Refresh** to confirm it stayed ticked, and unticked it. MySQL confirmed all seven requirements were back to their starting state.
- Opened the 860 px **Notes** popup and checked its student name, LRN, list, and editor. Added, edited, resolved, and reopened a note. MySQL and the checklist button agreed after each change to the open count.
- Left test note 58 resolved. The test student's original note stayed resolved, and the open count returned to zero. The checklist actions wrote audit entries 411–417.
