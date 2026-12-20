# Glossary

## Project Terms

| Term | Definition |
|------|------------|
| **Community** | A gated villa residential community managed as a single tenant. |
| **Tenant** | A UUID-identified community instance. All data is scoped to a tenant. |
| **Villa** | A residential unit (house/flat) within a community. |
| **Resident** | A person (family member) registered under a villa. |
| **Maintenance bill** | A periodic financial charge raised against a villa by the community admin. |
| **Contribution** | A payment made by a resident against a maintenance bill. |
| **Notice** | An admin-published announcement broadcast to all residents of a community. |
| **Notification** | A targeted push message sent to a specific resident's device. |
| **Poll** | A community vote with one or more options; each resident may vote once. |
| **Complaint** | A resident-submitted issue or grievance with lifecycle statuses. |
| **Marketplace listing** | A buy/sell offer posted by a resident within the community marketplace. |
| **Reward point** | A unit of the community loyalty scheme; earned and redeemed by residents. |
| **Visitor pass** | A pre-approved or active entry record for a guest visiting a villa. |
| **Parcel** | A delivery item logged at the gate and tracked until resident collection. |
| **SOS request** | An emergency distress signal raised by a resident. |
| **Service provider** | An external professional (plumber, electrician, etc.) listed in the directory. |
| **Business date** | Date used for effective-date checks on time-bound data. |

## Technical Terms

| Term | Definition |
|------|------------|
| **DTO** | Data Transfer Object — request/response payloads used at API and service boundaries. |
| **JPA** | Java Persistence API — used to map entities to relational tables. |
| **JPQL** | Java Persistence Query Language — used in repository `@Query` annotations. |
| **Spring Data repository** | Interface abstraction for persistence; extends `JpaRepository`. |
| **TenantOwned** | Marker interface requiring entities to expose `getTenantId()` / `setTenantId()`. |
| **TenantContext** | ThreadLocal holder for the current request's tenant UUID. |
| **ApiError** | Standardised JSON error response shape (timestamp, status, code, message, path). |

## Acronyms

| Acronym | Expansion |
|---------|-----------|
| API | Application Programming Interface |
| H2 | Embedded Java SQL database used in the development/test runtime |
| JPA | Java Persistence API |
| JWT | JSON Web Token |
| MVC | Model-View-Controller |
| SOS | Save Our Souls (emergency signal) |
| SQL | Structured Query Language |
| UUID | Universally Unique Identifier |
