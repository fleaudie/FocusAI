package com.fleaudie.focusai

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.core.common.DispatcherProvider
import com.fleaudie.focusai.core.common.TimeProvider
import com.fleaudie.focusai.core.ui.*
import com.fleaudie.focusai.data.reminders.ReminderScheduler
import com.fleaudie.focusai.domain.repository.*
import com.fleaudie.focusai.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@HiltViewModel
class WorkspaceViewModel @Inject constructor(
    private val repository: WorkspaceRepository,
    private val connection: ConnectionRepository,
    private val ai: AiProvider,
    private val appInfo: GetAppInfoUseCase,
    private val dispatchers: DispatcherProvider,
    private val time: TimeProvider,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    private val mutableState = MutableStateFlow(WorkspaceUiState())
    val state = mutableState.asStateFlow()
    private var observation: Job? = null
    private var scheduleKey: Pair<Boolean, Long?>? = null
    private var planDate: LocalDate? = null
    private var planJob: Job? = null
    private var adviceJob: Job? = null

    init {
        observe()
        viewModelScope.launch {
            connection.endpoint.catch { if (it is CancellationException) throw it; message("Unable to read AI connection settings.") }
                .collect { endpoint -> mutableState.update { it.copy(endpoint = endpoint) } }
        }
        viewModelScope.launch {
            try {
                val version = appInfo().versionName
                mutableState.update { it.copy(version = version) }
            } catch (e: CancellationException) { throw e } catch (_: Exception) { /* metadata is optional */ }
        }
        viewModelScope.launch {
            while (isActive) {
                val now = time.nowMillis()
                val today = time.today()
                val current = state.value
                if (current.workspace.timer != null || current.today != today) mutableState.update { it.copy(now = now, today = today) }
                val end = current.workspace.timer?.endsAt
                if (end != null && end <= now) {
                    try {
                        repository.update { w ->
                            val actualEnd = w.timer?.endsAt
                            if (actualEnd == null || actualEnd > now) w
                            else Productivity.finishTimer(w, now, Instant.ofEpochMilli(actualEnd).atZone(ZoneId.systemDefault()).toLocalDate())
                        }
                        message("Session complete.")
                    } catch (e: CancellationException) { throw e } catch (_: Exception) { message("Unable to save focus session.") }
                }
                delay(1000)
            }
        }
    }

    private fun observe() {
        observation?.cancel()
        observation = viewModelScope.launch {
            repository.workspace.catch { e ->
                if (e is CancellationException) throw e
                mutableState.update { it.copy(error = "Unable to open local data.", loaded = true) }
            }.collect { workspace ->
                mutableState.update { it.copy(workspace = workspace, loaded = true, error = null, now = time.nowMillis(), today = time.today()) }
                val key = workspace.profile.reminders to workspace.timer?.endsAt
                if (key != scheduleKey) {
                    scheduleKey = key
                    try { ReminderScheduler.schedule(context, key.first, workspace.timer) }
                    catch (_: Exception) { message("Background reminders could not be scheduled.") }
                }
            }
        }
    }

    fun onAction(action: WorkspaceAction) {
        when (action) {
            WorkspaceAction.ClearMessage -> mutableState.update { it.copy(message = null) }
            WorkspaceAction.Retry -> { mutableState.update { it.copy(loaded = false, error = null) }; observe() }
            WorkspaceAction.DismissPlan -> { planDate = null; mutableState.update { it.copy(suggestion = null) } }
            is WorkspaceAction.GeneratePlan -> generate(action)
            is WorkspaceAction.GenerateAdvice -> generateAdvice(action)
            WorkspaceAction.DismissAdvice -> mutableState.update { it.copy(advice = null) }
            WorkspaceAction.ApplyBreakdown -> launchSafely {
                val advice = state.value.advice ?: return@launchSafely
                require(advice.kind == AdviceKind.BREAKDOWN)
                repository.update { w ->
                    require(w.tasks.any { it.id == advice.taskId })
                    w.copy(tasks = w.tasks.map { t ->
                        if (t.id != advice.taskId) t else t.copy(subtasks = (t.subtasks + advice.items.filterNot { item ->
                            t.subtasks.any { it.title.equals(item, ignoreCase = true) }
                        }.map { Subtask(title = it) }).take(100))
                    })
                }
                mutableState.update { it.copy(advice = null) }
                message("Checklist added to task.")
            }
            is WorkspaceAction.AddSuggestedHabit -> launchSafely {
                val advice = state.value.advice ?: return@launchSafely
                require(advice.kind == AdviceKind.HABITS && action.title in advice.items)
                repository.update { w ->
                    if (w.habits.any { it.title.equals(action.title, ignoreCase = true) }) w
                    else w.copy(habits = w.habits + Habit(title = action.title, started = time.today()))
                }
                message("Habit added. Customize it in Habits.")
            }
            is WorkspaceAction.ApplyPlan -> applyPlan(action.date)
            is WorkspaceAction.SaveEndpoint -> launchSafely {
                connection.saveEndpoint(action.endpoint)
                message("Connection saved.")
            }
            is WorkspaceAction.Export -> launchSafely {
                val backup = repository.export()
                withContext(dispatchers.io) {
                    requireNotNull(context.contentResolver.openOutputStream(Uri.parse(action.uri), "wt")).bufferedWriter(Charsets.UTF_8).use { it.write(backup) }
                }
                message("Backup exported.")
            }
            is WorkspaceAction.Restore -> launchSafely {
                val raw = withContext(dispatchers.io) {
                    requireNotNull(context.contentResolver.openInputStream(Uri.parse(action.uri))).use { stream ->
                        val result = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var size = 0
                        while (true) {
                            val read = stream.read(buffer)
                            if (read < 0) break
                            size += read
                            require(size <= MAX_BACKUP_BYTES) { "Backup is too large." }
                            result.write(buffer, 0, read)
                        }
                        Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(result.toByteArray())).toString()
                    }
                }
                repository.restore(raw)
                // Discard previews derived from the workspace that was replaced.
                planJob?.cancelAndJoin()
                adviceJob?.cancelAndJoin()
                mutableState.update { it.copy(suggestion = null, advice = null, generating = false, advising = false) }
                planDate = null
                message("Backup restored.")
            }
            else -> launchSafely { repository.update { reduce(it, action) } }
        }
    }

    private fun reduce(w: Workspace, a: WorkspaceAction): Workspace {
        val today = time.today()
        val now = time.nowMillis()
        return when (a) {
            is WorkspaceAction.SaveProfile -> w.copy(profile = a.value)
            is WorkspaceAction.SaveTask -> w.copy(tasks = w.tasks.filterNot { it.id == a.value.id } + a.value)
            is WorkspaceAction.DeleteTask -> w.copy(tasks = w.tasks.filterNot { it.id == a.id }, blocks = w.blocks.filterNot { it.taskId == a.id },
                timer = w.timer?.let { if (it.taskId == a.id) it.copy(taskId = null) else it })
            is WorkspaceAction.ToggleTask -> Productivity.completeTask(w, a.id, today)
            is WorkspaceAction.ToggleSubtask -> w.copy(tasks = w.tasks.map { t ->
                if (t.id != a.taskId) t else t.copy(subtasks = t.subtasks.map { if (it.id == a.subtaskId) it.copy(done = !it.done) else it })
            })
            is WorkspaceAction.SaveHabit -> w.copy(habits = w.habits.filterNot { it.id == a.habit.id } + a.habit)
            is WorkspaceAction.DeleteHabit -> w.copy(habits = w.habits.filterNot { it.id == a.id }, logs = w.logs.filterNot { it.habitId == a.id })
            is WorkspaceAction.CheckHabit -> {
                val h = w.habits.first { it.id == a.id }
                require(a.delta == 1 || a.delta == -1)
                require(!a.date.isAfter(today) && !a.date.isBefore(h.started) && a.date.dayOfWeek.value in h.days)
                val count = (Productivity.count(w, h, a.date) + a.delta).coerceIn(0, h.target)
                w.copy(logs = w.logs.filterNot { it.habitId == a.id && it.date == a.date } + if (count == 0) emptyList() else listOf(HabitLog(a.id, a.date, count)))
            }
            is WorkspaceAction.SaveGoal -> w.copy(goals = w.goals.filterNot { it.id == a.goal.id } + a.goal)
            is WorkspaceAction.DeleteGoal -> w.copy(goals = w.goals.filterNot { it.id == a.id }, tasks = w.tasks.map { if (it.goalId == a.id) it.copy(goalId = null) else it })
            is WorkspaceAction.SaveBlock -> {
                val blocks = w.blocks.filterNot { it.id == a.block.id } + a.block
                require(PlannerEngine.validBlocks(blocks, w))
                w.copy(blocks = blocks)
            }
            is WorkspaceAction.DeleteBlock -> w.copy(blocks = w.blocks.filterNot { it.id == a.id })
            is WorkspaceAction.StartTimer -> {
                if (w.timer != null) w else {
                    require(a.minutes in 1..180)
                    val seconds = a.minutes * 60L
                    w.copy(timer = ActiveTimer(mode = a.mode, taskId = a.taskId?.takeIf { id -> w.tasks.any { it.id == id } },
                        totalSeconds = seconds, endsAt = now + seconds * 1000L))
                }
            }
            WorkspaceAction.PauseTimer -> {
                val timer = w.timer
                if (timer == null || timer.endsAt == null) w
                else if (timer.remaining(now) == 0L) Productivity.finishTimer(w, now, today)
                else w.copy(timer = timer.copy(remainingSeconds = timer.remaining(now), endsAt = null))
            }
            WorkspaceAction.ResumeTimer -> {
                val timer = w.timer
                if (timer == null || timer.endsAt != null) w else w.copy(timer = timer.copy(endsAt = now + timer.remainingSeconds * 1000L))
            }
            WorkspaceAction.CancelTimer -> w.copy(timer = null)
            else -> w
        }
    }

    private fun generate(action: WorkspaceAction.GeneratePlan) {
        if (state.value.generating || state.value.advising) return
        mutableState.update { it.copy(generating = true, suggestion = null) }
        planDate = null
        planJob = viewModelScope.launch {
            try {
                val w = repository.snapshot()
                val tasks = PlannerEngine.eligible(w, action.date.plusDays((action.days - 1).toLong()))
                var ranking: AiRanking? = null
                if (action.useAi) {
                    try { ranking = ai.rank(state.value.endpoint, action.token, w.profile, tasks, action.date) }
                    catch (e: CancellationException) { throw e }
                    catch (_: Exception) { message("AI unavailable or response invalid. Using offline planning.") }
                }
                val suggestion = withContext(dispatchers.default) { PlannerEngine.generate(w, action.date, ranking, action.days) }
                planDate = action.date
                mutableState.update { it.copy(suggestion = suggestion) }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { message("Could not generate a plan.") }
            finally { mutableState.update { it.copy(generating = false) } }
        }
    }

    private fun generateAdvice(action: WorkspaceAction.GenerateAdvice) {
        if (state.value.advising || state.value.generating) return
        mutableState.update { it.copy(advising = true, advice = null) }
        adviceJob = viewModelScope.launch {
            try {
                val w = repository.snapshot()
                val task = w.tasks.firstOrNull { it.id == action.taskId }
                require(action.kind != AdviceKind.BREAKDOWN || task != null)
                val today = time.today()
                val daily = (0..6).map { today.minusDays(it.toLong()) }
                val focus = daily.sumOf { Productivity.focusMinutes(w, it) }
                val done = w.tasks.count { it.completedOn?.let { day -> day in daily } == true }
                val habitRate = if (w.habits.isEmpty()) 0 else (w.habits.map { Productivity.consistency(w, it, today, 7) }.average() * 100).toInt()
                val contextText = when (action.kind) {
                    AdviceKind.BREAKDOWN -> "Task: ${task?.title}; estimated minutes: ${task?.minutes}; intention: ${w.profile.intent}"
                    AdviceKind.HABITS -> "Intention: ${w.profile.intent}; preferred focus length: ${w.profile.focusMinutes} minutes"
                    AdviceKind.REVIEW -> "Last seven days: focus minutes=$focus, completed tasks=$done, habit consistency=$habitRate%; intention: ${w.profile.intent}"
                }
                val fallback = when (action.kind) {
                    AdviceKind.BREAKDOWN -> listOf("Clarify the outcome", "Gather the resources needed", "Work on the first concrete step", "Review and check the result")
                    AdviceKind.HABITS -> listOf("Plan tomorrow for five minutes", "Review a learning note", "Take a short stretch break")
                    AdviceKind.REVIEW -> listOf("Recorded focus time: $focus minutes and $done completed tasks.", "Habit consistency: $habitRate% for scheduled days.", "Choose one realistic priority for the next week.")
                }
                var actual: List<String>? = null
                if (action.remote) {
                    try { actual = ai.advise(state.value.endpoint, action.token, action.kind, contextText) }
                    catch (e: CancellationException) { throw e }
                    catch (e: Exception) {
                        if (BuildConfig.DEBUG) {
                            android.util.Log.e(
                                "FocusAI_AI",
                                "Advice failed: ${e.javaClass.simpleName}"
                            )
                        }

                        message("AI unavailable. Showing local suggestions.")
                    }
                }
                val result = AdviceSuggestion(action.kind, actual ?: fallback, actual != null, task?.id)
                mutableState.update { it.copy(advice = result) }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { message("Could not generate suggestions.") }
            finally { mutableState.update { it.copy(advising = false) } }
        }
    }

    private fun applyPlan(date: LocalDate) = launchSafely {
        val suggestion = state.value.suggestion ?: return@launchSafely
        require(planDate == date)
        repository.update { w ->
            require(suggestion.blocks.isNotEmpty() && suggestion.blocks.all { b ->
                !b.date.isBefore(date) && b.date.isBefore(date.plusDays(suggestion.days.toLong())) && b.start >= w.profile.fromMinute && b.start + b.duration <= w.profile.untilMinute &&
                    w.tasks.any { it.id == b.taskId && !it.completed && it.minutes == b.duration }
            })
            val blocks = w.blocks.filterNot { !it.date.isBefore(date) && it.date.isBefore(date.plusDays(suggestion.days.toLong())) } + suggestion.blocks
            require(PlannerEngine.validBlocks(blocks, w))
            w.copy(blocks = blocks)
        }
        planDate = null
        mutableState.update { it.copy(suggestion = null) }
        message("Plan applied to calendar.")
    }

    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try { block() } catch (e: CancellationException) { throw e }
            catch (_: Exception) { message("Unable to complete this action. Check the values or try again.") }
        }
    }

    private fun message(text: String) = mutableState.update { it.copy(message = text) }
}
