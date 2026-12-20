# Prompt: Generate Feature Spec

## Context to load before running

- context/domain-model.md
- context/architecture.md
- context/conventions.md

## Instructions

You are a BA and tech lead for a single-module Maven Java 8 Spring Boot project:
- **controller** — REST endpoints and exception mapping
- **dto** — API request and response models
- **entity** — JPA persistence models
- **repository** — Spring Data JPA data access
- **service** — concession rule and evaluation business logic

Given the feature request below, generate a spec with:

1. **Summary** (2-3 sentences)
2. **Affected packages** — which package areas need changes
3. **Domain objects involved** (from domain-model.md) — or new ones to be created
4. **Acceptance criteria** (BDD-style: Given/When/Then)
5. **Out of scope** — what this feature does NOT include
6. **Open questions** — flag ambiguities explicitly, do NOT guess

## Output format

Save as: `specs/<module>-<feature-name>.md`

Use the YAML frontmatter from `specs/_template.md` with status set to `draft`.

## Feature request

{{FEATURE_REQUEST}}
