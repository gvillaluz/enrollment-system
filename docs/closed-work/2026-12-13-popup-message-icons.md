# Pop-up message icons (2026-12-13)

Ticket: #46 (part of #44).

## Result

Each pop-up message now shows the icon for its type:

| Type | Icon |
|---|---|
| Success | A tick in a white circle |
| Error | A red (`#B42318`) alert circle with a white "!" and a white rim |
| Info ("No changes detected.") | None |

No screen needed editing: the 56 calls in 15 files already say which type they are (37 errors, 18 successes, 1 info).

## Found on the way

- The ticket said success already showed a tick. It showed a white "i" in a circle. A real tick was drawn to replace it (agreed during the work).
- The error box is still solid red, not the white box in `DESIGN.md`. On it, the alert reads as a white-ringed "!" because the red inside is close to the red of the box. No ticket found for the white box.

## Checks

- `mvnw clean test`: 74 tests, no failures.
- `NotificationHelperTest` shows the three kinds of pop-up on a test window, with no database. Each of its tests was seen to fail on its own check.
- The success and error boxes were photographed from a test window with the app's stylesheet.

## Not yet checked

In the running app (to be done by the user):

- A success message after saving.
- An error message with MySQL stopped in XAMPP.
- "No changes detected." in Edit Section.
