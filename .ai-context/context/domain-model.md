# Community Service Domain Model

## Domain Summary

The service manages a gated villa community platform. Residents belong to a tenant (community). The platform covers their profile, household, finances, events, complaints, marketplace activity, rewards, visitor access, and emergency signalling. All data is scoped to a tenant UUID.

## Module Domain Map

```text
auth          -> UserAccount, RefreshToken
community     -> Villa, FamilyMember (resident profile)
finance       -> MaintenanceBill, Contribution, PaymentTransaction
event         -> CommunityEvent, EventParticipation, EventExpense, EventImage, EventContribution
notification  -> Notice, NoticeCategory, Notification, DeviceToken
poll          -> CommunityPoll, PollOption, PollVote
complaint     -> Complaint, ComplaintAttachment
marketplace   -> MarketplaceListing, MarketplaceWishlist, VendorProfile
rewards       -> RewardPointLedger, RewardCatalogItem
visitor       -> VisitorPass, Parcel, ParcelStatusEvent
emergency     -> SosRequest
reporting     -> FinancialDashboardResponse (aggregate, no own entity)
directory     -> ServiceProvider
tenant        -> TenantContext (ThreadLocal), TenantOwned (marker interface)
```

## Module Descriptions

### auth
User accounts, password hashing (BCrypt), JWT issuance and validation, refresh tokens. `UserAccount` carries `UserRole`. `JwtService` signs/verifies tokens. `AuthenticationController` exposes login and token-refresh endpoints.

### community
`Villa` represents a residential unit within the community. `FamilyMember` represents a resident linked to a villa. `CommunityProfileController` exposes profile read and update. `CommunityProfileService` handles the business logic.

### finance
`MaintenanceBill` — bill raised against a villa. `Contribution` — payment recorded against a bill. `PaymentTransaction` — gateway transaction record. `PaymentGateway` is an interface; `MockPaymentGateway` and `PhonePePaymentGateway` are implementations. `FinanceController` handles bill creation, contribution, and payment callbacks. `PaymentStatus` enum tracks transaction state.

### event
`CommunityEvent` with `EventStatus`. `EventParticipation` tracks who joined (`EventParticipationType`). `EventExpense` and `EventContribution` track financials. `EventImage` stores image references. `EventController` manages full event lifecycle.

### notification
`Notice` — admin-published announcement with `NoticeCategory`. `Notification` — targeted push notification record. `DeviceToken` — FCM/APNs token per device. `NotificationGateway` interface; `LoggingNotificationGateway` is the current implementation. `NoticeAdminController` and `NotificationController` expose the HTTP API.

### poll
`CommunityPoll` with `PollStatus`. `PollOption` holds choices. `PollVote` records resident votes. `PollController` and `PollService` manage creation and voting.

### complaint
`Complaint` with `ComplaintStatus`. `ComplaintAttachment` holds file references. `ComplaintController` and `ComplaintService` handle CRUD and status transitions.

### marketplace
`MarketplaceListing` with `ListingStatus`. `MarketplaceWishlist` tracks saved listings. `VendorProfile` holds vendor metadata. `MarketplaceController` and `MarketplaceService` manage listings.

### rewards
`RewardPointLedger` tracks point credits/debits via `RewardEntryType`. `RewardCatalogItem` lists redeemable items. `RewardController` and `RewardService` expose award and redemption endpoints.

### visitor
`VisitorPass` with `VisitorStatus`. `Parcel` with `ParcelStatus`. `ParcelStatusEvent` tracks parcel lifecycle events. `VisitorController` and `VisitorService` manage entry and parcel tracking.

### emergency
`SosRequest` (entity) and `SosRequestDto` (response). `SosController` and `SosService` handle emergency distress signal submission.

### reporting
`FinancialDashboardResponse` is a composite response DTO aggregating finance data. `FinancialDashboardController` and `FinancialDashboardService` serve dashboard reads — no dedicated entity.

### directory
`ServiceProvider` entity for external service providers (plumbers, electricians, etc.). `ServiceDirectoryController` and `ServiceDirectoryService` handle search and listing.

### tenant
`TenantContext` — `ThreadLocal<UUID>` holding the current request's tenant ID. Must be cleared after each request. `TenantOwned` — interface contract for entities with a `tenantId` field. `TenantContextFilter` populates `TenantContext` from the `X-Tenant-Id` header.

## Shared Infrastructure

| Class | Package | Purpose |
|-------|---------|---------|
| `ApiError` | `exception` | Standard error response shape |
| `ResourceNotFoundException` | `exception` | Thrown when a requested resource does not exist; mapped to 404 |
| `GlobalExceptionHandler` | `controller` | `@RestControllerAdvice` mapping exceptions to `ApiError` responses |
| `OpenApiConfig` | `config` | OpenAPI info, JWT security scheme, global `X-Tenant-Id` header |

## Cross-Cutting Invariants

- Every persisted community-owned entity must implement `TenantOwned` and persist a `tenantId` column.
- `TenantContext.requireTenantId()` throws `IllegalStateException` if called outside a request thread.
- All monetary values use `BigDecimal`; dates use `LocalDate`; timestamps use `LocalDateTime`.
- Entity IDs use `GenerationType.IDENTITY`.

## Open Questions

- Carpool and bulk modules exist as packages but their files were not listed in the initial scan — confirm whether they are fully implemented.
- Production database schema scripts and migration tool (Flyway/Liquibase) are not present in the repository; confirm the intended DDL strategy.
- `concession.cache.refresh-cron` config key remains in `application.yml` but the associated cache code was removed — remove or repurpose this key.
