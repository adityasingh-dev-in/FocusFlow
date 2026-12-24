# Changelog

## Unreleased

### Phase 1 — Project scaffold, theme, navigation, and rules
- Added `AGENTS.md`, `README.md`, `ARCHITECTURE.md`, and `CHANGELOG.md`.
- Configured single-module Gradle build with Kotlin, Jetpack Compose, Material 3, and pinned versions in `gradle/libs.versions.toml`.
- Added `FocusFlowApp`, `MainActivity` with 4-tab bottom navigation (`Focus`, `YouTube`, `Limits`, `Stats`), `Constants.kt`, `Theme.kt`, and placeholder screen composables.
- Added `AndroidManifest.xml` with `allowBackup="false"`, `strings.xml`, and `themes.xml`.
- Note: Build and device checks are pending JDK 17 and Android SDK installation.
