# Tests really run now (2026-12-12)

Ticket: #14 (prerequisite step).

## What was done

- `pom.xml`: added the official Apache test runner `maven-surefire-plugin` 3.6.1 (approved). Maven 3.8.5 bundles version 2.12.4, which does not run JUnit 5 tests and reported success with zero tests. Version 3.6.1 needs Maven 3.6.3 or newer.
- No other setting was needed: the Java module setup did not block the test.
- No app code changed. No test files were kept.

## Evidence (JDK 25, `mvnw.cmd`)

| Check | Result |
|---|---|
| `compile` after the change | BUILD SUCCESS |
| `test` with a temporary test expecting 1 + 1 = 3 | `Tests run: 1, Failures: 1`, `expected: <3> but was: <2>`, BUILD FAILURE |
| `test` with the same test changed to 1 + 1 = 2 | `Tests run: 1, Failures: 0`, BUILD SUCCESS |
| Temporary test deleted, then `clean test` | `No tests to run.`, BUILD SUCCESS |

- The runner reported `Using auto detected provider ... JUnitPlatformProvider`, so JUnit 5 is picked up without extra settings.
- The first run downloaded the plugin from Maven Central.

## Limits

- Running `test` without `clean` right after deleting a test still runs the old compiled copy left in `target/`. Use `mvnw.cmd clean test` after deleting or renaming tests.
- CLAUDE.md's "Tests and Checks" line was updated (approved) to say tests run and to use `clean test` after deleting or renaming a test.

## Manual check

None needed: the app's behavior did not change.
