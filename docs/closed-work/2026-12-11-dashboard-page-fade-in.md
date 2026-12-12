# Dashboard pages fade and glide in (2026-12-11)

Ticket: #4 (part of #2).

## What was done

- `utils/ViewNavigator.java`: the "switch content" step now places the new dashboard page, then fades it in (0 to fully visible) while it glides up 12 pixels, over 0.2 seconds with a gentle ease-out. Only JavaFX's built-in fade and move animations are used.
- Its two callers in `MainController` (first page after login, and every sidebar button including Add Grade 11 / Add Grade 12) were not changed.
- A fast click on another button simply puts a new page in place with its own animation, so the last page clicked always ends fully visible.

## Evidence

- `mvnw.cmd compile` with JDK 25 passes.
- The app started against the local XAMPP `enrollment_db` with no "Database Error".
- The user ran the manual check in the app and reported it done.

## Limits

- No automated test: the change is a visual animation, and the project cannot yet run JUnit 5 tests.
- Claude could not watch the animation itself: computer use is not available in the Claude Code CLI on Windows (only in the Claude desktop app).

## Manual check

1. Start XAMPP MySQL, then run `mvnw.cmd javafx:run` (JDK 25) and sign in.
2. Click every sidebar button once: each page fades and glides in quickly, including the first page after login.
3. Click 4-5 sidebar buttons fast: the last page clicked ends fully visible.
4. Search on a page and save a record: works as before.

## Slide-up removed (2026-12-12)

At the user's request, pages no longer slide up when opened. They still fade in. Ignore the glide in the manual check above.
