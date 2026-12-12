# Admin comparison: summary strip and per-grade charts (2026-12-12)

Ticket: #19 (parent #14). Plan approved, with the live check included.

## What was done

- A comparison box below Demographics, for Admins only: enrolled, dropped, dropout rate and sections (each with the previous school year's value), change badges, two charts per grade and a note on the dropout rate.
- "(1st semester so far)" on the active year while it has no 2nd-semester enrollments, and a "No previous school year" state.
- Comparison numbers are loaded only for Admins (checked in `DashboardService`).
- When a value is 0 in both years, the badge shows "0" with no percent.
- No database change and no new packages.

## Tests (local XAMPP `enrollment_db`, rolled back)

- `DashboardRepositoryTest`: 9 new tests (previous school year found or missing, dropped per grade, 2nd-semester check).
- `DashboardViewModelTest`: 13 tests without a database (change badges, good/bad, dropout rate, semester label, no previous year, chart bars, hidden state).

20 rules were broken on purpose, and each time at least one test failed on its assertion. The Admin check in the service has no automated test.

## Checks

| Check | Result |
|---|---|
| `clean test` | 40 tests, 0 failures |
| `compile` | BUILD SUCCESS |
| Admin, 2025-2026 open | "No previous school year": 1817 enrolled, 0 dropped, 0.0%. Matches a separate count from the database. |
| Admin, 2026-2027 opened for the check | Comparison with 2025-2026: badges, label, previous-year bars 904 and 913. Refresh twice: nothing stacked or lost. |
| Enrollment Staff | No box and no empty space. Refresh runs. |

Found in the app and fixed: the dropped chart's styling did not apply (a chart built from FXML takes only one `styleClass` there), a line stood left of the bars, and the bars were shaded.

The check switched the open school year to 2026-2027 and back to 2025-2026. No student records changed. It added Audit Trail entries 342 to 346 (sign-ins and the two switches).

## Limits

- Active-year (orange) and dropped (red) bars were never seen with a number above 0: the local data has no previous school year with data in both, and no dropped students.
- Sections are still counted per grade only when the name contains "11" or "12".

## Data contract

- Tables and columns: none changed. Reads `school_year.start_year`, and `enrollments.sem_term`, `grade_level` and `enrollment_status`.
- Repository methods:
  - `SchoolYearRepository.getPreviousSchoolYearId(conn, schoolYearId)` → the id of the school year that started one year earlier, or null.
  - `DashboardRepository.getDroppedCount(conn, schoolYearId, gradeLevel)` → students with a Dropped semester that year, each counted once.
  - `DashboardRepository.hasSecondSemester(conn, schoolYearId)` → true when an Enrolled or Dropped 2nd-semester row exists.
- Screens affected: Dashboard (Admin).
- Error cases: no previous school year → message instead of comparisons; database error → the same handling as the rest of the Dashboard (see below).

## Found, not fixed

- If the Dashboard fails to load, the Refresh icon keeps spinning and no error appears (already noted in #18).
