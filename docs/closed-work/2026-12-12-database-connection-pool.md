# App reuses database connections (2026-12-12)

## What was done

- `pom.xml`: added the HikariCP 7.1.0 connection pool (approved). It brings SLF4J, a small logging helper, with it.
- `module-info.java`: added `requires com.zaxxer.hikari;`.
- `utils/DatabaseConnection.java`:
  - `validate()` creates the pool once, after the two startup checks pass, from `db.url`, `db.user` and `db.password`. An action waits at most 5 seconds for a connection (the library default is 30). Every other pool setting is the default (up to 10 connections).
  - `getConnection()` borrows a connection from the pool. Callers did not change: they still close the connection, which hands it back.
  - `isConnected()` still opens its own direct connection, so the startup "Database Error" still appears quickly when MySQL is off.

## Evidence

MySQL's `Connections` counter (total connections ever opened) was read before and after clicking "next page" 5 times on Student Records. Each counter read opens 1 connection itself.

| | Page 1 | After 5 pages | Opened by the app |
|---|---|---|---|
| Old code | 12 | 23 | 10 |
| New code | 36 | 37 | 0 |

- `mvnw.cmd compile` with JDK 25: BUILD SUCCESS.
- New code against the local XAMPP `enrollment_db`: login, dashboard, page changes, search (last name "Santos"), saving a requirement note and batch sectioning (classroom size 40; dashboard then showed 26 sections each for Grade 11 and Grade 12) all worked.
- Closing the window left no Java process; the run ended with exit code 0.
- With MySQL stopped, the app showed "Database Error", closed after OK, and left no Java process.
- No exceptions in the app logs.

## Limits

- No automated test: the project cannot run JUnit 5 tests yet, and a pool can only be checked against a real database. The before/after counter reading takes its place.
- The 5-second wait when MySQL stops while the app is open was not tested.
- SLF4J prints a harmless "No SLF4J providers were found" warning to the console at startup. Users don't see the console.
- With MySQL on the same PC, the speed gain is small. It matters more if the database moves to another computer.
- Local test data left behind: the note "Pool check: test note" on the 2nd row of Requirements Checklist, and the sections created by batch sectioning.

## Manual check

1. Start XAMPP MySQL, then run `mvnw.cmd javafx:run` (JDK 25).
2. Log in, open Student Records and click through a few pages. Everything should load as before.
3. Close the app; nothing should stay running.
4. Stop MySQL and start the app: "Database Error" should appear and the app should close.
