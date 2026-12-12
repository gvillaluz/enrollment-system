# New Dashboard Overview, each student counted once per school year (2026-12-12)

Ticket: #18 (parent #14). Plan approved.

## Message for staff

> The Dashboard has a new Overview. Its numbers may be lower than before: a student enrolled in both semesters is now counted once, not twice. A student marked Dropped is no longer counted. No records were removed.

## What was done

- Overview card: the active school year, total enrolled, Grade 11 and Grade 12, each with its number of sections.
- Demographics card: a ring chart of boys and girls per grade, with counts and percentages.
- Counting: one count per student per school year, using the newest Enrolled row of their latest semester. One Dropped semester removes the student for that year. Other rows (Archived, or any other status) are ignored.
- No database change and no new packages. The four old Dashboard icons were removed.

## Tests (local XAMPP `enrollment_db`, rolled back)

`DashboardRepositoryTest` has 12 tests: once per year, twice in one semester, Dropped in either semester, 1st semester only, Archived rows, another status, grade change, girls per grade, and sections per grade.

Each rule was broken on purpose and at least one test failed on its assertion: latest semester, same-semester tie, Dropped, 1st-semester-only, other rows, Archived, girls, sections of the school year.

## Checks

| Check | Result |
|---|---|
| `clean test` | 18 tests, 0 failures |
| `compile` | BUILD SUCCESS |
| In app as Admin | 1817 enrolled (Grade 11: 904, 26 sections; Grade 12: 913, 27 sections), boys/girls 462/442 and 464/449. All match a separate count from the database. Layout matches the prototype. |
| Refresh | Runs; numbers and ring colours stay the same. No data changed in between. |
| In app as Enrollment Staff | Same numbers and layout; the Admin sidebar section is hidden; Refresh runs. |

The check changed no records. It added sign-in entries to the Audit Trail (number 338 onward).

## Limits

- The local data has no student enrolled in both semesters, so the numbers there did not drop. Only the tests show the once-per-year rule.
- This year's local data has rows with status `Pending`, which the app never creates. They are not counted, as before.
- Sex is stored once per student, so it cannot differ between semesters. Only the grade change is tested.
- Sections are still counted per grade only when the name contains "11" or "12".
- GitHub's check only compiles. The tests need the local database.

## Found, not fixed

- If the Dashboard fails to load, the Refresh icon keeps spinning and no error appears.
- Editing an enrollment does not check for duplicates, unlike adding one.
