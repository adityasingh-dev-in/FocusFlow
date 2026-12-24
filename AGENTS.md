# Coding Rules (Permanent)

Copy of Section 1 from Project Plan v2 for FocusFlow (`com.focusflow.local`). Follow these rules in every session.

## Readability
1. Write for a beginner who has never seen this project. Prefer plain code over clever code.
2. One file has one job. Aim for under 300 lines; split before 400.
3. Every file starts with a comment saying what it does, who calls it and what can break it.
4. Comment the *why*, especially for Android workarounds. Do not comment obvious lines.
5. Use full names (`dailyLimitMinutes`, not `lim`). Include the unit in time values (`Ms`, `Sec`, `Minutes`).
6. No magic values. Package names, view IDs, URLs and durations go in `core/Constants.kt`. Colors go in `ui/theme/Theme.kt`.
7. UI text goes in `res/values/strings.xml`.
8. Screens only draw state and send events. Logic lives in ViewModels and plain Kotlin classes. Database, network and system calls never happen inside a composable.

## Safety
9. Never crash on bad input, no internet, a missing permission or a missing app. Show a message saying what to do.
10. No empty `catch` blocks. Catch the specific exception and log it with the file's tag.
11. Never log, store or send text read from the screen by the accessibility service. Web addresses and channel names are compared in memory, then discarded.
12. Never block the dialer, emergency calling, the current launcher, the keyboard, System UI or this app.
13. No `!!`, no `GlobalScope`, no blocking work on the main thread.

## Working method
14. Read a file before editing it. Change only what the task needs.
15. Never replace code with placeholders such as "rest unchanged".
16. Build after every file group. Fix errors before continuing. Never delete a feature or a test to make the build pass.
17. Do not add a library without asking. Pin exact versions in `gradle/libs.versions.toml`.
18. Never use `fallbackToDestructiveMigration`. Any database change needs a version bump and a migration.
19. Commit to git after each working phase.
20. After each task, report: files changed, why, how to test, what is still unverified. Never claim something works on a device unless it was run on one.
21. Keep `README.md` (build, install, permissions), `ARCHITECTURE.md` (file map, data flow, "to change X, edit Y") and `CHANGELOG.md` current.
