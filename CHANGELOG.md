# Changelog

## 1.0.0 — 2026-12-21

First portfolio release of FocusAI, an offline-first Android productivity workspace.

### Features
- Today dashboard, task organization with subtasks/recurrence, goals, day/week/month planner.
- Habit check-ins and streaks, persistent focus timer and session history, activity and consistency insights.
- Deterministic offline daily/weekly plans and local advice. Optional AI task ranking, task breakdown, habit ideas and weekly review via a compatible endpoint, with explicit consent and approval.
- System/light/dark appearance, approximate reminders, validated JSON backup and restore.

### Engineering and design
- Kotlin, Jetpack Compose, Material 3, Hilt/KSP, Room, DataStore, Retrofit/OkHttp, Coroutines/Flow and multi-module architecture.
- Adaptive Intelligence theme, bundled Manrope and Inter fonts under SIL OFL, accessible progress and navigation.
- Focus Ring + Intelligence Spark launcher mark, adaptive/themed variants, brand-consistent native splash and notification icon.
- HTTPS-only release AI policy; debug loopback route, response limits and schema validation, atomic restore, no bundled credentials or hosted service.

### Release scope
Source version 1.0.0 (versionCode 1). The project owner reported successful signed APK creation and 12/12 final release smoke controls. GitHub publishing is the next step. Offline features require no account or paid service. For real AI, debug can connect to the included local Ollama development proxy; signed release requires a separately configured compatible HTTPS endpoint. JSON backups are not encrypted. See docs/RELEASE.md for verification and limitations.
