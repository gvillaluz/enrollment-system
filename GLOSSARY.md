# Enrollment System

A desktop system a senior high school uses to enroll Grade 11 and Grade 12 students, place them in sections, and report on enrollment for each school year.

## Language

### School years

**School year**:
The school's academic year, named by its start and end years (for example S.Y. 2026-2027).
_Avoid_: Academic year, SY (in code names)

**Active school year**:
The one school year that is currently open for enrollment.
_Avoid_: Current year, open year

**Previous school year**:
The school year that started one year before the active school year.
_Avoid_: Last year, prior year

### Enrollment

**Enrollment**:
One student's record of being enrolled in a grade level, track and strand for one semester of a school year.
_Avoid_: Registration, admission

**Enrolled student count**:
The number of different students with an enrollment in a school year, each counted once, no matter how many semesters they are enrolled in. A student with a dropped enrollment in that school year is not counted. A student who is simply not enrolled again for the 2nd semester still counts as enrolled.
_Avoid_: Enrollment count, total enrollments

**Dropped**:
An enrollment for the semester in which the student left school. Earlier semesters the student finished stay Enrolled.
_Avoid_: Dropout status, Archived (for students who left school)

**Archived**:
An enrollment that was put away because it was entered by mistake or is a duplicate. It does not mean the student left school.
_Avoid_: Dropped, deleted

**Dropped student count**:
The number of different students with a dropped enrollment in a school year, each counted once. Only students marked Dropped count; a student who is simply not enrolled again does not.
_Avoid_: Dropouts (in code names)

**Dropout rate**:
The dropped student count out of everyone who started the school year (enrolled student count plus dropped student count), as a percentage.
_Avoid_: Drop rate, attrition
