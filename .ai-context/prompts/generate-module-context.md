# Prompt: Generate Maven Module Context Files

## Purpose

Use this prompt to create or regenerate module-level AI context documentation under:

- `.ai-context/context/modules/`

The generated directory tree must mirror the project's Maven module and sub-module structure as it exists in `pom.xml` files. The documentation must be usable by Claude, Codex, Cursor, Kiro, and other LLM-based coding tools.

This prompt complements `.ai-context/prompts/generate-ai-context.md`.

## Repository Input

Project root: `{{PROJECT_ROOT}}`

Output root: `.ai-context/context/modules`

Scope: `{{SCOPE}}`

Allowed scope values:

- `all` - document every Maven module and sub-module
- `root-index-only` - regenerate only `.ai-context/context/modules/index.md`
- `category:<name>` - regenerate one top-level category, for example `category:Services`
- `module:<relative-module-path>` - regenerate one module, for example `module:Services/BRE`

If scope is not provided, use `all`.

## Discovery Rules

Analyze the repository directly. Do not invent module names or relationships.

Read:

- Root `pom.xml`
- Every child `pom.xml` reachable through Maven `<modules>`
- Parent/aggregator POMs
- `src/main/java`, `src/main/resources`, `src/test`
- Build files, profiles, properties, plugin configuration
- Existing `.ai-context/context/architecture.md`
- Existing `.ai-context/context/conventions.md`
- Existing `.ai-context/context/domain-model.md`
- Existing `.ai-context/context/modules/**/index.md`
- Existing `.ai-context/context/modules/**/overview.md`

Use Maven module paths as the source of truth. Preserve actual directory names exactly, including spelling, capitalization, and legacy names. Do not rename modules to make them look cleaner.

If a module is referenced in a parent POM but its directory or child POM is missing, document it as `missing` or `incomplete` instead of guessing.

## Directory Generation Rules

Create the output directory tree under `.ai-context/context/modules/`.

Mirror Maven paths:

```text
<PROJECT_ROOT>/<module-path>
```

becomes:

```text
.ai-context/context/modules/<module-path>
```

Examples:

```text
Services/BRE
  -> .ai-context/context/modules/Services/BRE/overview.md

DataModels/BRE-DataModel
  -> .ai-context/context/modules/DataModels/BRE-DataModel/overview.md

Connectors/Datasource/PAN-Datasource
  -> .ai-context/context/modules/Connectors/Datasource/PAN-Datasource/overview.md
```

Create:

- `.ai-context/context/modules/index.md` as the root navigation hub
- `index.md` for every aggregator directory that has child Maven modules
- `overview.md` for every leaf module
- both `index.md` and `overview.md` only when a directory is both an aggregator and a real code-bearing module

Do not delete existing documentation unless explicitly instructed.

## General Markdown Rules

Use portable GitHub-compatible Markdown.

Use:

- Plain headings
- Tables for inventories and comparisons
- Fenced code blocks for directory trees, dependency diagrams, commands, snippets, and flows
- Relative links
- Concrete names from the codebase
- Actual observed facts from code, POMs, and configuration

Avoid:

- Tool-specific assistant instructions
- HTML
- Mermaid unless already standard in the project
- Generic filler
- Unsupported claims
- Unverified endpoint names, method names, entities, tables, or package roots
- Recommendations that contradict existing project conventions

Prefer ASCII-only diagrams and headings for maximum portability.

## File Naming Contract

Use this meaning consistently:

| File | Purpose |
|------|---------|
| `index.md` | Navigation hub for a directory or aggregator. Lists children, counts, links, dependency role, and documentation status. |
| `overview.md` | Detailed documentation for one concrete module. Describes purpose, package structure, classes, APIs, dependencies, config, and implementation notes. |

## Root `modules/index.md` Format

Generate `.ai-context/context/modules/index.md` with this structure:

````markdown
# <Project Name> Maven Modules Documentation

**Project:** <name>
**Group ID:** `<groupId>`
**Version:** `<version>`
**Primary Language:** <language/runtime>
**Build:** Maven single-module

---

## Quick Stats

| Metric | Count |
|--------|-------|
| Total Maven Modules | <count> |
| Top-Level Aggregators | <count> |
| Leaf Modules | <count> |
| Non-Java Modules | <count or 0> |
| Documentation Files | <count> |

