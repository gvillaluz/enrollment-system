---
name: EnrollmentSystem
description: Desktop enrollment system for Antipolo City Senior High School
colors:
  school-orange: "#EF7707"
  action-orange: "#C4520A"
  action-orange-deep: "#B54708"
  orange-tint: "#FFF6ED"
  page: "#F4F5F7"
  card: "#FFFFFF"
  header-row: "#FCFCFD"
  row-hover: "#FAFAFB"
  line: "#E4E7EC"
  line-strong: "#D0D5DD"
  text: "#101828"
  text-soft: "#475467"
  text-faint: "#667085"
  disabled-text: "#98A2B3"
  gray-tint: "#F2F4F7"
  good: "#067647"
  good-tint: "#ECFDF3"
  bad: "#B42318"
  bad-tint: "#FEF3F2"
typography:
  page-title:
    fontFamily: "Segoe UI, System"
    fontSize: "22px"
    fontWeight: 700
  popup-title:
    fontFamily: "Segoe UI, System"
    fontSize: "16px"
    fontWeight: 700
  body:
    fontFamily: "Segoe UI, System"
    fontSize: "13px"
    fontWeight: 400
  label:
    fontFamily: "Segoe UI, System"
    fontSize: "13px"
    fontWeight: 700
  table-header:
    fontFamily: "Segoe UI, System"
    fontSize: "12px"
    fontWeight: 600
  small:
    fontFamily: "Segoe UI, System"
    fontSize: "12px"
    fontWeight: 400
rounded:
  sm: "6px"
  md: "8px"
  lg: "10px"
spacing:
  xs: "4px"
  sm: "8px"
  md: "12px"
  lg: "16px"
  xl: "20px"
  page: "32px"
components:
  button-main:
    backgroundColor: "{colors.action-orange}"
    textColor: "{colors.card}"
    rounded: "{rounded.md}"
    height: "36px"
    padding: "0 14px"
  button-main-hover:
    backgroundColor: "{colors.action-orange-deep}"
  button-second:
    backgroundColor: "{colors.card}"
    textColor: "{colors.text}"
    rounded: "{rounded.md}"
    height: "36px"
    padding: "0 14px"
  button-quiet:
    backgroundColor: "transparent"
    textColor: "{colors.text-soft}"
    rounded: "{rounded.md}"
    height: "36px"
  button-serious:
    backgroundColor: "{colors.bad}"
    textColor: "{colors.card}"
    rounded: "{rounded.md}"
    height: "36px"
  button-disabled:
    backgroundColor: "{colors.gray-tint}"
    textColor: "{colors.disabled-text}"
  button-small:
    height: "30px"
    padding: "0 10px"
  field:
    backgroundColor: "{colors.card}"
    textColor: "{colors.text}"
    rounded: "{rounded.md}"
    height: "36px"
    padding: "0 12px"
  card:
    backgroundColor: "{colors.card}"
    rounded: "{rounded.lg}"
  table-header-cell:
    backgroundColor: "{colors.header-row}"
    textColor: "{colors.text-soft}"
    typography: "{typography.table-header}"
    height: "38px"
    padding: "0 12px"
  table-cell:
    height: "42px"
    padding: "0 12px"
  page-button:
    rounded: "{rounded.sm}"
    size: "30px"
  page-button-current:
    backgroundColor: "{colors.orange-tint}"
    textColor: "{colors.action-orange-deep}"
  popup:
    backgroundColor: "{colors.card}"
    rounded: "{rounded.lg}"
    width: "440px"
  toast:
    backgroundColor: "{colors.card}"
    textColor: "{colors.text}"
    rounded: "{rounded.md}"
    width: "340px"
  tooltip:
    backgroundColor: "{colors.text}"
    textColor: "{colors.card}"
    rounded: "{rounded.sm}"
---

# Design

Chosen in round 1 of the shared-design prototype (option A, "Tidy cards", with white text on the deeper orange). The prototype is on the `prototype/shared-design` branch: `docs/prototypes/shared-design-prototype.html`.

## Overview

**North star: the tidy front desk.** Staff work fast while people wait in line, so every screen is calm, plain and the same: white cards on a light gray page, one orange main button, and words instead of puzzles. Colour is kept for things that carry news: the main action, an error, a status that is not the usual one.

It follows `PRODUCT.md`: make mistakes hard, use plain words and visible buttons, the same thing looks the same everywhere, and loading, empty and failed each look different.

The title bar stays as it is today. It is not part of this design.

## Colors

