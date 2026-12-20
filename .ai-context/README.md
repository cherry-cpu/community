# Community Service AI Context

Model-agnostic AI knowledgebase for the `concession-service` Spring Boot project (Villa Community Management Platform).

## Structure

| Folder | Purpose | Tool-specific? |
|--------|---------|----------------|
| `context/` | Universal ground truth (architecture, conventions, domain model, glossary, module docs) | No |
| `specs/` | Feature specifications at all stages | No |
| `workflow/` | Process documentation (spec-to-code) | No |
| `prompts/` | Reusable prompt templates | No |
| `adapters/` | Thin wrappers per AI tool | Yes (minimal) |
| `guardrails/` | Hard constraints for code generation | No |

## Key Principle

The knowledgebase is the single source of truth. Every AI tool is just a thin consumer of it.

## Target Project

- **Project:** concession-service (Community Management Platform)
- **Purpose:** Multi-module backend for gated villa community management — auth, profiles, finance, events, notifications, polls, marketplace, rewards, visitor management, complaints, emergency SOS, and reporting.
- **Java:** 8
- **Framework:** Spring Boot 2.7.18
- **Packaging:** Single executable JAR
- **GroupId:** com.praveen
- **ArtifactId:** concession-service
- **Base package:** com.praveen.community
- **Main class:** `com.praveen.community.CommunityServiceApplication`
- **Port:** 7088 | **Context path:** `/concession-service`

The files in `context/` are reconciled from the Maven build, Java sources, SQL scripts, configuration, and tests. Source code and `pom.xml` remain the source of truth.
