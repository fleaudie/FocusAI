# Architecture & implementation decisions

## Clean Architecture
- Existing root Gradle convention plugins and seven app/core/domain/data modules are preserved. Ten new independently compiled feature modules consume the shared UI contract, core models and pure domain logic.
- Dependency inversion is provided via `WorkspaceRepository`, `ConnectionRepository` and `AiProvider`. Hilt supplies Room/Retrofit/DataStore implementations; domain has no Android or Hilt imports.
- `WorkspaceViewModel` owns immutable StateFlow state and an explicit sealed action contract. Feature screens are stateless with only local editor/selection state. This intentionally centralizes cross-feature writes to avoid duplicate coordinators in this candidate. Feature-specific ViewModels and Navigation Compose migration are later refactoring options.
- `AppInfoRepository` and `GetAppInfoUseCase` from the baseline remain in use for Settings metadata.

## Data
Room v1 stores individual keyed records (kind, key, payload), rather than separate typed tables per entity. This is a deliberate implementation simplification: data changes are transactional and only changed/deleted rows are written. Referential constraints and bounds are validated in the repository codec; there are no SQL foreign keys. No destructive migration fallback is enabled. A future schema migration can normalize the records into separate tables and export Room schemas. DataStore stores only the optional AI endpoint.

Dates use LocalDate, scheduled times are minutes since local midnight. Focus timers persist wall-clock end timestamps. This supports process recreation and delayed completion without double-counting a completed session ID. Manual clock changes may change remaining time; no exact alarm guarantee is claimed. WorkManager is used for approximate reminders and timer completion. Background execution may be delayed by Android battery restrictions.

## AI
The app sends minimized data only on affirmative consent, with token in memory. Retrofit uses explicit timeouts, avoids redirects, bounds both success and error bodies before Retrofit buffers them, and rejects invalid IDs or malformed payloads. Parsed endpoint policy is shared by save and request boundaries; cleartext loopback is permitted only in debug builds. The supplied backend uses local Ollama, no billed API, loopback binding, bounded body/response, concurrency and per-process rate limit. It is a development proxy, not a public production service. Both server and client validate output. Planning itself is deterministic and bounded by availability, deadlines and non-overlap; overdue tasks can be scheduled as outstanding tasks. Task breakdown, habit ideas and weekly review use separate structured advice requests. Local suggestions are not represented as AI.

## UI
Adaptive Intelligence: indigo primary, violet accents, green progress, calm light surfaces and immersive dark timer. Original vector brand icon, Material 3, shared panels, semantic descriptions and controls; Manrope and Inter are bundled under the SIL Open Font License. Editorial copy is currently English-first. Screen transitions and progress use Compose animation.
