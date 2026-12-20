# CI/CD and Release Verification

The repository workflow at `.github/workflows/ci.yml` runs on pushes to `main`/`master` and pull requests.

## Quality gates

- Java 8 dependency resolution and dependency-tree inspection
- In-process Maven unit/integration tests
- Packaged Spring Boot artifact
- Docker image build
- Flutter dependency restore, analyzer, and tests
- Trivy high/critical filesystem and container-image scans

All jobs must pass before merging. The security job ignores unfixed findings but fails on known high or critical findings with available fixes.

## Smoke verification

After deploying the image, run:

```powershell
.\scripts\smoke-test.ps1 -BaseUrl http://localhost:8080/api
```

The smoke check verifies readiness and OpenAPI availability. Authenticated tenant-isolation and payment checks require environment credentials and should be run by the release operator using the operational runbook.

## Release and rollback

Build the immutable artifact from the commit SHA, publish the image from the same SHA, and record the image digest. Deploy to a non-production environment first and run the smoke checks plus authenticated tenant, notification, and payment-mock checks.

Keep the previous image digest available. Roll back application artifacts when the database schema is backward compatible. For incompatible schema changes, use the reviewed migration and restore procedure in the deployment runbook.
