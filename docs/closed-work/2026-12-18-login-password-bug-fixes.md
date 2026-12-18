# Login and Change Default Password bug fixes (2026-12-18)

Ticket: #71 (part of #44). Plan approved. **Implemented, checked by automated tests and checked in the running app.**

## What was done

- **Login checks the password first.** A wrong password always says "Invalid username or password.", even for an inactive account, so a stranger can't learn that an account exists. An inactive account with the right password says "This account is inactive. Ask an Admin to activate it."
- **Login wording.** "All fields are required." is now "Enter your username and password.". "Failed to log user." is now "Couldn't log in. Try again. If it keeps failing, ask an Admin."
- **Change Default Password messages.** After Save, the reason a password is refused shows in red under the field it is about, and that field gets a red border. The new password's rules are checked first: "Use at least 8 characters.", then "Add at least one capital letter and one number.". Then whether the two match: "The two passwords don't match." under Confirm. Before, nothing showed at all.
- **No borders while typing.** The green and red borders that changed while typing are gone, along with the unused green style.
- **Failed save.** "Couldn't save your new password. Try again. If it keeps failing, ask an Admin." shows under the button. It also shows when the save reaches the database but changes nothing.

## Checks

- Full suite from clean: 257 tests, 0 failures.
- 5 new tests:
  - 2 login tests use a made-up inactive account with a made-up password, which is added to the local database before each test and deleted after it. On the old code both failed on their own checks: each showed "Account Inactive: Your account has been deactivated.".
  - 3 Change Default Password tests need no database. Each checks the message and that the right field turns red.
- Broken on purpose, one at a time: the 8-character rule, the capital-and-number rule, the mismatch message put under the wrong field, and the red border removed. Each made its test fail on its own check. The code was restored after each.
- The school's starting password is not used in any test.

## Checked in the running app

Live check on 2026-12-18, against the local XAMPP database, with a made-up Enrollment Staff account `check71`:

1. Login with both fields empty: "Enter your username and password.". Pass.
2. Change Default Password, short password: "Use at least 8 characters." under New password, only that field red. Pass.
3. No capital or number: "Add at least one capital letter and one number." under New password, only that field red. Pass.
4. Passwords that differ: "The two passwords don't match." under Confirm, only that field red, and New password's red cleared. Pass.
5. Nothing turned red while typing (picture taken before pressing the button). Pass.
6. Save with MySQL stopped: the message showed but was cut off ("…If it keeps failing, ..."). **Fixed:** the message line now wraps. A throwaway screen test showed the cut-off text without the fix and the whole sentence with it; it was deleted after the check. Full suite after the fix: 257 tests, 0 failures.
7. Deactivated account, wrong password: "Invalid username or password.". Pass.
8. Deactivated account, right password: "This account is inactive. Ask an Admin to activate it.". Pass.

Left in the local database by the check: the account `check71` (deactivated), and audit_log rows 574, 583 and 590 to 595 (logins, add, password reset, password change, deactivate). Adding, resetting and deactivating were done by the user by hand, because those pop-up windows can't be driven by the screen-control tool.

## Limits

- The failed-save message has no automated test. It was checked in the app (step 6), after MySQL was stopped.
- The messages under the fields don't have the alert icon that DESIGN.md asks for, and the red border keeps its old shade. The failed-save message shows in the old red text under the button, not in the pale red box above the fields. The full new look of this screen is a later ticket.

## Data contract

No tables, columns or repository methods changed. Screens affected: Login, Change Default Password.
