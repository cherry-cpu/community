# Operations Runbook

## Startup checks

1. Verify `/actuator/health/readiness` is `UP`.
2. Verify `/v3/api-docs` loads and the deployed API version is expected.
3. Verify MySQL and Redis health checks are passing.
4. Run an authenticated request with a valid `X-Tenant-Id` and confirm the JWT tenant matches.

## Incident response

- `401`: verify token expiry, signing secret, and the `Authorization: Bearer` format.
- `400` for tenant context: verify `X-Tenant-Id` is a UUID and matches the token tenant.
- `403`: verify the user role and endpoint authorization.
- Database failures: stop traffic if readiness fails, preserve logs, and check connection saturation before restarting.
- Payment callback failures: do not replay callbacks blindly; inspect provider reference and transaction status for idempotent recovery.

## Rollback

Keep the previous application artifact available. Roll back the application first when the schema is backward compatible. For schema changes, restore the database backup or apply the reviewed down-migration before rolling back an incompatible artifact.
