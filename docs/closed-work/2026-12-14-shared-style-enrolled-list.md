# Shared style file, with the Enrolled students list moved onto it (2026-12-14)

Ticket: #50 (part of #44). Plan approved. **Implemented and checked by automated tests. The user's check in the running app is still to be done.**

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

## To check in the running app

- Grade 11 and Grade 12 lists look right.
- Edit, Archive, Mark as dropped, Enroll for 2nd semester and "Add student" open, and the tooltips show.
- With MySQL stopped, Refresh shows the pop-up and the failed message; with it started again, the list comes back.

## Data contract

No stored data, tables or repository methods changed. Screen affected: the Enrolled students list (Grade 11 and Grade 12).

## Found, not fixed

- Searching from page 2 or later with no match makes the whole table vanish, leaving a blank card until the search is changed. The old screen did the same (checked by running both). In `backlog.md`.
