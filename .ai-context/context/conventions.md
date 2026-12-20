# Community Service Coding Conventions

This file describes conventions observed in the repository and overrides generic generation guidance when they conflict.

## Naming and Placement

| Concern | Pattern | Example |
|---------|---------|---------|
| Base package | `com.praveen.community` | — |
| Feature module | `com.praveen.community.<module>` | `com.praveen.community.finance` |
| Controllers | `*Controller` | `FinanceController`, `PollController` |
| Services | `*Service` (flat, no `Impl` split needed for simple modules) | `FinanceService`, `PollService` |
| Repositories | `*Repository` | `MaintenanceBillRepository` |
| Entities | Domain noun, no suffix | `MaintenanceBill`, `VisitorPass` |
| DTOs | Descriptive with `Request` / `Response` / `Dto` suffix | `BillCreateRequest`, `PaymentResponse` |
| Enums | Domain noun or type | `PaymentStatus`, `ListingStatus`, `UserRole` |
| Exceptions | `*Exception` | `AuthenticationException`, `ResourceNotFoundException` |

Java code lives under `src/main/java/com/praveen/concession`. Tests live under the matching path in `src/test/java`. Resources live under `src/main/resources`.

Each feature module is **self-contained**: controller, service, repository, entity, DTO, and any enums live inside `com.praveen.community.<module>`. Cross-module shared types live in `exception`, `tenant`, `config`, and `controller` (global handler only).

## Dependency Injection and Object Construction

- Use Lombok `@RequiredArgsConstructor` with `final` field injection on controllers and services.
- Do **not** use `@Autowired` field injection.
- DTOs and entities use `@Getter` and `@Setter` (or `@Data` for simple DTOs).
- Entities that need all-args construction also use `@AllArgsConstructor`.

## Persistence

- Entities use JPA annotations with explicit uppercase `@Table` and `@Column` names.
- IDs use `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
- Relationships default to `FetchType.LAZY`.
- Repository queries use `@Query` with named JPQL parameters (`@Param`); never concatenate user input.
- Monetary values: `BigDecimal`. Dates: `LocalDate`. Timestamps: `LocalDateTime`. Tenant IDs: `UUID`.
- Entities owned by a tenant must implement `TenantOwned` and include a `tenantId UUID` column.

## Multi-Tenancy

- `TenantContextFilter` reads `X-Tenant-Id` from the request header and calls `TenantContext.setTenantId()`.
- `TenantContext.requireTenantId()` must be called inside service methods that need the tenant ID — never pass it as a method parameter from the controller.
- `TenantContext.clear()` is called by the filter in a `finally` block after the response.

## Security

- All endpoints are protected by JWT Bearer auth via `JwtAuthenticationFilter`.
- The JWT secret is externalised via env `JWT_SECRET`; never hardcode secrets.
- Do not expose raw exception messages or stack traces in API responses.
- Validate all inbound data at the controller boundary using `@Valid`.

## API Style

- Controllers annotated with `@RestController` and `@RequestMapping("/api/<module>")`.
- Use `@Valid @RequestBody` on mutation endpoints.
- Use `ResponseEntity<T>` for explicit HTTP status control (201 on create, 204 on no-content operations).
- All endpoints globally require `X-Tenant-Id` header (documented via `OpenApiConfig`).
- Error responses use `ApiError` (timestamp, status, code, message, path).

## Configuration

- All configuration in `src/main/resources/application.yml`.
- Active keys: `server.port` (7088), `server.servlet.context-path` (/concession-service), `spring.datasource.*`, `spring.jpa.*`, `spring.h2.console.enabled`, `security.jwt.*`, `management.*`, `springdoc.*`.
- The `concession.cache.refresh-cron` key is a leftover from the removed concession module and should be removed or repurposed.

## Testing

- Tests under `src/test/java` using Spring Boot Test + JUnit 5 + Mockito.
- Follow the existing controller slice (`@WebMvcTest`) and service unit test (`@ExtendWith(MockitoExtension.class)`) patterns.
- Do not add secrets or real PII to test fixtures.

## Generated Code Guardrails

- Do not introduce a multi-module Maven build unless the pom is intentionally changed.
- Do not add a controller endpoint without an explicit API contract discussion.
- Do not add Maven dependencies without justification.
- Do not modify `target/` output.
- Do not add cross-module service-to-service calls; each module is independent.
