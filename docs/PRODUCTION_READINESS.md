# FocusAI — Production Readiness & Final QA

## Scope

This small overlay is based on the user-confirmed UI polish candidate (Functional 12/12, AI Integration 14/14, UI Polish 12/12). Keep the current application installed and export a backup before testing restore. Do not erase app data to integrate. Version remains 0.9.0 until the signed release step.

## Critical hardening

- Shared parsed URL validation on connection save and every AI call. No credentials, query or fragment in saved endpoint URLs. Debug local HTTP supported for emulator and ADB reverse; release requires HTTPS. Explicit release-only cleartext denial. No changes to the validated local model, proxy URL, schema or timeout configuration.
- Response body limit 128,000 bytes enforced before Retrofit conversion for both success/error responses, including unknown-length/decoded bodies. Strict schema version, task IDs and string suggestion checks. Debug logs contain exception class only. Python remains a loopback development server, not a public deployment.
- Backup import and export enforce the same 8,000,000-byte UTF-8 size limit. Malformed UTF-8 rejected; version checked. Validation for duplicate/invalid subtask IDs and description/reference lengths. Restore is transactional, and successful restore cancels and clears stale generated previews.
- No Room schema/version bump, destructive migration, database encryption change or new dependency. Historical session links may reference removed tasks. Backup remains readable JSON and excludes active timer and endpoint; keep it private. Backups above the size limit cannot be exported/restored in this candidate.
- Fixed invalid JSON string in the prior Room test source; added five security unit cases, two Room cases and three backend cases. Design polish preserved, apart from disabling parallel AI requests.

## Build and regression gate

Run from the existing project root after overlay:

```powershell
.\gradlew.bat assembleDebug test lint :app:assembleRelease
.\gradlew.bat :app:connectedDebugAndroidTest :data:connectedDebugAndroidTest
Push-Location backend
python -m unittest -v
Pop-Location
git diff --check
git status --short
```

The release build here is an unsigned build check. Signing, new release version and portfolio materials occur in the next stage. An emulator must be running for instrumentation. Do not publish private credentials, backups, signing keys or local.properties.

## Final smoke controls (12)

1. Start current debug installation and confirm existing data/profile stays intact after upgrade.
2. Restart app; confirm task, habit, goal, settings and plan persistence.
3. Run a one-minute focus session, pause/resume; verify exactly one completed focus session.
4. Confirm repeating tasks do not create duplicate next occurrences.
5. Reject overlapping calendar blocks; approve/discard a smart plan and verify calendar scope.
6. Export a backup using a non-sensitive local test file; verify active timer/connection URL are not included.
7. Restore a valid backup after a reversible test change; verify record values, stale plan/advice cleared, and connection preserved.
8. Select an invalid JSON backup (e.g. unsupported version) and confirm no current data is deleted.
9. Try invalid AI endpoint (e.g. http://example.com/rank or https://example.com/rank?token=test); reject without replacing valid saved configuration.
10. Restore the working debug URL (ADB reverse or emulator host) and confirm real suggestions/plans still succeed. Keep backend loopback-only.
11. Stop Python proxy temporarily and confirm local planning/advice still works and is truthfully labeled; restart it and reverify.
12. Check light/dark navigation, reminders permission, and no crashes on fresh launch. If testing fresh install use a separate emulator or backup first.

## Verification status and limitations

Executed here: source structure and archive integrity checks, Python unit tests (11/11, simulated model responses), and source diff review. Android Gradle distribution could not be fetched in this environment and Android SDK is not present; no local Kotlin build, lint, emulator instrumentation, signed release or live Ollama inference claimed for this patch. User previously verified the debug Ollama workflow. Verify it again after installation.

Current release scope: offline personal task/habit/planner/focus workspace, optional compatible external HTTPS AI endpoint configured by the user. Bundled Python/Ollama tooling runs locally for development; no hosted AI service or inference engine is bundled into the APK. WorkManager reminders are approximate. No formal security penetration test, performance benchmark, translation, normalized schema migration, or encrypted backup claim. These are not release blockers for the intended local portfolio demo, but must be disclosed.
