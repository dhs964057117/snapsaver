# WorkPair Reports — local Android beta

An experimental before/after work report tool. Commercial demand is unvalidated; see `../research/decision.md`.

## Implemented scope

- Local work reports, clients, editable report date, notes and paired photos.
- System image/file selection and delegated system camera capture; no broad storage, camera or location permission.
- Owned, normalized JPEG copies, automatic atomic metadata save, history search.
- A4 PDF generation, on-device preview, save/share PDF, report-page JPEG sharing.
- User-controlled ZIP backup and validated restore.
- Explicitly labeled illustrated sample; no fictional customer testimonials.

This beta has **no billing, ads, analytics, remote service, or commercial entitlement**. Do not describe it as a monetized or production-ready app. The application ID ends in `.beta` to keep it separate from any future production package.

## Build

JDK 17, Android SDK 36, Build Tools 35.0.0, Gradle 8.13, AGP 8.13.2.

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:bundleRelease :app:lintDebug
```

`local.properties` is machine-local and ignored. Release signing is intentionally not configured. Do not copy the existing app's keys or passwords into this repository.

## Release gates

See `release/READINESS.md`. An APK build is not a published app, a code test is not customer validation, and an unsigned bundle is not a releasable signed artifact.
