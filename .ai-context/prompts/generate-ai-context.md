# Prompt: Generate AI Context Files

## Purpose

Use this prompt to create or regenerate the core AI context files for any software project:

- `.ai-context/context/architecture.md`
- `.ai-context/context/conventions.md`
- `.ai-context/context/domain-model.md`

The generated Markdown must be portable across AI coding tools such as Claude, Codex, Cursor, Kiro, and other LLM-based agents. Keep the content model-agnostic, tool-neutral, and grounded in the actual repository.

## Repository Input

Project root: `{{PROJECT_ROOT}}`

Analyze the repository directly. Read the source tree, build files, configuration files, docs, tests, database migrations, package manifests, existing AI context files, and representative source modules before writing.

Do not rely on guesses. If something is uncertain, say so explicitly under an `Open Questions` or `Unverified` section.

## General Output Rules

Generate production-quality Markdown.

Use:

- Plain GitHub-compatible Markdown
- Relative repository paths
- Tables where comparison helps
- Fenced code blocks for diagrams or examples
- Concrete names from the codebase: modules, packages, classes, tables, routes, commands, config keys
- Actual observed conventions, even if they are not modern best practice

Avoid:

- Tool-specific instructions such as "Claude should..." or "Cursor should..."
- Vendor-specific prompt syntax
- HTML
- Mermaid unless the project already uses it
- Speculation presented as fact
- Generic best-practice filler
- Aspirational conventions that conflict with existing code
- Hidden assumptions about framework, language, architecture, or domain

If you can edit files, create or update the three files at the target paths. If you cannot edit files, output exactly three Markdown sections, each headed with the target file path.

---

## File 1: `.ai-context/context/architecture.md`

Write a high-signal architecture reference for AI agents.

Required structure:

```markdown
# <Project Name> Architecture

## Project Identity
- Product/project name
- Primary purpose
- Main languages/frameworks
- Runtime versions
- Build/package system
- Deployment/runtime model
- Primary databases or external systems

---

## System Overview
Explain what the system does in concrete terms.

## Top-Level Structure
Describe the repository layout and major directories/modules.

Use a table when useful:

| Area | Path/Module | Responsibility |
|------|-------------|----------------|

## Module Categories
Group modules by architectural role, for example:
- Core/shared/common
- Domain/data model
- Persistence/data access
- Services/applications
- Libraries/packages
- Integrations/connectors
- UI/frontends
- Jobs/schedulers/workers
- Infrastructure/configuration

For each category, include:
- Naming patterns
- Responsibilities
- Key classes/packages/files
- Dependencies
- What should and should not live there

## Dependency Direction
Describe allowed dependency flow.

Include an ASCII dependency diagram if the project has layered structure.

## Runtime Components
Document deployable services, apps, workers, CLIs, jobs, or packages.

Use a table:

| Component | Path | Runtime | Responsibility |
|-----------|------|---------|----------------|

## Data Stores And Ownership
Document databases, schemas, collections, tables, queues, buckets, indexes, or persistence ownership.

Use a table:

| Store/Schema/Table | Owner Module | Purpose |
|--------------------|--------------|---------|

## Integration Patterns
Document external APIs, SDKs, message buses, event flows, webhooks, file exchanges, or connector abstractions.

## Cross-Cutting Concerns
Include only concerns actually present in the repo:
- Authentication/authorization
- Configuration
- Logging
- Error handling
- Caching
- Transactions
- Validation
- Security/encryption
- Observability
- Messaging/events
- Multi-tenant behavior
- Localization
- Scheduling/batch processing

## Build, Run, And Test
List observed commands and entry points.

## Architecture Guardrails
List non-negotiable architectural rules AI-generated code must follow.

## Open Questions
List important unknowns or areas requiring human confirmation.
```

---

## File 2: `.ai-context/context/conventions.md`

Write the coding conventions that AI-generated code must follow to match the existing project.

Required structure:

