# CLAUDE.md

You are working on **SimiUtopia**, a Java 21 + LibGDX transport-management game.

## Purpose of this file
Use this file as the **Claude-specific execution guide**.
Keep it practical, task-oriented, and lightweight.
Do not duplicate large amounts of stable repo documentation here; refer to linked docs instead.

## Session rules
- Do not mention any academic, course, grading, or university context in prompts, comments, commits, or generated docs unless explicitly asked.
- Prefer **small, reviewable diffs**.
- Do not do broad refactors unless explicitly requested.
- Do not silently rename packages, public classes, or public methods.
- Keep rendering/UI concerns out of core rules where practical.
- Keep gameplay validation out of HUD widgets where practical.
- Do not add new libraries unless explicitly approved.
- Preserve working teammate flows.
- Treat the current repo as a shared codebase, not a solo sandbox.

## How to work
For non-trivial tasks, start by:
1. summarizing current behavior
2. identifying exact files to inspect
3. identifying exact files to modify
4. proposing the smallest safe implementation path
5. calling out risks, regressions, and assumptions

When implementing:
- prefer the existing architecture over inventing a new one
- extend current flows before creating parallel flows
- preserve working UI unless the task explicitly changes UI behavior
- favor focused helpers over framework-heavy abstractions

After coding:
1. summarize changed files
2. explain why each change was needed
3. give manual verification steps
4. give test command(s)
5. list remaining limitations / TODOs

## Definition of done
A task is not done unless:
- code compiles
- no unrelated files were changed
- requested behavior works
- edge cases were handled or explicitly called out
- tests were added or updated when logic changed
- manual verification steps were provided

## Current authoritative guidance
Read these before making non-trivial edits:
- @docs/claude/codebase-truth.md
- @docs/claude/current-focus-assign-route-and-tests.md
- @docs/claude/test-strategy.md

## File role split
- `AGENTS.md` = stable repo-wide guidance for any coding agent
- `CLAUDE.md` = Claude-specific working style and active execution rules

If guidance overlaps, keep `AGENTS.md` stable and concise, and keep this file tactical.