- **School orange (`#EF7707`)** is the brand colour. It stays in the title bar and marks the current page button.
- **Action orange (`#C4520A`)** is the main button's colour, with white text. White on school orange reads at only 2.9 to 1; action orange reads at 4.6 to 1. When the pointer is over the button it turns to `#B54708`. Action orange also marks the field being typed in.
- **One red (`#B42318`)** for every error, error message and serious action, with `#FEF3F2` behind it where a background is needed. The Dashboard red (`#D92D20`), the old error red (`#C53434`) and the other reds go away.
- **One green (`#067647`)** for success and "Enrolled", with `#ECFDF3` behind it.
- **One family of grays**: text `#101828`, softer text `#475467`, hints `#667085`, lines `#E4E7EC`, field borders `#D0D5DD`, page `#F4F5F7`. The old grays (`#333333`, `#B9B9B9`) go away.

## Typography

One font, the Windows system font (Segoe UI), which the app already uses. Page titles 22 px bold, popup titles 16 px bold, everything else 13 px, with 12 px for table headers, small notes and errors under fields. Field labels are bold. Numbers line up in columns.

## Layout

- Page: gray background, 24 px top and 32 px side padding.
- **Page heading**: the title says what the list is, in plain words, such as "Grade 11 · Enrolled students". Below it, one gray line with the school year and the count. No coloured chips.
- **List card**: a white card holding the toolbar, the table and the page buttons.
  - **Toolbar** (top of the card): search on the left; Refresh (quiet) and the main button on the right.
  - **Table**: every column the screen has today stays, except ID columns (User ID, Log ID, Section ID and the like), which staff never use.
  - **Page bar** (bottom of the card): "Showing 1–17 of 904" on the left, page buttons on the right.
- Screens must fit a 1366×768 laptop without scrolling sideways.

## Elevation & Depth

Flat. Cards have a 1 px line and no shadow. Only things that float above the screen get a soft shadow: the More menu, popups and pop-up messages. Behind a popup, the screen is dimmed.

## Shapes

Corners: 6 px for small things (page buttons, tooltips, menu rows), 8 px for buttons, fields and pop-up messages, 10 px for cards and popups. Status marks are small squares with 2 px corners.

## Components

- **Buttons**, all 36 px tall with an icon drawn in one line style, never a typed "+" character:
  - **Main** (one per screen or popup): action orange with white text. For example "Add student" or "Save".
  - **Second**: white with a gray border. For example "Cancel".
  - **Quiet**: no border, gray text, a light gray background when the pointer is over it. Used for Refresh, so it no longer looks like a second main button. A quiet button always has an icon; without one it looks like plain text, so a button with only words uses Second instead (for example "Clear this step").
  - **Serious**: red with white text, used only inside a confirm popup. For example "Mark as dropped".
  - **Can't be used yet**: light gray with gray text.
  - **Chosen with the keyboard**: a dark outline.
