# Login fades into the dashboard (2026-12-12)

Ticket: #6 (part of #2).

## What was done

- `controllers/login/LoginController.java`: after a normal sign-in, the dashboard replaces the login screen and fades in (0 to fully visible) over 0.2 seconds with a gentle ease-out.
- `controllers/login/ChangeDefaultController.java`: the same fade after a first-time user changes their default password.
- `controllers/login/ChangeDefaultController.java` (approved as option A): the new password is saved on a background thread, and the dashboard used to be opened straight from that thread. It now opens on the screen thread (`Platform.runLater`), as the sign-in path already did, so the screen change and the fade run where JavaFX expects them.
- The dashboard's first page keeps its own fade and glide from #4, which runs at the same time.
- Only JavaFX's built-in fade animation is used.

## Evidence

- `mvnw.cmd compile` with JDK 25 passes.
- Each `goToDashboard` step is private and used only in its own controller, so no other screen is affected.

## Limits

- No automated test: the change is a visual animation, and the project cannot yet run JUnit 5 tests.
- Claude could not watch the animation itself: computer use is not available in the Claude Code CLI on Windows.
- The manual check below is still to be done by the user.

## Manual check (local XAMPP `enrollment_db` only)

1. Start XAMPP MySQL, then in PowerShell run `$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-25.0.5.103-hotspot"` and `.\mvnw.cmd javafx:run`.
2. Sign in normally: the dashboard fades in quickly.
3. Sign out, then sign in with a wrong password: the error message still shows.
4. Sign in with an account that still has its default password, change it: the dashboard fades in the same way.
5. Sign out and sign in with the new password: it works.
