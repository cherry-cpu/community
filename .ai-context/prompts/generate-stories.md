# Prompt: Break Spec into Stories

## Context to load

- specs/{{SPEC_FILE}}
- context/conventions.md
- context/architecture.md

## Instructions

Break the spec into independently deliverable user stories.

For each story provide:

1. **Title** — concise description
2. **Package area** — which package area this story belongs to
3. **Acceptance criteria** — extracted from the spec's Given/When/Then
4. **Dependencies** — other stories that must be completed first
5. **Definition of Done** — what "complete" looks like for this story

Rules:
- Each story should be completable in one sprint or less.
- Each story must be independently testable.
- Stories should respect the dependency direction: controller -> service -> repository -> entity.
- Flag any story that spans multiple package areas — these need architectural review.

## Spec file

{{SPEC_FILE}}
