# Manage Tracks and Manage Strands new look

[Ticket #62](https://github.com/gvillaluz/enrollment-system/issues/62) is part of #44. The implementation, automated checks and look review passed. The in-app check also passed.

## Changes

- **Manage Tracks** is one plain list in the shared screen style. The heading reads "Manage Tracks" with **Add track** (the only main button) beside it. The plan put this button in the card toolbar; it follows the prototype and Manage Strands instead. The card's toolbar shows the count ("3 tracks", "1 track") and a quiet **Refresh**. The columns are Track code, Description and Actions. The Track ID column is gone.
- **Manage Strands** uses layout C. A narrow card on the left lists **All tracks** with the total first, then each track with its strand count. The picked row is pale orange with bold orange text. The table shows only the picked track's strands, and the toolbar names them ("ACAD · 4 strands", "All tracks · 7 strands"). Picking only narrows the list already loaded; nothing is loaded or saved. The columns are Strand code, Description, Track and Actions. The Strand ID column and the wrong card title "SHS Tracks Record" are gone.
- **Reusable picker:** `controllers/shared/GroupPicker` takes any list and a rule for which group each row belongs to. It draws the rows and counts, and hands back the picked group's rows. If a reload removes the picked group (for example after it is archived), it goes back to "All …". Its look is in `shared/screen.css`, so Manage Sections (by strand) and Manage Users (by role) can use it as is.
- **Row actions:** each row has a small **Edit** button, then "…" (tooltip "More actions"), which opens a menu with **Archive**. The menu lines up with the button's right edge.
- **Archive wording:** "Delete" became "Archive". The confirm popup asks "Archive the ACAD track?" or "Archive the ICT strand?", says what will be hidden, says that enrolled students keep it, and ends "To bring it back, add a track (strand) with the code … again." The red button reads **Archive**. The pop-up messages are "ACAD track archived." and "Couldn't archive the track. Try again. If it keeps failing, ask an Admin." (and the same for strands).
- **Popups** (Add track, Edit track, Add strand, Edit strand) use the student popup's look. They are 440 px wide, with a title bar and close button, labels above the fields, then **Cancel** and the main button ("Add track" or "Add strand" when adding, "Save" when editing). The Track dropdown shows "TVL · Technical-Vocational-Livelihood Track" and reads "Choose a track" when empty. That dropdown style is limited to the Strand popup, so the Student popup and Classlist Generator dropdowns are unchanged.
- **Table messages:** "No tracks yet" / "No strands yet" with "Press Add track (strand) to add the first one.", and the shared failed-load message with a Refresh button. After a failed load the count above the list and the picker's counts are hidden, since the list is empty.
- `managetracks.css` and `managestrands.css` now hold only a note. Both files stay because the app loads each screen's style file by name.
- Saving, archiving, bringing back and the Audit Trail entries are unchanged. That code was not touched.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db` passed all 165 tests on December 17, 2026.
- New tests:
  - `GroupPickerTest` checks "All tracks" with the total, each track's count, that picking keeps only that track's rows, and what happens on reload (the pick is kept if the track is still there, otherwise it goes back to All). It also checks that picking with the keyboard keeps focus on the picked row (found in code review).
  - `TrackScreenTest` and `StrandScreenTest` cover the shared style, the column names with no ID column, the single orange button, the quiet Refresh, and the count line. They also open the "…" menu and check the Archive popup's title, text and red button, and check the empty and failed messages. The Strands test also checks that the picker is left of the table, that picking ACAD shows only ACAD strands without loading again, and that "SHS Tracks Record" is gone.
  - `TrackFormScreenTest` and `StrandFormScreenTest` check the labels above the fields, Cancel then the main button's words, the 440 px width, and the Track dropdown's "code · name" words.
- Each new test was seen failing on its assertion first, against the old screen or code broken on purpose (old dropdown words, a pick that reloads, picker counts shown after a failed load).
- The impeccable AI-slop check covered pictures of both screens (list, open menu, picked track, empty, failed) and both popups at 1116×650. Round 1 found three problems, all fixed: the menu hung off the window's right edge, "Archive" was bold, and a false "0" count showed after a failed load.
- Limits:
  - Saving and archiving are not tested automatically, because those tests would write rows to the database. The in-app check covers them.
  - A track with no strands doesn't appear in the picker, because the picker is built from the strands already loaded (approved).
  - The prototype's toolbar line also names the track ("ACAD · Academic Track · 4 strands"), but the loaded strands carry only the track code, so the line reads "ACAD · 4 strands" (approved).
  - Loading still shows the spinner, not gray placeholder rows. That is tracked for every screen in #77.

## Checks in the running app

Done by Claude on December 17, 2026, in the running app against local XAMPP `enrollment_db`, logged in as an Admin. Each step was confirmed in the database and the Audit Trail:

- Manage Tracks: added track `ZTST`, edited its description, archived it with "…" → Archive (popup wording and red button as planned, "ZTST track archived."), and brought it back by adding `ZTST` again (logged as Restore).
- Manage Strands: the picker showed All tracks 10, Acad 3, Tech-Pro 7. Picking Acad showed its 3 strands and "Acad · 3 strands". Added strand `ZTS1` under `ZTST` (the dropdown read "ZTST · Test track restored"); the picker kept Acad picked and added `ZTST 1`. Edited, archived (the picker went back to All tracks once `ZTST` had no strands) and brought it back.
- The "…" menu opens under its button, lined up with its right edge. All four popups match the planned look.
- Clean-up: `ZTS1` and `ZTST` were archived again, so both lists show what they showed before (2 tracks, 10 strands). Audit Trail entries 442 to 452 came from this check.
- Not checked in the app: the failed-load message with MySQL stopped (covered by the screen tests).
- The add and edit popups still say "Track successfully added." and similar, including when a code is brought back. That wording is unchanged by this ticket.

## Data contract

- Tables and columns: none changed.
- Repository methods: none changed.
- Screens affected: Manage Tracks, Manage Strands and their Add/Edit popups.
- Error cases: unchanged, apart from the archive failure message's wording.
