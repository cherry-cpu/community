# Prompt: Generate AI Tool Adapter Context Files

## Purpose

Use this prompt to create or regenerate tool-specific adapter files under:

- `.ai-context/adapters/`

Adapter files are thin entry points for AI coding tools. They should tell each tool which shared context files, workflows, prompts, and guardrails to load before doing project work.

The adapter files must remain portable, model-agnostic, and easy to copy or symlink into tool-specific locations when needed.

This prompt complements:

- `.ai-context/prompts/generate-ai-context.md`
- `.ai-context/prompts/generate-module-context.md`

## Repository Input

Project root: `{{PROJECT_ROOT}}`

Output root: `.ai-context/adapters`

Adapters to generate: `{{ADAPTERS}}`

Allowed adapter values:

- `all`
- `claude`
- `codex`
- `cursor`
- `kiro`

If `{{ADAPTERS}}` is not provided, generate `all`.

## Discovery Rules

Analyze the repository directly. Read:

- `.ai-context/context/architecture.md`
- `.ai-context/context/conventions.md`
- `.ai-context/context/domain-model.md`
- `.ai-context/context/modules/index.md` if present
- `.ai-context/workflows/spec-to-code.md` if present
- `.ai-context/prompts/*.md`
- Existing `.ai-context/adapters/**` files
- Project root docs such as `README.md`, `AGENTS.md`, `CLAUDE.md`, `.cursorrules`, or `.kiro/steering/*.md` if present

Use shared context files as the source of truth. Do not duplicate long architecture, domain, or module documentation inside adapter files.

If a referenced shared file does not exist, either omit it or list it under `Missing Shared Context` instead of linking to a nonexistent file.

## Adapter File Targets

Generate these files when requested:

| Adapter | Target File | Purpose |
|---------|-------------|---------|
| Claude Code | `.ai-context/adapters/claude/CLAUDE.md` | Claude Code project instructions |
| Codex / OpenAI Agents | `.ai-context/adapters/codex/AGENTS.md` | Codex/OpenAI agent project instructions |
| Cursor | `.ai-context/adapters/cursor/.cursorrules` | Cursor AI rules file |
| Kiro | `.ai-context/adapters/kiro/.kiro/steering/<project-slug>-context.md` | Kiro steering context |

Create parent directories as needed.

Keep `.gitkeep` files only if the directory would otherwise be empty. Do not remove existing `.gitkeep` files unless explicitly instructed.

## General Adapter Rules

Each adapter file must:

- Be short enough to load quickly as a tool entry point
- Reference shared `.ai-context` files instead of repeating them
- Use repository-root-relative paths such as `.ai-context/context/architecture.md`
- State that shared context reflects actual codebase conventions, not aspirational best practices
- State the required workflow before code/spec/test generation
- Include the main reusable prompt files
- Include concrete guardrails extracted from `architecture.md` and `conventions.md`
- Avoid model-specific language except the adapter name in the title and first sentence
- Avoid hidden assumptions about one vendor's capabilities
- Avoid tool commands that may not exist in every environment

## Common Adapter Structure

Use this structure for every adapter, changing only the title and first sentence for the target tool:

````markdown
# <Project Name> - AI Development Context (<Adapter Name>)

This file is the entry point for <Adapter Name> when working on the `<repository-name>` project. Read all referenced files before generating any code, spec, test, or documentation.

## Context Files

Load these files first. They describe the actual codebase, not aspirational patterns.

- `.ai-context/context/architecture.md` - architecture, module structure, dependency direction, integration patterns
- `.ai-context/context/conventions.md` - coding conventions, package naming, response/error/configuration patterns
- `.ai-context/context/domain-model.md` - business entities, relationships, state lifecycles
- `.ai-context/context/modules/index.md` - Maven module navigation and module-level documentation, if present

## SDLC Workflow

All feature work follows the workflow defined in:

- `.ai-context/workflows/spec-to-code.md`

Do not generate implementation code before the spec gate is approved. Do not generate tests before the code gate is approved, unless the workflow explicitly says otherwise.

## Prompts For Each Step

Use the appropriate prompt file for each stage:

