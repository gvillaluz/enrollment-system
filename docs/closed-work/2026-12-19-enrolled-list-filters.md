# Filters on the Grade 11 and Grade 12 enrolled students lists (2026-12-19)

Ticket: #110. Plan approved. **Implemented and checked by automated tests. Not yet checked in the running app.**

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

## Still to check in the running app

1. Grade 11: open Filters, try each dropdown, two together, and a filter plus a search; check "Showing … of N" and the page buttons.
2. Clear filters empties the dropdowns and keeps the search; the badge hides.
3. Refresh keeps the filters; leaving and reopening Grade 11 starts empty.
4. Grade 12: the same button and panel.
5. Tab through the Filters button, the dropdowns and Clear filters with the keyboard.
6. Student Records: Filters button, badge, panel and grey "Any" look the same as before. One form with dropdowns (Add student) looks unchanged.
7. The row Edit and More buttons on the enrolled list look as they did before #110.

## Limits

- The Section filter lists both grades' sections (sections have no grade); picking the other grade's section shows an empty list. Accepted in the ticket.
- Out-of-scope items and pre-existing problems found in review are in `backlog.md`.