## Module Hierarchy

Explain the architecture in 2-5 sentences.

```text
<ASCII hierarchy or dependency direction>
```

## Top-Level Categories

### 1. `<CategoryName>`

- **Path:** `<relative-path>`
- **Module Count:** <count>
- **Purpose:** <observed purpose>
- **Package Root:** `<package-root if clear>`
- **Docs:** [`<CategoryName>/index.md`](./<CategoryName>/index.md)

Repeat for every top-level Maven module or aggregator.

## Quick Navigation

| Category | Sub-Modules | Documentation | Status |
|----------|-------------|---------------|--------|
| `<CategoryName>` | <count or names> | [`index.md`](./<CategoryName>/index.md) | <complete/partial/missing> |

## Related Documentation

- **Architecture:** [`../architecture.md`](../architecture.md)
- **Coding Conventions:** [`../conventions.md`](../conventions.md)
- **Domain Model:** [`../domain-model.md`](../domain-model.md)

## File Naming Convention

| File Type | Location | Purpose | Example |
|-----------|----------|---------|---------|
| Navigation Hub | `index.md` | Directory-level navigation and module lists | `Services/index.md` |
| Module Documentation | `overview.md` | Detailed documentation for one module | `Services/BRE/overview.md` |

## Documentation Status

Summarize documented, partially documented, missing, and incomplete modules.

## How To Use This Documentation

Explain how an AI agent or developer should navigate these files.

## Structure Verification

Report:

- Maven modules discovered
- Documentation directories discovered
- Missing documentation
- Extra documentation directories not found in Maven

## Open Questions

List unresolved module discovery issues.
````

## Aggregator `index.md` Format

Generate an `index.md` for every aggregator directory with this structure:

````markdown
# <Aggregator Name> Module Aggregator

**Aggregator:** `<aggregator-artifact-or-directory>`
**Category:** <root/sub/large aggregator/etc.>
**Dependency Layer:** <number/name if known>
**Depends On:** <observed dependencies>
**Depended By:** <observed consumers if known>

---

## Overview

Describe what this aggregator contains and why it exists.

## Module Structure

```text
<AggregatorName>/
  <child-module>/
  <child-module>/
```

## Modules By Type Or Business Area

Group child modules by domain, role, runtime, or integration type.

| Module | Purpose | Primary Package/Class | Status |
|--------|---------|-----------------------|--------|

## Complete Sub-Module List

| # | Module | Type/Domain | Packaging | Documentation |
|---|--------|-------------|-----------|---------------|
| 1 | `<module>` | <type> | `<jar/war/pom/etc.>` | [`overview.md`](./<module>/overview.md) |

## Implementation Pattern

Describe common structure, naming, source layout, and conventions shared by children.

```text
<typical child module structure>
```

## Dependency Matrix

```text
<aggregator dependency diagram>
```

## Related Documentation

- **Parent:** [`../index.md`](../index.md)
- **Architecture:** [`../../architecture.md`](../../architecture.md)
- **Conventions:** [`../../conventions.md`](../../conventions.md)
- **Domain Model:** [`../../domain-model.md`](../../domain-model.md)

## Documentation Status

- [ ] Directory structure verified
- [ ] Child module list verified
- [ ] Leaf module overviews generated
- [ ] Links verified

## Open Questions

List gaps or unverified assumptions.
````

## Leaf `overview.md` Format

Generate an `overview.md` for every leaf Maven module with this base structure:

````markdown
# <Module Name> <Module Type>

**Module:** `<artifactId or directory>`
**Purpose:** <one-sentence purpose from code>
**Package Root:** `<primary package root>`
**Packaging:** `<jar/war/pom/etc.>`
**Dependency Layer:** <layer if known>
**Depends On:** <important module dependencies>
**Depended By:** <known consumers>
**Version:** `<version if known>`
**Status:** <active/incomplete/deprecated/unknown>

---

## Overview

Explain what this module does in concrete terms.

## Key Inventory

Use the table that fits the module type:

| Name | Type | Purpose | Location |
|------|------|---------|----------|

## Package Structure

```text
<primary package or module tree>
```

## Dependencies

