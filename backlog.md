# Backlog

Parked or deferred work. Each item needs its own plan and approval before it starts.

## Enrolled students list

- **Table vanishes on an empty search from a later page (found in #50).** On page 2 or later, a search that matches nobody leaves a blank card with no message, until the search is changed. Older than #50. No ticket yet. Since #77 the list no longer sits inside the built-in page control, which may have been the cause; not checked.
- **Narrower filter lists (left out of #110).** Choosing a track does not shorten the Strand list, and choosing a strand does not shorten the Section list.
- **"Unassigned" in the Section filter (left out of #110).** There is no way to list only the students who have no section yet.
- **Grade 12 sections in the Grade 11 filter (left out of #110).** Sections have no grade, so each grade's Section filter lists both grades' sections, and picking the other grade's section shows an empty list. Fixing it needs the database change under Dashboard, "Give sections a grade".
- **Gender or Grade filter (left out of #110).** The table doesn't show gender, and the screen already sets the grade.
- **Remember filters (left out of #110).** Filters start empty each time the screen opens.
- **Export the filtered list (left out of #110).**
- **Rows that share a date can jump between pages (found in #110 review).** The list is sorted by date enrolled only, so students enrolled on the same day have no fixed order and can show on two pages or none while paging. Student Records also sorts by enrollment number. Older than #110.
- **`%` and `_` in the search act as wildcards (found in #110 review).** Typing `_` or `%` matches more students than expected. Older than #110.
- **Silent empty filter lists (found in #110 review).** If loading the tracks, strands or sections fails, the dropdown just stays empty with no message. Student Records does the same. Copied in #110.

## Add Student

- **Enroll for Grade 12 shortcut.** A row action that enrolls a Grade 11 student from the previous school year into Grade 12 of the active school year, already filled in, like the 2nd semester shortcut (#34). For now staff use "+ Add student": typing the LRN fills in the details (#33).

## Requirements Checklist

- **Table disappears after a search from a later page (found while checking #53).** On page 2 or later, searching for a name leaves only the page buttons; Refresh does not bring the table back, clearing the search does. It happened before #53 too. The page builder hands back the same table for every page, which is the likely cause (not proven). The Enrolled students list and Student Records build their pages the same way; they have not been tried.

## Run Batch Sectioning

- **Students in an archived strand are skipped (found in #65).** The screen and popup say every enrolled student is placed, but a student whose strand is archived gets no section, and loses the one they had. No ticket yet.

## Dashboard

- **Semester-to-semester comparison.** Compare the active school year's 1st semester with the previous school year's 1st semester, so a comparison made in the middle of the year is fair. For now the dashboard only labels which semesters the active year's numbers cover.
- **Give sections a grade.** Sections have no grade in the database, so the dashboard guesses it from whether the section name contains "11" or "12". Sections named differently are left out of the per-grade counts. Needs a database change.
- **Enrolled students without a section.** Show how many enrolled students in the active school year have no section yet.
- **Students with missing requirements.** Show how many enrolled students still have missing requirements.
- **Latest Audit Trail actions.** Show the most recent actions from the Audit Trail on the Admin dashboard.

## Student popup

- **Edit loading screen (from #30).** Open the Edit popup at once with "Loading student…" and locked fields, fill it in when the student arrives, and close it with the usual red error message if loading fails. Skipped on 2026-12-13: with the database on the same computer, fetching a student took 10–40 ms. Build it if the database moves to another computer or Edit starts to feel slow.
- **Show an error when LRN auto-fill fails (found in #52).** If the database fails while looking up a 12-digit LRN to fill in a student's details, nothing tells staff what happened. Pre-existing; no ticket yet.

## Pop-up messages

- **White pop-up box (from #46).** `DESIGN.md` says pop-up messages are white and 340 px wide, with normal-weight text and a small close icon. Today the success and error boxes are still solid green and red, and the close icon on the plain information box is hard to see. No ticket found for this.

## Manage Users

- **Database rule for unique usernames (from #44).** The app will refuse a username that is already taken, but the database itself still allows two. A database rule would block it fully. It is a structure change, so the user makes it in the local database separately and then refreshes `docs/schema.sql`.

## Wording

- **PRODUCT.md and DESIGN.md still say "Admin" (left out of the Administrator rename).** The screens now say "Administrator"; the two design files still use "Admin" for the role and in the example error message.
