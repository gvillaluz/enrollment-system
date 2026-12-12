---
name: app-check
description: Check a change in the running EnrollmentSystem app with screen control and read-only database queries. Use for a task's in-app check, or when the user asks to try a change in the app.
---

The in-app check catches what tests miss: cut-off text, hidden columns, a button that does nothing. Judge the screens by eye; confirm stored data with a database query, which costs far less than a screenshot.

## 1. Prepare

- Write the check list first: each acceptance criterion as one thing to do and the screen or row that proves it.
- Ask the user for a local test login (Admin when the change is Admin-only). Keep it out of files, commands and logs.
- Pick a test record that the check can put back afterwards. Note its starting state with a query (step 3).

## 2. Start the app

Run from the folder that holds the change (it needs `database.properties`; XAMPP MySQL must be running), in the background:

```bash
./mvnw.cmd javafx:run > "<scratchpad>/app.log" 2>&1
```

Then `request_access` with the app name `java.exe` (other names such as "Java(TM) Platform SE binary" are not found). If the window shows "Database Error", read `app.log`.

## 3. Query the database (read-only)

Read the login from `database.properties` without printing it, and use XAMPP's client:

```bash
U=$(grep '^db.user' database.properties | sed 's/.*= *//' | tr -d '\r')
export MYSQL_PWD=$(grep '^db.password' database.properties | sed 's/^[^=]*= *//' | tr -d '\r')
/c/xampp/mysql/bin/mysql.exe -u "$U" enrollment_db -e "SELECT ..."
```

Only `SELECT`. Tables and columns are in `docs/schema.sql`. The app's own actions change data; the query only confirms them.

## 4. Drive the screens

- Batch the clicks you can predict; take a screenshot at half scale (`scale: 0.5`), and zoom only to read small text.
- After each action, confirm the stored result with one query (status, audit_log row) instead of more screenshots.
- Leave alone actions that change many real records, such as Batch Sectioning and Delete on real data. Check them by reading their query instead, and say so in the report.

## 5. Put things back

- Return every test record to its starting state through the app (Restore, Edit), and confirm it with a query.
- Close the app window.
- List the audit_log rows the check created, so the user knows they came from the check.

Done when every item on the check list has a screen or a query result as evidence, and every test record is back to its starting state.
