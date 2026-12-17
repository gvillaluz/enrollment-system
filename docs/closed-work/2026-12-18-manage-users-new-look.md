# Manage Users new look

[Ticket #68](https://github.com/gvillaluz/enrollment-system/issues/68) is part of #44. Plan approved. **Implemented. Automated tests, the look check and the check in the running app passed.**

## Changes

- **Manage Users** uses layout B in the shared screen style. "Users Management" is now "Manage Users", with **Add user** as the only orange button and a quiet **Refresh**.
- **Role picker:** All users, Admins and Enrollment Staff with their counts. Picking a role narrows the list already loaded. The line above the list reads like "Enrollment Staff · 5 users · 2 inactive".
- **Columns:** Name (last, first, middle), Username, Role, Status and Actions. The User ID column is gone. The prototype also left out Role; it was kept (approved).
- **Row actions:** **Edit**, then "…" with **Reset password** and **Deactivate** (red) or **Activate**. Your own row says "· you" and has no "…". Clicking the Status word does nothing.
- **Confirm popups** name the person, such as "Reset Ana Reyes's password?". The reset popup says the password goes back to the school's starting password and a new one must be chosen at the next login. It never shows the starting password.
- **Add and Edit user** use the student popup's look. The password shows as dots with a **Show** / **Hide** button, in Add user only.
- **Loading:** all users are loaded at once, so the role counts are right. The screen splits them into pages of 15. A refresh or a save keeps the picked role and goes to page 1.
- **Page buttons, on every list that has them (approved addition):** they show only when there is more than one page. This covers Manage Users, Enrolled students, Student Records, Requirements Checklist, Archived Records and Audit Trail. Student Records keeps the bar itself, because "Showing 1–5 of 5" sits on it. The shared code is `controllers/shared/PageButtons` and the `one-page` style in `core/main.css`.
- What Add, Edit, reset and status changes save, their Audit Trail entries and their pop-up messages are unchanged.
- Removed, because nothing uses them now: `styles/shared/form.css`, `add-icon.png` and `close-window.png`.
- The wait cursor now stays on until a password reset or status change has finished saving.

## Verification

- `mvnw.cmd clean test` with local XAMPP `enrollment_db`: 237 tests, no failures (December 18, 2026). After merging main with #67: 252 tests, no failures.
- `UserManagementScreenTest` (14 tests), `UserFormScreenTest` (3), `UserStatusPromptScreenTest` (2) and `PageButtonsTest` (5) need no database. All 24 failed on their own checks against the old screens.
- `UserRepositoryTest` has one new test: 16 made-up users are all loaded. They are rolled back after the test.
- The new code was then broken on purpose in 19 ways. The tests caught 18. The one missed (an Inactive status staying green) got its own check, which then caught it.
- impeccable AI-slop check at 1116×650 with made-up users: the list, the "…" menu, the reset popup, Add user with the password hidden and shown, two pages, and the failed load. One problem was found and fixed: the Show button covered the field's right border when the pointer was over it.

## Check in the running app

The user checked it in the running app and reported it done on December 18, 2026, with no problems raised. The steps given were: the role picker and counts, page buttons on all six lists, your own row, reset password, Deactivate and Activate with their Audit Trail entries, and Add and Edit user.

## Limits

- No automatic test saves a user, resets a password or changes a status, because that would write to the database. Tests check that confirming asks the service.
- While the list refreshes, the old rows stay and the Refresh icon turns, as in Manage Sections. The spinner shows only when the list is empty.
- The field errors still show as a red pop-up message, as in the other popups. The prototype shows them under the field.

## Data contract

- Tables and columns: none changed.
- `UserRepository.getAllUsers(conn)`: returns every user. It returned 15 at a time before.
- Removed, because nothing uses them now: `UserRepository.countUsers` and `UserService.getTotalCount`.
- Screens affected: Manage Users and its popups. The page buttons only: Enrolled students, Student Records, Requirements Checklist, Archived Records, Audit Trail.
- Error cases: unchanged.

## Found, not fixed

- Changing the status of a user who no longer exists still says "Status successfully updated." (already noted in #66).
- While users first load, the line above the list reads "All users · 0 users" for a moment, as in Strands and Sections.
- If "…" is left open while the list reloads, its actions use whoever is in that row after the reload. The confirm popup names that person. If the reload failed, the click does nothing. Strands, Tracks and School Years use the same menu code.
