# Dashboard moved onto the shared style (2026-12-14)

Ticket: #51 (part of #44). Plan approved. **Complete: automated tests (including database tests), rendered screen checks, AI-slop check, and the user's check in the running app all passed.**

## What was done

- `Dashboard.fxml` now loads the shared `styles/shared/screen.css` for the gray page background, page title, soft gray text, flat white cards (10 px corners, 1 px border, no shadow), and the quiet Refresh button. Page side padding is now 32 px to match the shared layout.
- `dashboard.css` drops all repeated shared rules and keeps only what is special to the Dashboard (scroll background, card padding, divider lines, ring charts, bar charts, and strand bars). Its old red (`#D92D20`) was replaced with the shared red (`#B42318`), and the Total enrolled number uses `#C4520A` (4.6:1 contrast on white).
- Refresh uses the shared quiet gray style (`quiet-btn`) while keeping its spinning animation on load and red error pop-up on failure.
- The "Active school year" label on the Overview card is now plain gray text instead of a pale orange pill with a dot, and the Dashboard numbers use 22 px bold (matching `DESIGN.md` and the prototype).
- Every comparison change is now written in plain gray words with no arrows and no coloured pills:
  - Summary strip: e.g. `"106 more than S.Y. 2025-2026 (+13.2%)"`, `"5 fewer than S.Y. 2025-2026 (-20.8%)"`, `"5 more than S.Y. 2025-2026"` (when the previous year was 0), and `"Same as S.Y. 2025-2026"` (when unchanged, including 0 in both years).
  - Track headings and strand rows: e.g. `"40 more (+15.4%)"`, `"15 fewer (-9.1%)"`, `"12 more (new)"`, and `"No change"`, with `"425 to 450"` instead of `"425 → 450"`.
- Removed the now-unused arrow, green/red pill, `"from …"`, and `moreIsGood` code across `DashboardController`, `DashboardViewModel`, `ComparisonStatViewModel`, and `StrandBarViewModel`.

## Checks

- `mvnw.cmd clean test` (full suite with local XAMPP MySQL running): 98 tests, 0 failures, 0 errors (`DashboardViewModelTest`: 16 tests, `DashboardScreenTest`: 1 test, `DashboardRepositoryTest`: 28 tests, plus 53 other tests across the project). All 168 main source files and 16 test files compile cleanly.
- Mutation checks on `ComparisonStatViewModel`: 6 wording rules were broken on purpose across two runs, producing 9 assertion failures (`DashboardViewModelTest`) and confirming every wording rule is caught by tests.
- Temporary screen look check (`DashboardLookTest`, deleted afterwards) rendered the real Dashboard at 1116×708 (the space beside the sidebar and title bar on a 1366×768 laptop) using made-up data for:
  - Enrollment Staff (comparison card hidden, quiet Refresh, no arrows or pills, no horizontal overflow).
  - Admin with no previous school year ("No previous school year" box shown, charts hidden).
  - Admin with previous school year (all four summary columns, upright bar charts, and enrolled/dropped track and strand charts).
  - Found from the first picture: `106 more than S.Y. 2025-2026 (+13.2%)` wrapped `(+13.2%)` onto a second line on column 1. Tightening stat horizontal padding from 24 px to 16 px (matching the prototype) put all four summary columns on one clean line, confirmed on a second picture.
- AI-slop check: checked all 5 rendered pictures against `DESIGN.md`, `PRODUCT.md`, and impeccable's craft floor (impeccable's scripts folder is not installed). Passed.
- Code review against `java-code-review`: no issues found.
- In-app check: verified by the user in the running app with local XAMPP MySQL running.

## Limits

- The temporary screen check used made-up data for layout screenshots; live-database rendering and interaction inside the full window were covered by the full database test suite and the user's check in the running app.

## Data contract

No stored data, tables, columns, repository methods, or services changed. Screen affected: Dashboard (Admin and Enrollment Staff).
