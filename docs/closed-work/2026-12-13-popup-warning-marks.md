# Required marks on the student popup (2026-12-13)

No ticket: found while timing the popup for #30.

## What was wrong

- The student popup asks for a small red triangle in the corner of each required field, shown as soon as the popup opens. None were drawn.
- The library that draws them (ControlsFX) tries while the popup is still opening, before the fields are fully built. It then needs a part of JavaFX that Java blocks by default, so every try failed with an error in the log.
- The error marks after clicking Next were not affected: the fields are built by then.

## What was done

- `pom.xml`: added the Java option that lets ControlsFX in (`--add-opens javafx.graphics/javafx.scene=org.controlsfx.controls`) to the `javafx:run` settings. No code, screen file, database or dependency changed.

## Evidence

- Before the fix: opening the popup logged 42 of these errors, all while it was opening and none from the Next button. The user saw the error marks after Next.
- After the fix: none of these errors in the log. The user saw the popup and chose to keep the red triangles.
- After the fix: the user opened Edit on a student and the details filled in correctly; no errors in the log.
- After the fix: the user clicked Next on the empty Add form and the error marks appeared.
- `mvnw.cmd clean test` with JDK 25: 58 tests, 0 failures, BUILD SUCCESS.

## Limits

- No automated test: the problem only shows in the running app.
- The option applies to `mvnw.cmd javafx:run`. Starting the app from a code editor or as an installed program would need the same option.

## Manual check

1. Start XAMPP MySQL, then run `mvnw.cmd javafx:run` (JDK 25) and sign in.
2. Open Grade 11 and click Add New: each required field has a small red triangle in its corner.
3. Leave the form empty and click Next: error marks appear.
4. Close it and open Edit on a student: the popup fills in as before. Close without saving.
