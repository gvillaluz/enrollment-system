# School Year Module new look

[Ticket #64](https://github.com/gvillaluz/enrollment-system/issues/64) is part of #44. Plan approved. The implementation, automated checks, look check, code review and in-app check passed.

## Changes

- **School Year Module** uses layout C, "the rules beside the list", in the shared screen style. The main button reads **Add school year** (it was "Add New").
- **List:** School year, Status and Actions, newest year first. The Academic Year ID column is gone. The line above the list counts the school years ("4 school years"), beside a quiet **Refresh**. Only this screen's list is sorted; the school year dropdown in Archived Records uses the same query and keeps its order.
- **Status:** Open has a green square and green word. Closed is plain text, and clicking it does nothing.
- **Row actions:** every year has **Edit**. A closed year also has "…" with **Make this the open year**.
- **Rules card:** "How school years work", on the right of the list, says what Add school year, Make this the open year and Edit do.
- **Add and Edit popups** use the student popup's look: 440 px wide, labels above the fields, "The year after the start year." under End year, then **Cancel** and **Save**.
- **Confirm popups** are now the shared one. They ask "Make S.Y. 2025-2026 the open year?" or "Add S.Y. 2027-2028 and open it?" and name the year that will be closed. When no open year is known (none is open, or the list didn't load), they say "Any open school year will be closed."
- **Add with an empty field** shows the error straight away. Before, the confirm popup opened first.
- **Messages:** opening a year says "S.Y. 2025-2026 is now the open year." The table says "No school years yet", or shows the shared failed-load message with a Refresh button. The count is hidden after a failed load.
- `SchoolYearConfirmModal.fxml` and `SYActivationModalController` were deleted, with the unused import of that controller in `BatchSectioningViewModel`.
- What Add, Edit and opening a year save, and their Audit Trail entries, are unchanged.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db`: 191 tests, no failures (December 17, 2026).
- `SchoolYearModuleScreenTest` (12 tests, no database) checks the shared style, the columns, the rules card and its place, the order, the count, the status mark, the row actions, that clicking "Closed" opens nothing, the confirm popup and that confirming asks the service, and the empty and failed messages.
- `SchoolYearFormScreenTest` (7 tests, local `enrollment_db`, made-up years deleted afterwards) has 4 new tests: the Add popup's look, the Edit popup's values, the confirm popup for Add, and Add with empty fields. The 3 Edit tests from #61 still pass.
- All 12 list tests first failed on their own checks against the old screen. The new code was then broken on purpose, and each break failed on its own check: order, confirm button, hidden count, green mark, the year named in the popups, the menu on an open year, the click on "Closed", the empty-field check, the popup title and the hint.
- impeccable AI-slop check at 1116×650 with made-up years: the list, the menu, the confirm popup, the empty and failed states, and the Add and Edit popups. No problems found.

## Code review

Two reviews ran: one against the coding rules, one against #64. Neither found a bug or a missing requirement.
- Fixed: an error message that could never show was removed, and two lines of this note were corrected. All 191 tests pass after the fix.
- Left as they are: no gray line under the title, and the 14 px title on the rules card. Both follow the approved layout C.

## Check in the running app

Done by the user on December 18, 2026 in the local XAMPP `enrollment_db`. The user reported the check as done, with no problems. The steps given were:
1. The list order, the count and the rules card.
2. Clicking "Closed" does nothing.
3. Opening 2026-2027 from its "…" menu.
4. Putting 2025-2026 back as the open year.
5. Edit, then Save without changes.
6. Add with empty fields, then 2028/2029 and Cancel at the confirm popup.

A read-only look at the database afterwards agrees: 2025-2026 is the only open year, and no 2028-2029 was added. Audit Trail rows made by this check: 466 (2026-2027 opened), 467 (2025-2026 opened) and 468 (2025-2026 saved without changes).

## Limits

- No automatic test confirms an Add or opens a year in the database, because that would close the real open year. Opening a year was checked in the running app. Saving a new year was not: the in-app steps cancel at that popup.
- Loading still shows the spinner, not gray placeholder rows. #77 covers those rows for the Enrolled students list only.
- The messages after saving an Add or Edit, and the service's error messages, keep today's wording. The prototype shows newer words for some of them, such as "S.Y. 2027-2028 already exists."

## Data contract

- Tables and columns: none changed.
- Repository methods: none changed.
- Screens affected: School Year Module and its popups.
- Error cases: unchanged. An error message in the screen that could never show ("Failed to change status. Year remains Closed.") was removed.
