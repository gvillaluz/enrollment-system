# Unused files removed (2026-12-13)

Ticket: #49 (part of #44).

## Result

Four files were deleted. Nothing loaded any of them, and no other file needed to change.

| File | Why it was unused |
|---|---|
| `views/dashboard/admin/EditUser.fxml` | Empty. Editing a user uses `UserForm.fxml`. |
| `views/dashboard/enrollment/NoteItem.fxml` | Old layout for one note. The notes popup builds each note with `NoteListCell`. |
| `controllers/dashboard/enrollment/NoteItemController.java` | Only `NoteItem.fxml` used it. |
| `styles/enrollment/noteitem.css` | Empty style file for that layout. |

## Checks

- Automated: a clean build and all 71 tests passed, both before and after the deletion.
- Search: no file outside `graphify-out/` refers to the deleted files.
- In the running app, checked by hand by the user: the Edit User window in Manage Users and the Requirements Checklist notes popup both opened and worked.

## Limits

- The tests do not open Manage Users or the notes popup.
- `graphify-out/` is a saved snapshot of the code map and still mentions the old files. `graphify update .` refreshes it.
