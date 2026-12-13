# Product

<!-- impeccable:product-schema 1 -->

## Platform

desktop (JavaFX on Windows; not one of impeccable's web/ios/android values, so web-only advice such as URLs, hover-only actions and browser widths does not apply)

## Users

- **Enrollment Staff** at Antipolo City Senior High School. They add students, keep requirement documents up to date, and print classlists. Some are not confident with computers and use only the mouse.
- **Admin.** Everything Enrollment Staff can do, plus setting up school years, tracks, strands and sections, running batch sectioning, managing user accounts, and reviewing the Archived Records and the Audit Trail.

## Product Purpose

A desktop system the school uses to enroll Grade 11 and Grade 12 students, check their requirement documents, place them in sections, and report on enrollment for each school year. Success means staff can enroll a student quickly and correctly while people wait, and the numbers the school reports are right.

## Operating Context

- The hardest use is the **enrollment rush**: a few weeks when students and parents wait in line while staff type details from paper forms. Screens must be quick to scan and hard to get wrong.
- The rest of the year: corrections, reports, classlists and setting up the next school year.
- The app runs on a mix of laptops (about 1366×768) and desktop monitors (about 1920×1080), and opens full-screen. Screens must work on the small laptop first.
- It uses a local MySQL database on the school's computer. Classlists are exported to Excel.

## Capabilities and Constraints

- Two roles: Enrollment Staff and Admin. Admin-only screens are hidden from staff.
- One school year is open for enrollment at a time (the active school year). Each school year has a 1st and 2nd semester.
- A student's details follow DepEd forms: the LRN, the requirement documents (PSA birth certificate, SF9 report card, Good Moral, BEEF form, Affidavit of Undertaking, ALS documents) and "Returning learner (Balik-Aral)".
- Words follow `GLOSSARY.md`: student (not learner, except in DepEd form wording), enrollment, section, strand, track, school year, semester, Dropped, Archived.

## Brand Commitments

- The school's name, Antipolo City Senior High School, and its logo and splash picture (in the app's assets).
- The app's orange, already used by the Dashboard and the Add Student screens, is the approved main colour.

## Evidence on Hand

- The local database holds enrollment data. It is never copied into designs, prototypes, tests or logs. Designs use made-up students only.
- There are no user quotes, measurements or surveys yet. Do not invent them.

## Product Principles

1. **Correct before fast:** a screen must make the wrong action hard: a duplicate enrollment, the wrong grade, an unsaved change that looks saved.
2. **Plain for people new to computers:** plain words, visible buttons with text or a tooltip, no hidden or keyboard-only actions.
3. **One app, one way:** the same thing looks and works the same on every screen.
4. **Tell the truth about state:** loading, saved, failed and empty each look different, and a failure always says what to do next.

## Accessibility & Inclusion

- Mouse-only use must be enough for every task.
- Text and controls readable by staff who are not confident with computers. No special vision needs were reported.
