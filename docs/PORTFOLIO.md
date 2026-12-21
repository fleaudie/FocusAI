# FocusAI — GitHub & portfolio publication

## Repository metadata

- Repository name: `FocusAI`
- Suggested description: Offline-first Android productivity workspace with smart planning, habit tracking, focus sessions and optional local AI. Built with Kotlin & Jetpack Compose.
- Suggested topics: `android`, `kotlin`, `jetpack-compose`, `clean-architecture`, `mvvm`, `hilt`, `room`, `ollama`, `ai`, `productivity`, `offline-first`, `multi-module`
- Social preview: upload `docs/branding/social-preview.png` via repository Settings → General → Social preview.
- README screenshot gallery: [SHOWCASE.md](SHOWCASE.md).

## First publication

1. Create an empty GitHub repository called FocusAI in the intended account. For public portfolio visibility choose Public only if the project owner approves. Do not initialize with a README, .gitignore or license; those would create unrelated history. Choose a project license separately if desired. Public visibility alone does not grant an open-source license.
2. Verify the screenshot profile/tasks are safe for public display. The curated gallery is under docs/screenshots; raw originals in focusai-screens are excluded by .gitignore.
3. In the local project root, run Git status and confirm no prior remote or commits unexpectedly exist. Initialize Git if needed. Configure the local Git identity; to avoid GH007, use the exact GitHub-provided noreply email from Settings → Emails if keeping email private.
4. Stage changes and inspect them before committing:

```powershell
cd A:\CVProjects\FocusAI
git init
git branch -M main
git add .
git diff --cached --name-only
git diff --cached --check
git status --short
```

Never commit a keystore, key/password file, API token, local.properties, personal backup, signed APK, app/release mapping/output or raw screenshots containing private details. Current .gitignore excludes the raw screenshot folder and normal Android/signing outputs; review staged files anyway. If a private file appears, unstage it and fix the ignore rule before committing.

5. After inspection:

```powershell
git commit -m "feat: initial release of FocusAI v1.0.0"
git remote -v
git remote add origin https://github.com/fleaudie/FocusAI.git
git push -u origin main
```

If origin already exists, inspect its value before changing anything. Check README rendering, screenshot links and the Actions run. No passing remote CI is assumed.

6. After verification, create and push the annotated version tag:

```powershell
git tag -a v1.0.0 -m "FocusAI v1.0.0"
git push origin v1.0.0
```

Create a GitHub Release from that tag. Title: FocusAI v1.0.0. Copy the content of [RELEASE_NOTES_v1.0.0.md](RELEASE_NOTES_v1.0.0.md) into the release description. Upload the locally verified signed APK as `FocusAI-v1.0.0.apk` (release variant only). Do not upload a signing key or publish a debug APK in its place. Optionally provide SHA-256 calculated on the final asset:

```powershell
Get-FileHash -Algorithm SHA256 -LiteralPath "A:\CVProjects\FocusAI-release\FocusAI-v1.0.0.apk"
```

Use the actual file path. After publishing, test the release download and link it in the README if desired.

## CV text (English)

**FocusAI — Android Productivity & AI Planning App** | Kotlin, Jetpack Compose, Hilt, Room, Retrofit, Ollama

- Built an offline-first productivity workspace with 17 Gradle modules, unidirectional state management and dependency-inverted data and AI layers.
- Integrated an optional local LLM for task prioritization and structured suggestions, with deterministic scheduling, response validation, consent and offline fallback.
- Designed a cohesive Compose design system and implemented tasks, habits, time blocking, focus timers, goals, analytics and validated local backup/restore.

## Suggested 45–60 second recorded demo

Show Today in light mode, a task with checklist, weekly time blocks, a focus timer, a habit check-in, and a generated AI task breakdown in the debug variant. Indicate explicitly that local Ollama is connected for the AI scene; the signed APK runs offline without it. Prefer non-sensitive test content. End with the dark-mode dashboard and project/release link.

For an even stronger showcase, optionally re-capture Goals after creating a goal and linking tasks, and Insights after completing a focus session and task. The current images honestly show an empty goal state and initial activity values; no fictitious metrics are added.
