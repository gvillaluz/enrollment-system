# School Year page renamed to Manage School Years (2026-12-19)

Ticket: #106 (part of #105, sidebar new look). Plan approved. **Done: automated checks passed, and the user confirmed the in-app check.**

## What was done

- The School Year page title reads "Manage School Years", matching Manage Tracks, Manage Strands and Manage Sections.
- Enrolling a student with no open school year now says "No open school year. Ask an Admin to open one in Manage School Years."
- DESIGN.md's "Help beside a list" example names the page "Manage School Years".
- Not changed, on purpose:
  - The Audit Trail still saves "School Year Module", so old and new school year entries filter together.
  - The sidebar button still says "School Year Module". The sidebar ticket renames it.
  - Code, file and class names stay as they are.

## Checks

- `mvnw clean test`: 289 tests, no failures.
- New screen test `SchoolYearModuleScreenTest.pageTitleIsManageSchoolYears` reads the page title. Run before the rename, it failed on its own check: expected "Manage School Years" but was "School Year Module".

## Limits

- The "no open school year" message has no automated test. Reaching it needs a database with no open school year. It was checked by reading the code.

## In-app check (done 2026-12-19, confirmed by the user)

1. The app was run from this branch with the local XAMPP `enrollment_db`, signed in as an Admin.
2. School Year Module in the sidebar opened the page titled "Manage School Years". A picture was shown to the user. Nothing was changed in the app.
3. Not done: the "no open school year" message in the app, because that needs a database with no open school year.

## Data contract

No tables or columns changed. Nothing new is stored. The Audit Trail's saved module words ("School Year Module") are unchanged.
