---
title: Villa Community Management Super App
status: approved
version: 0.1
owner: Product and Engineering
---

# Villa Community Management Super App

## Summary

Build a multi-tenant community management platform for villa communities, beginning with a 100-villa community. Residents and administrators use Flutter mobile applications, while administrators use a web dashboard. Spring Boot Java 8 REST services provide authentication, resident/community operations, payments, notifications, collaboration, reporting, and SaaS tenant isolation.

The initial release must establish a secure, production-ready foundation and deliver the highest-value community workflows: authentication and resident management, bulk buying, events and contributions, notices, maintenance, visitors, complaints, marketplace, vendors, notifications, and financial reporting. Remaining collaboration, rewards, car pooling, parcel, emergency, and AI savings capabilities are included in the product roadmap and must use the same tenant-aware platform contracts.

## Affected Components

| Component | Responsibility |
|-----------|----------------|
| Flutter resident app | Responsive Material 3 mobile experience, BLoC state management, dark/light themes, Firebase push notifications |
| Admin web dashboard | Community administration, moderation, financial and operational reporting |
| Spring Boot API | Java 8 REST APIs, Spring Security, JWT, validation, business workflows |
| MySQL persistence | Tenant-aware relational storage and migrations/scripts |
| Redis | Cache, rate-limit counters, and short-lived workflow data |
| Firebase integration | Push notification delivery and device-token management |
| OpenAPI | Versioned API contract and Swagger UI |
| Docker/CI-CD | Reproducible local and deployment environments |

## Tenancy And Roles

- Every business record must be associated with a community tenant.
- A user may belong to one or more communities in future; the first release may restrict a user to one active community only if documented as a temporary constraint.
- Super Admin manages platform-wide and community administration according to explicit permission scopes.
- Villa Owner/Resident can manage their profile/family, participate in community activities, pay dues/contributions, and create or consume marketplace content.
- Tenant accounts must be mapped to a villa and have permissions distinct from owners.
- Authorization must be enforced server-side using roles and permissions; client-side visibility is not a security control.

## Functional Scope

### Release 1: Secure Community Foundation

1. Authentication and user management: mobile OTP and email login, JWT access/refresh tokens, forgot/change password, profile, family members, villa mapping, tenant management, device tokens.
2. Community administration: communities, villas, residents, roles, permissions, moderation, audit logs.
3. Notice board and smart notifications: announcements, water/security/maintenance/electricity/emergency notices, Firebase push delivery, read state.
4. Maintenance and contributions: monthly bills, water/electricity charges, penalties, fixed/custom contributions, UPI/QR payment intent integration boundary, payment status, reminders, receipts.
5. Visitor and parcel operations: visitor passes, QR entry, guest approval, delivery/package status, history.
6. Complaint management: category, description, photos, ticket status, assignment, SLA timestamps, updates, closure.

### Release 2: Community Commerce And Activities

1. Bulk buying: purchase request, category, images, deadline, delivery date, vendor/discount details, interested quantities, per-villa totals, payment status, savings.
2. Events: creation, budget, images, contributions, attendance, volunteers, expenses, event chat.
3. Vendor directory and quotations: registration, categories, contacts, ratings, quotation upload, comparison.
4. Marketplace: listings, images, search, wishlist, buyer/seller chat, ratings and reviews.
5. Polls and surveys: authenticated voting, anonymous option, result dashboard, one-vote enforcement.

### Release 3: Engagement And Intelligence

1. Community and private chat, purchase discussion, event chat, admin broadcast.
2. Car pooling, service directory, emergency SOS and configured emergency contacts.
3. Rewards points, earning rules, redemption catalog, balance and audit.
4. AI savings dashboard: monthly savings, bulk-purchase savings, event/community spending trends, most-purchased items.
5. Society financial dashboard: income, expenses, outstanding dues, collections, event financial reports.

## Domain Objects

Core tables/entities are:

`Community`, `User`, `Role`, `Permission`, `Villa`, `FamilyMember`, `BulkPurchase`, `BulkPurchaseItem`, `PurchaseOrder`, `Payment`, `Event`, `EventContribution`, `Vendor`, `VendorQuote`, `MarketplaceItem`, `Chat`, `Message`, `Notification`, `Visitor`, `Complaint`, `Poll`, `Vote`, `MaintenanceBill`, `RewardPoint`, and `AuditLog`.

Additional supporting objects are expected for tenant membership, refresh tokens, device tokens, media metadata, payment-provider references, SLA history, attendance, volunteer assignments, expenses, parcel records, emergency contacts, wishlist entries, ratings, and report snapshots. Exact normalization and ownership must be confirmed during schema design.

## Primary Workflows

### Authentication

**Given** a registered user requests OTP or email authentication  
**When** the credentials are verified  
**Then** the API returns short-lived JWT access and refresh tokens with tenant, user, role, and permission context, records the authentication audit event, and never stores a raw password or OTP.

### Bulk Purchase

**Given** an authorized resident creates a purchase request  
**When** the request is published before its deadline  
**Then** eligible residents can select quantities, the system calculates total quantity, total amount, per-villa amount, and savings, and each participant can confirm and pay.

**Given** participants submit quantities  
**When** the purchase is recalculated  
**Then** totals are deterministic, currency calculations use decimal arithmetic, and changes after the deadline are rejected or require an administrator override recorded in the audit log.

### Event And Contribution

