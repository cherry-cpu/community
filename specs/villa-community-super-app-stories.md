# Villa Community Management Super App Stories

**Source specification:** [`villa-community-super-app.md`](./villa-community-super-app.md)  
**Gate:** 2 — Story review  
**Status:** draft

## Release 1 — Foundation

### VCS-01 — Establish tenant-aware platform foundation

- **Package/component:** Spring Boot API, MySQL, Redis, Docker
- **Dependencies:** None
- **Acceptance criteria:**
  - Given a request includes a valid tenant context, when it reaches a protected service, then tenant scope is available to authorization and persistence operations.
  - Given a query executes for a tenant, when records are returned, then records from other tenants are excluded by design and test.
  - Given the local stack starts, when Docker Compose health checks run, then API, MySQL, and Redis are reachable.
- **Definition of done:** Base Maven structure, migration strategy, tenant context, common error envelope, audit base, Docker local stack, and integration-test fixtures exist.

### VCS-02 — Implement authentication and token lifecycle

- **Package/component:** Backend security API, Flutter authentication flow
- **Dependencies:** VCS-01
- **Acceptance criteria:**
  - Given valid OTP or email/password credentials, when authentication succeeds, then access and refresh tokens are issued with user, tenant, role, and permission claims.
  - Given an invalid or expired credential, when authentication is attempted, then a documented unauthorized response is returned without revealing credential details.
  - Given a refresh token is rotated or revoked, when it is reused, then authentication is rejected and the security event is audited.
- **Definition of done:** BCrypt, OTP/email provider boundary, JWT filters, refresh-token persistence/revocation, rate limiting, logout, forgot/change password, Flutter login states, and tests.

### VCS-03 — Implement users, villas, family members, roles, and permissions

- **Package/component:** User/community administration API, Flutter profile, admin dashboard
- **Dependencies:** VCS-01, VCS-02
- **Acceptance criteria:**
  - Given an administrator manages a villa, when a resident or tenant is mapped, then the mapping is tenant-scoped and authorization-checked.
  - Given a resident manages family members, when the request is submitted, then only members belonging to that resident's villa can be changed.
  - Given a user lacks a permission, when a protected operation is called, then the API returns forbidden and creates no state change.
- **Definition of done:** CRUD APIs, validation, RBAC/permission matrix implementation, profile screens, admin screens, audit events, and tests.

### VCS-04 — Implement notices and push notifications

- **Package/component:** Notice API, Firebase integration, Flutter notification inbox
- **Dependencies:** VCS-02, VCS-03
- **Acceptance criteria:**
  - Given an authorized administrator publishes a notice, when its audience is resolved, then only the intended tenant/audience receives the notice and push event.
  - Given a user opens a notification, when read state is saved, then the unread count is updated idempotently.
  - Given Firebase delivery fails, when the notification is processed, then the failure is retried or recorded without failing the originating business transaction.
- **Definition of done:** Device-token management, notification persistence, Firebase adapter, retry/dead-letter policy, notice moderation, mobile inbox, and tests.

### VCS-05 — Implement contributions, maintenance bills, and payments

- **Package/component:** Finance API, payment provider adapter, Flutter payments, admin finance dashboard
- **Dependencies:** VCS-01, VCS-02, VCS-03
- **Acceptance criteria:**
  - Given a bill or contribution is assigned to a villa, when the resident views it, then only the tenant-scoped amount, due date, penalty, and status are shown.
  - Given a payment is initiated, when the same idempotency key is retried, then only one payable transaction is created.
  - Given a verified provider callback is received, when it is replayed, then financial state and receipt are changed only once.
- **Definition of done:** Decimal money handling, bill/contribution lifecycle, payment adapter contract, callback verification, receipts, reminders, reconciliation fields, and integration tests using a provider mock.

### VCS-06 — Implement visitor and parcel management

- **Package/component:** Visitor/parcel API, security workflow, Flutter resident/security screens
- **Dependencies:** VCS-02, VCS-03, VCS-04
- **Acceptance criteria:**
  - Given a resident creates a visitor pass, when security scans it within its validity window, then entry is accepted and the pass is consumed or marked used.
  - Given a pass is expired or revoked, when scanned, then entry is rejected and the scan is audited.
  - Given a parcel is received, when the resident is notified and collects it, then status history records receipt and collection.
