# Enrolled students list: row menu, page bar and loading rows

[Ticket #77](https://github.com/gvillaluz/enrollment-system/issues/77) is part of #44. Plan approved. **Done. Automated tests, the look check and the user's check in the running app passed.**

## Changes

- **Row actions:** each row has a small **Edit** button and a small **"…"** button (tooltip "More actions"). The menu holds **Archive**, **Mark as dropped** (in red) and **Enroll for 2nd semester**. Enroll for 2nd semester shows only on 1st semester rows, as before. Archive and Mark as dropped still ask first, with the same popups. The four icons are gone.
- **Page bar:** "Showing 1–17 of 904" on the left. On the right: ‹, the page numbers, ›. Long lists shorten, such as `1 2 3 4 5 … 54`, `1 … 9 10 11 … 54` or `1 … 50 51 52 53 54`. Seven pages or fewer show every number. One page shows no buttons. The bar is hidden while there is nothing to count (loading, a failed load, an empty list). ‹ and › have the tooltips "Previous page" and "Next page".
- The built-in page control could not show "…" and the last page, so this list now has its own simple page bar. The other screens keep the built-in one.
- If a page empties since it was picked, such as after archiving its only row, the list moves to the new last page. The built-in control did this by itself before.
- **Loading:** gray bars shaped like table rows instead of the spinning circle. As before, they show while the table is empty (the first load). Moving to another page keeps the old rows until the new ones arrive. The Refresh icon still turns while loading.
- `styles/shared/screen.css` has the new page bar and loading row styles. `enrollment.css` lost the old icon styles.
- The Actions column is 128 px wide (was 148), so "Edit" fits and nothing else is cut off.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db` (December 18, 2026): 280 tests, no failures. This run took much longer than usual. The app was open on the same computer at the time. The cause was not found.
- `EnrollmentViewModelTest` (3 tests, no database): which page numbers show for 5, 7 and 54 pages, and the count line on the first page, the last page and an empty list. Expected values worked out by hand.
- `EnrollmentScreenTest` (4 tests, made-up rows, nothing saved): loading shows the gray rows; each row has Edit and "…"; the menu items and the red Mark as dropped; no 2nd semester item on a 2nd semester row; Archive and Mark as dropped open their confirm popups (Cancel pressed); one page shows no page buttons and the list stays.
- Every new test failed on its own check first. The code was then broken on purpose 9 ways, and each break was caught by a check: 2nd semester item always shown, Mark as dropped not red, Archive opening the wrong popup, no Edit button, no loading rows, wrong middle page numbers, the count line off by one, the empty count not blank, and page buttons on one page.
- `PageButtonsTest` no longer checks this list (approved), because it no longer uses the built-in page control. Its one-page check moved to `EnrollmentScreenTest`. To set the page count there, the screen's viewmodel can now be reached by tests, as on Manage Strands.
- A temporary read-only test (deleted) on the real Grade 11 list in local `enrollment_db` (905 students, 54 pages): Next, the last page ("Showing 902–905 of 905", 4 rows), Previous, and Refresh back to page 1 all worked, and ‹ and › locked at the ends.
- impeccable AI-slop check at 1116×650 with made-up rows: loading, page 1, page 10 with the menu open, the last page, and the failed load. Fixed: "Edit" was cut to "…" (column widened), and an empty page bar left a blank strip after a failed load (now hidden).

## Check in the running app

Done by the user on December 18, 2026, for Grade 11 and Grade 12. All passed:

- Edit opens the student popup.
- In "…": Archive and Mark as dropped ask first, and Enroll for 2nd semester opens the popup. It is missing on 2nd semester rows.
- The page bar: the count line, the page numbers with "…", ‹ and ›, the last page.
- The gray rows when the list first opens.
- A search with no match from a later page.

## Limits

- No automatic test opens Edit or Enroll for 2nd semester, because both need the database.
- The gray rows show only on the first load, as the spinner did. Paging keeps the old rows until the new ones arrive.
- The other screens still use the built-in page buttons, without "…" or the count line.

## Data contract

- Tables and columns: none changed.
- Repository methods: none changed.
- Screens affected: the Enrolled students list (Grade 11 and Grade 12).
- Error cases: unchanged. A failed load shows its message and the red pop-up. The page bar is hidden.

## Found, not fixed

- The backlog item "Table vanishes on an empty search from a later page" may be gone. The table is no longer inside the built-in page control. The user's in-app check included this search.
- Code review: a slow older load can still finish after a newer one (Refresh or a new search) and put back older rows. This was true before #77. Archived Records and Student Records already guard against it; this list does not.
