# Change old Archived records to Dropped

Before the Dropped status existed, students who left school were saved as **Archived**. Until those records are changed, those students are not marked as Dropped.

These steps are for the owner, on the local XAMPP database `enrollment_db` only. Do them once, in order.

## Before you start

- In the XAMPP Control Panel, start **Apache** and **MySQL**.
- The queries are run in phpMyAdmin: open `http://localhost/phpmyadmin`, click `enrollment_db` on the left, open the **SQL** tab, paste the query and press **Go**.
- The results contain student data. Do not copy or screenshot them into the project, GitHub or a chat.

## Step 1: Back up the database

Run this in PowerShell. It saves a copy of the whole database to your user folder, outside the project, because the file contains student data and account passwords (stored scrambled). **If you are doing these steps again, rename the old backup first**, or this command replaces it. When it asks for a password, type your database password (on a default XAMPP, user `root` has none, so just press Enter).

```powershell
& "C:\xampp\mysql\bin\mysqldump.exe" -u root -p --routines --result-file="$HOME\enrollment_db-backup.sql" enrollment_db
```

Then check that the copy is complete. The last line must start with `-- Dump completed`. If it does not, stop here.

```powershell
Get-Content "$HOME\enrollment_db-backup.sql" -Tail 1
```

## Step 2: List the Archived records

This query only reads. It lists every Archived record, oldest school year first. Each line is one semester of one student. If phpMyAdmin shows only 25 lines, tick **Show all**.

```sql
SELECT e.enrollment_id,
       e.student_lrn,
       s.last_name,
       s.first_name,
       s.middle_name,
       CONCAT(sy.start_year, '-', sy.end_year) AS school_year,
       e.sem_term,
       e.grade_level,
       st.strand_code
FROM enrollments e
JOIN student s ON e.student_lrn = s.student_lrn
JOIN school_year sy ON e.school_year_id = sy.school_year_id
JOIN shs_strand st ON e.shs_strand_id = st.shs_strand_id
WHERE e.enrollment_status = 'Archived'
ORDER BY sy.start_year, s.last_name, s.first_name, e.sem_term;
```

For each line, decide:

- **The student left school in this semester:** write down the `enrollment_id` (the first column, not the LRN).
- **The record was a mistake or a duplicate:** leave it. It stays Archived.
- **The student finished this semester and left later:** do not write it down. In the app (log in as an Admin), open Archived Records and press **Restore** on it. Only the semester in which the student left becomes Dropped.
- **You are not sure:** leave it. You can do these steps again later.

For records of the **active** school year you can use the app instead, which also saves the change in the Audit Trail: **Restore** the record in Archived Records, then press **Mark as dropped** on the Enrollment table.

## Step 3: Change the records you wrote down

First check that your numbers are the right ones. This query only reads and shows the records you typed. Replace `TYPE_YOUR_NUMBERS_HERE` with your `enrollment_id` numbers, separated by commas, for example `12, 15, 40`. If you run a query without replacing it, you get an error and nothing changes.

```sql
SELECT e.enrollment_id,
       s.last_name,
       s.first_name,
       CONCAT(sy.start_year, '-', sy.end_year) AS school_year,
       e.sem_term
FROM enrollments e
JOIN student s ON e.student_lrn = s.student_lrn
JOIN school_year sy ON e.school_year_id = sy.school_year_id
WHERE e.enrollment_status = 'Archived'
  AND e.enrollment_id IN (TYPE_YOUR_NUMBERS_HERE);
```

Every line must be a student who left in that semester, and there must be one line for each number you typed. A mistyped number can point to another student's record, so read the names.

Then change them, using the same numbers:

```sql
UPDATE enrollments
SET enrollment_status = 'Dropped'
WHERE enrollment_status = 'Archived'
  AND enrollment_id IN (TYPE_YOUR_NUMBERS_HERE);
```

The query changes only the numbers you typed, and only if they are still Archived. phpMyAdmin then says how many rows were affected. It should be the same as the number of lines the check above showed.

Archived Records now shows these as Dropped, and they can no longer be deleted.

This change skips the app, so it is **not** saved in the Audit Trail. Keep the backup from step 1 as your record.

## Step 4: Check the result

This query only reads. It shows how many Dropped and Archived records each school year has.

```sql
SELECT CONCAT(sy.start_year, '-', sy.end_year) AS school_year,
       COUNT(CASE WHEN e.enrollment_status = 'Dropped' THEN 1 END) AS dropped_records,
       COUNT(CASE WHEN e.enrollment_status = 'Archived' THEN 1 END) AS archived_records
FROM school_year sy
LEFT JOIN enrollments e ON e.school_year_id = sy.school_year_id
GROUP BY sy.school_year_id, sy.start_year, sy.end_year
ORDER BY sy.start_year;
```

These are records (one per semester), not students. A student with two Dropped records in one school year counts twice here.

## If something went wrong

This puts the database back to how it was in step 1. **Everything saved after the backup is lost.** Close the app first.

```powershell
cmd /c 'C:\xampp\mysql\bin\mysql.exe -u root -p enrollment_db < "%USERPROFILE%\enrollment_db-backup.sql"'
```

When you are sure the result is right, delete the backup file or move it somewhere safe. It contains student data.
