# Login and Change Default Password bug fixes (2026-12-18)

Ticket: #71 (part of #44). Plan approved. **Implemented and checked by automated tests. The in-app checks below are still waiting for the user.**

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

## Checked in the running app (waiting for the user)

With XAMPP running:

1. Log in with an account that still has the starting password. On Change Default Password, press Save with a short password, then with one that has no capital or number, then with two that differ. Each time the message shows under the right field and only that field is red. Nothing turns green or red while typing.
2. On that screen, stop MySQL in XAMPP and press Save with a good password. "Couldn't save your new password…" shows under the button. Start MySQL again.
3. Deactivate a test account in Manage Users. Log in with it using the wrong password: "Invalid username or password.". With the right password: "This account is inactive…".

## Limits

- The failed-save message has no automated test. It is checked in the app (step 2).
- The messages under the fields don't have the alert icon that DESIGN.md asks for, and the red border keeps its old shade. The failed-save message shows in the old red text under the button, not in the pale red box above the fields. The full new look of this screen is a later ticket.

## Data contract

No tables, columns or repository methods changed. Screens affected: Login, Change Default Password.
