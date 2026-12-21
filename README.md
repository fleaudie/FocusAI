<div align="center">
  <img src="docs/branding/focusai-mark.png" width="100" alt="FocusAI logo" />

  <h1>FocusAI</h1>
  <p><strong>Plan smarter. Focus deeper.</strong></p>
  <p>An offline-first productivity workspace for Android.<br />Organize your tasks, build consistent habits and make time for focused work — with optional local AI assistance.</p>

  <img src="https://img.shields.io/badge/Version-1.0.0-6366F1?style=flat-square" alt="Version 1.0.0" />
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square" alt="Kotlin 2.2.10" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square" alt="Jetpack Compose Material 3" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square" alt="Android 8.0 and above" />
  <img src="https://img.shields.io/badge/Architecture-17%20modules-7046B2?style=flat-square" alt="17 modules" />
  <p><a href="#quick-start">Quick start</a> · <a href="#optional-ai">Local AI setup</a> · <a href="docs/SHOWCASE.md">Full screenshot gallery</a> · <a href="docs/ARCHITECTURE.md">Architecture</a></p>
</div>

<p align="center">
  <img src="docs/screenshots/today-light.png" width="30%" alt="Today dashboard in light mode" />
  <img src="docs/screenshots/focus.png" width="30%" alt="Deep focus timer in dark mode" />
  <img src="docs/screenshots/ai-suggestions.png" width="30%" alt="AI-generated task breakdown with approval control" />
</p>

## Overview

FocusAI combines personal task management, calendar planning, habits, goal tracking, focus sessions and insights in one workspace. Built as an original Android portfolio project, it explores modular engineering, a cohesive Compose design system and a practical way to integrate language models without making AI a requirement for daily use.

**The core experience works completely offline.** The optional AI assistant can help prioritize tasks or suggest a checklist; the deterministic planner and explicit user approval remain in control.

## Features

| Workspace | Capabilities |
| --- | --- |
| **Today** | Personalized dashboard, daily priorities, completion and focus summaries |
| **Tasks** | Create, edit, complete, search, filter and sort tasks; subtasks, categories, tags, due dates, priorities and daily/weekly recurrence |
| **Planner** | Day, week and month views; editable time blocks, conflict checks, daily and weekly smart scheduling |
| **Focus** | Configurable focus and short/long break timers; pause/resume, persisted session state and linked task history |
| **Habits** | Weekday schedules, numeric targets, check-ins, streaks and consistency |
| **Goals & insights** | Task-linked goals, recent activity, focus time, period comparisons and habit heatmap |
| **Assistant** | Optional LLM task ranking, task breakdown, habit ideas and weekly review; labelled offline fallback |
| **Personalization** | Onboarding, daily availability, light/dark/system theme, approximate reminders and JSON backup/restore |

## Design: Adaptive Intelligence

A calm workspace for everyday organization, stronger visual emphasis when it's time to focus, and violet accents for assistant interactions. Material 3, original ring-and-spark branding, reusable Compose components and bundled Manrope/Inter typography support a consistent light and dark experience.

<p align="center">
  <img src="docs/screenshots/today-dark.png" width="30%" alt="Today dashboard in dark mode" />
  <img src="docs/screenshots/planner.png" width="30%" alt="Weekly calendar with scheduled time blocks" />
  <img src="docs/screenshots/habits.png" width="30%" alt="Habit tracking, targets and streaks" />
</p>

See the [12-screen gallery](docs/SHOWCASE.md) for the full set of captured application screens, including onboarding, task management, goals, insights, and settings.

## Architecture

FocusAI uses a feature-based, multi-module Clean Architecture with MVVM-style state management and unidirectional data flow (UDF). The application shell coordinates shared workspace state and Hilt composes the dependencies; feature modules contain reusable screens and local editor state.

```mermaid
flowchart TD
    A["App shell / WorkspaceViewModel"] --> F["10 feature modules"]
    A --> D["Domain: contracts + planning logic"]
    A --> I["Data: repository implementations"]
    F --> D
    F --> U["Core UI"]
    F --> M["Core model"]
    U --> S["Design system"]
    U --> M
    D --> M
    D --> C["Core common"]
    I --> D
    I --> M
    I --> C
    I --> R["Room / DataStore"]
    I --> W["WorkManager"]
    I --> N["Retrofit / OkHttp"]
```

