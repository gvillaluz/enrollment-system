# Worktrees

Each task is built in its own worktree beside the project, so the main folder stays clean (CLAUDE.md, learned rule 7).

A new worktree has only the files saved in git. It has no `target/` folder, no downloaded packages and no `database.properties`.

## Create

Run from the main folder (`enrollment-system`). Replace `<slice>` and `<branch>`:

```powershell
git worktree add ../enrollment-system-<slice> -b feat/<branch>
```

Then, inside the new folder:

1. **Database settings (ask first).** Copy `database.properties` from the main folder. If there is none, copy `database.properties.example` to `database.properties` and fill in your local XAMPP login. The file is ignored by git; never commit it.
2. **JDK.** `JAVA_HOME` must point to JDK 25.
3. **Packages (ask first).** The first `mvnw.cmd compile` or `mvnw.cmd test` downloads only what the build needs into the shared Maven folder (`~/.m2`). Ask before running it if new packages may be downloaded.

## Check

```powershell
.\mvnw.cmd clean test
```

```powershell
.\mvnw.cmd compile
```

## Clean up (after the branch is merged)

Run from the main folder:

```powershell
git worktree remove ../enrollment-system-<slice>
```

```powershell
git branch -d feat/<branch>
```

`git worktree remove` refuses when the worktree has uncommitted changes. Check them first; never force it on work that is not saved elsewhere. The copied `database.properties` is deleted with the folder.
