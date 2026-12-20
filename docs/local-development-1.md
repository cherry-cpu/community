# Local Development Run Guide

This guide runs the Spring Boot service with local MySQL/Redis dependencies, then runs the Flutter app as an Android APK or in a desktop browser. Keep the service running in its own terminal while using the app.

## Prerequisites

- JDK 17
- Maven 3.6 or newer
- Docker Desktop with Docker Compose
- Flutter SDK, with Android SDK/Android Studio for Android builds
- Google Chrome for `flutter run -d chrome`

From PowerShell, change to the repository root before starting the backend:

```powershell
Set-Location C:\GIT\Community\Community
```

## 1. Start the backend dependencies

The Compose file starts MySQL and Redis; it does not start the Spring Boot application. MySQL is published on port `3306` with the local development database and credentials expected by the default Spring profile.

```powershell
docker compose up -d
docker compose ps
```

Wait for MySQL to report healthy before starting Spring. On its first initialization, Compose creates the `community` database and loads `src/main/resources/db/mysql-schema.sql`. The named MySQL volume persists data across restarts.

## 2. Run the Spring Boot service

In a second PowerShell terminal, from the repository root:

```powershell
mvn spring-boot:run
```

The default profile connects to MySQL at `localhost:3306` and listens on port `7088` with context path `/concession-service`. Its base URLs are:

- Service base: `http://127.0.0.1:7088/concession-service`
- API base: `http://127.0.0.1:7088/concession-service/api`
- Health: `http://127.0.0.1:7088/concession-service/actuator/health/readiness`
- Swagger UI: `http://127.0.0.1:7088/concession-service/swagger-ui.html`
- OpenAPI JSON: `http://127.0.0.1:7088/concession-service/v3/api-docs`

Check readiness from another PowerShell terminal:

```powershell
Invoke-WebRequest http://localhost:7088/concession-service/actuator/health/readiness
```

Stop Spring with `Ctrl+C`. For local development the default JWT secret is configured in `application.yml`; do not use that development value in a shared or production environment.

## 3. Run the Flutter app in an Android emulator

Start an Android emulator, then open a third terminal:

```powershell
Set-Location C:\GIT\Community\Community\mobile
flutter pub get
flutter devices
flutter run -d <emulator-id> --dart-define=API_BASE_URL=http://10.0.2.2:7088/concession-service/api
```

Replace `<emulator-id>` with the Android emulator ID printed by `flutter devices`. Android's `10.0.2.2` address reaches the host computer from the standard Android emulator; `localhost` inside the emulator refers to the emulator itself.

To build a debug APK instead of launching directly:

```powershell
flutter build apk --debug --dart-define=API_BASE_URL=http://10.0.2.2:7088/concession-service/api
```

The APK is written to `mobile/build/app/outputs/flutter-apk/app-debug.apk`. Install it on the running emulator with:

```powershell
adb install -r build/app/outputs/flutter-apk/app-debug.apk
```

For a physical Android device, use the computer's LAN IPv4 address in `API_BASE_URL`, for example `http://192.168.1.25:7088/concession-service/api`. The phone and computer must be on the same network, and the computer firewall must allow inbound connections on port `7088`. Local HTTP is enabled only for debug builds; use an HTTPS endpoint for a release APK.

## 4. Run the Flutter app in a web browser

With the backend still running, use Chrome from the `mobile` directory:

```powershell
flutter run -d chrome --dart-define=API_BASE_URL=http://localhost:7088/concession-service/api
```

To build deployable web assets instead:

```powershell
flutter build web --release --dart-define=API_BASE_URL=https://your-service-host/concession-service/api
```

The web build output is in `mobile/build/web`. For a browser running on the same computer, `localhost` is correct. If the browser or hosted web app runs on another device, set `API_BASE_URL` to a host/IP reachable from that device and serve the API over HTTPS for non-local deployments. The Spring security configuration currently allows cross-origin requests; restrict allowed origins before exposing a deployment publicly.

## 5. Optional: use the Docker Spring profile

The `docker` Spring profile uses port `8080` and context path `/api`. Its controllers also include an `/api` route prefix, so its external API base is `/api/api` (while health and Swagger remain directly under the context path). When Spring runs directly on the host (not inside a container), start the dependencies with Compose, then run:

```powershell
$env:JWT_SECRET = "replace-with-a-random-secret-at-least-32-characters-long"
$env:SPRING_PROFILES_ACTIVE = "docker"
mvn spring-boot:run
```

Its API base is `http://127.0.0.1:8080/api/api`. For this profile, set Flutter's `API_BASE_URL` to `http://10.0.2.2:8080/api/api` on the Android emulator, or `http://localhost:8080/api/api` in a same-computer browser. Close the terminal or clear the environment variables when returning to the default profile:

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
```

## Troubleshooting

- **Backend cannot connect to MySQL:** run `docker compose ps`, confirm MySQL is healthy, and check that port `3306` is not occupied by another database.
- **Android app cannot reach the backend:** confirm Spring is running; use `10.0.2.2` for the emulator, not `localhost`; use the computer's LAN address for a physical device.
- **Browser reports a network/CORS error:** verify the backend URL and that the backend is running. Local CORS is enabled in the current security configuration.
- **Unauthenticated API request returns `401` or `400`:** protected API operations need a valid bearer token and `X-Tenant-Id`; the tenant header is also required for login requests.
- **Swagger or readiness URL returns `404`:** check whether Spring is running with the default profile (`7088/concession-service`) or the `docker` profile (`8080/api`).

## Stop local services

Stop the Spring and Flutter processes with `Ctrl+C`, then stop the dependency containers:

```powershell
docker compose down
```

This keeps the MySQL data volume. Do not remove the volume unless you intentionally want to erase the local database.