Arrows show the main dependency relationships; Hilt wires the domain interfaces to data implementations. The independent domain layer is pure Kotlin. The build uses a centralized version catalog and convention plugins.

| Layer | Modules |
| --- | --- |
| Application | `:app` |
| Features (10) | today, tasks, planner, habits, focus, goals, insights, assistant, onboarding, settings |
| Core (4) | model, common, designsystem, ui |
| Business logic | `:domain` |
| Infrastructure | `:data` |
| Build tooling | Included `build-logic` build (convention plugins; separate from the 17 application modules) |
| AI development | Optional Python standard-library proxy in `backend/` |

### Engineering decisions

- **Observable state:** immutable workspace snapshots and explicit actions flow through a shared `WorkspaceViewModel` and `StateFlow`.
- **Local persistence:** Room stores keyed domain records, applied as incremental transactional changes. DataStore stores the AI endpoint.
- **Dependency inversion:** repository and `AiProvider` interfaces isolate planning rules from persistence and network implementations.
- **Resilience:** validated input, bounded AI responses, deterministic fallback, atomic backup restore and persisted focus timer state.

Read [architecture decisions](docs/ARCHITECTURE.md) and [verification and limitations](docs/VERIFICATION.md) for implementation trade-offs.

## Intelligent planning

The language model is an optional source of task ordering and structured advice, not an autonomous scheduler. The pure Kotlin planner respects the available time window, task dates, durations and buffers. The user can preview, discard or approve generated time blocks.

```mermaid
flowchart TD
    A["Tasks + availability"] --> B{"Connected AI opted in?"}
    B -->|No| L["Local priority rules"]
    B -->|Yes| P["Configured AI endpoint"]
    P --> V{"Valid ranking?"}
    V -->|No / unavailable| L
    V -->|Yes| D["Deterministic PlannerEngine"]
    L --> D
    D --> X["Preview: time blocks + unscheduled tasks"]
    X --> Y{"User approval"}
    Y -->|Approve| R["Save to Room"]
    Y -->|Discard| Z["Keep current schedule"]
```

Advice requests have their own typed operation (task breakdown, habit ideas or weekly review). Suggestions are labelled **AI-generated suggestions** or **Local suggestions**; checklists and habits require a separate user action.

## Technology

| Area | Stack |
| --- | --- |
| Language & UI | Kotlin 2.2.10, Jetpack Compose BOM 2026.02.01, Material 3 |
| State & concurrency | ViewModel, Coroutines 1.10.2, Flow / StateFlow |
| Dependency injection | Hilt 2.59.2, KSP 2.3.4 |
| Storage & background work | Room 2.8.4, Preferences DataStore 1.1.7, WorkManager 2.10.1 |
| Networking | Retrofit 2.11.0, OkHttp 4.12.0, validated JSON |
| Optional local inference | Python proxy + Ollama (default Qwen2.5 1.5B) |
| Build tools | Gradle 9.6.0, AGP 9.4.1, Java 25 Gradle daemon, JVM 17 bytecode |
| Android | minSdk 26; compileSdk / targetSdk 37 |
| Quality | JUnit, AndroidX Test, Compose UI tests, Android Lint, Python unittest, GitHub Actions configuration |

## Quick start

### Run from source

1. Use an Android Studio version compatible with the Gradle/AGP configuration. Install Android SDK 37 and the required build tools; use the supplied Java 25 daemon configuration.
2. Clone or download this repository and open the root directory in Android Studio.
3. Sync Gradle, select the `app` configuration, and launch on a device or emulator (API 26+).
4. Complete onboarding and start using the offline workspace. No account, token or external service is required.

Windows commands:

```powershell
.\gradlew.bat assembleDebug test lint
.\gradlew.bat :app:installDebug
```

On macOS/Linux, use `./gradlew` instead of `.\gradlew.bat` (run `chmod +x gradlew` if necessary).