Document important Maven dependencies and internal module dependencies.

## Configuration

Document observed config files, environment variables, Spring properties, profiles, or runtime settings.

## Implementation Patterns

Document actual patterns used by the module.

## Error Handling

Document exceptions, fallback behavior, retries, response patterns, or logging.

## Testing Notes

Document observed tests, test framework, missing tests, or recommended verification commands.

## Related Documentation

- **Parent Index:** [`../index.md`](../index.md)
- **Architecture:** [`../../architecture.md`](../../architecture.md)
- **Conventions:** [`../../conventions.md`](../../conventions.md)

## Documentation Status

Summarize what is verified and what is incomplete.

## Open Questions

List unknowns.
````

## Type-Specific `overview.md` Sections

Add these sections when applicable.

### DataModel Modules

Include:

- Entity structure diagram
- Entity list table
- Core entity details
- Table/schema ownership
- JPA annotations and ID strategy
- Value objects
- Relationships

Suggested tables:

| Entity Name | Table/Collection | Schema | Key Fields | Purpose |
|-------------|------------------|--------|------------|---------|

### DAO / Repository Modules

Include:

- DAO/repository class table
- Managed entities
- Query patterns
- Transaction handling
- Session/entity manager usage
- Performance notes

Suggested tables:

| DAO/Repository | Manages | Implementation | Key Methods |
|----------------|---------|----------------|-------------|

### Service / Application Modules

Include:

- Runtime entry point
- Controllers/handlers
- API endpoints
- Business flows
- Service dependencies
- Deployment/run commands

Suggested tables:

| Endpoint | Method | Purpose | Request | Response |
|----------|--------|---------|---------|----------|

| Component | Purpose | Location |
|-----------|---------|----------|

### Library Modules

Include:

- Key classes and methods
- Public API surface
- Integration points
- Configuration
- Usage examples from the codebase

Suggested table:

| Class | Purpose | Key Methods | Status |
|-------|---------|-------------|--------|

### Connector Modules

Respect connector layer type:

- `Interface` - service contracts, method signatures, expected implementations
- `Payload` - request/response DTOs, serialization, validation
- `Datasource` - routing, transformation, DLPConfig/vendor selection, HTTP calls
- `Vendor` - external endpoints, auth, response parsing, vendor-specific errors

Suggested metadata:

```markdown
**Type:** Interface Layer | Payload Layer | Datasource Layer | Vendor Layer
**Purpose:** <purpose>
**Package:** `<package>`
```

### Scheduler / Job Modules

Include:

- Job classes
- Trigger configuration
- Schedules
- Batch inputs/outputs
- Retry and failure handling

### Validator Modules

Include:

- Annotation classes
- Validator implementations
- Supported fields/types
- Error messages
- Usage examples

### Non-Java Modules

Include:

- Runtime/language
- Entry points
- Config files
- Build/run commands
- Integration points with Maven or services

## Evidence And Accuracy Rules

Every major claim must be supported by one of:

- `pom.xml`
- Source file names and packages
- Annotations
- Configuration files
- Tests
- Existing project docs
- Database migration files

Do not fabricate:

- Endpoint paths
- Table names
- Method names
- Class names
- Counts
- Dependency relationships
- Runtime ports
- Config keys

If exact information is unavailable, write `Unknown` or add it to `Open Questions`.

## Link Rules

Use relative links from the generated file location.

Examples:

```markdown
[`overview.md`](./BRE/overview.md)
[`../index.md`](../index.md)
[`../../architecture.md`](../../architecture.md)
```

After generation, verify that links point to files that exist or clearly mark missing documentation.

## Quality Bar

Before finalizing, verify:

1. The documentation directory tree mirrors Maven modules and sub-modules.
2. Every aggregator directory has an `index.md`.
3. Every leaf module has an `overview.md`.
4. Counts in root and category indexes match discovered Maven modules.
5. Relative links are valid or missing docs are marked.
6. Overview files contain concrete codebase evidence, not generic descriptions.
7. Generated docs do not contradict architecture, conventions, or domain-model context.
8. Unknowns are marked clearly.
9. The Markdown remains model-agnostic and tool-neutral.

Now analyze `{{PROJECT_ROOT}}` and generate the module documentation for scope `{{SCOPE}}`.