**Given** an authorized resident or administrator creates an event with a budget  
**When** contributions and expenses are recorded  
**Then** the event displays target, collected, pending, spent, and remaining amounts, with contributor/payment audit history.

### Maintenance

**Given** a bill is generated for a villa and billing period  
**When** the resident views or pays it  
**Then** the API shows principal charges, penalties, total due, payment status, receipt reference, and outstanding balance without exposing another villa's data.

### Visitor

**Given** a resident creates a visitor pass  
**When** security scans the QR code  
**Then** the API validates tenant, villa, validity window, revocation, and usage state before allowing entry and records the scan audit event.

### Complaint

**Given** an authenticated resident submits a complaint with a supported category  
**When** the complaint is accepted  
**Then** it receives a ticket number, status, SLA deadline, attachment metadata, and notification events; unauthorized users cannot modify it.

### Marketplace

**Given** a resident publishes a listing  
**When** another resident searches and contacts the seller  
**Then** tenant-scoped search, media metadata, chat authorization, wishlist, and rating rules are enforced.

## Non-Functional Requirements

- Java 8 and Spring Boot 2.x compatible implementation built with Maven.
- Flutter latest stable at implementation time, BLoC state management, Material Design 3, responsive layouts, and dark/light themes.
- MySQL as the production relational database; schema migrations must be repeatable and tenant keys/indexes must be explicit.
- Redis must support cache invalidation and rate limiting without being the source of truth for financial or audit data.
- Spring Security with BCrypt password hashing, JWT rotation/revocation strategy, RBAC/permission checks, secure headers, input validation, parameterized queries, output encoding, and CSRF policy appropriate to bearer-token APIs.
- API rate limiting must be tenant/user/IP aware and return a documented 429 response.
- OpenAPI documentation must cover authentication, tenant context, authorization failures, validation errors, pagination, idempotency, and payment states.
- Audit logs must capture security-sensitive and financial state changes without passwords, tokens, OTPs, or unnecessary PII.
- File uploads require type/size validation, malware-scanning integration boundary, private storage, authorization checks, and metadata-only database records.
- Docker Compose must support local API, MySQL, Redis, and documented Firebase/payment mocks or emulators.
- CI/CD must run formatting/static checks, unit tests, integration tests, security/dependency checks, build images, and publish deployment artifacts.
- APIs must be versioned and support pagination, filtering, sorting, idempotency for payment/contribution operations, and consistent error envelopes.

## Data And API Constraints

- All write operations must validate the active tenant and authorization context.
- Financial amounts must use `BigDecimal`/decimal database types; no floating-point money calculations.
- Payment callbacks must be authenticated, idempotent, replay-resistant, and persist provider references.
- User, villa, family, visitor, complaint, and payment data are sensitive; responses must expose only fields required by the caller.
- Community deletion, user deletion, and financial record retention require an explicit retention policy and must not silently destroy audit history.

## Deliverables

1. Flutter resident mobile application.
2. Spring Boot Java 8 REST API.
3. Admin web dashboard.
4. MySQL schema/migrations and seed data for non-sensitive reference values.
5. OpenAPI/Swagger documentation.
6. Docker and local development setup.
7. Unit and integration test suites.
8. CI/CD pipeline configuration.
9. Production deployment and operations guide.

## Out Of Scope For Gate 1 Approval

- Selecting a specific payment gateway, OTP provider, Firebase project, cloud provider, object storage, or web frontend framework.
- Final visual branding, logo, copy, localization languages, and accessibility conformance level.
- Autonomous AI decision-making; the AI savings dashboard is reporting/analytics unless a separately approved specification defines recommendations.
- Physical access-control hardware integration beyond documented QR validation and API boundaries.
- Direct replication of proprietary behavior, designs, or content from MyGate, NoBrokerHood, or ApnaComplex.

## Open Questions

1. Should the existing `concession-service` repository be transformed into this platform, or should a new repository/project be created?
2. Which payment provider(s) will support UPI, QR, refunds, webhooks, and reconciliation?
3. Which OTP/email providers and Firebase project/environment will be used?
4. Is the admin web dashboard also Flutter (Flutter Web) or a separate web stack?
5. What is the required tenant hierarchy: platform -> community -> villa, and can users belong to multiple communities?
6. What exact permission matrix distinguishes Super Admin, community admin/committee, security, vendor, owner, tenant, and family member?
7. Which release-1 modules are mandatory for the first production launch, and what is the target timeline/team size?
8. What are the data-retention, privacy, consent, export, and deletion requirements for Indian residents and payment records?
9. Which cloud, region, availability target, backup policy, monitoring stack, and disaster-recovery RPO/RTO are required?
10. Are chat messages expected to be real-time, and which transport/provider is approved?
11. What media storage and malware-scanning service is approved?
12. Should the initial community be seeded as exactly 100 villas, or must onboarding support arbitrary community sizes from day one?
13. What are the calculation rules for bulk-purchase discounts, delivery charges, rounding, cancellation, and refunds?
14. What approval workflows are required for announcements, events, vendors, marketplace listings, polls, and expenses?

## Gate 1 Review Checklist

- [ ] Product scope and release boundaries are accurate.
- [ ] Tenant model and role/permission model are approved.
- [ ] Release-1 modules and external providers are selected.
- [ ] Payment, privacy, deployment, and retention decisions are resolved or explicitly accepted as open questions.
- [ ] Acceptance criteria are testable and sufficiently specific.
- [ ] Architecture and schema boundaries are approved.
