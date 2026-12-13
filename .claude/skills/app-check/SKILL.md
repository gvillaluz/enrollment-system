---
name: app-check
description: Check a change on screen in EnrollmentSystem, with TestFX screen tests first and screen control of the running app as the backup. Use for a task's in-app check, or when the user asks to try a change in the app.
---

A check on screen catches what logic tests miss: cut-off text, hidden columns, a button that does nothing. A screen test answers in text, so it costs far less than screenshots of the running app.

## 1. Write the check list

Each acceptance criterion as one thing to do, the screen or row that proves it, and its route:

- **Screen test** (default): words, buttons, fields, showing and hiding, table rows, place and size.
- **Running app** (backup): actions that save or change data, moving between screens, exploring with no fixed steps, the user asking to try the change, or a screen a test cannot run.

## 2. Screen tests

Read [screen-test.md](screen-test.md) and follow it.

A flow worth re-checking after later changes stays as `<Screen>ScreenTest`, named in the task's plan. A test made only to look at a screen is deleted after the check.

When the task changes how a screen looks, save one picture of it and run impeccable's AI-slop check on that picture.

## 3. Running app

Only for the items on that route.

### Prepare

- Ask the user for a local test login (Admin when the change is Admin-only). Keep it out of files, commands and logs.
- Pick a test record that the check can put back afterwards. Note its starting state with a query.

### Start

Run from the folder that holds the change (it needs `database.properties`; XAMPP MySQL must be running), in the background:

```bash
./mvnw.cmd javafx:run > "<scratchpad>/app.log" 2>&1
```

Then `request_access` with the app name `java.exe` (other names such as "Java(TM) Platform SE binary" are not found). If the window shows "Database Error", read `app.log`.

### Drive

- Batch the clicks you can predict; take a screenshot at half scale (`scale: 0.5`), and zoom only to read small text.
- After each action, confirm the stored result with one query (status, audit_log row) instead of more screenshots.
- Leave alone actions that change many real records, such as Batch Sectioning and Delete on real data. Check them by reading their query instead, and say so in the report.

### Put things back

- Return every test record to its starting state through the app (Restore, Edit), and confirm it with a query.
- Close the app window.
- List the audit_log rows the check created, so the user knows they came from the check.

## Query the database (read-only)

Read the login from `database.properties` without printing it, and use XAMPP's client:

```bash
U=$(grep '^db.user' database.properties | sed 's/.*= *//' | tr -d '\r')
export MYSQL_PWD=$(grep '^db.password' database.properties | sed 's/^[^=]*= *//' | tr -d '\r')
/c/xampp/mysql/bin/mysql.exe -u "$U" enrollment_db -e "SELECT ..."
```

Only `SELECT`. Tables and columns are in `docs/schema.sql`. The app's own actions change data; the query only confirms them.

Done when every item on the check list has a test result, a picture, a screen or a query result as evidence, every test record is back to its starting state, and temporary tests are deleted.
