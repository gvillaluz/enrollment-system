# Sidebar new look, grouped by work (2026-12-19)

Ticket: #107 (part of #105). Plan approved. **Implemented and checked by automated tests. Not yet checked by the user in the running app (see below).**

## What was done

- **Order and groups** (option D on `prototype/sidebar`): Dashboard; **Enrollment**: the "Enrolled Students" label (not a button) with Grade 11 and Grade 12 always showing under it, then Requirements Checklist, Student Records, Classlist Generator. Admin only: **School Setup** (Manage School Years, Manage Tracks, Manage Strands, Manage Sections, Run Batch Sectioning) and **Users and Records** (Manage Users, Archived Records, Audit Trail).
- **Pinned bottom.** The user's name, role and Logout sit below the menu and never scroll. Only the menu above them scrolls.
- **Look.** White sidebar, 13 px text, one Font Awesome icon per item, light gray under the pointer, pale orange with bold orange words for the page you're on, gray group headings, a dark outline for the keyboard, and Logout as a white Second button. Values are in DESIGN.md's new Sidebar section.
- **Words.** The sidebar item now says "Manage School Years". The page title and the "no open school year" message are #106 and were not touched here.
- **Clean-up.** The "Add Student" fold, its turning arrow, their code and styles, and the 12 old sidebar pictures were removed. Clicking an item opens the same page as before; Staff still never see the Admin groups.
- **DESIGN.md.** New Sidebar section. The lines that kept the sidebar out of the design now cover only the title bar.

Files: `views/dashboard/core/Main.fxml`, `controllers/dashboard/core/MainController.java`, `styles/core/main.css` (only the sidebar's own rules; shared rules untouched), `assets/icons/` (12 pictures deleted), `DESIGN.md`, new `MainScreenTest.java`.

## Checks

- Full suite from clean: 294 tests, 0 failures (288 before, plus 6 new).
- 6 new screen tests open the real main window at 1366×689 (a maximized window on a 1366×768 laptop) with a made-up user:
  - Staff see exactly their items and headings, in order, and no Admin ones.
  - Admin see both Admin groups, in setup order.
  - Grade 11 and Grade 12 show with no click.
  - Clicking Grade 12 marks only Grade 12.
  - As Admin the menu needs scrolling, and Logout is fully inside the window.
  - The 14 icons are all different.
- All 6 failed against the old sidebar. Then each behaviour was broken on purpose, one at a time (Admin groups shown to Staff, Tracks and Strands swapped, Grade 11 hidden, the old mark not cleared, the user box moved back into the scrolling menu, Strands given the Tracks icon). Each made its own test fail on its own check. The code was restored after each.
- The look was checked in pictures drawn by a throwaway screen test, which was then deleted. That check found Logout being squeezed shorter when the Admin menu is long; it was fixed so the user box keeps its full height (Logout measured 36 px).
- impeccable's AI-slop check passed: no gradient, glow or side stripe, icons from the app's one icon set, "you are here" shown by a tint, colours only from DESIGN.md.

## Checked in the running app

Not yet. Steps for the user (local XAMPP `enrollment_db` only), with `mvnw javafx:run`:

1. Log in as Staff: the Staff list in order, Grade 11 and 12 showing, no Admin headings.
2. Click Grade 11, then Grade 12, then another item: each opens its page as before, and only the clicked item is orange.
3. Log in as Admin on a laptop-size screen: School Setup and Users and Records showing, the menu scrolls, and name, role and Logout stay at the bottom.
4. Press Tab: a dark outline moves through the items.
5. Logout works.

## Limits

- The test output shows `java.nio.BufferOverflowException` lines from the test's off-screen renderer. They appeared with the old sidebar too and fail no test.
- Logout's keyboard outline is 1 px thicker than its normal border, so the button can shift by 1 px when it gets keyboard focus. The app's Second button behaves the same way, and Logout copies it.

## Review fixes

- The made-up test user had first and last name swapped (shown as "Santos Maria" in the pictures). Fixed in the test.
