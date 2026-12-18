# Sidebar new look, grouped by work (2026-12-19)

Ticket: #107 (part of #105). Plan approved. **Implemented, checked by automated tests, and checked in the running app.**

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

Done on 2026-12-19, local XAMPP `enrollment_db` only, from the worktree with `mvnw javafx:run`, on a full-size maximized window:

1. Staff (`jazzlyncruz`): Dashboard, Enrollment, Enrolled Students, Grade 11, Grade 12, Requirements Checklist, Student Records, Classlist Generator, in that order. No Admin headings. Name, role and Logout at the bottom.
2. Clicking Grade 11, Grade 12, then Student Records opened each page as before, and only the clicked item was orange.
3. Tab: the dark outline showed on the focused item (Grade 12).
4. Logout returned to the login screen.
5. Admin (`kiangabriel`): School Setup and Users and Records showed in order. Manage School Years and Audit Trail opened their pages, with only the clicked item marked. Logout worked.

Not seen in the app: the scrolling menu on a laptop-size (1366×768) screen, because this screen fits the whole Admin menu. The screen test covers it at 1366×689.

The check changed no data. It added two login rows to `audit_log` (727 `jazzlyncruz`, 728 `kiangabriel`). One login as `check71` was refused (wrong password) and added no row.

## Leftover clean-up

Done at the user's request after the review: deleted the unused `logout-icon.png` and `down-icon.png`; removed `MainController`'s unused `scrollPane` and `userInfoContainer` fields, the `User` and `ScrollPane` imports, and their `fx:id`s in `Main.fxml`; removed the 14 deleted icons from `graphify-out/manifest.json` (its other stale entries from earlier tickets were left). Full suite after: 294 tests, 0 failures.

## Limits

- The test output shows `java.nio.BufferOverflowException` lines from the test's off-screen renderer. They appeared with the old sidebar too and fail no test.
- Logout's keyboard outline is 1 px thicker than its normal border, so the button can shift by 1 px when it gets keyboard focus. The app's Second button behaves the same way, and Logout copies it.

## Review fixes

- The made-up test user had first and last name swapped (shown as "Santos Maria" in the pictures). Fixed in the test.
