# FocusAI local final verification

Start with an installed debug build. Export a backup before destructive tests. Mark only checks actually passed.

## Installation
- [ ] Gradle Sync, assembleDebug, test, lint all succeed.
- [ ] Fresh install opens onboarding; default setup and customized setup work.
- [ ] App restarts without repeating onboarding; version displayed as 1.0.0-debug.
- [ ] Light, Dark and System theme update; rotation and navigation work.

## Tasks and goals
- [ ] Create/edit/delete task; validate required title, dates and duration.
- [ ] Set category, tags, priority, notes and reminder time.
- [ ] Search and filter Open/All/Done; switch sorting.
- [ ] Add and check subtasks; complete/reopen parent.
- [ ] Complete repeating daily/weekly task; next occurrence exists exactly once.
- [ ] Create/edit goal, link a task, check progress; deleting goal unlinks task.

## Planner and AI
- [ ] Day/week/month navigation; choose a date, add/edit/delete block.
- [ ] Overlapping time block rejected; complete linked task.
- [ ] Generate local daily/weekly plan; verify breaks, capacity and unscheduled tasks.
- [ ] Discard preview does not modify calendar; approve replaces only targeted date range.
- [ ] AI endpoint absent → local planning still works.
- [ ] Optional: start local Ollama proxy, grant consent and test rank/advice.
- [ ] Disconnect model/invalid endpoint → labelled local fallback.
- [ ] Task breakdown adds checklist only when approved; habit suggestion creates habit only on Add.
- [ ] Weekly review displays suggestions and source.

## Habits
- [ ] Create/edit habit, select weekdays, numeric target, check in/undo.
- [ ] Off-schedule day cannot be checked in; verify streak and consistency.
- [ ] Delete removes its logs; all saved data survives restart.

## Focus
- [ ] Start 1-minute focus, pause, resume and complete exactly one session.
- [ ] Navigate to other tabs, rotate, background and return to timer.
- [ ] Kill/relaunch process; timer reconstructs remaining time or records completed session.
- [ ] Short/long breaks do not increase recorded focus time; canceled session does not count.
- [ ] Link task; view history and analytics.

## Data and reminders
- [ ] Create a task and habit reminder, grant permission, verify approximate delivery.
- [ ] Export backup; delete records; confirm restore; check profile/tasks/logs/goals/blocks/sessions.
- [ ] Invalid backup rejected without deleting current data.
- [ ] Restore confirmation shown; canceled picker does not change data.
- [ ] Insights values match recorded completed tasks, focus time and habits.
- [ ] Run instrumentation tests and assembleRelease; verify signed build before v1.0.0.
