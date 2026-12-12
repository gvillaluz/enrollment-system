# Delegation

Read before starting a subagent (CLAUDE.md, Agents and Delegation).

## The brief

Each delegation states:

- Approved objective
- Allowed paths
- Acceptance criteria
- Verification commands
- Prohibited actions

## Limits

- Parallel subagents work on independent tasks and separate files.
- Subagents stay inside the brief: they do not expand scope, start further agents, install dependencies, change the database, or commit/push.
- A reviewer reports findings without editing.

## The report

Subagents report:

- Changed files
- Checks and results
- Blockers
- Risks

The main agent checks the combined result itself. A subagent's report alone does not prove the work is done.
