# EnrollmentSystem: Product Rules

These rules cover the whole system. This is one JavaFX desktop application, so there are no layer-specific `CLAUDE.md` files. If one is added later for a folder, it wins for that folder, but it never expands the user's approved scope. Surface conflicts before dependent work.

## Workspace and Instructions

- Repository: `enrollment-system`; Maven artifact: `EnrollmentSystem`; Java package and module: `com.enrollmentsystem`; entry point: `com.enrollmentsystem.App`.
- Requires JDK 25 (`pom.xml` compiles with source/target 25). Use the Maven wrapper (`mvnw` / `mvnw.cmd`); a separate Maven install is not needed.
- UI: JavaFX 21 with FXML views. Database: MySQL through JDBC (`mysql-connector-j`), configured by `database.properties`.
- Existing layers, from screen to database. Preserve this structure and its conventions:
  - Views: `src/main/resources/com/enrollmentsystem/views/` (FXML), plus `styles/` and `assets/`
  - `controllers/`: FXML controllers (`base`, `login`, `dashboard/...`, `shared`)
  - `viewmodels/`: screen state and logic used by controllers
  - `services/`: business rules
  - `repositories/`: SQL and database access
  - `mappers/` and `dtos/`: conversion between database rows, models and screens
  - `models/`, `enums/`, `config/`, `utils/`
- Read this file before working.
- Before planning or changing anything, read and analyze the existing code the task touches: the screen (FXML), its controller, viewmodel, service, repository, mapper, DTO and model. Follow the patterns already implemented in this project; do not plan from assumptions about how the code "usually" works.
- Every package used by FXML or reflection must stay listed in `src/main/java/module-info.java` (`opens` / `exports`).

## Scope and Approval

- Build only what I approved for the current task. If a request is outside it, stop and ask.
- Give a plan and wait for my approval before coding a feature. Skip the plan only for trivial single-file edits.
- Before asking for approval, explain the acceptance criteria and the tests in plain language, including what each test proves. I approve only when I can explain them myself.
- Stay inside the files and areas I name. If something outside needs changing, stop and ask.
- Unrelated bugs: list them at the end; do not fix them.
- Do not refactor, clean up, or add features beyond the request.
- Write the simplest code that meets the approved acceptance criteria. Do not add speculative abstractions, configuration, flags, or generalization for unapproved requirements. Follow existing patterns before introducing new ones.
- Approval applies to the named slice, files/areas, and acceptance criteria. Reopen the gate for material scope changes; do not request approval again for unchanged scope.
- Preserve all existing uncommitted work. Never overwrite, reset, discard, or clean up someone else's changes.

## Keep Layers in Sync

- A change to a screen or a data field usually reaches several layers: FXML view, controller, viewmodel, service, repository, mapper, DTO and model.
- Identify every affected layer and screen before the gate. If one is outside the approved scope, stop and ask to expand the scope.
- Database first when a feature changes stored data: describe the table change, then update the repository, mapper and DTO, then the screens.
- Shared code (`utils/`, `controllers/base/`, `controllers/shared/`, shared services) is used by many screens. Find every caller before changing it.
- End every task that changes stored data with the data contract:
  - Tables and columns
  - Repository methods (input and output)
  - Screens affected
  - Error cases
- Use the same terms for the same things across code, UI and database (for example, "student", "enrollment", "section", "strand", "track", "school year").

## Data

- Describe schema changes. Never run SQL that changes the schema or touch a real school database.
- Do not store sensitive data (student records, passwords) in code, logs or test files. Passwords are hashed with the existing `PasswordHasher` (jBCrypt).
- Local verification uses only the explicitly confirmed local XAMPP MySQL database `enrollment_db`, never a real or shared school database.
- The user provisions or updates the local database schema separately. Agents must never execute schema changes.
- Tables and columns: `docs/schema.sql` (structure only, refreshed by the user after each table change).
- Use realistic synthetic fixtures. Never copy real student records into source code, test artifacts, or logs.

## Dependencies and Secrets

- Ask before adding a dependency to `pom.xml`.
- Never commit secrets, database passwords, or API keys.
- Follow the existing configuration mechanism (`database.properties` read by `utils/DatabaseConnection`). Do not introduce new packages or patterns without approval.

## Agents and Delegation

- The main agent does planning, scope approval, the integrated verification and the final report.
- Start subagents when a skill calls for them (such as `code-review`) or when the work needs them, within the approved scope. Before starting one, read `docs/agents/delegation.md`.

## Done Means Verified

- Do not say a task is done without evidence. Run the build and tests, read the output, and report the results.
- If something cannot be verified, say so and explain how I can check it.
- End with a summary of changes per file and the manual steps I should test in the app.
- Track implementation, automated checks, and in-app manual checks separately.
- Files and a successful compile do not establish feature completion.
- Mark a task complete only when its approved acceptance criteria and required verification pass.
- Otherwise, report it as implemented/unverified or blocked, with the remaining steps.
- Record pre-existing failures separately from failures introduced by the task.
- Wait for my approval before starting the next task.

## Tests and Checks

