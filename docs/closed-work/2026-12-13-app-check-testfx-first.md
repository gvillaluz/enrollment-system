# app-check uses screen tests first (2026-12-13)

No ticket: follows the TestFX trial (#40).

## What was done

- `.claude/skills/app-check/SKILL.md`: checks go through TestFX screen tests first. Screen control of the running app is now the backup, for saving actions, moving between screens, exploring, and screens a test cannot run. A changed screen gets one picture reviewed with impeccable's AI-slop check.
- `.claude/skills/app-check/screen-test.md` (new): how to write a screen test, with an example that prints a screen as text and saves a picture.

No app code, screen file, test, dependency or database changed.

## Evidence

- The example test was run on the login screen: it printed the screen in 12 lines and saved a picture that showed the logo, titles, both fields, the eye button and Login correctly.
- A 1366-wide test window failed with `BufferOverflowException`; 1280 wide passed. The instructions say so.

## Limits

- Tried on the login screen only. A screen that loads data has not been tried, and the instructions say so.
