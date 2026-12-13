# Graph Report - enrollment-system-graphify  (2026-12-13)

## Corpus Check
- 290 files · ~141,406 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .fxml 29, (none) 8, .jar 1)

## Summary
- 3406 nodes · 8548 edges · 172 communities (107 shown, 65 thin omitted)
- Extraction: 82% EXTRACTED · 18% INFERRED · 0% AMBIGUOUS · INFERRED: 1535 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d41ebd05`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuditModule
- javafx.fxml.FXML
- EnrollmentController.java
- list
- javafx.collections.ObservableList
- AuditController
- Semester
- org.junit.jupiter.api.Test
- EnrollmentFormDTO
- AppContext
- .getConnection
- TrackDTO
- SchoolYearViewModel
- NoteViewModel
- Security Audit Skill
- DashboardViewModel
- AcademicInformationViewModel
- User
- TrackViewModel
- new-work.md
- StudentRequirementDTO
- ArchiveFilter
- live.md
- Test Quality Skill (JUnit 5 + AssertJ)
- Concurrency Review Skill
- javafx.scene.layout.VBox
- ComparisonDTO
- DashboardDTO
- EnrollmentDTO
- Maven Dependency Audit Skill
- EnrollmentController
- ArchiveRecordsViewModel
- RequirementSummaryDTO
- EnrollmentRepositoryTest.java
- EnrollmentFormController
- java.sql.Connection
- RequirementNote
- StrandDTO
- ArchiveDTO
- StudentRecordDTO
- SectionDTO
- UserDTO
- Responsive Design
- StrandViewModel
- StudentFilter
- EnrollmentRepositoryTest
- RequirementNoteDTO
- Student
- impeccable/SKILL.md
- LearnerInformationViewModel
- EnrollmentSummaryDTO
- .runBatchSectioning
- Strand
- animate.md
- onboard.md
- UserManagementController
- RequirementsController
- StudentRecordViewModel
- SectionManagementController
- BatchSectioningViewModel
- The Toolkit
- ClasslistRecordDTO
- Operate mode depth (and Read notes)
- StrandBarViewModel
- AuditDTO
- .processEnrollment
- DashboardController.java
- SchoolYearDTO
- RecordViewModel
- AuthService.java
- Review Checklist
- StudentRecordsController
- Section
- Enrollment
- ArchiveViewModel
- New visual work
- MainController.java
- UserViewModel
- AcademicInformation
- EnrollmentSystem: Product Rules
- Generate Report
- audit.native.md
- LoginScreenTest.java
- steps
- ClasslistGeneratorViewModel
- RequirementsSummaryViewModel
- critique.md
- Handle `generate`
- new-work-world.md
- javafx.beans.property.StringProperty
- .call
- UserFormViewModel
- optimize.md
- ModalConfig
- EnrollmentSummaryViewModel
- Impeccable Asset Producer
- document.md
- Role
- LoginController
- ClasslistRecordViewModel
- ExcelHelper.java
- Generate Combined Critique Report
- Simplify the Design
- Hardening Dimensions
- .loginUser
- StudentRequirementViewModel
- StudentViewModel
- clarify.md
- Nielsen's 10 Heuristics
- quieter.md
- .showModal
- ClasslistGeneratorController
- SectionFormViewModel
- SectionViewModel
- StrandFormViewModel
- Override
- ChangeDefaultController
- BatchAuditDTO
- Cognitive Load Assessment
- EnrollmentFormController.java
- Common Cognitive Load Violations
- iOS platform
- Shape
- RequirementNoteController.java
- Admin comparison: boys and girls, sections, and track/strand charts (2026-12-12)
- Override
- adapt.native.md
- Android platform
- Persona-Based Design Testing
- Init flow
- Admin comparison: summary strip and per-grade charts (2026-12-12)
- New Dashboard Overview, each student counted once per school year (2026-12-12)
- Add Student: new look for the Enrolled students list (2026-12-13)
- Change old Archived records to Dropped
- .call
- Impeccable Finish Reviewer
- Impeccable Manual Edit Applier
- Issue tracker: GitHub
- Dashboard pages fade and glide in (2026-12-11)
- Status names match the database: Archived (2026-12-12)
- Steps to change old Archived records to Dropped (2026-12-12)
- Student popup opening speed (2026-12-13)
- Required marks on the student popup (2026-12-13)
- .call
- app-check/SKILL.md
- Domain Docs
- App opens without the 3-second wait (2026-12-11)
- Smooth arrow turn and button press (2026-12-12)
- Tests really run now (2026-12-12)
- Login fades into the dashboard (2026-12-12)
- Popups fade and grow in (2026-12-12)
- Third-Party Notices
- Impeccable Documenter
- Visualize: Direction Comps & Asset Production
- JavaFX Animation, Canvas, and Render Loops
- JavaFX Concurrency and Services
- JavaFX FXML, Controls, and CSS
- JavaFX UI Layout and Navigation
- Delegation
- Install agent skills (2026-12-11)
- App reuses database connections (2026-12-12)
- Worktrees
- Language
- Backlog
- Command guidance
- StringConverter<>
- triage-labels.md
- PracticeProject:EnrollmentSystem

## God Nodes (most connected - your core abstractions)
1. `EnrollmentFormDTO` - 89 edges
2. `AppContext` - 79 edges
3. `Semester` - 73 edges
4. `Gender` - 62 edges
5. `AuditModule` - 61 edges
6. `AuditAction` - 58 edges
7. `EnrollmentStatus` - 57 edges
8. `DashboardViewModel` - 56 edges
9. `SectionDTO` - 49 edges
10. `StrandDTO` - 49 edges

## Surprising Connections (you probably didn't know these)
- `Workspace and Instructions` --references--> `App`  [INFERRED]
  CLAUDE.md → src/main/java/com/enrollmentsystem/App.java
- `What was done` --references--> `MainController`  [INFERRED]
  docs/closed-work/2026-12-11-dashboard-page-fade-in.md → src/main/java/com/enrollmentsystem/controllers/dashboard/core/MainController.java
- `Data` --references--> `PasswordHasher`  [INFERRED]
  CLAUDE.md → src/main/java/com/enrollmentsystem/utils/PasswordHasher.java
- `Tests (local XAMPP `enrollment_db`, rolled back)` --references--> `DashboardRepositoryTest`  [INFERRED]
  docs/closed-work/2026-12-12-dashboard-overview.md → src/test/java/com/enrollmentsystem/repositories/DashboardRepositoryTest.java
- `What was done` --references--> `LoginScreenTest`  [INFERRED]
  docs/closed-work/2026-12-13-testfx-trial.md → src/test/java/com/enrollmentsystem/controllers/login/LoginScreenTest.java

## Import Cycles
- None detected.

## Communities (172 total, 65 thin omitted)

### Community 0 - "AuditModule"
Cohesion: 0.04
Nodes (30): ListCell<AuditAction>, ListCell<AuditModule>, StringConverter<AuditAction>, StringConverter<AuditModule>, AuditAction, ADD, ARCHIVE, DELETE (+22 more)

### Community 1 - "javafx.fxml.FXML"
Cohesion: 0.06
Nodes (5): SYActivationModalController, SYFormController, NoteItemController, ReRunBatchController, ConfirmationModalController

### Community 2 - "EnrollmentController.java"
Cohesion: 0.15
Nodes (3): App, NotificationHelper, ViewNavigator

### Community 3 - "list"
Cohesion: 0.10
Nodes (6): What was done, SchoolYearMapper, UserSession, AuditRepository, AuditService, DatabaseConnection

### Community 4 - "javafx.collections.ObservableList"
Cohesion: 0.11
Nodes (6): SectionService, StrandService, TrackService, ValidationHelper, SectionManagementViewModel, UserManagementViewModel

### Community 5 - "AuditController"
Cohesion: 0.06
Nodes (4): AuditController, ModernDatePickerSkin, AuditTrailViewModel, AuditViewModel

### Community 6 - "Semester"
Cohesion: 0.06
Nodes (11): BatchRecordDTO, EnrollmentStatus, ARCHIVED, DROPPED, ENROLLED, Gender, FEMALE, MALE (+3 more)

### Community 8 - "EnrollmentFormDTO"
Cohesion: 0.09
Nodes (4): EnrollmentFormDTO, AcademicMapper, EnrollmentMapper, EnrollmentMapperTest

### Community 9 - "AppContext"
Cohesion: 0.11
Nodes (14): AppContext, AcademicRepository, EnrollmentRepository, SchoolYearRepository, SectionRepository, StudentRepository, ArchiveService, BaseService (+6 more)

### Community 11 - "TrackDTO"
Cohesion: 0.10
Nodes (6): StringConverter<TrackDTO>, StringConverter<TrackDTO>, TrackDTO, TrackMapper, Track, TrackRepository

### Community 12 - "SchoolYearViewModel"
Cohesion: 0.09
Nodes (6): SYModuleController, Callback<>, TableCell<>, SchoolYearFormViewModel, SchoolYearModuleViewModel, SchoolYearViewModel

### Community 13 - "NoteViewModel"
Cohesion: 0.12
Nodes (3): NoteListCell, NoteViewModel, RequirementNoteViewModel

### Community 14 - "Security Audit Skill"
Cohesion: 0.05
Nodes (40): Allowlist vs Blocklist, Authentication & Authorization, Authorization Checks, Avoid Java Serialization, Bean Validation (JSR 380), Code Review, Configuration, Configuration Files (+32 more)

### Community 16 - "AcademicInformationViewModel"
Cohesion: 0.09
Nodes (3): ListCell<StrandDTO>, ListCell<TrackDTO>, AcademicInformationViewModel

### Community 17 - "User"
Cohesion: 0.11
Nodes (4): UserStatus, ACTIVE, INACTIVE, User

### Community 18 - "TrackViewModel"
Cohesion: 0.09
Nodes (4): TrackManagementController, Callback<>, TableCell<>, TrackViewModel

### Community 19 - "new-work.md"
Cohesion: 0.07
Nodes (27): Craft (deprecated alias), /impeccable doctor, Monorepo notes, Opting out of the boot check, Step 1: Run the pass, Step 2: Act by severity, Step 3: Finding-specific rules, Apply (+19 more)

### Community 20 - "StudentRequirementDTO"
Cohesion: 0.08
Nodes (3): StudentRequirementDTO, RequirementMapper, StudentRequirement

### Community 21 - "ArchiveFilter"
Cohesion: 0.10
Nodes (11): Data contract, Database, Dropped status: mark as dropped, and Dropped records in Archived Records (2026-12-12), Evidence (JDK 25, `mvnw.cmd`), In-app check (done by Claude with screen control, test Admin login), Limits, Tests (local XAMPP `enrollment_db`, rolled back), What was done (+3 more)

### Community 22 - "live.md"
Cohesion: 0.06
Nodes (32): Apply at system scale, Audit before choosing, Choose a strategy, Contrast and perception, Live-mode signature params, Verify, Visitor mode, Step 1: Parse the request (+24 more)

### Community 23 - "Test Quality Skill (JUnit 5 + AssertJ)"
Cohesion: 0.06
Nodes (35): 1. Generate test skeleton first, 2. Implement incrementally, 3. Reuse patterns, After test generation, suggest:, Anti-patterns, AssertJ over standard assertions, AssertJ Power Features, Best Practices Summary (+27 more)

### Community 24 - "Concurrency Review Skill"
Cohesion: 0.06
Nodes (34): 1. Forgetting @EnableAsync, 2. Calling Async from Same Class, 3. @Async on Non-Public Methods, 4. Default Executor Creates Thread Per Task, 5. SecurityContext Not Propagating, Analysis Commands, Choose the Right Collection, Classic Concurrency Issues (+26 more)

### Community 25 - "javafx.scene.layout.VBox"
Cohesion: 0.12
Nodes (7): SectionFormController, StrandFormController, TrackFormController, UserFormController, DateFormatter, TrackFormViewModel, TrackManagementViewModel

### Community 26 - "ComparisonDTO"
Cohesion: 0.18
Nodes (3): ComparisonDTO, ComparisonStatViewModel, DashboardViewModelTest

### Community 29 - "Maven Dependency Audit Skill"
Cohesion: 0.06
Nodes (31): 1. Check for Outdated Dependencies, 2. Analyze Dependency Tree, 3. Security Vulnerability Scan, 4. Generate Audit Report, Aggressive (For Active Development), Analyze Unused Dependencies, Audit Workflow, Categorize Updates (+23 more)

### Community 31 - "ArchiveRecordsViewModel"
Cohesion: 0.11
Nodes (4): ArchiveController, Callback<>, ListCell<>, ArchiveRecordsViewModel

### Community 35 - "java.sql.Connection"
Cohesion: 0.12
Nodes (4): SchoolYearStatus, CLOSED, OPEN, SchoolYear

### Community 37 - "StrandDTO"
Cohesion: 0.13
Nodes (4): StringConverter<StrandDTO>, StringConverter<StrandDTO>, StrandDTO, StrandMapper

### Community 40 - "SectionDTO"
Cohesion: 0.11
Nodes (5): ListCell<>, ListCell<>, StringConverter<SectionDTO>, ListCell<SectionDTO>, SectionDTO

### Community 42 - "Responsive Design"
Cohesion: 0.08
Nodes (25): Assess Adaptation Challenge, Breakpoints: Content-Driven, Content Adaptation, Desktop Adaptation (Mobile → Desktop), Detect Input Method, Not Just Screen Size, Email Adaptation (Web → Email), Implement Adaptations, Layout Adaptation Patterns (+17 more)

### Community 43 - "StrandViewModel"
Cohesion: 0.16
Nodes (4): StrandManagementController, Callback<>, StrandManagementViewModel, StrandViewModel

### Community 45 - "EnrollmentRepositoryTest"
Cohesion: 0.17
Nodes (9): Data contract, Database, Duplicate check on Edit (2026-12-13), Evidence (JDK 25, `mvnw.cmd`), In-app check (done by Claude with screen control, test Admin login, made-up students), Limits, Tests (local XAMPP `enrollment_db`, rolled back), What was done (+1 more)

### Community 48 - "impeccable/SKILL.md"
Cohesion: 0.08
Nodes (20): Before you finish, Scope is sovereign, The amplification, The skeleton test, Why it reads flat, Extract Flow, Step 1: Discover the Design System, Step 2: Identify Patterns (+12 more)

### Community 53 - "animate.md"
Cohesion: 0.09
Nodes (20): Accessibility and control, Choose material by meaning, Find the job, Hover, Implement to the runtime, Set the motion thesis, Timing and easing, Verify (+12 more)

### Community 54 - "onboard.md"
Cohesion: 0.09
Nodes (22): Assess Onboarding Needs, Context Over Ceremony, Contextual Help, Design Onboarding Experiences, Documentation & Help, Empty State Design, Feature Discovery & Adoption, Guided Tours & Walkthroughs (+14 more)

### Community 55 - "UserManagementController"
Cohesion: 0.11
Nodes (3): UserManagementController, Callback<>, TableCell<>

### Community 56 - "RequirementsController"
Cohesion: 0.15
Nodes (3): RequirementsController, Callback<>, RequirementsChecklistViewModel

### Community 58 - "SectionManagementController"
Cohesion: 0.13
Nodes (3): SectionManagementController, Callback<>, TableCell<>

### Community 60 - "The Toolkit"
Cohesion: 0.10
Nodes (20): Animate complex properties, Assess What "Extraordinary" Means Here, For data-heavy interfaces, For functional UI, For performance-critical UI, For visual/marketing surfaces, Implement with Discipline, Interact with the device (+12 more)

### Community 62 - "Operate mode depth (and Read notes)"
Cohesion: 0.10
Nodes (17): Craft floor, Refuse, Verify, Constraints and failure modes, Flow, /impeccable hooks, Routing, Triage findings (+9 more)

### Community 65 - ".processEnrollment"
Cohesion: 0.15
Nodes (7): Checked in the app, Data, Edit can save an enrollment that has no section, Seen, not changed, Tests, The problem, What changed

### Community 69 - "AuthService.java"
Cohesion: 0.20
Nodes (7): AppConfig, UserMapper, UserRepository, AuthService, UserService, PasswordHasher, MainViewModel

### Community 70 - "Review Checklist"
Cohesion: 0.11
Nodes (17): 1. Null Safety, 2. Exception Handling, 3. Collections & Streams, 4. Concurrency, 5. Java Idioms, 6. Resource Management, 7. API Design, 8. Performance Considerations (+9 more)

### Community 75 - "New visual work"
Cohesion: 0.12
Nodes (17): 1. Decide what is already true, 2. Ask what will change the work, 3. Choose the right amount of invention, 4. Commit the world, 5. Record the decision, 6. Build with full commitment, 7. Inspect and finish, Both paths (+9 more)

### Community 79 - "EnrollmentSystem: Product Rules"
Cohesion: 0.12
Nodes (15): Agent skills, Agents and Delegation, Data, Dependencies and Secrets, Domain docs, Done Means Verified, EnrollmentSystem: Product Rules, Issue tracker (+7 more)

### Community 80 - "Generate Report"
Cohesion: 0.12
Nodes (15): 1. Accessibility (A11y), 2. Performance, 3. Theming, 4. Responsive Design, 5. Implementation Integrity (CRITICAL), Audit Health Score, Detailed Findings by Severity, Diagnostic Scan (+7 more)

### Community 81 - "audit.native.md"
Cohesion: 0.12
Nodes (15): 1. Accessibility (VoiceOver / TalkBack), 2. Performance, 3. Appearance & Theming, 4. Platform Conformance (CRITICAL), 5. Adaptivity, Audit Health Score, Detailed Findings by Severity, Diagnostic Scan (+7 more)

### Community 82 - "LoginScreenTest.java"
Cohesion: 0.16
Nodes (6): Evidence, Limits, Manual check, TestFX trial: screen tests with no window (2026-12-13), What was done, LoginScreenTest

### Community 83 - "steps"
Cohesion: 0.12
Nodes (15): runs-on, steps, jobs, compile, name, on, pull_request, push (+7 more)

### Community 86 - "critique.md"
Cohesion: 0.13
Nodes (14): Ask the User, Assessment A: Design Review, Assessment B: Detector and Browser Evidence, Assessment Orchestration, Deliver the Report, Hard Invariants, Issue Severity (P0–P3), Persist the Snapshot (+6 more)

### Community 87 - "Handle `generate`"
Cohesion: 0.13
Nodes (15): 1. Read the screenshot (if present), 2. Wrap the element, 3. Load the action's reference, 4. Plan three variants: identity first, then mode, then axes, 5. Apply the freeform prompt (if present), 6. Deliver variants, 7. Parameters (composition-sized, 0-4 per variant), 8. Signal done (+7 more)

### Community 88 - "new-work-world.md"
Cohesion: 0.13
Nodes (11): Comps, Directions, Operate, Comps, Directions, Persuade and Experience, Comps, Directions (+3 more)

### Community 90 - ".call"
Cohesion: 0.15
Nodes (4): TableCell<>, ListCell<>, StringConverter<Integer>, StringConverter<SchoolYearDTO>

### Community 92 - "optimize.md"
Cohesion: 0.14
Nodes (13): Animation Performance, Assess Performance Issues, Core Web Vitals Optimization, Cumulative Layout Shift (CLS < 0.1), Interaction to Next Paint (INP < 200ms), Largest Contentful Paint (LCP < 2.5s), Loading Performance, Network Optimization (+5 more)

### Community 95 - "Impeccable Asset Producer"
Cohesion: 0.15
Nodes (11): Act on the receipt, Assemble and review, Plan and asset review, Plan, capture, serve, Core Rule, Decision Comps, Impeccable Asset Producer, Input Contract (+3 more)

### Community 96 - "document.md"
Cohesion: 0.15
Nodes (12): Scan mode, Seed mode, Step 1: Find the design assets, Step 2: Auto-extract tokens and stage frontmatter, Step 3: Ask the user for qualitative language, Step 4: Write DESIGN.md, Step 4b: Write `.impeccable/design.json` sidecar (extensions only), Step 5: Confirm and refine (+4 more)

### Community 97 - "Role"
Cohesion: 0.19
Nodes (4): StringConverter<Role>, Role, ADMIN, ENROLLMENT_STAFF

### Community 101 - "Generate Combined Critique Report"
Cohesion: 0.17
Nodes (12): All Findings, Design Health Score, Design Specificity Verdict, Generate Combined Critique Report, Minor Observations, Overall Impression, Persona Red Flags, Priority Issues (+4 more)

### Community 102 - "Simplify the Design"
Cohesion: 0.17
Nodes (11): Assess Current State, Code Simplification, Content Simplification, Document Removed Complexity, Information Architecture, Interaction Simplification, Layout Simplification, Plan Simplification (+3 more)

### Community 103 - "Hardening Dimensions"
Cohesion: 0.17
Nodes (11): Accessibility Resilience, Assess Hardening Needs, Edge Cases & Boundary Conditions, Error Handling, Hardening Dimensions, Input Validation & Sanitization, Internationalization (i18n), Performance Resilience (+3 more)

### Community 107 - "clarify.md"
Cohesion: 0.18
Nodes (10): Actions and navigation, Audit the language, Errors and permissions, Forms, Help and instructional text, Loading, empty, and success states, Rewrite by function, Set the message hierarchy (+2 more)

### Community 108 - "Nielsen's 10 Heuristics"
Cohesion: 0.18
Nodes (11): 10. Help and Documentation, 1. Visibility of System Status, 2. Match Between System and Real World, 3. User Control and Freedom, 4. Consistency and Standards, 5. Error Prevention, 6. Recognition Rather Than Recall, 7. Flexibility and Efficiency of Use (+3 more)

### Community 109 - "quieter.md"
Cohesion: 0.18
Nodes (10): Assess Current State, Color Refinement, Composition Refinement, Motion Reduction, Plan Refinement, Refine the Design, Simplification, Verify Quality (+2 more)

### Community 115 - "Override"
Cohesion: 0.18
Nodes (5): ListCell<Gender>, ListCell<Integer>, ListCell<SectionDTO>, ListCell<Semester>, ListCell<StrandDTO>

### Community 118 - "Cognitive Load Assessment"
Cohesion: 0.20
Nodes (9): Cognitive Load Assessment, Cognitive Load Checklist, Critique rubric, Extraneous Load: Bad Design, Germane Load: Learning Effort, Heuristics Scoring Guide, Intrinsic Load: The Task Itself, The Working Memory Rule (+1 more)

### Community 122 - "Common Cognitive Load Violations"
Cohesion: 0.22
Nodes (9): 1. The Wall of Options, 2. The Memory Bridge, 3. The Hidden Navigation, 4. The Jargon Barrier, 5. The Visual Noise Floor, 6. The Inconsistent Pattern, 7. The Multi-Task Demand, 8. The Context Switch (+1 more)

### Community 123 - "iOS platform"
Cohesion: 0.22
Nodes (9): Color & materials, Components & controls, iOS platform, Layout & structure, Motion, The iOS slop test, Touch targets, Typography (+1 more)

### Community 124 - "Shape"
Cohesion: 0.22
Nodes (8): Cadence, Confirm and stop, Phase 1: Discovery interview, Phase 2: Resolve the design direction, Phase 3: Write the brief, Round 1: purpose, people, and outcome, Round 2: material, behavior, and boundaries, Shape

### Community 126 - "Admin comparison: boys and girls, sections, and track/strand charts (2026-12-12)"
Cohesion: 0.22
Nodes (8): Admin comparison: boys and girls, sections, and track/strand charts (2026-12-12), Check in the running app (as Admin, local `enrollment_db`), Checks, Data contract, Found, not fixed, Limits, Tests (local XAMPP `enrollment_db`, rolled back), What was done

### Community 127 - "Override"
Cohesion: 0.28
Nodes (3): ListCell<>, StringConverter<Gender>, StringConverter<SectionDTO>

### Community 128 - "adapt.native.md"
Cohesion: 0.25
Nodes (7): Adaptation Strategies, Assess Adaptation Challenge, Implement & Verify, Orientation & foldables, Phone → Tablet (iPad / large screens), Platform → platform (iOS ↔ Android), Web → native (porting a website or web app)

### Community 129 - "Android platform"
Cohesion: 0.25
Nodes (8): Android platform, Color & theming, Components & motion, Layout & structure, The Android slop test, Touch targets, Typography, Verifying the build

### Community 130 - "Persona-Based Design Testing"
Cohesion: 0.25
Nodes (8): 1. Impatient Power User: "Alex", 2. Confused First-Timer: "Jordan", 3. Accessibility-Dependent User: "Sam", 4. Deliberate Stress Tester: "Riley", 5. Distracted Mobile User: "Casey", Persona-Based Design Testing, Project-Specific Personas, Selecting Personas

### Community 131 - "Init flow"
Cohesion: 0.25
Nodes (8): Completion gate, Init flow, Step 1: Load current state, Step 2: Explore the project, Step 3: Interview for product truth, Step 4: Write PRODUCT.md, Step 5: Record workflow defaults, Step 6: Wrap up or resume

### Community 132 - "Admin comparison: summary strip and per-grade charts (2026-12-12)"
Cohesion: 0.25
Nodes (7): Admin comparison: summary strip and per-grade charts (2026-12-12), Checks, Data contract, Found, not fixed, Limits, Tests (local XAMPP `enrollment_db`, rolled back), What was done

### Community 133 - "New Dashboard Overview, each student counted once per school year (2026-12-12)"
Cohesion: 0.25
Nodes (7): Checks, Found, not fixed, Limits, Message for staff, New Dashboard Overview, each student counted once per school year (2026-12-12), Tests (local XAMPP `enrollment_db`, rolled back), What was done

### Community 134 - "Add Student: new look for the Enrolled students list (2026-12-13)"
Cohesion: 0.25
Nodes (7): Add Student: new look for the Enrolled students list (2026-12-13), Checks in the running app (as Admin, S.Y. 2025-2026, local `enrollment_db`), Data contract, Found, not fixed, Limits, Tests, What was done

### Community 135 - "Change old Archived records to Dropped"
Cohesion: 0.25
Nodes (7): Before you start, Change old Archived records to Dropped, If something went wrong, Step 1: Back up the database, Step 2: List the Archived records, Step 3: Change the records you wrote down, Step 4: Check the result

### Community 137 - "Impeccable Finish Reviewer"
Cohesion: 0.29
Nodes (6): Checks, in order, Disposition, Impeccable Finish Reviewer, Input Contract, Output Contract, Verdict Pass

### Community 138 - "Impeccable Manual Edit Applier"
Cohesion: 0.29
Nodes (6): Checks, Entry Atomicity, Impeccable Manual Edit Applier, Input Contract, Output Contract, Workflow

### Community 139 - "Issue tracker: GitHub"
Cohesion: 0.29
Nodes (6): Conventions, Issue tracker: GitHub, Pull requests as a triage surface, Wayfinding operations, When a skill says "fetch the relevant ticket", When a skill says "publish to the issue tracker"

### Community 140 - "Dashboard pages fade and glide in (2026-12-11)"
Cohesion: 0.29
Nodes (6): Dashboard pages fade and glide in (2026-12-11), Evidence, Limits, Manual check, Slide-up removed (2026-12-12), What was done

### Community 141 - "Status names match the database: Archived (2026-12-12)"
Cohesion: 0.29
Nodes (6): Database test pattern, Evidence (JDK 25, `mvnw.cmd`), Limits, Manual check, Status names match the database: Archived (2026-12-12), What was done

### Community 142 - "Steps to change old Archived records to Dropped (2026-12-12)"
Cohesion: 0.29
Nodes (6): Checks, Data contract, Limits, Steps to change old Archived records to Dropped (2026-12-12), What was done, Why database commands and not the app

### Community 143 - "Student popup opening speed (2026-12-13)"
Cohesion: 0.29
Nodes (6): Agreed goal, Limits, Result, Skipped, Student popup opening speed (2026-12-13), Times

### Community 144 - "Required marks on the student popup (2026-12-13)"
Cohesion: 0.29
Nodes (6): Evidence, Limits, Manual check, Required marks on the student popup (2026-12-13), What was done, What was wrong

### Community 146 - "app-check/SKILL.md"
Cohesion: 0.33
Nodes (5): 1. Prepare, 2. Start the app, 3. Query the database (read-only), 4. Drive the screens, 5. Put things back

### Community 147 - "Domain Docs"
Cohesion: 0.33
Nodes (5): Before exploring, read these, Domain Docs, File structure, Flag ADR conflicts, Use the glossary's vocabulary

### Community 148 - "App opens without the 3-second wait (2026-12-11)"
Cohesion: 0.33
Nodes (5): App opens without the 3-second wait (2026-12-11), Evidence, Limits, Manual check, What was done

### Community 149 - "Smooth arrow turn and button press (2026-12-12)"
Cohesion: 0.33
Nodes (5): Evidence, Limits, Manual check, Smooth arrow turn and button press (2026-12-12), What was done

### Community 150 - "Tests really run now (2026-12-12)"
Cohesion: 0.33
Nodes (5): Evidence (JDK 25, `mvnw.cmd`), Limits, Manual check, Tests really run now (2026-12-12), What was done

### Community 151 - "Login fades into the dashboard (2026-12-12)"
Cohesion: 0.33
Nodes (5): Evidence, Limits, Login fades into the dashboard (2026-12-12), Manual check (local XAMPP `enrollment_db` only), What was done

### Community 152 - "Popups fade and grow in (2026-12-12)"
Cohesion: 0.33
Nodes (5): Evidence, Limits, Manual check, Popups fade and grow in (2026-12-12), What was done

### Community 153 - "Third-Party Notices"
Cohesion: 0.40
Nodes (4): Consent rules in the browser extension, Fonts in the browser extension, Platform Design Skills, Third-Party Notices

### Community 154 - "Impeccable Documenter"
Cohesion: 0.40
Nodes (4): Impeccable Documenter, Input Contract, Output Contract, Workflow

### Community 155 - "Visualize: Direction Comps & Asset Production"
Cohesion: 0.40
Nodes (5): After approval: the comp becomes a spec, Generate three compositional options, One approval point, Plates and provenance, Visualize: Direction Comps & Asset Production

### Community 156 - "JavaFX Animation, Canvas, and Render Loops"
Cohesion: 0.40
Nodes (4): Example, Gotchas, JavaFX Animation, Canvas, and Render Loops, Setup notes

### Community 157 - "JavaFX Concurrency and Services"
Cohesion: 0.40
Nodes (4): Example, Gotchas, JavaFX Concurrency and Services, Setup notes

### Community 158 - "JavaFX FXML, Controls, and CSS"
Cohesion: 0.40
Nodes (4): Example, Gotchas, JavaFX FXML, Controls, and CSS, Setup notes

### Community 159 - "JavaFX UI Layout and Navigation"
Cohesion: 0.40
Nodes (4): Example, Gotchas, JavaFX UI Layout and Navigation, Setup notes

### Community 160 - "Delegation"
Cohesion: 0.40
Nodes (4): Delegation, Limits, The brief, The report

### Community 161 - "Install agent skills (2026-12-11)"
Cohesion: 0.40
Nodes (4): Evidence, Install agent skills (2026-12-11), Limits, What was done

### Community 162 - "App reuses database connections (2026-12-12)"
Cohesion: 0.40
Nodes (4): App reuses database connections (2026-12-12), Evidence, Limits, Manual check

### Community 163 - "Worktrees"
Cohesion: 0.40
Nodes (4): Check, Clean up (after the branch is merged), Create, Worktrees

### Community 164 - "Language"
Cohesion: 0.40
Nodes (4): Enrollment, Enrollment System, Language, School years

### Community 166 - "Backlog"
Cohesion: 0.50
Nodes (3): Backlog, Dashboard, Student popup

### Community 167 - "Command guidance"
Cohesion: 0.50
Nodes (3): Command guidance, No-argument routing: the context-aware menu, Workflow questions

## Knowledge Gaps
- **35 isolated node(s):** `PracticeProject:EnrollmentSystem`, `ADD`, `ARCHIVE`, `RESTORE`, `UPDATE` (+30 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1139 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **65 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Semester` connect `Semester` to `EnrollmentController.java`, `list`, `javafx.collections.ObservableList`, `EnrollmentFormDTO`, `AcademicInformationViewModel`, `EnrollmentDTO`, `EnrollmentController`, `ArchiveRecordsViewModel`, `EnrollmentRepositoryTest.java`, `ArchiveDTO`, `StudentRecordDTO`, `StudentFilter`, `EnrollmentRepositoryTest`, `.runBatchSectioning`, `StudentRecordViewModel`, `.processEnrollment`, `RecordViewModel`, `StudentRecordsController`, `Enrollment`, `ArchiveViewModel`, `AcademicInformation`, `EnrollmentSummaryViewModel`, `Override`, `localdate`, `EnrollmentFormController.java`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **What connects `PracticeProject:EnrollmentSystem`, `ADD`, `ARCHIVE` to the rest of the system?**
  _35 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuditModule` be split into smaller, more focused modules?**
  _Cohesion score 0.04095172729352551 - nodes in this community are weakly interconnected._
- **Why does `Gender` connect `Semester` to `EnrollmentController.java`, `list`, `javafx.collections.ObservableList`, `EnrollmentFormDTO`, `EnrollmentFormController`, `StudentRecordDTO`, `StudentFilter`, `Student`, `LearnerInformationViewModel`, `.runBatchSectioning`, `StudentRecordViewModel`, `ClasslistRecordDTO`, `RecordViewModel`, `StudentRecordsController`, `ClasslistRecordViewModel`, `StudentViewModel`, `Override`, `localdate`, `EnrollmentFormController.java`, `Override`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Should `javafx.fxml.FXML` be split into smaller, more focused modules?**
  _Cohesion score 0.060764587525150904 - nodes in this community are weakly interconnected._
- **Why does `EnrollmentStatus` connect `Semester` to `EnrollmentRepositoryTest.java`, `EnrollmentController.java`, `list`, `javafx.collections.ObservableList`, `ArchiveDTO`, `Enrollment`, `ArchiveViewModel`, `EnrollmentSummaryDTO`, `.runBatchSectioning`, `ArchiveFilter`, `localdate`, `EnrollmentSummaryViewModel`, `EnrollmentDTO`, `EnrollmentController`, `ArchiveRecordsViewModel`?**
  _High betweenness centrality (0.026) - this node is a cross-community bridge._
- **Should `EnrollmentController.java` be split into smaller, more focused modules?**
  _Cohesion score 0.14876385336743392 - nodes in this community are weakly interconnected._