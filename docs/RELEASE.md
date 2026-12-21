# Release & Branding — FocusAI v1.0.0

## Release identity

| Item | Value |
| --- | --- |
| Application | FocusAI |
| Package (release) | com.fleaudie.focusai |
| Package (debug) | com.fleaudie.focusai.debug |
| Version name | 1.0.0 |
| Version code | 1 (first portfolio release) |
| Minimum API | 26 |
| Tagline | Plan smarter. Focus deeper. |
| Design | Adaptive Intelligence |
| Mark | Focus Ring + Intelligence Spark |

The brand assets use an original ring/spark path with indigo/violet gradient. App includes adaptive foreground/background, monochrome variant for API 33+, matching density-specific legacy icons, native system splash for API 31+ and a branded window background for API 26–30. Splash uses system light/dark theme; in-app theme follows user preference after loading. The UI uses the same mark beside the wordmark. Raster and vector brand exports are in docs/branding. Font notices remain under docs/licenses.

Release optimizer settings are unchanged from the previously verified production build. No new dependencies, Room schema changes, signing credentials, or APK binaries are part of this overlay. The project owner reported successful signed APK creation and 12/12 release smoke controls. No independent signature verification or remote CI result is claimed.

## Build & integrate

Extract the overlay to the project root, retaining all previously validated files:

```powershell
cd A:\CVProjects\FocusAI
Expand-Archive -LiteralPath "A:\CVProjects\FocusAI-Release-Branding.zip" -DestinationPath "." -Force
.\gradlew.bat assembleDebug test lint :app:assembleRelease
```

Use the actual download path if different. Debug's Settings/About should show 1.0.0-debug. The Gradle release build is an unsigned verification build unless local signing configuration exists. APK signing is separate.

## Sign locally (Android Studio)

1. Build > Generate Signed App Bundle or APK > APK; choose the app module.
2. Create a new FocusAI keystore outside the repository, or select your existing FocusAI release key if one exists. Use a strong unique password, a long validity, a stable alias, and secure backups. Do not share the key or passwords.
3. Choose the release variant, choose a destination outside the project (e.g. A:\CVProjects\FocusAI-release), and sign. Keep APK Signature Scheme v2 or newer enabled.
4. Find the generated release APK and verify with Android SDK apksigner. Sign the actual release APK, not the debug APK.

```powershell
$apk = Get-ChildItem "A:\CVProjects\FocusAI-release" -Filter "*.apk" -Recurse |
    Where-Object { $_.Name -notmatch "unsigned|debug" } |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1

if (-not $apk) { throw "Signed release APK not found." }

$apksigner = Get-ChildItem "$env:LOCALAPPDATA\Android\Sdk\build-tools" -Filter apksigner.bat -Recurse |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1

if (-not $apksigner) { throw "Install Android SDK Build-Tools." }

& $apksigner.FullName verify --verbose --print-certs $apk.FullName
if ($LASTEXITCODE -ne 0) { throw "APK signature verification failed." }

$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb install -r $apk.FullName
& $adb shell dumpsys package com.fleaudie.focusai | Select-String "versionName=|versionCode="
```

If installation reports an incompatible signature, do not uninstall a data-bearing installation before exporting a backup and identifying the key. Debug can coexist with release; their data is separate. Use a non-sensitive test profile for release verification. Do not store the keystore, passwords, backups, or signed binary in the source repository.

## Final Release Smoke Tests (12)

1. Signed APK verifies with apksigner and installs/opens as com.fleaudie.focusai.
2. Settings/About displays 1.0.0 (no debug suffix).
3. Launcher shows the new FocusAI adaptive icon; themed icon renders where launcher supports themed icons.
4. Cold start shows appropriate native splash with no broken asset, then onboarding/dashboard.
5. Fresh onboarding and user settings work; light/dark/system appearance and scrolling remain readable.
6. Create/edit/complete task, open planner and approve a local plan.
7. Habit check-in and goal progress persist; insights reflect actual activity.
8. Complete a focus session and verify persisted history after reopening.
9. Export/restore a test backup; invalid file does not replace current data.
10. Notification permission/reminder path works subject to OS scheduling; small icon is recognizable.
11. Release rejects insecure endpoints (including debug loopback HTTP); offline plan/advice still works without the local Python server or internet.
12. Reopen the release build and navigate all primary screens with no observed crash.

Real local AI has already passed debug smoke testing. Do not claim live AI in the signed release unless a compatible HTTPS endpoint is separately configured and tested. Keep the local proxy bound to loopback; do not expose it publicly.

## Publish only after verification

Commit the first complete project snapshot once all release checks pass, after inspecting staged files. Create a GitHub repository, push the main branch, and publish a release tag v1.0.0 with the signed APK attached as a release asset, not committed binary. The project owner has chosen to postpone all GitHub commits/push until the finished project. The README and visual showcase include twelve owner-supplied screenshots; the release description is in [RELEASE_NOTES_v1.0.0.md](RELEASE_NOTES_v1.0.0.md). CI is configured but must be checked after the first push.

User-reported verification: 241/241 pre-release controls, automatic production quality gates and 12/12 final signed release controls, for 253/253 total. GitHub publication is pending. See [PORTFOLIO.md](PORTFOLIO.md) for the publication checklist.
