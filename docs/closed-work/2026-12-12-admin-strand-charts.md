# Admin comparison: boys and girls, sections, and track/strand charts (2026-12-12)

Ticket: #20 (parent #14). Plan approved. **Implemented and checked in the running app.** Not pushed.

## What was done

- Four charts added to the Admin comparison box: boys and girls, sections per grade, students per track and strand, dropped students per track and strand.
- The four upright charts are all 220 high. The strand charts have the previous year on top, strands under a track heading with the track's total, and a change badge on each.
- Strand charts are plain colored bars in rows, not JavaFX's built-in chart (approved: the built-in chart has no place for a track heading or a badge beside each strand).
- A strand code too long for its column is cut off with "…", so every row's bars keep the same scale.
- No previous school year → all four stay hidden, like the per-grade charts.
- No database change and no new packages.

## Tests (local XAMPP `enrollment_db`, rolled back)

- `DashboardRepositoryTest`: 7 new tests (per-strand enrolled and dropped, two school years, strand switch, Archived row, archived strand, empty strand, boys and girls per year); the sections test now checks both years.
- `DashboardViewModelTest`: 2 new tests (track totals and badges, for enrolled and dropped); the chart test now checks boys/girls and sections bars.

15 rules were broken on purpose, and each time at least one test failed on its assertion.

## Checks

| Check | Result |
|---|---|
| `clean test` | 49 tests, 0 failures |
| `compile` | BUILD SUCCESS |
| Screen drawn from made-up numbers (temporary test, not kept) | Loads; charts drawn, long strand code cut off |
| Check in the running app | Passed (below) |

## Check in the running app (as Admin, local `enrollment_db`)

| Checked | Seen |
|---|---|
| 2025-2026 open (no previous year) | The comparison charts are hidden |
| 2026-2027 open | All four new charts show |
| Boys and girls, 2025-2026 | 926 and 891, same as the database count |
| Sections per grade | 26 and 27, same as the database count |
| Students per strand | All 10 strands match the database count |
| Track totals | 540 + 1277 = 1817, same as the summary strip |
| Dropped per strand | All zeros, same as the database count |
| Chart height | The four upright charts are the same height |
| Refresh | Charts reload once; nothing doubled or missing |

2025-2026 was set back to Open afterwards (confirmed by query). The check added Audit Trail rows 347 to 349 (one sign-in, two school year switches). No student records changed.

## Limits

- 2026-2027 has no students and nobody is dropped in either year, so in the app every "this year" bar and every dropped bar was zero. Non-zero values for those are covered by the tests and the made-up screen drawing only.
- Enrollment Staff was not checked again; the new charts sit inside the box already hidden from them.
- The Admin check in the service has no automated test (unchanged from #19).
- Sections are still counted per grade only when the name contains "11" or "12".

## Data contract

- Tables and columns: none changed. Reads `enrollments` (`student_lrn`, `school_year_id`, `sem_term`, `enrollment_status`, `shs_track_id`, `shs_strand_id`), `shs_track.track_code`, `shs_strand.strand_code`.
- Repository method: `DashboardRepository.getStrandCounts(conn, previousSchoolYearId, schoolYearId)` → one row per track and strand that had students in either year: enrolled and dropped for both years. Each student counts once per year, under their latest semester.
- Screens affected: Dashboard (Admin).
- Error cases: no previous school year → the charts are hidden and the method is not called; database error → the same handling as the rest of the Dashboard (see below).

## Found, not fixed

- If the Dashboard fails to load, the Refresh icon keeps spinning and no error appears (already noted in #18).
- A badge with no change shows a green up arrow and "0" (same as the summary strip from #19); the dropped strand chart shows many of these.