- Spec generation: `.ai-context/prompts/generate-spec.md`
- Story breakdown: `.ai-context/prompts/generate-stories.md`
- Code generation: `.ai-context/prompts/generate-code.md`
- Test generation: `.ai-context/prompts/generate-tests.md`
- Core AI context generation: `.ai-context/prompts/generate-ai-context.md`
- Maven module context generation: `.ai-context/prompts/generate-module-context.md`
- Adapter context generation: `.ai-context/prompts/generate-adapter-context.md`

## Guardrails

Do not violate these rules. They are required for generated work to match the repository.

1. Follow `.ai-context/context/conventions.md` exactly. If a prompt conflicts with conventions, conventions win.
2. Follow dependency direction and module boundaries from `.ai-context/context/architecture.md`.
3. Place new files in the module specified by the module placement rules.
4. Do not introduce dependencies unless explicitly approved and already compatible with the build.
5. Use the repository's observed dependency injection, persistence, timestamp, response, logging, and error-handling patterns.
6. Use domain reference-data patterns from `.ai-context/context/domain-model.md`.
7. Do not hardcode schema names, config keys, routes, statuses, or business constants if the project has constants/configuration for them.
8. Treat business errors and system errors according to existing response and exception patterns.
9. Create or update ADRs in `.ai-context/context/decisions/` for significant architectural decisions, if that convention exists.
10. If required information is missing, ask or mark it as an open question instead of guessing.

## Missing Shared Context

List any expected shared context files that were not found.
````

## Adapter-Specific Rules

### Claude Code

Target: `.ai-context/adapters/claude/CLAUDE.md`

Title adapter name: `Claude Code`

First sentence:

```markdown
This file is the entry point for Claude Code when working on the `<repository-name>` project.
```

### Codex / OpenAI Agents

Target: `.ai-context/adapters/codex/AGENTS.md`

Title adapter name: `Codex / OpenAI Agents`

First sentence:

```markdown
This file is the entry point for OpenAI Codex or any OpenAI-compatible agent when working on the `<repository-name>` project.
```

### Cursor

Target: `.ai-context/adapters/cursor/.cursorrules`

Title adapter name: `Cursor`

First sentence:

```markdown
This file is the entry point for Cursor IDE AI features when working on the `<repository-name>` project.
```

Keep the file Markdown-compatible, even though the filename has no `.md` extension.

### Kiro

Target: `.ai-context/adapters/kiro/.kiro/steering/<project-slug>-context.md`

Title adapter name: `Kiro`

First sentence:

```markdown
This file is the entry point for Kiro AI when working on the `<repository-name>` project.
```

Use a lowercase project slug for the filename. Examples:

| Project Name | Kiro File |
|--------------|-----------|
| Digital Lending Platform | `.ai-context/adapters/kiro/.kiro/steering/digital-lending-platform-context.md` |
| DLP | `.ai-context/adapters/kiro/.kiro/steering/dlp-context.md` |
| My Service | `.ai-context/adapters/kiro/.kiro/steering/my-service-context.md` |

If an existing Kiro steering filename is present, preserve that filename.

## Guardrail Extraction Rules

Build the guardrail list from actual shared context.

Prefer guardrails about:

- Code generation precedence
- Module boundaries
- Dependency restrictions
- File placement
- Domain model invariants
- API/response/error conventions
- Persistence conventions
- Configuration and feature flags
- Security-sensitive handling
- ADR or decision-record requirements

Keep the guardrail list to 8-12 items. It must be concrete enough to prevent common AI-generated code mistakes.

## Output Rules

If file editing is available, create or update the requested adapter files directly.

If file editing is not available, output one section per target file using this header:

```markdown
## `<target-file-path>`
```

Then provide the full file content in a fenced Markdown block.

## Quality Bar

Before finalizing, verify:

1. Every requested adapter file exists.
2. Adapter files point to existing shared context files or list missing files explicitly.
3. The four adapters are consistent in content.
4. Only adapter-specific title, first sentence, and target path differ unless the tool requires a specific format.
5. Paths are repository-root-relative.
6. Guardrails are grounded in actual project context.
7. The files are short entry points, not duplicated full documentation.
8. Markdown is portable and tool-neutral.

Now analyze `{{PROJECT_ROOT}}` and generate adapter context files for `{{ADAPTERS}}`.