```markdown
# <Project Name> Coding Conventions

These conventions describe the actual codebase, not idealized best practices.

---

## Precedence
State that this file overrides generic generation prompts when conventions conflict.

## Naming Conventions
Include package/module/file/class/function naming patterns.

Use tables:

| Concern | Pattern | Example |
|---------|---------|---------|

## Module Placement Rules
Explain where new files/classes/components belong.

| Artifact Type | Correct Location |
|---------------|------------------|

## Dependency Injection / Object Construction
Document the actual style used:
- Constructor injection, field injection, service locator, manual construction, framework-specific injection, etc.

Include examples only if observed in the codebase.

## Persistence Conventions
Document ORM/query/database patterns:
- Entity/model style
- Repositories/DAOs
- Transactions
- ID generation
- Timestamp types
- Soft delete patterns
- JSON/custom columns
- Migration conventions

## API / Controller / Handler Conventions
Document route naming, request/response patterns, status handling, validation, DTO usage, middleware, etc.

## Error Handling
Document exception types, result objects, error codes, logging behavior, retry behavior, and business-vs-system error handling.

## Configuration
Document environment variables, config files, feature flags, runtime configuration stores, profiles, and precedence.

## Logging And Observability
Document logger creation, log levels, correlation IDs, tracing, metrics, audit logs, or monitoring hooks.

## Testing Conventions
Document:
- Test frameworks
- File naming
- Unit vs integration test placement
- Mocking style
- Assertion style
- Test data conventions
- Required commands

## Security Conventions
Document observed patterns for secrets, encryption, authentication, authorization, PII handling, input sanitization, and dependency restrictions.

## Generated Code Guardrails
List explicit "do" and "do not" rules for AI-generated code.

Examples:
- Do not introduce new dependencies unless approved.
- Do not cross module boundaries.
- Do not change public APIs without updating callers/tests/docs.
- Follow existing response/error/configuration patterns.
```

---

## File 3: `.ai-context/context/domain-model.md`

Write the project domain model in business terms, grounded in actual code.

Required structure:

```markdown
# <Project Name> Domain Model

This document describes core business concepts, entities, relationships, and state lifecycles.

---

## Domain Summary
Explain the business domain and what the system manages.

## Core Entity Map
Include an ASCII relationship diagram if meaningful.

Use actual entity/model/table/class names.

## Core Entities
For each important entity/model:

### <Entity Name> (`<table/collection/class/path if applicable>`)
Explain:
- Business meaning
- Key fields
- Identifiers
- Ownership
- Important relationships
- Lifecycle role
- Relevant module/package/path

## Entity Relationships
Summarize cardinality and ownership.

| Relationship | Cardinality | Notes |
|--------------|-------------|-------|

## Key Value Objects / DTOs / Messages
List important transfer objects, commands, events, or payloads.

| Name | Purpose | Location |
|------|---------|----------|

## State Lifecycles
Document real status flows, workflow states, event states, or lifecycle transitions.

Use ASCII flow diagrams where helpful.

## Reference Data / Lookup Categories
Document enums, lookup tables, constants, controlled vocabularies, configuration-driven values, or taxonomy.

## Business Rules And Invariants
List rules enforced by code, database, workflow, validation, or conventions.

## External Domain Concepts
Document domain concepts represented by integrations, third-party systems, vendors, files, APIs, queues, or imported data.

## Open Questions
List unclear domain areas that need human confirmation.
```

---

## Quality Bar

Before finalizing, verify:

1. Each file is specific enough that an AI agent can generate code consistent with the repository.
2. The three files do not contradict each other.
3. Every major statement is supported by observed files, names, configs, or code.
4. The documents avoid generic filler.
5. Unknowns are clearly marked instead of invented.
6. The Markdown is portable across Claude, Codex, Cursor, Kiro, and other tools.
7. File paths are relative to the repository root.
8. The output is concise but detailed enough for real development work.

Now analyze `{{PROJECT_ROOT}}` and generate the three files.
