# Login and Change Default Password new look (2026-12-18)

Ticket: #72 (part of #44). Plan approved. **Implemented and checked by automated tests. The check in the running app is still to do (see below).**

## What was done

- **Both screens use layout A** from round 5 (prototype views L-A and CP-A on `prototype/login`): one white card in the middle of the gray page, with the school logo, "Antipolo City Senior High School" and "Enrollment System Management Access" (the same words as the splash picture), labelled fields and one full-width orange button. No title bar or sidebar.
- **Login.** Fields "Username" and "Password". The button says "Log in" (was "Login"). Any login message shows in a pale red box (`#FEF3F2`, no border) with the red alert icon, above the fields. With no message, there is no box.
- **Change Default Password.** A "Choose a new password" title, then "Logged in as **<username>**. You used the school's starting password, so choose your own before you continue." (story 67). "New password" has one gray help line under it: "At least 8 characters, with a capital letter and a number.". "Confirm New Password" is now "Type it again". The button says "Save new password" (was "Update Password").
- **Messages.** A refused password still shows its reason in red under its field, now with the alert icon, and the field turns red. The failed-save message moved from under the button to the pale red box above the fields, following the Login rule in DESIGN.md.
- **Show button.** The eye sits in a small quiet button inside the field. It shows the eye only, with no word, and switches to a crossed-out eye while the password is readable. A first version said "Show"/"Hide"; the user preferred the eye alone after trying it in the app.
- **Shared style.** `shared/screen.css` now lets a password field turn red. Before, only plain fields could. The only other password field (the user popup) never turns red, so it doesn't change.
- `login/login.css` keeps only what is special to these two screens.
- The splash picture is not touched.

## Checks

- Full suite from clean: 280 tests, 0 failures (279 before the failed-save test was added) (was 257 after #71; other tickets added tests since).
- 6 new tests. All of them failed on their own checks against the old screens before the change:
  - Login: a message shows in the box, and the box sits above the Username field. The box is hidden while there is no message.
  - Login: the button says "Log in".
  - Login: the eye button stays a word-free eye and switches to the crossed-out eye and back, while the password swaps between dots and readable text (added to the existing test).
  - Change Default Password, with a made-up logged-in user `areyes` and no database: the screen says "Logged in as areyes.". The help line sits between New password and Type it again. The labels say "New password" and "Type it again", and the button says "Save new password".
- Broken on purpose, one at a time: the box never showing, the eye never switching to the crossed-out eye, and the username not filled in. Each made its test fail on its own check. The code was restored after each.
- The look was checked in pictures at 1366×690 (a laptop's maximized window), drawn by a throwaway screen test that was then deleted. Both cards fit with room to spare.
- impeccable's AI-slop check passed on both screens: no glow, gradient or side stripe, one card with no card inside it, one orange button, icons from the app's one icon set, colours only from DESIGN.md. The red text in the box reads at about 6 to 1.

## Checked in the running app

Checked by the user on 2026-12-18 with `mvnw javafx:run`:

1. Login with empty fields: the pale red box above the fields. Passed.
2. Wrong password: the same box with the usual message. Passed.
3. Show on Login, and on both fields of Change Default Password. Passed (with the first "Show"/"Hide" version; the user then asked for the eye alone). The eye-only version was checked by the Login screen test and by pictures of both screens at 1366×690: the eye sits inside the field with no word, crosses out while the password is readable, and on Change Default Password each eye shows only its own field. The pictures were deleted after the check.
4. Change Default Password says "Logged in as <that username>", with the help line under New password. Passed.
5. A short password after Save: the message under its field with a red border. Passed.
6. A good new password goes to the Dashboard. Passed.
7. The splash picture did not show. Expected: it is not set up in the project (see Limits); this was already the case before this work.

Save with the database unreachable: checked by a new screen test instead of stopping MySQL. The test saves a good password with no database connected and checks that "Couldn't save your new password…" shows in the pale red box above the fields. Removing the box's show rule made it fail on its own check. It covers no database at all rather than a stopped one; both end in the same message.

## Limits

- The eye buttons on Change Default Password have no automated test (checked by the user in the app and by picture).
- The splash picture isn't set up in the project's files; the app only closes it once Login is ready. It shows only when the app is launched the way that sets it up, which may not include `mvnw javafx:run`.
- Found, not fixed: Change Default Password's Save button never shows its spinner while saving, because its "loading" switch is never turned on. This was already like this.

## Data contract

No tables, columns or repository methods changed. Screens affected: Login, Change Default Password.
