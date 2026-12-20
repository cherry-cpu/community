# Spec-Driven Development Workflow

## Overview

Every feature follows this review-gated process. No step is skipped. Human approval is required at each gate before proceeding to the next stage.

## The Process

```
1. Describe feature in natural language
        |
2. AI generates spec (prompts/generate-spec.md)
        |
    [Gate 1] — Is the spec accurate?
        | approved
3. Commit spec to specs/<module>-<feature>.md
        |
4. AI generates stories (prompts/generate-stories.md)
        |
    [Gate 2] — Are stories right-sized?
        | approved
5. AI generates code (prompts/generate-code.md)
        |
    [Gate 3] — Does code match spec?
        | approved
6. AI generates tests (prompts/generate-tests.md)
        |
    [Gate 4] — Do tests cover acceptance criteria?
        | approved
7. Raise PR — link spec in description
        |
    [Gate 5] — Peer review against spec
        | merged
8. Move spec to specs/done/ — update knowledgebase
```

## The Five Review Gates

### Gate 1 — Spec Review (Most Critical)

Errors here cascade through everything downstream. Check:

- [ ] Spec aligns with `context/domain-model.md`
- [ ] No conflict with existing ADRs in `context/decisions/`
- [ ] Acceptance criteria are BDD-style and testable
- [ ] Correct Maven module assigned
- [ ] Open questions flagged (not silently assumed)

### Gate 2 — Story Review

- [ ] No story spans multiple Maven modules unnecessarily
- [ ] Each story is independently testable
- [ ] Dependencies between stories are explicit
- [ ] Sizing is realistic for one sprint

### Gate 3 — Code Review

- [ ] AI followed `context/conventions.md` (package structure, injection style)
- [ ] No new Maven dependencies added without justification
- [ ] No cross-module violations introduced
- [ ] Domain events emitted for state changes (if applicable)
- [ ] Code matches the approved spec — no extra features, no missing requirements

### Gate 4 — Test Review

- [ ] Each acceptance criterion from the spec has a corresponding test
- [ ] Tests assert behaviour, not just coverage
- [ ] Edge cases from spec are tested
- [ ] `mvn test` passes

### Gate 5 — PR Review (Team)

- [ ] Spec is linked in the PR description
- [ ] Code matches the approved spec
- [ ] Architecture compliance confirmed
- [ ] Ready to merge → spec moved to `specs/done/`

## After Merge

Update the knowledgebase:

| What changed | What to update |
|-------------|----------------|
| New architectural decision made | Add ADR to `context/decisions/` |
| New entity or relationship | Update `context/domain-model.md` |
| New coding pattern established | Update `context/conventions.md` |
| Feature completed | Move spec to `specs/done/` |
| New module added | Update `context/architecture.md` |

## Key Principle

The spec is the contract. Code is judged against the spec. Tests are judged against the acceptance criteria. PRs are judged against all of the above.
