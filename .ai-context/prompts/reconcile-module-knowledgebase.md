# Prompt: Reconcile Maven Module Knowledgebase With Source Code

## Purpose

Reconcile the AI knowledgebase under:

- `.ai-context/context/modules`

with the actual source code and Maven module structure under:

- `{{PROJECT_ROOT}}`

The source code and Maven `pom.xml` files are the source of truth. The knowledgebase must be corrected when it is stale, incomplete, or inconsistent.

## Inputs

Project root: `{{PROJECT_ROOT}}`

Knowledgebase root: `.ai-context/context/modules`

Scope: `{{SCOPE}}`

Allowed scope values:

- `all`
- `category:<name>` such as `category:Services`
- `module:<relative-module-path>` such as `module:Services/BRE`

If scope is not provided, use `all`.

## Task

Analyze the Maven project and reconcile the module knowledgebase with the actual codebase.

Do not guess. If something cannot be verified from source, mark it as `Unverified` or add it to `Open Questions`.

## Source Discovery

Read and build an inventory from:

- Root `pom.xml`
- All child `pom.xml` files reachable through Maven `<modules>`
- Module `artifactId`, `groupId`, `version`, `packaging`
- Maven dependencies between modules
- `src/main/java`
- `src/main/resources`
- `src/test`
- Spring Boot entry points
- Controllers and request mappings
- Services and implementations
- DAOs/repositories
- JPA entities and table/schema annotations
- DTOs/VOs/payload classes
- Connector interfaces, datasource modules, payload modules, and vendor modules
- Configuration files and profiles
- Test files and test frameworks

## Knowledgebase Discovery

Read existing documentation from:

- `.ai-context/context/modules/index.md`
- `.ai-context/context/modules/**/index.md`
- `.ai-context/context/modules/**/overview.md`
- `.ai-context/context/architecture.md`
- `.ai-context/context/conventions.md`
- `.ai-context/context/domain-model.md`

## Reconciliation Rules

Compare source code against the knowledgebase.

Detect and fix or report:

1. Maven modules missing from `.ai-context/context/modules`
2. Documentation directories that do not map to real Maven modules
3. Missing `index.md` files for aggregator modules
4. Missing `overview.md` files for leaf modules
5. Incorrect module counts in index files
6. Incorrect Maven coordinates, packaging, Java version, or Spring Boot version
7. Incorrect dependency direction or dependency lists
8. Stale package roots
9. Classes, controllers, entities, DAOs, services, or config keys mentioned in docs but missing from source
10. Source classes, endpoints, entities, tables, or config files missing from docs
11. Broken relative links
12. Claims that are generic, speculative, or unsupported by source

## Update Rules

If file editing is available:

- Update the existing Markdown files in place.
- Create missing directories and missing docs only when supported by Maven/source evidence.
- Do not delete documentation unless explicitly instructed.
- For stale claims that cannot be safely corrected, move them to `Open Questions` or `Unverified`.
- Preserve the existing `index.md` and `overview.md` style.
- Keep docs model-agnostic and tool-neutral.

If file editing is not available:

- Produce a reconciliation report with:
  - `Missing Documentation`
  - `Stale Documentation`
  - `Incorrect Claims`
  - `Broken Links`
  - `Suggested File Updates`
  - `Open Questions`

## Required Output Format

When editing files, also provide this final summary:

```markdown
# Module Knowledgebase Reconciliation Summary

## Scope
<scope reconciled>

## Source Inventory
| Metric | Count |
|--------|-------|
| Maven modules discovered | <count> |
| Aggregator modules | <count> |
| Leaf modules | <count> |
| Knowledgebase module directories | <count> |

## Changes Made
| File | Change |
|------|--------|

## Issues Found
| Issue | Source Evidence | Resolution |
|-------|-----------------|------------|

## Remaining Open Questions
- <question or none>

## Verification
- Maven module tree parsed: yes/no
- Knowledgebase links checked: yes/no
- Counts reconciled: yes/no
```

## Quality Bar

Before finalizing, verify:

1. Maven module discovery is complete.
2. Documentation structure mirrors actual Maven module paths.
3. Root and category module counts match source.
4. Every factual claim is backed by source code, POMs, configs, tests, or existing context.
5. Broken or uncertain claims are not left as facts.
6. Relative links are valid.
7. Generated or updated Markdown remains usable by Claude, Codex, Cursor, Kiro, and other tools.

Now reconcile `.ai-context/context/modules` against the Maven source code in `{{PROJECT_ROOT}}`.