- **Row actions**: one visible small **Edit** button, then a small "…" button (tooltip "More actions") that opens a menu. Rarer or serious actions go in the menu, such as Archive, and Mark as dropped in red. A slip of the mouse can't reach them, and they still ask for confirmation.
- **Status words**: a small coloured square and the word, such as Enrolled (green), Dropped (red), Archived or Inactive (gray). Colour is used only where a list mixes statuses. A list that shows only one status, such as Enrolled students, shows the plain word with no colour. A missing value is gray italic, such as "No section yet".
- **Page buttons**: 30 px squares with no border; the current page has an orange border, a pale orange background and bold text. Long ranges show "…" and the last page.
- **Fields**: a bold label above, "(optional)" in gray when the field isn't required. The field is 36 px tall with a gray border. The field being typed in gets a 2 px action-orange border, with no glow. An error turns the border red and shows one line of red text under it with an alert icon, such as "This username is already taken." A locked field has a gray background.
- **Popups (Add, Edit)**: in the middle of the dimmed screen, 440 px wide. A title bar with a close button; the body holds the fields; the bottom bar has Cancel then the main button, on the right.
- **Confirm popup**: the title asks the question by name, such as "Mark Juan Dela Cruz as dropped?". The body says exactly what will change, using the student's name, never "he" or "she": the app doesn't know. Buttons: Cancel, then the serious button that repeats the action's name.
- **Pop-up messages** (top right): white, 340 px, with a green tick for success, a **red alert icon for errors**, and no icon for plain information such as "No changes detected.". Normal-weight text and a small close icon. An error says what failed and something staff can do, such as "Couldn't save the student. Try again. If it keeps failing, ask an Admin." Never ask staff to check the database.
- **Dashboard numbers**: a gray line saying what is compared ("2026-2027 compared with 2025-2026"), then each number at page-title size with its label above and the change in plain gray words below: "106 more than 2025-2026 (+13.2%)", "3 fewer than 2025-2026", "Same as 2025-2026". No arrows and no coloured pills.
- **Notes popup**: the one wide popup, 860 px, because staff read the notes and write a new one at the same time. Notes on the left, the writing box on the right. The title names the student, with the LRN under it.
- **Group picker**: when a list belongs to groups (sections to strands, strands to tracks, users to roles), a narrow white card on the left lists "All …" first, then each group with its count on the right. The picked one has a pale orange background and bold orange text. The table beside it shows only that group, and its toolbar names the group and its count. No label above the picker: the "All …" row already says what it lists. The two cards stretch to the same height so their bottom edges line up.
- **Filter panel**: when a screen has many filters and a long table (Classlist Generator, Audit Trail), the filters stack in a white card on the left, each with its label above, with Clear filters (Second) and the main button at the bottom. The table card beside it stretches to the same height.
- **Status tabs**: when one list holds two statuses that mean different things (Dropped and Archived), each gets a tab with its count, and a gray line under the tabs says what that tab holds. The picked tab has orange text and a 2 px action-orange line under it. The list then needs no Status column or dropdown.
- **Password field**: shows dots, with a small quiet Show button inside the field on the right. When a new password has rules, one gray help line under the field says them ("At least 8 characters, with a capital letter and a number."); the reason a password is refused shows in red under it after Save. No green or red borders while typing.
- **Login and Change Default Password**: no title bar or sidebar. One white card in the middle of the gray page, with the school's logo, the school's name and "Enrollment System Management Access" (the same words as the splash picture), then labelled fields and one full-width main button ("Log in", "Save new password"). A message that isn't about one field, such as "Invalid username or password.", shows in a pale red box (`#FEF3F2`, no border) with the red alert icon above the fields. The splash picture stays as the picture shown while the app opens.
- **Sidebar**: white, 250 px wide, with a 1 px `#E4E7EC` line on its right edge. Only the menu scrolls, with a thin gray scroll bar; the user's name (13 px bold), role (12 px, `#667085`) and Logout sit below it, above a 1 px `#E4E7EC` line, and always stay in sight. Logout is a full-width Second button with the logout icon.
  - **Order**: Dashboard; **Enrollment**: the "Enrolled Students" label (13 px, `#475467`, not a button) with Grade 11 and Grade 12 always showing, indented 40 px under it, then Requirements Checklist, Student Records, Classlist Generator. Admin only: **School Setup** (Manage School Years, Manage Tracks, Manage Strands, Manage Sections, Run Batch Sectioning), then **Users and Records** (Manage Users, Archived Records, Audit Trail).
  - **Items**: 36 px tall, 6 px corners, 12 px side padding, 13 px `#101828` text, and one Font Awesome icon each (14 px, `#667085`, 12 px before the words). No two items share an icon; the grade rows have none.
  - **Group headings**: 12 px bold `#667085`, with more space above (18 px) than below (6 px).
  - **States**: a light gray `#F2F4F7` background under the pointer; the page you are on has a pale orange `#FFF6ED` background with bold `#B54708` words and icon, and only one item is marked at a time; the keyboard shows a 2 px `#101828` outline.
- **Help beside a list**: a once-in-a-while screen (Manage School Years) can have a white card on the right of the list with a bold title and short points saying what each button does. Name each button in bold as it appears on screen.
- **Note box on a page**: a plain gray box (`#F2F4F7`) with a gray info icon and a bold first line, then short points. No blue or coloured note boxes.
- **Student popup buttons**: "Clear this step" (Second) on the left; Back (Second) and Next or Save (Main) on the right.
- **Tooltips**: dark text colour as the background, white text, 6 px corners.
- **Loading**: the table shows gray placeholder rows instead of a spinning icon.
- **Empty list**: an icon, a bold line saying what is empty ("No students match "Santos""), and what to do ("Check the spelling, or clear the search.").
- **Failed load**: a red alert icon, "Couldn't load the list." in bold, "Press Refresh to try again.", and a Refresh button, together with the red pop-up message.

## Do's and Don'ts

- **Do** give every button words or a tooltip. **Don't** use icon-only buttons without a tooltip.
- **Do** put one main (orange) button on a screen or popup. **Don't** make Refresh or other helpers orange.
- **Do** keep serious actions behind the More menu and a confirm popup. **Don't** put them next to Edit.
- **Do** use the one red, one green and one set of grays above. **Don't** add new shades.
- **Do** show loading, empty and failed as three different things. **Don't** show "No records found." when the load failed.
- **Do** use colour only where it carries news. **Don't** decorate with coloured pills, dots or chips, or put the same coloured status on every row.
- **Don't** use the "big number with a coloured arrow" look. Say the change in words.
- **Don't** put a glow around fields or buttons.
- **Do** write messages staff can act on, and use names instead of "he" or "she".
- **Don't** put white text on school orange (`#EF7707`); it is too faint to read.
- **Don't** change the title bar as part of this design.
