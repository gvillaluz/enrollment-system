# Backlog

Parked or deferred work. Each item needs its own plan and approval before it starts.

## Dashboard

- **Semester-to-semester comparison.** Compare the active school year's 1st semester with the previous school year's 1st semester, so a comparison made in the middle of the year is fair. For now the dashboard only labels which semesters the active year's numbers cover.
- **Give sections a grade.** Sections have no grade in the database, so the dashboard guesses it from whether the section name contains "11" or "12". Sections named differently are left out of the per-grade counts. Needs a database change.
- **Enrolled students without a section.** Show how many enrolled students in the active school year have no section yet.
- **Students with missing requirements.** Show how many enrolled students still have missing requirements.
- **Latest Audit Trail actions.** Show the most recent actions from the Audit Trail on the Admin dashboard.

## Student popup

- **Edit loading screen (from #30).** Open the Edit popup at once with "Loading student…" and locked fields, fill it in when the student arrives, and close it with the usual red error message if loading fails. Skipped on 2026-12-13: with the database on the same computer, fetching a student took 10–40 ms. Build it if the database moves to another computer or Edit starts to feel slow.
