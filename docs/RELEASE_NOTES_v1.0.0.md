# FocusAI v1.0.0

First portfolio release — an offline-first Android productivity workspace with optional AI assistance.

## Highlights

- Today dashboard with daily tasks, habit progress and focus summaries.
- Task management, subtasks, categories, tags, priorities and recurrence.
- Day/week/month calendar and daily/weekly smart planning.
- Persistent focus sessions and breaks, habits, task-linked goals and activity insights.
- Optional AI task ranking, task breakdown, habit suggestions and weekly review, with explicit consent, preview/approval and offline fallback.
- Adaptive Intelligence light/dark design, original launcher and splash branding, bundled Manrope and Inter typography.
- Versioned local JSON backup/restore and approximate reminders.

## Install

Android 8.0 (API 26) or newer. Install the signed APK attached by the publisher to the GitHub release. No account or external service is needed for offline use.

The APK does not include Ollama or a language model. Connected AI requires a compatible HTTPS endpoint in the signed release. The included loopback development proxy is for debug use only.

## Verification

- Owner-reported successful Android build and signed release creation.
- 253/253 cumulative manual smoke controls, including 12/12 final release controls.
- 11/11 Python proxy unit tests passed against simulated responses.
- Static source structure verified. GitHub Actions run status is tracked separately by the repository.

## Known limitations

Backups are plaintext; reminders are approximate; AI output can be incorrect; no cloud sync or hosted AI service is included. The app is English-first. See the README for technical scope and setup.
