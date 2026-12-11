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

## Limits

- No automated test: the change removes a pause and an unused tool and adds no logic, and the project cannot yet run JUnit 5 tests.
- Not checked by the agent: the app opening in the real app against XAMPP `enrollment_db` (manual check below).
- The splash picture's close and the login fade-in code were not touched.

## Manual check

1. Start XAMPP MySQL, then run `mvnw.cmd javafx:run` (JDK 25).
2. The login screen should appear without a 3-second pause and fade in.
3. Sign in normally.
