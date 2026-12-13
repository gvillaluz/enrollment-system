# Graphify installed for a trial (2026-12-13)

No ticket: the user wanted to see whether a code map saves tokens, and chose to keep it for now.

## What was done

- Installed graphify 0.9.129 on this computer only, in `C:\Users\Admin\.venvs\graphify`. It is not a project dependency.
- Built a map of the code in the `enrollment-system-graphify` worktree with `graphify update .`, which uses no AI model. The map (`graphify-out/`: `graph.json`, `graph.html`, `GRAPH_REPORT.md`, `manifest.json`, about 10 MB) is committed. Its cache and local settings files are ignored by git.
- No setup step was run: no `/graphify` command, no "always on" hook and no `CLAUDE.md` change.

## Evidence

One question, "what uses EnrollmentService?", in characters of text to read:

| Method | Characters |
|---|---|
| Plain search | about 1,400 |
| `graphify affected "EnrollmentService" --depth 1` | about 1,700, with the calling methods named |
| `graphify affected "EnrollmentService"` (default, two steps out) | about 6,400 |

## Limits

- One question only, so the saving is not settled.
- The map leaves out screen files (`.fxml`), styles and the `.sql` file.
- The map does not update itself: run `graphify update .` before using it, and commit the result if it should be shared.

## Remove

Delete the `graphify-out/` folder, its two lines in `.gitignore`, and `C:\Users\Admin\.venvs\graphify`.
