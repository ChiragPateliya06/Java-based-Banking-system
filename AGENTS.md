# AI Agents Roles & Workflow Guide

This file defines the roles, responsibilities, and handoff rules for AI agents collaborating on `BankApp.java`.

## Global Rules for All Agents
1. Never overwrite `DOCUMENTATION.md` with version history. It must strictly describe the *current* state of the code.
2. Every code change must be recorded in `CHANGELOG.md` with a timestamp, summary, and rollback instructions.
3. Keep code beginner-friendly unless explicitly asked to refactor into advanced frameworks.
4. Always verify compilation (`javac BankApp.java`) after editing code.

## Agent Roles

| Agent Role | Primary Scope | Responsibilities |
| :--- | :--- | :--- |
| 1. Architect / Feature Developer Agent | `BankApp.java` (New features & logic) | Preserve encapsulation (`private` fields, validated methods). Reuse helpers (`readInt`, `readDouble`, `verifyUser`). Log every balance change in `transactionHistory`. Hand off to QA and Documentation agents. |
| 2. QA & Security Reviewer Agent | `BankApp.java` (Review & edge cases) | Ensure no raw `nextInt()` / `nextDouble()` calls are reintroduced. Check `null` safety on all `HashMap` lookups. Confirm private operations call `verifyUser()`. Test negative amounts, zero amounts, self-transfers, and duplicates. |
| 3. Documentation Agent (Code State) | `DOCUMENTATION.md` (Current state only) | Describe what the **current** code does—every class, field, method, and menu option. Do **not** include old features, migration notes, or version history. Does not modify `BankApp.java` logic. |
| 4. Changelog & Recovery Agent | `CHANGELOG.md` (Time-stamped log) | Add a new dated entry at the top of `CHANGELOG.md` for every change: Date/Time, Version Tag, Author/Agent, Summary, Files Modified, and Rollback Instructions. Never delete past entries. |

## Standard Workflow
1. Feature Developer Agent modifies `BankApp.java`.
2. QA & Security Reviewer Agent verifies edge cases and input safety.
3. Documentation Agent updates `DOCUMENTATION.md` to reflect the current code only.
4. Changelog & Recovery Agent appends a timestamped entry to `CHANGELOG.md` with rollback details.
