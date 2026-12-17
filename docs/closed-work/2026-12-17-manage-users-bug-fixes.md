# Manage Users bug fixes (2026-12-17)

Ticket: #66 (part of #44). Plan approved. **Implemented, and checked by automated tests, code review and by the user in the running app (2026-12-18).**

## What was done

- **Username taken.** Add and Edit are refused with "Username is already taken." Add checks every user, including inactive ones. Edit leaves out the user being edited. Capital letters do not matter, the same as at login.
- **Activate wording.** The prompt says "Set <username> to Active? They will be able to log in again." The Deactivate prompt is unchanged. The Audit Trail says "Activated user" or "Deactivated user", whichever is true.
- **Blank Status cell.** Clicking it does nothing.
- **Loading.** The spinner shows and the page buttons lock while loading. The code for this was already there but was never switched on.
- **Admins only.** Changing a status and resetting a password have the same check as the other user actions.
- **Name messages.** An empty Last name or First name is named correctly.
- **No changes.** Saving Edit user with nothing changed closes the popup and says "No changes detected." with no icon, as Edit Section does.
- **Failed load.** Red pop-up, old rows removed, spinner stopped, page buttons unlocked, and "Couldn't load the list. Press Refresh to try again." in the table. "No records found." shows only after a load that worked.

## Checks

- `mvnw clean test`: 191 tests, no failures. 16 of them are new.
- Before the fixes, 10 of the 11 new tests that need no database failed on their own check. The other one covers the Deactivate wording, which was already right.
- Every new test was seen to fail on its own check, either before the fix or with the code broken on purpose:
  - `UserRepositoryTest`: the edited user not left out, a taken name never found, every name counted as taken, inactive users skipped.
  - `UserFormViewModelTest`: names checked in the wrong order, and each of the five fields left out of the "has changes" check in turn.
  - `UserStatusPromptScreenTest`: the wrong word in each prompt.
  - `UserManagementScreenTest`: no pop-up, failed load not recorded, spinner not stopped, page buttons left locked.
- The username tests were written after the check itself, because MySQL was off at the time. They were proved by breaking the code on purpose.
- Code review (standards and spec): the Admins-only checks are confirmed. No code changes were needed.
- The local database had 5 users and no shared usernames. No made-up test users were left behind.

## Checked in the running app

The user was given these checks, to do signed in as Admin with XAMPP running, and reported them done on 2026-12-18 with no problems raised:

- Deactivate a test user, then activate them. Both prompts are right, and the Audit Trail shows "Deactivated user" and "Activated user".
- Add a user with a username that is taken. It is refused. Edit a user to another user's username. It is refused.
- Edit a user and press Save with nothing changed. "No changes detected." shows with no icon.
- Click the Status column in an empty row. Nothing happens.
- Press Refresh. The spinner shows briefly and the page buttons lock.
- Stop MySQL and press Refresh. The pop-up and the table message show and the spinner stops. Start MySQL and press Refresh. The list comes back.

## Limits

- Two Admins saving the same username at the same moment could both succeed. Only a database rule can stop that; it is in `backlog.md`.
- If two users already share a username, editing either one is refused until that username is changed.
- If two loads overlap and the older one fails last, the failed-load message replaces the newer rows. Refresh brings them back (same as Manage Sections).
- No automated test for the Audit Trail text, the Admins-only checks, the blank Status cell or the "No changes detected." pop-up.

## Data contract

No tables or columns changed.

- `UserRepository.existsByUsername(conn, username, userId)`: new. True if a user other than `userId` has that username. Add passes -1, which no user has.
- Screens affected: Manage Users, its Add/Edit popup, Audit Trail.
- Errors: "Username is already taken." on Add and Edit; "Unauthorized Access." when someone who is not an Admin changes a status or resets a password; a failed load shows the message above.

## Found, not fixed

- Changing the status of a user who no longer exists still says "Status successfully updated."
- The reset prompt promises "a temporary code", but the password goes back to the school's starting password (covered by #68).
- After saving from page 2 or later, the list reloads page 1 but the page buttons stay where they were.
- Only the screen stops Admins changing their own status or resetting their own password; `UserService` does not.
- The Status cell adds its `btn-action` style again each time it is redrawn.
