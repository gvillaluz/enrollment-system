# Popups fade and grow in (2026-12-12)

Ticket: #5 (part of #2).

## What was done

- `utils/ViewNavigator.java`: both popup steps (general popups and confirmation popups) now call one small shared step, `popIn`. When the popup window appears, the dimmed background and the popup fade in together (from invisible to fully visible), while the popup grows from 95% to full size, over 0.2 seconds with a gentle ease-out. Only JavaFX's built-in fade and scale animations are used.
- The dimmed background starts invisible and fades as one piece with the popup, so it cannot flash ahead of it.
- The animation starts when the popup window is on screen, so none of it is missed while the window opens.
- The popup still waits for the user as before. None of the 18 places that open popups changed.

## Evidence

- `mvnw.cmd compile` with JDK 25 passes.
- `git diff` shows `ViewNavigator.java` as the only changed code file, so no popup caller changed.
- A search found no other code that opens its own popup window or sets the popup's opacity or size.
- The app started against the local XAMPP `enrollment_db` with no "Database Error".
- The user ran the manual check in the app (add, edit and delete confirmation popups; save, cancel and close) and reported all good.

## Limits

- No automated test: the change is a visual animation, and the project cannot yet run JUnit 5 tests.
- Claude could not watch the animation itself: computer use is not available in the Claude Code CLI on Windows.

## Manual check

1. Start XAMPP MySQL, then run `mvnw.cmd javafx:run` (JDK 25) and sign in.
2. Open an add popup (for example, add a track or section): the dimmed background and popup fade and grow in quickly, with no dark flash first.
3. Type in it and save, then open it again and cancel, then open it again and close it: each works as before.
4. Open an edit popup and do the same.
5. Click delete on a record: the confirmation popup animates the same way. Cancel it, then confirm it on a test record.
