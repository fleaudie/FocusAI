package com.fleaudie.focusai.core.model

import java.time.LocalDate
import java.util.UUID

fun newId(): String = UUID.randomUUID().toString()
enum class Priority { LOW, NORMAL, HIGH }
enum class Repeat { NONE, DAILY, WEEKLY }
enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class SessionMode { FOCUS, SHORT_BREAK, LONG_BREAK }

data class Task(
    val id: String = newId(),
    val title: String,
    val notes: String = "",
    val category: String = "Personal",
    val tags: String = "",
    val priority: Priority = Priority.NORMAL,
    val date: LocalDate,
    val minutes: Int = 25,
    val completed: Boolean = false,
    val completedOn: LocalDate? = null,
    val subtasks: List<Subtask> = emptyList(),
    val goalId: String? = null,
    val repeat: Repeat = Repeat.NONE,
    val reminderMinute: Int? = null,
)
data class Subtask(val id: String = newId(), val title: String, val done: Boolean = false)
data class Habit(
    val id: String = newId(),
    val title: String,
    val description: String = "",
    val days: Set<Int> = (1..7).toSet(),
    val target: Int = 1,
    val started: LocalDate,
    val reminderMinute: Int? = null,
)
data class HabitLog(val habitId: String, val date: LocalDate, val count: Int)
data class Goal(val id: String = newId(), val title: String, val description: String = "", val due: LocalDate)
data class PlanBlock(
    val id: String = newId(),
    val taskId: String,
    val date: LocalDate,
    val start: Int,
    val duration: Int,
)
data class FocusSession(
    val id: String = newId(),
    val taskId: String? = null,
    val date: LocalDate,
    val seconds: Long,
)
data class ActiveTimer(
    val id: String = newId(),
    val mode: SessionMode = SessionMode.FOCUS,
    val taskId: String? = null,
    val totalSeconds: Long,
    val remainingSeconds: Long = totalSeconds,
    val endsAt: Long? = null,
) {
    fun remaining(now: Long): Long = endsAt?.let { ((it - now + 999L) / 1000L).coerceIn(0, totalSeconds) } ?: remainingSeconds
}
data class Profile(
    val name: String = "",
    val intent: String = "Build better habits",
    val fromMinute: Int = 9 * 60,
    val untilMinute: Int = 18 * 60,
    val focusMinutes: Int = 25,
    val dailyGoalMinutes: Int = 120,
    val onboarded: Boolean = false,
    val reminders: Boolean = false,
    val theme: ThemeMode = ThemeMode.SYSTEM,
)
data class Workspace(
    val profile: Profile = Profile(),
    val tasks: List<Task> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val logs: List<HabitLog> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val blocks: List<PlanBlock> = emptyList(),
    val sessions: List<FocusSession> = emptyList(),
    val timer: ActiveTimer? = null,
)
data class PlanSuggestion(val blocks: List<PlanBlock>, val unscheduled: List<String>, val reason: String, val isAi: Boolean, val days: Int = 1, val startDate: LocalDate? = null)
data class AiRanking(val orderedIds: List<String>, val reason: String)

enum class AdviceKind { BREAKDOWN, HABITS, REVIEW }
data class AdviceSuggestion(val kind: AdviceKind, val items: List<String>, val isAi: Boolean, val taskId: String? = null)