- **Definition of done:** QR generation/validation, approval/revocation, visitor history, parcel statuses, notifications, and tests.

### VCS-07 — Implement complaints and SLA tracking

- **Package/component:** Complaint API, Flutter resident/admin screens
- **Dependencies:** VCS-02, VCS-03, VCS-04
- **Acceptance criteria:**
  - Given a resident submits a valid complaint, when it is accepted, then a ticket number, status, SLA deadline, and tenant scope are created.
  - Given an authorized assignee updates a complaint, when the status changes, then the resident receives a notification and the transition is audited.
  - Given an attachment is uploaded, when validation fails for type or size, then it is rejected before persistence.
- **Definition of done:** Ticket lifecycle, assignment, SLA timestamps, attachment metadata boundary, notifications, admin queue, and tests.

## Release 2 — Commerce And Activities

### VCS-08 — Implement bulk purchasing and savings calculation

- **Package/component:** Bulk purchase API, Flutter commerce screens, admin/vendor views
- **Dependencies:** VCS-03, VCS-05, VCS-07
- **Acceptance criteria:**
  - Given an authorized resident publishes a purchase request, when it is before the deadline, then eligible residents can submit quantities.
  - Given quantities and pricing are submitted, when totals are recalculated, then total quantity, amount, per-villa amount, and savings use deterministic decimal arithmetic.
  - Given the deadline has passed, when a participant changes quantity, then the change is rejected or requires an audited administrator override.
- **Definition of done:** Categories, images, vendor/discount data, deadline lifecycle, participation, payment integration, savings report, and tests.

### VCS-09 — Implement events, attendance, volunteers, contributions, and expenses

- **Package/component:** Event API, Flutter event screens, admin dashboard
- **Dependencies:** VCS-03, VCS-04, VCS-05
- **Acceptance criteria:**
  - Given an authorized creator publishes an event, when residents view it, then event details, budget, images, and participation actions are tenant-scoped.
  - Given contributions and expenses are recorded, when the event dashboard is opened, then target, collected, pending, spent, and remaining values reconcile.
  - Given a resident registers attendance or volunteers, when the same action is repeated, then duplicate participation is prevented.
- **Definition of done:** Event lifecycle, budget, contribution/payment links, attendance, volunteers, expenses, moderation, notifications, and tests.

### VCS-10 — Implement vendors, marketplace, chat, and reviews

- **Package/component:** Vendor/marketplace/chat APIs, Flutter commerce UI
- **Dependencies:** VCS-03, VCS-04, VCS-08
- **Acceptance criteria:**
  - Given a resident creates a listing or vendor profile, when moderation rules are applied, then unpublished content is not visible to general residents.
  - Given a buyer and seller share a tenant, when chat is opened, then only authorized participants can read or send messages.
  - Given a completed interaction, when a rating is submitted, then duplicate or unauthorized ratings are rejected.
- **Definition of done:** Media metadata boundary, search/filter, wishlist, vendor quotes/comparison, chat authorization, reviews, moderation, and tests.

### VCS-11 — Implement polls, surveys, and community governance

- **Package/component:** Poll API, Flutter voting UI, admin dashboard
- **Dependencies:** VCS-03, VCS-04
- **Acceptance criteria:**
  - Given a resident is eligible for a poll, when a vote is submitted, then exactly one vote is recorded unless the poll explicitly permits multiple choices.
  - Given a poll is anonymous, when results are displayed, then individual voter identity is not exposed.
  - Given a poll closes, when results are requested, then voting is rejected and aggregate results remain available to authorized users.
- **Definition of done:** Poll lifecycle, eligibility, anonymous storage strategy, result aggregation, moderation, and tests.

## Release 3 — Engagement And Intelligence

### VCS-12 — Implement community communication and emergency operations

