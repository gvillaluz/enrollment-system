# "Admin" shown as "Administrator" (2026-12-19)

No ticket. Plan approved in chat ("UI changes only"). **Implemented, checked by automated tests, and checked in the running app.**

## What was done

- **Role name on screen.** The role now has a separate on-screen name (`Role.getLabel()`): "Administrator" and "Enrollment Staff". It shows under the user's name in the sidebar, in the Role column and the role picker of Manage Users, in the Add/Edit User role dropdown, and in a requirement note's "(role) · date" line.
- **Saved word unchanged.** The database still stores "Admin" (`Role.getValue()`), so existing accounts, login and the Administrator-only pages work as before. No table change.
- **Role picker.** Manage Users groups people under "Administrators" (was "Admins"). Not named in the plan; same file and same rename, so it was included and reported.
- **Messages.** The 17 messages that said "ask an Admin" (and "once an Admin", "until an Admin") now say "Administrator".
- Code comments that say "Admin" were left as they are.

Files: `enums/Role.java`; controllers `MainController`, `UserManagementController`, `UserFormController`, `NoteListCell`, `ClasslistGeneratorController`, `StrandManagementController`, `TrackManagementController`, `EnrollmentController`; services `AuthService`, `EnrollmentService`, `StudentService`; `viewmodels/login/ChangeDefaultViewModel.java`; tests `ClasslistScreenTest`, `UserManagementScreenTest`, `UserStatusPromptScreenTest`, `ChangeDefaultPasswordScreenTest`, `LoginInactiveAccountScreenTest`.

## Checks

- Full suite from clean: 305 tests, 303 pass. The 2 failures are in `BatchSectioningScreenTest` ("The local open school year needs sections"): the local database has no sections in its open school year. They fail the same way on the old code (known limit, see 2026-12-18-batch-sectioning-rerun-warning.md).
- The 5 changed screen tests (9 wording checks) were run against the old wording and failed on their wording check, then passed with the new wording.
- Saving still stores "Admin": the database tests insert and read "Admin" users and pass.
- impeccable (fallback: PRODUCT.md and DESIGN.md read directly): plain words, nothing new to style. "Administrator(s)" is shorter than "Enrollment Staff", which already fits in the sidebar, the Role column, the 220 px role picker, the dropdown and the note line, so nothing should cut off.

## Checked in the running app

Done on 2026-12-19, local XAMPP `enrollment_db` only, from the worktree with `mvnw javafx:run`, signed in as `kiangabriel`:

1. Sidebar: "Administrator" under the user's name.
2. Manage Users: the Role column says "Administrator" for the 3 administrators; the picker says "Administrators 3"; picking it shows "Administrators · 3 users".
3. Add user: the Role dropdown lists "Enrollment Staff" and "Administrator". Closed with Cancel; nothing saved (still 6 users).
4. Note line: not reachable in the app without adding data, because the Requirements Checklist lists only the active school year's students and it has none. Checked instead with a throwaway screen test of a note by an administrator: it showed "(Administrator) · December 12, 2026 2:40 PM", and failed with the old word put back. The test was then deleted.

The check changed no data. It added one login row to `audit_log` (804 `kiangabriel`).

## Limits

- PRODUCT.md and DESIGN.md still say "Admin" (see backlog, Wording).
