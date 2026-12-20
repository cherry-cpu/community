# Deployment Guide

## Prerequisites

- Java 17
- Maven 3.6+
- Docker and Docker Compose for the MySQL/Redis stack
- A strong JWT secret supplied through the environment

For end-to-end local startup, Android APK, and Flutter web instructions, see
[Local Development Run Guide](local-development.md).

## Local verification

```powershell
mvn -q -DforkCount=0 test
mvn -q spring-boot:run
```

The default profile connects to MySQL at `localhost:3306` and listens on port
`7088` with context path `/concession-service`. Start the local MySQL and Redis
dependencies with `docker compose up -d` before running the service.

## Docker stack

Start dependencies:

```powershell
docker compose up -d
```

Build and run the application with the Docker profile:

```powershell
$env:JWT_SECRET = "<random-secret-at-least-32-characters>"
$env:SPRING_PROFILES_ACTIVE = "docker"
mvn -q package
java -jar target\community-service-1.0.0.jar
```

When Spring runs on the host alongside the Compose dependencies, the Docker profile uses MySQL at `localhost:3306` and Redis at `localhost:6379` by default. If you run the application inside a container, override `SPRING_DATASOURCE_URL` to use the Compose MySQL service name and set `REDIS_HOST=redis`; `localhost` inside the application container is not the Compose host.

## Required production configuration

| Variable | Purpose |
|---|---|
| `JWT_SECRET` | JWT signing secret; never use the development default |
| `JWT_EXPIRATION_SECONDS` | Access-token lifetime |
| `MYSQL_USER` / `MYSQL_PASSWORD` | Database credentials |
| `SPRING_DATASOURCE_URL` | Database connection URL |
| `REDIS_HOST` / `REDIS_PORT` | Redis connection |

Use a secret manager or orchestrator secret store. Do not commit values or put them in client configuration.

## Readiness and liveness

Spring Boot exposes:

- `/actuator/health/liveness`
- `/actuator/health/readiness`

Only health endpoints are public. Detailed health components are not exposed. Route the load balancer to readiness and remove instances that fail it; use liveness for restart decisions.

## Database migration

The checked-in MySQL schema is intended for a new environment. Existing environments require a reviewed migration process before applying schema changes. Back up the database, apply migrations in a maintenance window, and verify tenant-scoped indexes and unique constraints before enabling traffic.