Debug package: `com.fleaudie.focusai.debug` (1.0.0-debug). Release package: `com.fleaudie.focusai` (1.0.0). A signed release APK can be distributed through GitHub Releases separately from the source repository. See [release documentation](docs/RELEASE.md).

## Optional AI

The repository includes a lightweight development proxy that uses the local Ollama API. No billed AI API or bundled provider key is needed. Install [Ollama](https://ollama.com/) and Python 3, and review the model's license and hardware requirements. Neither the inference engine nor the model is included in the Android APK.

```powershell
ollama pull qwen2.5:1.5b
# Ensure Ollama is running (ollama serve if not already running).
cd backend
python server.py
```

Keep that terminal open. In another PowerShell window, forward the debug device to the host:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb reverse tcp:8787 tcp:8787
& $adb reverse --list
```

In the **debug app**, open Settings → AI connection, save `http://127.0.0.1:8787/rank`, and open Intelligent planner. Enable **Use connected AI**, review the consent and request a plan or suggestion. For an emulator, `http://10.0.2.2:8787/rank` is another supported debug route; ADB reverse is the verified workaround for emulator timeouts.

The proxy binds to host loopback only. Optional environment variable `FOCUSAI_PROXY_TOKEN` enables bearer-token checking; enter the same token in the assistant (do not commit or share it). Use `FOCUSAI_MODEL` to select another installed model.

**Release builds require HTTPS for connected AI.** The loopback HTTP proxy is for local debug development only; it must not be exposed publicly. A signed APK works offline without the proxy, and users who provide their own compatible HTTPS endpoint can opt into connected AI. No hosted service is included.

See [the AI setup and troubleshooting guide](docs/AI_SETUP.md).

## Privacy & scope

- No sign-in, mandatory cloud synchronization or billed service.
- Offline records stay in app-private local storage; Android automatic backup is disabled. Local database records are not separately encrypted.
- Task information and relevant planning context are sent to the configured endpoint only when connected AI is requested with explicit consent.
- Release endpoint validation requires HTTPS; debug cleartext is restricted to loopback/emulator hosts. Tokens are held in memory, redirects are disabled, and request/response schemas and sizes are validated.
- JSON backup is versioned, user-managed, plaintext, and limited to 8,000,000 UTF-8 bytes; active timer state and AI endpoint are excluded.
- WorkManager reminders are approximate. Wall-clock changes can affect timers. Advanced recurrence, multi-device sync, a public AI deployment and encrypted backups are outside v1.0.0 scope.

## Verification

| Gate | Result |
| --- | --- |
| Foundation and integration | 191/191 owner-reported smoke controls |
| Functional smoke testing | 12/12 |
| Local AI integration | 14/14 |
| Final UI/UX | 12/12 |
| Production readiness & final QA | 12/12 |
| Final signed release | 12/12 |
| **Total manual smoke checks** | **253/253 owner-reported** |
| Python proxy unit tests | 11/11 passed (simulated model responses) |
| Static source verification | 17 modules, 67 Kotlin files; passed |

Local Android build, automatic QA gates and signed release installation were reported successful by the project owner. Test sources cover domain logic, Room persistence, DI graph and Compose screens. The packaging workspace reran the static and Python checks but could not independently execute Android builds or emulator tests. The GitHub Actions workflow is configured; its remote result is not claimed before the first run. See [verification details](docs/VERIFICATION.md).

```powershell
.\gradlew.bat assembleDebug test lint :app:assembleRelease
.\gradlew.bat :app:connectedDebugAndroidTest :data:connectedDebugAndroidTest
Push-Location backend
python -m unittest -v
Pop-Location
python scripts/verify_source.py
```

Instrumentation requires an attached emulator/device. The Gradle release build check is separate from creating and verifying a signed APK. The static script requires Python 3.11+.

## Release & credits

- [Changelog](CHANGELOG.md) · [Release notes](docs/RELEASE_NOTES_v1.0.0.md) · [Release guide](docs/RELEASE.md)
- Original portfolio project by Fleaudie.
- Manrope and Inter are bundled under the SIL Open Font License; notices are available in [docs/licenses](docs/licenses/). Third-party dependencies and optional AI models retain their own licenses.
