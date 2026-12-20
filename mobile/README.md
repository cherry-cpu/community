# Villa Community Mobile App

Flutter resident-app foundation using BLoC, Material 3, responsive layouts, and system dark/light themes.

## Run

Run the backend and choose the matching API URL for your target:

```powershell
flutter pub get
# Android emulator with the default backend profile:
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:7088/concession-service/api
# Flutter web in a browser on the same computer:
flutter run -d chrome --dart-define=API_BASE_URL=http://localhost:7088/concession-service/api
```

See [the local development run guide](../docs/local-development.md) for backend startup, APK builds, physical-device setup, and Flutter web deployment. The login flow expects `POST /api/auth/login` to return an `accessToken`; the tenant identifier is sent as `X-Tenant-Id`.
