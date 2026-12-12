# TestFX trial: screen tests with no window (2026-12-13)

No ticket: a quick trial to see whether Claude can check screens with TestFX instead of computer use, which needs a screenshot after almost every click.

## What was done

- `pom.xml`: added two test-only libraries, approved by the user: TestFX 4.0.18 (`testfx-junit5`, clicks through screens in tests) and Monocle 21.0.2 (`openjfx-monocle`, runs those screens with no window). They also bring Hamcrest, AssertJ and OSGi core, used only when tests run.
- `pom.xml`: the test runner now starts screens with no window, and lets Monocle into two parts of JavaFX that Java blocks by default (`com.sun.glass.ui`, `com.sun.javafx.application`). This applies to tests only, never to the app.
- `LoginScreenTest` (new): opens the real login screen, types a made-up password and clicks the eye button twice. The password must become readable, then hidden again.
- `CLAUDE.md`: learned rule 8, use impeccable for all UI design work and its AI-slop check on every screen change. Anthropic's frontend-design skill was considered and skipped: it is written for websites and pushes bold looks, while impeccable has a mode for app screens like ours.

No app code, screen file or database changed.

## Evidence

- `mvnw.cmd clean test` with JDK 25 and the local XAMPP database: 59 tests, 0 failures, 0 skipped, BUILD SUCCESS. No window appeared.
- The eye button was broken on purpose (it did nothing): the test failed on its own check, "After one click the password should be readable". The break was then undone.
- The whole test result is a few lines of text, compared with several screenshots for the same check with computer use.

## Limits

- Only the login screen was tried, and it does not use the database. A screen that loads data (for example the Enrolled students list) has not been tried yet.
- No screenshot or text printout of a screen was tried, so a design review through TestFX is untested.
- The `app-check` skill still uses computer use. Switching it to TestFX first is a separate task.

## Manual check

1. From the project folder, run `mvnw.cmd test -Dtest=LoginScreenTest` (JDK 25). No window should appear, and the result should say `Tests run: 1, Failures: 0`.
2. Run `mvnw.cmd clean test` with XAMPP MySQL running: 59 tests, 0 failures.
