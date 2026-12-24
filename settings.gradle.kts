// File: settings.gradle.kts
// Purpose: Declares the FocusFlow project name, module list, and plugin/library repositories.
// Called by: Gradle during every build and sync.
// What can break it: Removing google() or mavenCentral() prevents AndroidX and Kotlin libraries from resolving.

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "FocusFlow"
include(":app")
