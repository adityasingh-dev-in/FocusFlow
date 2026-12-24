// File: build.gradle.kts
// Purpose: Declares top-level Gradle plugins shared by the project without applying them to the root.
// Called by: Gradle when configuring all modules.
// What can break it: Mismatched plugin versions with gradle/libs.versions.toml or Gradle itself.

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
