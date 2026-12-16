# Classlist Generator new look (layout B)

[Ticket #57](https://github.com/gvillaluz/enrollment-system/issues/57) is part of #44. The implementation, automated checks, look review, and the user's check in the running app passed.

## Changes

- The screen uses the shared screen style and layout B. A left card, "Choose a section", holds Grade level above Section, then **Show classlist** and **Clear filters**. The list card has a line naming the shown section and its number of students (for example "STEM 11-A · 38 students"), then **Refresh** and **Export to Excel**, the only main button.
- The page heading shows the active school year under the title.
- The grade dropdown reads "Grade 11" and "Grade 12". The empty dropdowns read "Choose a grade" and "Choose a section".
- The table shows "Choose a grade level and a section" before a list is shown, the existing "No sections yet" message when the school year has no sections, and the shared failed-load message with a Refresh button.
- Wording: "Load Data" became "Show classlist", "Clear Fields" became "Clear filters", "Export Record" became "Export to Excel". The screen never said "Term".
- A section with no enrolled students shows "No enrolled students in this section yet" (approved).
- Export pop-ups use the prototype wording: "Classlist exported." and "Couldn't export the classlist. Try again. If it keeps failing, ask an Admin." (approved).
- Export fixes: the file name and the Excel sheet use the section that was shown, so changing the dropdowns afterwards no longer crashes the export or names the wrong section. The waiting mouse pointer is put back on the screen thread after a failed export.
- All six columns, the dropdown locks, the pop-up messages, Refresh and export are kept. The database and the Excel file are unchanged.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db` passed all 130 tests on December 17, 2026.
- New tests: `ClasslistGeneratorViewModelTest` checks the line's wording, including "1 student". `ClasslistScreenTest` checks the shared style, the panel order, the button names and that only Export is orange, the six columns, Export locked with no list, the grade words, and the three table messages. Each was seen failing on its assertion first (old screen, or code broken on purpose).
- The impeccable AI-slop check covered pictures of the populated, empty, no-sections and failed states at 1116×650. It found unfilled dropdown prompts and a left-aligned two-line message; both were fixed.
- The code review found that the school year was set from a background thread now that a label shows it. This was fixed. The "No sections yet" message now uses the alert icon, as in the prototype.
- Limit: no test runs a real classlist load through the line above the list; the in-app check covers it.

## Checks in the running app

The user ran the app from the worktree build against local XAMPP MySQL, opened **Classlist Generator**, tried showing and exporting a classlist, and approved the look on December 17, 2026. The agent had no screen control, so the individual steps were checked by the user and were not recorded one by one.