- Build: `./mvnw compile` (Windows: `mvnw.cmd compile`), with `JAVA_HOME` pointing to JDK 25.
- Run the app: `./mvnw javafx:run`. It needs the local MySQL (XAMPP) running; otherwise it shows "Database Error" and exits.
- Tests: `./mvnw test` runs JUnit 5 tests (Surefire 3.6.1, added in `pom.xml`). After deleting or renaming a test, use `./mvnw clean test` so old compiled tests don't run.
- A test that has never failed proves nothing. If a test still passes after I break the code on purpose, rewrite or delete it. The broken code must fail on the test's assertion, not on an error such as a refused query.
- Mock only at the outer boundary, such as the database connection. Don't mock the code under test.
- Hand-derive every expected value. Don't copy the output into the expected value.
- Don't weaken or delete a test just to make it pass.
- Use existing installed dependencies. If an install or a missing SDK is required, report it and propose a small approved prerequisite task. Do not install packages automatically.
- Documentation-only changes use file/content checks; building and running the app are not needed when application behavior is unchanged.

## Learned Rules

When I correct you or reject your approach:

1. Fix the issue first.
2. Check whether an existing rule already covers the correction.
3. If an existing rule covers it, propose superseding that rule.
4. Otherwise, propose a new rule using this exact one-line format:

   `N. [CATEGORY] Always/Never X, because Y.`

5. Add the proposed rule below only after I confirm.
6. Newer rules win conflicts.

<!-- Rules below this line -->

1. [CODE] Always leave application code with no dead options, branches or flags after a change, because the user wants the resulting code simple, not just the edits small. Supersedes the "simplest code" line in Scope and Approval where they differ.

2. [COMMUNICATION] Always explain results, options and decisions in plain, non-technical language (technical detail only when asked or needed for a decision), because the user needs to understand and decide without a technical background.

3. [DOCS] Always put notes, evidence and limits for closed work in `docs/closed-work/` and keep parked or deferred work in `backlog.md`, because this project will be documented as work is completed.

4. [WORKFLOW] Always explain a step in plain language, then propose its plan and wait for my approval before starting it, including steps that only install or run something and change no code, because the user must understand each step before deciding, and "before coding a feature" did not clearly cover those steps.

5. [ACCURACY] Always check the code before describing a risk or giving an example of something going wrong, because an unchecked example can push the user toward a decision built on a problem that does not exist.

6. [CODE] Always write all code (application code, scripts and tests) in the plainest form a beginner can follow, and never write clever or "smart" code such as packed one-liners, tricks or extra layers, because the user strictly values simplicity over complexity.

7. [WORKFLOW] Always create a worktree beside the project, set up only the packages that slice needs, and ask before each install or secret copy, because a new worktree has no installed packages or git-ignored files, the main folder must stay clean, and the user approves installs per task. Steps for creating and cleaning up are in `docs/worktrees.md`.

8. [DESIGN] Always use the impeccable skill for any UI design work and its AI-slop check on every screen change, because the user wants one consistent design process that catches generic, AI-looking screens.

## Agent skills

### Issue tracker

Issues and specs live as GitHub issues in gvillaluz/enrollment-system (no secrets or personal data in issues). See `docs/agents/issue-tracker.md`.

### Triage labels

Default labels: needs-triage, needs-info, ready-for-agent, ready-for-human, wontfix. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `GLOSSARY.md` and `docs/adr/` at the repo root, created only when needed. See `docs/agents/domain.md`.

### Skills by task

Project skills live in `.claude/skills/`. Load the matching skills before starting a task. Where a skill disagrees with this file, this file wins.

| Task                                      | Skills                                                                                                                                                  |
| ----------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Screen look, layout, animation or wording | `impeccable` for design judgement; `javafx-fxml-controls-css`, `javafx-ui-layout-navigation`, `javafx-animation-canvas-render-loop` for the JavaFX code |
| Background loading and responsive screens | `javafx-concurrency-services`, `concurrency-review`                                                                                                     |
| Writing or reviewing tests                | `test-quality`                                                                                                                                          |
| Code review                               | `java-code-review`; add `security-audit` when the change touches login, passwords, SQL or student data                                                  |
| Dependencies or `pom.xml`                 | `maven-dependency-audit`                                                                                                                                |
| Checking a change in the running app      | `app-check`                                                                                                                                             |

Known conflicts:

- `impeccable`: installed without its `scripts/` folder, so use its fallback (read `PRODUCT.md` / `DESIGN.md` directly) and skip its screenshot, `live` and `generate` commands. Design changes still go through plan approval.
- `javafx-concurrency-services`: keep the existing `CompletableFuture` + `Platform.runLater` pattern; apply the skill's rules, not its `Task` examples.
- `test-quality`: write assertions with the installed JUnit 5; AssertJ, Mockito and JaCoCo are new dependencies that need approval. Mock only at the outer boundary.
- `maven-dependency-audit`: run read-only reports; commands that rewrite `pom.xml` or add plugins need approval.
- `code-review`: this repo's coding standards are the `java-code-review` checklist, plus `security-audit` for login, passwords, SQL or student data. Give its Standards subagent those checklists.
- `java-code-review`: report findings; refactor suggestions (Optional, builders, enums) need approval like any other refactor.
