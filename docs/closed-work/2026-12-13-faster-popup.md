# Student popup opening speed (2026-12-13)

Ticket: #30 (part of #27).

## Result

No speed change was needed. The popup is over half a second only the first time it opens after the app starts. The Edit loading screen was skipped and moved to `backlog.md`.

## Agreed goal

The popup starts to appear within half a second of a click. The first one after starting the app may take up to 1 second.

## Times

Measured in the running app against the local XAMPP `enrollment_db`, with temporary timing lines that were removed afterwards. The clock ran from the click until the popup's first frame was drawn. The 0.2-second fade-in comes on top.

| Popup (milliseconds) | Run 0 | Run 1 | Run 2 |
|---|---|---|---|
| First after starting the app | 881 (Edit) | 763 (Add) | 695 (Add) |
| Later Add, Grade 11 | | 365 | 342, 266 |
| Later Add, Grade 12 | | 312, 350 | |
| Later Edit, Grade 11 | 460, 333 | | 364, 292 |
| Later Edit, Grade 12 | | 283, 282 | |

- Run 2 was made with the warning marks error switched off (fixed since, in `2026-12-13-popup-warning-marks.md`). It made no clear difference to the times.
- Fetching the student for Edit took 10–40 ms. Most of the time goes into building the form and opening the popup window.

## Skipped

- **Edit loading screen** ("Loading student…", locked fields, close on failure). It would have made Edit appear only as much sooner as the fetch takes, 10–40 ms here.

## Limits

- No code changed, so there are no times "after".
- The times are for one computer with the database on it. They say nothing about a database on another computer.
- The times were not taken again after the warning marks fix.
