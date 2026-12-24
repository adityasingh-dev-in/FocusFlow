# FocusFlow

Local-only Android focus app built with Kotlin, Jetpack Compose, and Material 3. No ads, no analytics, no paywall, and no login required.

## Status
Currently at **Phase 4 scaffold** (local Room database, Timer/Pomodoro/Stopwatch, permissions cards, `UsageStatsManager.queryEvents` monitor, Limits list, whitelist mode, Accessibility service, `TYPE_ACCESSIBILITY_OVERLAY` blocker, and unit tests). Source code has **not yet been compiled** because JDK 17 and the Android SDK are not yet installed on this machine.

All database tables and queries stay 100% on-device in local SQLite (`focusflow.db`). There is no login, logout, or online database.

## Planned Requirements
- Android 8.0+ (`minSdk 26`, `compileSdk 36`, `targetSdk 36`)
- JDK 17
- Android SDK Platform 36 and Build-Tools

## Build and Test (once JDK & Android SDK are installed)
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```
The debug APK will be written to:
`app/build/outputs/apk/debug/app-debug.apk`

## Permissions (planned)
Permissions are added only in the phase that needs them:
- Phase 2: `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`
- Phase 3: `PACKAGE_USAGE_STATS`
- Phase 4: Accessibility service (`BIND_ACCESSIBILITY_SERVICE`)
- Phase 5: Device Admin receiver (optional, for uninstall prevention)
- Phase 6: `INTERNET` (for YouTube sync and embedded player)
- Phase 8: Foreground service (media playback for focus sounds)

## Documentation
- [AGENTS.md](AGENTS.md) — permanent coding rules
- [ARCHITECTURE.md](ARCHITECTURE.md) — file map and where to change things
- [CHANGELOG.md](CHANGELOG.md) — release and phase history