- **Package/component:** Chat, SOS, service directory, car pooling, Flutter UI
- **Dependencies:** VCS-03, VCS-04, VCS-10
- **Acceptance criteria:**
  - Given a user belongs to a community/event/purchase chat, when a message is sent, then membership and moderation rules are enforced.
  - Given a resident activates SOS, when the request is accepted, then configured emergency contacts and security receive an urgent notification and an audit event.
  - Given a service provider is community-approved, when residents search the directory, then its category, contact, and rating are tenant-scoped.
- **Definition of done:** Real-time transport decision, moderation, emergency contact configuration, SOS throttling, service directory, car-pool workflows, and tests.

### VCS-13 — Implement rewards and savings/financial dashboards

- **Package/component:** Rewards/reporting APIs, analytics jobs, Flutter/admin dashboards
- **Dependencies:** VCS-05, VCS-08, VCS-09
- **Acceptance criteria:**
  - Given a qualifying action completes, when points are awarded, then the points ledger records the source and prevents duplicate awards.
  - Given a user redeems points, when balance is insufficient or the request is replayed, then redemption is rejected or remains idempotent.
  - Given a permitted user opens a financial dashboard, when the period is selected, then income, expenses, dues, collections, event spending, and savings reconcile with source transactions.
- **Definition of done:** Point ledger, rewards catalog, aggregation strategy, report authorization, scheduled/materialized summaries, dashboard screens, and tests.

## Cross-Cutting Delivery Stories

### VCS-14 — Publish API contracts and operational documentation

- **Package/component:** OpenAPI, deployment documentation, admin/mobile integration
- **Dependencies:** VCS-02 through VCS-13 as applicable
- **Acceptance criteria:**
  - Given an API is deployed, when Swagger UI/OpenAPI is loaded, then authentication, tenant headers/context, schemas, errors, pagination, and authorization responses are documented.
  - Given an operator follows the deployment guide, when the production configuration is supplied, then secrets are externalized and health/readiness checks are available.
- **Definition of done:** Versioned OpenAPI, production deployment guide, configuration reference, runbooks, and security model documentation.

### VCS-15 — Establish CI/CD, quality gates, and production verification

- **Package/component:** Repository pipeline, Docker images, test infrastructure
- **Dependencies:** VCS-01, VCS-02
- **Acceptance criteria:**
  - Given a change is submitted, when CI runs, then unit, integration, static/security/dependency checks, frontend checks, and image build checks execute.
  - Given a release candidate is deployed to a non-production environment, when smoke tests run, then authentication, tenant isolation, notification, payment mock, and core health checks pass.
- **Definition of done:** Pipeline configuration, secrets strategy, artifact/image publishing, migration verification, smoke tests, rollback procedure, and coverage thresholds approved by the team.

## Gate 2 Review Checklist

- [x] Stories are independently testable and sized for the delivery team.
- [x] Dependencies and release sequencing are correct.
- [x] Release 1 scope is confirmed before implementation starts.
- [x] External integrations have owner/provider decisions.
- [x] Cross-cutting stories are scheduled rather than deferred implicitly.

### Gate 2 Decision

**Status:** Approved with documented assumptions and deferred items  
**Decision date:** 2026-09-27

Approval is based on the current staged implementation and the following assumptions:

- The existing `concession-service` repository remains the backend delivery unit.
- PhonePe, Firebase, OTP/email, storage, and deployment-provider selections remain adapter/configuration decisions; production credentials and ownership are still required before launch.
- The initial release uses the current tenant model, role set, H2 test schema, MySQL production schema, and Flutter resident application.
- VCS-10 vendor quotations, marketplace chat/reviews, richer poll eligibility, and other explicitly noted feature gaps remain deferred work and are not treated as complete acceptance criteria for this gate.
- The current bounded list APIs are accepted for the staged release; pagination and materialized reporting summaries remain hardening work.
- VCS-14 and VCS-15 provide the scheduled cross-cutting documentation, health, CI, security-scan, packaging, and smoke-test work, while GitHub-hosted Flutter/Trivy execution and production smoke credentials remain environment-dependent.

The deferred items must be resolved before production launch or explicitly accepted in the release readiness review.
