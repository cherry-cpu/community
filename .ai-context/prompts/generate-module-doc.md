# Prompt: Generate Module Documentation

## Context to load before running

- guardrails/guardrails.md
- context/modules/{{MODULE_PATH}}/ (the target directory for this module)

## Instructions

You are documenting the single Maven application module `com.praveen:concession-service`.

Given the module path below, generate a complete `module.md` for that module by:

1. Reading `{{MODULE_PATH}}/pom.xml` — extract: artifactId, packaging (pom/jar), declared dependencies, submodule list (if parent)
2. Scanning `{{MODULE_PATH}}/src/main/java/` — identify the root Java package and list all top-level classes with their role
3. Scanning `{{MODULE_PATH}}/src/test/java/` — list test classes
4. Applying the dependency rules from `guardrails/guardrails.md` — state what this module can and cannot import

Rules:
- Do NOT invent classes, dependencies, or packages that do not exist in the source tree.
- If `src/main/java/` is empty or absent, mark Status as **Placeholder** and omit the Key Classes section.
- If the module has `<modules>` entries in its `pom.xml`, include a Submodules table and link each submodule to its own `module.md`.
- Dependency rules must exactly match `guardrails/guardrails.md` — do not deviate.
- Use Java package notation for the package (e.g. `com.praveen.community.service`), not the file path.

## Output format

Save as: `context/modules/{{MODULE_PATH}}/module.md`

```markdown
# Module: <artifactId>

## Identity

| Property | Value |
|----------|-------|
| artifactId | <artifactId> |
| groupId | com.praveen |
| packaging | <pom or jar> |
| Java package | <root package or "N/A — no sources yet"> |
| Status | <Placeholder or Active> |

## Purpose

<One paragraph: what this module owns, its role in the architecture, and when code belongs here.>

## Submodules

<Table of child modules with links — parent modules only. Omit section for leaf modules.>

| Submodule | ArtifactId | Role |
|-----------|-----------|------|
| [<name>](<name>/module.md) | <artifactId> | <one-line role> |

## Dependencies

- **Can import from:** <list from guardrails>
- **Must NOT import from:** <list from guardrails>

**Maven dependencies declared in pom.xml:**
- <dependency 1>
- <dependency 2>

## Key Classes

<Leaf modules only. Omit section for placeholder or parent modules.>

| Class | Package | Role |
|-------|---------|------|
| `<ClassName>` | `<package>` | <one-line role> |

## Directory Structure

<Source tree snippet — main and test packages only.>

## Current Status

<What exists now (classes, tests, config) vs. what is planned or pending.>
```

## Module path

{{MODULE_PATH}}
