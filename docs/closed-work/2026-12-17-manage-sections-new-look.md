# Manage Sections new look

[Ticket #63](https://github.com/gvillaluz/enrollment-system/issues/63) is part of #44. Plan approved. The implementation, automated checks and look review passed. The in-app check by the user is still to do (steps below).

## Changes

- **Manage Sections** uses layout C in the shared screen style, like Manage Strands. The heading reads "Manage Sections". The line under it reads "SY 2026-2027 · Sections are made by Run Batch Sectioning. Here you rename a section, change its strand or set its room." The school year comes from the sections already loaded, so it is left out of the line when there are none.
- **Strand picker:** the shared `GroupPicker` (from #62), used as it is. A narrow card on the left lists **All strands** with the total, then each strand with its section count. Picking only narrows the list already loaded; nothing is loaded or saved.
- **Toolbar:** the count line, such as "HUMSS · 3 sections · 2 with room TBA" (the TBA part shows only when there is one), and a quiet **Refresh**.
- **Columns:** Section, Strand, Room, Actions. The Section ID and School Year columns are gone. The Strand column stays, as the Track column stayed on Manage Strands. A room still "TBA" is gray italic.
- **Row action:** a small **Edit** button. Sections can't be archived, so there is no "…" menu. There is no Add button: sections are made by Run Batch Sectioning, and today's screen has no Add either.
- **Table messages:** "No sections yet" with "Run Batch Sectioning makes this year's sections.", and the shared failed-load message with a Refresh button. After a failed load the count line and the picker are hidden.
- **Edit section popup** uses the student popup's look: 440 px wide, title bar "Edit section" with a close button, labels above the fields (Section name, Strand, Room), then **Cancel** and **Save**. The Strand dropdown shows the code and reads "Choose a strand" when empty. The dropdown text style in `shared/screen.css` now covers the Strand and Section popups.
- `managesections.css` now holds only the gray TBA rule.
- Saving, "No changes detected." and the save messages are unchanged.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db`: 175 tests, no failures (December 17, 2026).
- `SectionManagementScreenTest` (5 tests) checks:
  - The shared style, the title and subtitle, and that there is no main button. Refresh is quiet.
  - The columns are Section / Strand / Room / Actions, the picker sits left of the table, and each row has Edit.
  - The picker counts (All strands 3, HUMSS 1, STEM 2) and the count lines. Picking STEM shows only the STEM rows without loading again.
  - The empty and failed messages, with the picker and count hidden after a failed load.
  - A failed Refresh clears the old rows.
- `SectionFormScreenTest` (2 tests) checks:
  - The 440 px popup style, the title, the labels above the fields, and Cancel then an orange Save.
  - The section's strand is picked and drawn as "STEM".
- The new tests first failed on their own assertions against the old screen. The code was then broken on purpose four ways; each break failed on its own assertion:
  - TBA count left out
  - Picker left visible after a failed load
  - Picking starting a load
  - School year left out of the line
- impeccable AI-slop check, round 1, at 1116×650 with made-up sections: the list, a picked strand, the empty and failed states, and the popup. No problems found. In a picked strand the Strand column repeats the same code; it was kept on purpose (approved).
- Limits:
  - Saving is not tested automatically here (it writes to the database); `SectionFormViewModelTest` still covers the change check. The in-app check covers the save.
  - Loading still shows the spinner, not gray placeholder rows (tracked for every screen in #77).

## Checks in the running app (to do by the user)

1. Open Manage Sections as an Admin. The picker shows All strands and each strand with a count, and the line under the title starts with the open school year.
2. Pick a strand: only its sections show, and the count line names it. Pick All strands again.
3. Press Edit on a section. The popup shows its name, strand and room. Save with no change says "No changes detected."
4. Change the room, Save: the table updates. Put it back.
5. Optional: stop MySQL and press Refresh. The red message shows, and the picker and count are hidden.

## Data contract

- Tables and columns: none changed.
- Repository methods: none changed.
- Screens affected: Manage Sections and its Edit section popup.
- Error cases: unchanged.
