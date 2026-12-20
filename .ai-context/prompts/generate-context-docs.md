# Prompt: Generate Context Documentation

Generates four context files for this Maven Spring Boot Java project:
`architecture.md`, `domain-model.md`, `conventions.md`, `glossary.md`

---

## Step 1 — Read the following files before writing anything

From the project at `{{PROJECT_ROOT}}`:

1. `pom.xml` (root) — groupId, artifactId, version, Java version, packaging, and dependencies
2. Any child `pom.xml` files if the root declares Maven modules
3. Every Java file under any `src/main/java/` directory — packages, class names, annotations, patterns
4. Every file in any `src/main/resources/` directory — application.properties, application.yml, profiles
5. `guardrails/guardrails.md` if it exists — for enforced rules to incorporate into conventions

Do not generate output until all of the above have been read.

---

## Step 2 — Apply these writing rules to all four files

- Write only facts derivable from the source files. Do not invent classes, packages, or configuration.
- If a module has no Java sources, state "no sources yet" — do not invent package names or classes.
- Use bullet lists for rules and standards. Use tables only for naming conventions and glossary entries.
- Keep each file as concise as the content allows. Prefer one line per point.
- Use HTML comments (`<!-- ... -->`) as placeholders where content is expected but does not yet exist.
- All four files are plain Markdown — no YAML frontmatter, no tool-specific directives.

---

## Step 3 — Generate each file using the exact template below

---

### Output File 1: `context/architecture.md`

```markdown
# Architecture

## System Overview

<One line: framework name, Java version, and any key runtime model (e.g. reactive, servlet).>

## Module Responsibilities

- **<module-name>** — <one-line description>. <Depends on: x, y | No internal dependencies.>
- **<module-name>** — <one-line description>. <Depends on: x, y | No internal dependencies.>
<!-- Repeat for each module -->

## Dependency Graph

```
<leaf-module-1> (<role>)
    ^
    |
<leaf-module-2> (<role>)
    ^
    |
<mid-tier-module> (<role>) -----> depends on: <leaf-module-1>, <leaf-module-2>
    ^
    |
<top-tier-module> (<role>) --> depends on: <leaf-module-1>, <mid-tier-module>, <leaf-module-2>
```

## Layering Rules

- Dependencies flow downward only — no circular dependencies allowed.
- <leaf modules are named> are leaf modules — they depend on nothing internal.
- <mid-tier module> accesses persistence and uses entities from <leaf module>.
- <top-tier module> orchestrates business logic using <mid-tier> for data access and <leaf> for entities.
- Cross-module communication should go through well-defined interfaces, not direct class references where possible.

## Build

- **Parent POM** at root declares all modules and manages dependency versions via `<dependencyManagement>`.
- **Packaging:** Parent modules are `pom`; executable modules are `jar`.
- **Build order** is determined by Maven reactor based on dependency graph.
- **GroupId:** `<groupId from root pom>`
- **Version:** `<version>` (all modules share parent version via `${project.version}`)
```

---

### Output File 2: `context/domain-model.md`

```markdown
# Domain Model

## Overview

This document defines the bounded contexts, entities, and relationships for the <Project Name> project. Update this file as new entities are introduced.

## Module Ownership

| Module | Owns |
|--------|------|
| <module> | <what it owns — e.g. All entity classes, DTOs, value objects> |
| <module> | <what it owns — e.g. Shared utilities (no domain objects)> |
| <module> | <what it owns — e.g. Repository interfaces and implementations> |
| <module> | <what it owns — e.g. Service-layer business logic> |

## Entities

<!-- Add entities as they are created. Example format below: -->

### Entity Template

```
### EntityName (package: entity)
- **id** — Long, primary key
- **name** — String, required
- **status** — Enum (ACTIVE, INACTIVE)
- **createdAt** — LocalDateTime
- **updatedAt** — LocalDateTime

Relationships:
- Has many: RelatedEntity
- Belongs to: ParentEntity
```

## Enums

<!-- Add enums as they are created. -->

## DTOs

<!-- Add DTOs as they are created. Example: -->
<!-- - **CreateEntityRequest** — name, status -->
<!-- - **EntityResponse** — id, name, status, createdAt -->

## Relationships

<!-- Document cross-entity relationships here as the domain grows. -->
```

