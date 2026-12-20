# API Contract

The service exposes an OpenAPI 3 contract generated from the Spring controllers.

## Endpoints

With the default profile:

- Swagger UI: `http://localhost:7088/concession-service/swagger-ui.html`
- Wireframe gallery: `http://localhost:7088/concession-service/wireframes.html`
- OpenAPI JSON: `http://localhost:7088/concession-service/v3/api-docs`
- Health: `http://localhost:7088/concession-service/actuator/health`

With Docker:

- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- Wireframe gallery: `http://localhost:8080/api/wireframes.html`
- OpenAPI JSON: `http://localhost:8080/api/v3/api-docs`
- Health: `http://localhost:8080/api/actuator/health`

## Request requirements

Authenticated requests send:

```http
Authorization: Bearer <JWT>
X-Tenant-Id: <tenant UUID>
Content-Type: application/json
```

`X-Tenant-Id` is mandatory on every API request, including authentication requests. The tenant in the header must match the tenant claim in the JWT. Missing or malformed tenant IDs return `400`. Static dashboard assets, Swagger/OpenAPI, and Actuator health probes do not require the header.

Authentication endpoints are under `/api/auth`. Payment callbacks are intentionally unauthenticated and must be verified by the payment gateway adapter before production use.

## Authorization

| Role | Typical access |
|---|---|
| `RESIDENT` | Own profile, resident operations, payments, participation, rewards redemption |
| `SECURITY` | Visitor validation and security operations |
| `COMMUNITY_ADMIN` | Community moderation, approvals, rewards awarding, financial reports |
| `SUPER_ADMIN` | Platform administration and community administration |
| `TENANT` | Tenant-scoped account access |

Unauthorized requests return `401`; authenticated users without the required role return `403`.

## Error envelope

Application errors use:

```json
{
  "timestamp": "2026-09-27T12:00:00Z",
  "status": 400,
  "code": "INVALID_REQUEST",
  "message": "Invalid request",
  "path": "/api/rewards/redeem"
}
```

Validation errors use `VALIDATION_FAILED`; missing resources use `RESOURCE_NOT_FOUND`. Payment and redemption operations must supply their documented idempotency keys. Replaying a supported idempotent operation returns the original result rather than creating a second record.

## Contract boundaries

The current release uses bounded list responses rather than cursor pagination. Endpoints that may grow without bound must add explicit pagination before production scale-up; this limitation is tracked for the API hardening release.

Binary uploads are represented by validated metadata and storage keys. The API does not expose a local file-storage contract.
