# Prompt: Generate Code from Story

## Context to load

- specs/{{SPEC_FILE}}
- context/architecture.md
- context/conventions.md
- context/domain-model.md

## Instructions

Generate production-ready Java 8 code for the story below.

Rules:
- Follow package structure from conventions.md: `com.praveen.community.<layer>`
- Use constructor injection — never `@Autowired` on fields.
- Use Java 8-compatible language features; do not introduce records, sealed classes, or pattern matching.
- Do not add Maven dependencies not already in pom.xml — if a new dependency is needed, flag it explicitly.
- Add Javadoc to all public methods.
- Respect package boundaries from architecture.md — no circular dependencies.
- Place classes in the existing package based on responsibility:
  - Entities → `entity`
  - DTOs → `dto`
  - Repositories and data access → `repository`
  - Services and business logic → `service`
  - HTTP endpoints → `controller`

## Story

{{STORY}}
