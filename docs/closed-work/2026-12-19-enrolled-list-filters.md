# Filters on the Grade 11 and Grade 12 enrolled students lists (2026-12-19)

Ticket: #110. Plan approved. **Implemented, checked by automated tests, and checked in the running app.**

## What was done

- **Filters button** beside the search box on the enrolled students screen (Grade 11 and Grade 12 share it). It opens a row of four dropdowns, Semester, Track, Strand and Section, each starting at "Any", and a Clear filters button. Copied from Student Records: the icon, "Filters" text, "N on" badge and chevron.
- **Clear filters** sits inside the panel, so it shows only while the panel is open. The owner chose this over Student Records' always-visible bar, because this screen has no summary bar and the badge already shows filters are set. It empties the four dropdowns and keeps the search.
- **Updating the list.** Any dropdown change reloads from page 1. A student must match every filter and the search. "Showing … of N" and the page buttons count only matching students; the total under the heading stays the grade's full total.
- **Empty message.** Search typed and no match: the existing search message. No search, a filter set, no match: "No students match these filters" / "Change or clear the filters.". Nothing set: "No students yet".
- **Kept and reset.** Refresh and the reloads after add, edit, archive and dropped keep the filters. Filters start empty each time the screen opens.
- **Older loads ignored.** Only the newest load may change the list, so changing filters quickly never leaves the list showing an older choice (same guard as Student Records).
- **Styles.** The filter styles moved from Student Records' own stylesheet to the shared `screen.css`, unchanged, with the dropdown rules limited to the filter panel so other forms' dropdowns don't change. The enrolled screen no longer loads Student Records' stylesheet. Approved by the owner.
- **Data.** No schema change. The list and count queries add a condition only for each filter that is set, as query parameters.

Files: `views/dashboard/enrollment/Enrollment.fxml`, `controllers/dashboard/enrollment/EnrollmentController.java`, `viewmodels/enrollment/addstudent/EnrollmentViewModel.java`, `services/EnrollmentService.java`, `repositories/EnrollmentRepository.java`, `styles/shared/screen.css`, `styles/enrollment/studentrecords.css`, `EnrollmentRepositoryTest.java`, `EnrollmentScreenTest.java`.

## Data contract

- **Tables and columns:** read only. `enrollments` (`grade_level`, `school_year_id`, `enrollment_status`, `sem_term`, `shs_track_id`, `shs_strand_id`, `section_id`, `date_enrolled`), joined to `student`, `school_year`, `shs_track`, `shs_strand`, `sections` as before.
- **Repository methods:** `EnrollmentRepository.getRowsCount(conn, StudentFilter, schoolYearId, search)` returns the number of matching enrolled students. `getLatest20(conn, StudentFilter, schoolYearId, search)` returns up to 17 of them for the page in the filter's offset. The filter carries grade level, semester, track, strand, section and offset; its name, LRN and gender parts are not used here.
- **Screens affected:** Grade 11 and Grade 12 enrolled students list. Student Records looks the same; only where its filter styles live changed.
- **Error cases:** a failed list or count load shows the existing "couldn't load" state. A failed track, strand or section list load leaves that dropdown empty with no message (same as Student Records; in the backlog).

## Checks

- Full suite from clean on the integration branch, run by the main agent: 305 tests, 0 failures, 0 errors (before: 295 at `main`, plus 7 database tests and 3 screen tests).
- **Database tests** with made-up rows, rolled back after each: each filter alone, two filters together, a filter plus a search, and no filter. Each checks the exact students returned and that the count equals them. Each was broken on purpose (each condition removed, the section condition always applied, the filters dropped from the count only) and failed on its own check.
- **Screen tests:** Filters opens and closes the four dropdowns; two filters show "2 on", Clear filters empties them, hides the badge and keeps the search; a filter with no matching students shows the new message. Each was broken on purpose and failed on its own check. The last test uses the local `enrollment_db` (read only) and needs XAMPP running.
- **Not tested automatically:** the older-load guard. The services can't be faked without changing the code under test, so there was no test to break.
- impeccable AI-slop check (fallback mode): passed. No new colours or wording; the controls copy Student Records.
- Code review (standards and ticket): no missing requirements, no SQL injection risk. Fixed after the review: the older-load guard, the style move, an unused `fx:id`, and the search pattern built once per query.

## Checked in the running app

Done on 2026-12-19, local XAMPP `enrollment_db` only, from the worktree with `mvnw javafx:run`, signed in as Admin by the user. Expected counts were worked out from a read-only query before each step.

1. Grade 11 opened with the plain Filters button, "Showing 1–17 of 905". Filters opened the four "Any" dropdowns and Clear filters; the chevron turned up.
2. Semester 2nd: "of 454", 27 pages, badge "1 on", every row 2nd Sem; the heading still said 905 students.
3. Semester 2nd + Strand STEM: "of 42", 3 pages, badge "2 on".
4. Search "Castro" with Strand STEM: "of 3" (expected 3). Clear filters: all four back to "Any", badge gone, "Castro" kept, "of 9" (expected 9).
5. A search with no match ("Castrox") with a filter set showed the search message, not the filters message.
6. From page 3 of STEM ("35–51 of 85"), choosing Semester 2nd went back to page 1, "1–17 of 42". Refresh kept both filters and "of 42".
7. Grade 12 with Semester 2nd: "of 450" (expected 450). Back to Grade 11: filters empty, panel closed, "of 905".
8. Track Acad: "of 263", 16 pages. Track Acad + Section STEM 12-1 (a Grade 12 section): empty list with "No students match these filters" / "Change or clear the filters.". Track Acad + Section STEM 11-1: "of 29" (expected 29).
9. Keyboard: Tab goes Search, Filters (dark outline), Refresh, Add student, Semester. Down on the focused Semester dropdown chose "1st" and reloaded: "of 451" (expected 451).
10. Row Edit and More buttons look as before. Student Records: Filters panel, "1 on" badge, open state and grey "Any" look as before. The Add student form's "Select one" dropdown looks as before (opened and closed without saving).
11. impeccable AI-slop check on a picture of the open panel: passed. Same orange accent, white panel and type as Student Records; no new colours or decoration.

The check changed no data. It added one login row to `audit_log` (794, the user's sign-in).

Seen once and not reproduced: while typing in the search box, Strand changed from STEM to the next strand (BE) by itself. Two exact repeats did not do it again. Pressing Down on a focused dropdown picks the next item (step 9), so a stray Down key from the screen-control tool reaching the Strand dropdown is the likely cause.

## Limits

- The Section filter lists both grades' sections (sections have no grade); picking the other grade's section shows an empty list. Accepted in the ticket.
- Out-of-scope items and pre-existing problems found in review are in `backlog.md`.
- Each arrow key press in a focused dropdown reloads the list (Student Records waits for Show records instead). Only the newest load is shown, so the list always matches the dropdowns.
- Grade 12's heading says 914 students while its list says 915: one test student is enrolled in both semesters, and the heading counts students while the list counts enrollments. Older than #110.
