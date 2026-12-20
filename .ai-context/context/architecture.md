# Community Service Architecture

## Project Identity

- **Purpose:** Multi-module community management platform for gated villa communities. Covers resident authentication, community profiles, finance, events, notifications, polls, marketplace, rewards, visitor management, emergency SOS, and reporting.
- **Framework/runtime:** Spring Boot 2.7.18, Java 8, servlet-based Spring MVC.
- **Build:** Maven; artifact `com.praveen:concession-service:1.0.0`.
- **Packaging:** Executable JAR via `spring-boot-maven-plugin`.
- **Persistence:** Spring Data JPA with H2 in-memory (Oracle-compatible mode); `ddl-auto: none` — schema managed separately.
- **API documentation:** SpringDoc OpenAPI (Swagger UI at `/concession-service/swagger-ui.html`).

## System Overview

The application is a single Spring Boot JAR that hosts all community feature modules under one classpath. Every HTTP request carries a `X-Tenant-Id` UUID header and a JWT Bearer token. A servlet filter (`TenantContextFilter`) extracts and stores the tenant ID per request thread. Spring Security validates the JWT via `JwtAuthenticationFilter`.

## Top-Level Structure

| Area | Path | Responsibility |
|------|------|----------------|
| Application entry | `com.praveen.community.CommunityServiceApplication` | Spring Boot bootstrap and `@EnableScheduling` |
| Auth | `com.praveen.community.auth` | JWT authentication, user accounts, refresh tokens |
| Community | `com.praveen.community.community` | Resident profiles, family members, villas |
| Finance | `com.praveen.community.finance` | Maintenance bills, contributions, payment gateway |
| Events | `com.praveen.community.event` | Community events, participation, expenses, images |
| Notifications | `com.praveen.community.notification` | Notices, push notifications, device tokens |
| Polls | `com.praveen.community.poll` | Community polls, options, votes |
| Complaints | `com.praveen.community.complaint` | Resident complaints and attachments |
| Marketplace | `com.praveen.community.marketplace` | Buy/sell listings, wishlist, vendor profiles |
| Rewards | `com.praveen.community.rewards` | Reward point ledger, catalog items, redemption |
| Visitor | `com.praveen.community.visitor` | Visitor passes and parcel tracking |
| Emergency | `com.praveen.community.emergency` | SOS requests |
| Reporting | `com.praveen.community.reporting` | Financial dashboard aggregation |
| Directory | `com.praveen.community.directory` | Service provider directory |
| Bulk | `com.praveen.community.bulk` | Bulk operations |
| Carpool | `com.praveen.community.carpool` | Carpool coordination |
| Tenant | `com.praveen.community.tenant` | Tenant context (ThreadLocal) and `TenantOwned` marker interface |
| Config | `com.praveen.community.config` | OpenAPI / security configuration |
| Exception | `com.praveen.community.exception` | Shared `ApiError` and `ResourceNotFoundException` |
| Controller (shared) | `com.praveen.community.controller` | `GlobalExceptionHandler` |

## Dependency Direction

```text
controller (per module) -> service (per module) -> repository -> entity
         |                      |
         +----> dto (per module)
                                |
                         tenant.TenantContext
                         exception.*
```

All modules follow the same layered pattern. Repositories do not depend on controllers or DTOs.

## Runtime Configuration

- **Port:** `7088`
- **Context path:** `/community`
- **Spring app name:** `COMMUNITY-SERVICE`
- **Datasource:** H2 in-memory (`jdbc:h2:mem:communitydb;MODE=Oracle`)
- **H2 Console:** enabled at `/community-service/h2-console`
- **Scheduling:** `@EnableScheduling` active on the application class
- **Cache refresh cron:** `community.cache.refresh-cron` = `0 */5 * * * *`

## Security

- **JWT:** HMAC secret from `security.jwt.secret` (env `JWT_SECRET`); expiry from `security.jwt.expiration-seconds` (env `JWT_EXPIRATION_SECONDS`, default 900).
- **Filter chain:** `JwtAuthenticationFilter` → Spring Security → `TenantContextFilter`.
- **Tenant isolation:** `X-Tenant-Id` header (UUID) required on every request; documented globally via `OpenApiConfig.tenantHeaderDocumentation()`.
- **API security scheme:** Bearer JWT (`bearerAuth`) declared in OpenAPI components.

## Cross-Cutting Concerns

- **Validation:** `@Valid` + JSR-303 (`javax.validation`) on all request bodies.
- **Error handling:** `GlobalExceptionHandler` (`@RestControllerAdvice`) → `ApiError` response: 404 for not-found, 401 for auth failure, 400 for validation/client errors, 500 for unexpected errors.
- **Tenant context:** `TenantContext` (ThreadLocal UUID) cleared after each request.
- **Multi-tenancy marker:** `TenantOwned` interface marks entities that carry a `tenantId` column.
- **SQL visibility:** `show-sql: true`, `format_sql: true`.
- **Actuator:** health and info endpoints exposed; liveness and readiness probes enabled.

## Build, Run, and Test

- Build/test: `mvn test`
- Run: `mvn spring-boot:run`
- Main class: `com.praveen.community.CommunityServiceApplication`
- Swagger UI: `http://localhost:7088/concession-service/swagger-ui.html`

## Architecture Guardrails

- Each feature module is self-contained; do not create cross-module service-to-service calls.
- Use constructor injection via Lombok `@RequiredArgsConstructor` with `final` fields.
- All persisted entities that belong to a community must implement `TenantOwned`.
- Repository queries must use named JPQL parameters; do not concatenate user input into queries.
- Do not modify `target/` output.
- Do not introduce a multi-module Maven build without an explicit decision.
- Do not add dependencies without justification against `pom.xml`.
