# Install agent skills (2026-12-11)

## What was done

Copied 10 agent skills into `.claude/skills/` (this project only). No application code changed.

| Skill | Source | License |
|---|---|---|
| `impeccable` | github.com/pbakaus/impeccable | Apache 2.0 (LICENSE and NOTICE.md kept in the folder) |
| `javafx-animation-canvas-render-loop`, `javafx-fxml-controls-css`, `javafx-ui-layout-navigation`, `javafx-concurrency-services` | github.com/JohannesRabauer/javafx-skills | None stated |
| `java-code-review`, `security-audit`, `test-quality`, `maven-dependency-audit`, `concurrency-review` | github.com/decebals/claude-code-java | MIT (LICENSE kept in each folder) |

## Evidence

- Files were copied directly from the GitHub repositories. No installer was run.
- Every JavaFX and Java skill file was read in full before copying. Impeccable's main file was read in full, and its 50 guide files were searched for risky instructions (downloads, installs, settings changes, secrets). None were found.
- Claude Code listed all 10 skills as available right after the copy.
- `git status` showed only the new `.claude/` folder.

## Limits

- **Impeccable is installed without its `scripts/` folder.** Its launcher downloads and runs a separate program from GitHub, and its screenshot and live-preview tools only work on web pages, not JavaFX. The skill has a built-in fallback for when the launcher is missing. Commands that depend on those scripts (`live`, `generate`, screenshots, design hooks) will not work.
- **The JavaFX skills have no license.** Using them locally is fine, but committing them to a shared or public repository is not clearly allowed. Decide before committing.
- **Some skill advice conflicts with this project's rules.** For example, `test-quality` recommends AssertJ, Mockito and JaCoCo, `maven-dependency-audit` mentions commands that update `pom.xml`, and `javafx-concurrency-services` prefers `Task` over the `CompletableFuture` pattern this project uses. `CLAUDE.md` rules win: ask before adding dependencies, and follow the existing patterns.
- Nothing has been committed.
