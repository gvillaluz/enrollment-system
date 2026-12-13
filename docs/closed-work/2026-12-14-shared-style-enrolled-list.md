# Shared style file, with the Enrolled students list moved onto it (2026-12-14)

Ticket: #50 (part of #44). Plan approved. **Implemented and checked by automated tests, including clicking through the list. The user's approval of the look in the running app is still to be done.**

## What was done

- New `styles/shared/screen.css` with the parts every screen repeats, in `DESIGN.md` colours: page heading, buttons (main, second, quiet, serious), card and toolbar with the search field, table, page buttons, status badge, empty-list and failed-load messages, tooltip. A screen loads it from its FXML.
- `enrollment.css` keeps only what is special to this list.
- The list: heading "Grade 11 · Enrolled students" with school year and count below; search, quiet Refresh and "Add student" inside the card; "Enrolled" as a plain word; thicker deeper-orange border on the search field.
- Empty list and failed load now have an icon, a bold line and what to do. The failed one has its own Refresh button.
- Column widths are now plain numbers in the FXML (the controller's percentages are gone), so nothing is cut off on a 1366×768 laptop.

The second button is used by the failed-load message. The serious button and status badge have no screen yet; #50 asks for them for the screens that follow.

## Where it differs from `DESIGN.md`

- This list's cells have 8 px side padding, not 12. With 12 px its twelve columns cut off the LRN, school year, semester, section and status on the laptop.

## Checks

- `mvnw clean test`: 77 tests before and after, no failures. No new permanent tests: looks and wording only, as #44 says.
- A temporary screen test (deleted) opened the real list against the local database, read-only, at the space left beside the sidebar on a 1366×768 laptop, for Grade 11 and 12: no cut-off heading or cell on the first page, no sideways scrolling, Refresh, page 2, search with no match, search by LRN, and the failed message's Refresh button.
- The failed state was set by the test, not by stopping the database.
- AI-slop check: by eye on the test's pictures against the impeccable rules (the skill's scripts are not installed). Passed.

## Click-through (second temporary screen test, deleted)

Run on the real list against the local database, for Grade 11 and 12. All passed.

- With the app's database connection closed, the list showed the failed message; after reconnecting, the message's Refresh button brought the rows back. MySQL itself was not stopped.
- The four row tooltips showed.
- Edit, Enroll for 2nd semester and "Add student" opened and closed with X.
- Archive and "Mark as dropped" asked first; Cancel was pressed. The student count and the row were unchanged afterwards.

## To check in the running app

- Grade 11 and Grade 12 lists look right.
- Not covered by the tests: the list inside the full window (sidebar and title bar), the failed-load pop-up, and a really stopped MySQL.

## Data contract

No stored data, tables or repository methods changed. Screen affected: the Enrolled students list (Grade 11 and Grade 12).

## Found, not fixed

- Searching from page 2 or later with no match makes the whole table vanish, leaving a blank card until the search is changed. The old screen did the same (checked by running both). In `backlog.md`.