---

### Output File 3: `context/conventions.md`

```markdown
# Coding Conventions

## Java Standards

- Java <version> — use features available in the configured Java version.
- Constructor injection only — never use `@Autowired` on fields.
- All public APIs must have Javadoc.
- Prefer immutability — use `final` fields and unmodifiable collections where possible.

## Package Structure

```
<groupId>.<layer>
```

Examples:
<!-- Fill with actual packages observed in the source. If none exist yet, use the pattern: -->
- `<groupId>.entity.ExampleEntity`
- `<groupId>.repository.ExampleRepository`
- `<groupId>.service.ExampleService`
- `<groupId>.controller.ExampleController`

## Naming Conventions

| Type | Pattern | Example |
|------|---------|---------|
| Services | `*Service` | `PaymentService` |
| Repositories / DAOs | `*Repository` or `*Dao` | `UserRepository` |
| DTOs (request) | `*Request` | `CreateUserRequest` |
| DTOs (response) | `*Response` | `UserResponse` |
| Entities | Plain noun | `User`, `Payment` |
| Exceptions | `*Exception` | `EntityNotFoundException` |
| Utilities | `*Util` or `*Helper` | `DateUtil`, `StringHelper` |
| Constants | `*Constants` | `AppConstants` |
<!-- Add or replace rows based on actual class names observed in the source -->

## Testing

- Unit tests: suffix `*Test` (e.g., `UserServiceTest`)
- Integration tests: suffix `*IT` (e.g., `UserRepositoryIT`)
- Use JUnit 5 for all tests.
- Use AssertJ for assertions, Mockito for mocking.
- Test methods should follow: `should_ExpectedBehavior_When_Condition` naming.

## Code Style

- Max line length: 120 characters.
- Use `var` for local variables only when the type is obvious from context.
- Prefer method references over lambdas when the lambda body is a single method call.
- No wildcard imports (`import java.util.*`).
- Order imports: java/javax, then third-party, then project — each group separated by blank line.

## Maven

- Never add dependencies directly to child modules if they can be managed in the parent `<dependencyManagement>`.
- All dependency versions must be declared as properties in the parent POM.
- Do not add dependencies not already in `pom.xml` without explicit justification.
```

---

### Output File 4: `context/glossary.md`

```markdown
# Glossary

Project-specific terminology for <Project Name>.

## Project Terms

| Term | Definition |
|------|-----------|
<!-- Fill from module names and project-specific concepts found in source -->
| **<ModuleName>** | <one-line definition> |
| **Parent POM** | The root `pom.xml` that declares all modules and manages shared dependency versions. |
| **Reactor** | Maven's mechanism for determining module build order based on inter-module dependencies. |
| **dependencyManagement** | Parent POM section that centralizes dependency version declarations without adding them to the classpath. |

## Technical Terms

| Term | Definition |
|------|-----------|
| **DTO** | Data Transfer Object — a plain object used to transfer data between layers or modules. |
| **DAO** | Data Access Object — encapsulates database access logic. |
| **ADR** | Architecture Decision Record — a document capturing an important architectural decision and its rationale. |
| **BDD** | Behaviour-Driven Development — writing acceptance criteria in Given/When/Then format. |
| **Spec** | A feature specification document that drives implementation through the spec-to-code workflow. |
<!-- Add project-specific technical terms as needed -->

## Acronyms

| Acronym | Expansion |
|---------|-----------|
| POM | Project Object Model (Maven configuration file) |
| JPA | Java Persistence API |
| JDBC | Java Database Connectivity |
| REST | Representational State Transfer |
<!-- Add project-specific acronyms as needed -->
```

---

## Step 4 — Save the files

Write each output to:
- `{{PROJECT_ROOT}}/context/architecture.md`
- `{{PROJECT_ROOT}}/context/domain-model.md`
- `{{PROJECT_ROOT}}/context/conventions.md`
- `{{PROJECT_ROOT}}/context/glossary.md`

If any of these files already exist, overwrite them.

---

## Step 5 — After writing, report

State which files were written, and note any gaps where source content was absent and HTML comment placeholders were used instead.

---

## Usage

Replace `{{PROJECT_ROOT}}` with the path to the `context/` directory's parent. For this project:

```
{{PROJECT_ROOT}} = .ai-context
```
