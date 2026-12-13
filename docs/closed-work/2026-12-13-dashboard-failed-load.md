# A failed Dashboard load says so (2026-12-13)

Ticket: #47 (part of #44).

## Result

When the Dashboard fails to load:

- A red pop-up says "Couldn't load the dashboard. Press Refresh to try again."
- The Refresh icon stops, and Refresh can be pressed again.
- After a failed Refresh, the numbers from the last good load stay on screen.
- If the user has already left the Dashboard, no pop-up shows.

A successful load is unchanged. No database change.

## Found on the way

Not changed by this ticket:

- With no school year open, the Dashboard also counts as failed to load. The same pop-up says to press Refresh, which will not help until a school year is opened.
- The Refresh icon does not spin during the first load, only after pressing Refresh.
- Refresh can be pressed while a load is still running. The icon then stops when the first of the two loads finishes.
- `DESIGN.md` also describes a "Failed load" message inside the screen, for lists. The Dashboard shows only the pop-up, as the ticket asks.

## Checks

- `mvnw clean test`: 76 tests, no failures.
- Two new tests: `DashboardViewModelTest.loadingEndsWhenTheLoadFails` and `DashboardScreenTest`. Both make the load fail by having nobody logged in, so they need no database.
- Each was seen to fail on its own check: with the loading state left on, with a plain pop-up in place of the red one, and with other words.

## Checked in the running app

Done by the user on 2026-12-13:

- With MySQL stopped in XAMPP after logging in, Refresh showed the red pop-up, the icon stopped and the old numbers stayed.
- Pressing Refresh again did the same.
- With MySQL started again, Refresh loaded with no error.
