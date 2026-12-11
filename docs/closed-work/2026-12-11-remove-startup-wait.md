# App opens without the 3-second wait (2026-12-11)

Ticket: #3 (part of #2).

## What was done

- `App.java`: removed the fixed 3-second pause before the app starts.
- `utils/ViewNavigator.java`: removed the CSSFX start call and its import.
- `module-info.java`: removed the CSSFX module requirement.
- `pom.xml`: removed the CSSFX dependency. No dependency was added.

Styling is unchanged: screens still use the CSS files in `styles/`. CSSFX only reloaded those files live while the app ran; CSS edits now show on the next app start.

## Evidence

- Searching `src/` and `pom.xml` for "cssfx" finds nothing.
- `mvnw.cmd compile` with JDK 25 passes.
- Live check against the local XAMPP `enrollment_db`: the app started with no "Database Error" and no CSSFX error, and the login window appeared about 5 seconds after the app's program started (Java startup and database check, no fixed pause). A window capture showed the styled login screen.
- The user signed in and reached the dashboard.

## Limits

- No automated test: the change removes a pause and an unused tool and adds no logic, and the project cannot yet run JUnit 5 tests.
- The login fade-in was not confirmed separately (a still capture cannot show it).
- The splash picture's close and the login fade-in code were not touched.

## Manual check

1. Start XAMPP MySQL, then run `mvnw.cmd javafx:run` (JDK 25).
2. The login screen should appear without a 3-second pause and fade in.
3. Sign in normally.
