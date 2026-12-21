package com.fleaudie.focusai.domain.usecase

import com.fleaudie.focusai.core.model.*
import java.time.LocalDate

object PlannerEngine {
    fun eligible(workspace: Workspace, date: LocalDate): List<Task> =
        workspace.tasks.filter { !it.completed && !it.date.isAfter(date) }
            .sortedWith(compareByDescending<Task> { it.priority.ordinal }.thenBy { it.date }.thenBy { it.id })

    fun generate(workspace: Workspace, date: LocalDate, ranking: AiRanking? = null, days: Int = 1): PlanSuggestion {
        require(days in 1..7)
        val tasks = eligible(workspace, date.plusDays((days - 1).toLong()))
        require(tasks.size <= 5000)
        val validRanking = ranking?.takeIf {
            it.orderedIds.size == tasks.size && it.orderedIds.toSet() == tasks.map(Task::id).toSet()
        }
        val ordered = validRanking?.orderedIds?.map { id -> tasks.first { it.id == id } } ?: tasks
        val blocks = mutableListOf<PlanBlock>()
        val skipped = mutableListOf<String>()
        val cursors = MutableList(days) { workspace.profile.fromMinute }
        val end = workspace.profile.untilMinute
        for (task in ordered) {
            val scheduled = task.minutes
            val eligibleDay = cursors.indices.firstOrNull { index ->
                scheduled > 0 && cursors[index] + scheduled <= end &&
                    !date.plusDays(index.toLong()).isAfter(maxOf(date, task.date))
            }
            if (eligibleDay == null) {
                skipped += task.id
            } else {
                val start = cursors[eligibleDay]
                blocks += PlanBlock(taskId = task.id, date = date.plusDays(eligibleDay.toLong()), start = start, duration = scheduled)
                cursors[eligibleDay] = start + scheduled + 5
            }
        }
        blocks.sortWith(compareBy<PlanBlock> { it.date }.thenBy { it.start })
        return PlanSuggestion(blocks, skipped, validRanking?.reason ?: "Priority, due date and available time. Five-minute breaks between tasks.", validRanking != null, days, date)
    }

    fun validBlocks(blocks: List<PlanBlock>, workspace: Workspace): Boolean {
        val ids = workspace.tasks.map(Task::id).toHashSet()
        return blocks.all { b ->
            b.duration in 1..720 && b.start in 0..1439 && b.start + b.duration <= 1440 &&
                b.taskId in ids
        } && blocks.groupBy { it.date }.values.all { day ->
            day.sortedBy { it.start }.zipWithNext().all { (a, b) -> a.start + a.duration <= b.start }
        }
    }
}

object Productivity {
    fun completeTask(workspace: Workspace, id: String, date: LocalDate): Workspace {
        val task = workspace.tasks.firstOrNull { it.id == id } ?: return workspace
        if (task.completed) return workspace.copy(tasks = workspace.tasks.map {
            if (it.id == id) it.copy(completed = false, completedOn = null) else it
        })
        val nextDate = when (task.repeat) {
            Repeat.NONE -> null
            Repeat.DAILY -> maxOf(task.date.plusDays(1), date.plusDays(1))
            Repeat.WEEKLY -> generateSequence(task.date.plusWeeks(1)) { it.plusWeeks(1) }.first { it.isAfter(date) }
        }
        val next = nextDate?.let { day ->
            val nextId = "${task.id.substringBefore("@")}@${day}"
            if (workspace.tasks.any { it.id == nextId }) null else task.copy(
                id = nextId, date = day, completed = false, completedOn = null,
                subtasks = task.subtasks.map { it.copy(done = false) },
            )
        }
        val tasks = workspace.tasks.map { if (it.id == id) it.copy(completed = true, completedOn = date) else it }
        return workspace.copy(tasks = tasks + listOfNotNull(next))
    }

    fun count(workspace: Workspace, habit: Habit, date: LocalDate): Int =
        workspace.logs.firstOrNull { it.habitId == habit.id && it.date == date }?.count ?: 0

    fun streak(workspace: Workspace, habit: Habit, today: LocalDate): Int {
        val completed = workspace.logs.asSequence().filter { it.habitId == habit.id && it.count >= habit.target }.map { it.date }.toHashSet()
        var day = today
        var current = 0
        if (day.dayOfWeek.value in habit.days && day !in completed) day = day.minusDays(1)
        while (!day.isBefore(habit.started)) {
            if (day.dayOfWeek.value in habit.days) {
                if (day !in completed) break
                current++
            }
            day = day.minusDays(1)
        }
        return current
    }
    fun longest(workspace: Workspace, habit: Habit, today: LocalDate): Int {
        val completed = workspace.logs.asSequence().filter { it.habitId == habit.id && it.count >= habit.target }.map { it.date }.toHashSet()
        var day = habit.started
        var current = 0
        var best = 0
        while (!day.isAfter(today)) {
            if (day.dayOfWeek.value in habit.days) {
                current = if (day in completed) current + 1 else 0
                best = maxOf(best, current)
            }
            day = day.plusDays(1)
        }
        return best
    }
    fun consistency(workspace: Workspace, habit: Habit, today: LocalDate, days: Int = 30): Float {
        val dates = (0 until days).map { today.minusDays(it.toLong()) }.filter {
            !it.isBefore(habit.started) && it.dayOfWeek.value in habit.days
        }
        val completed = workspace.logs.asSequence().filter { it.habitId == habit.id && it.count >= habit.target }.map { it.date }.toHashSet()
        return if (dates.isEmpty()) 0f else dates.count { it in completed }.toFloat() / dates.size
    }
    fun focusMinutes(workspace: Workspace, date: LocalDate): Int =
        (workspace.sessions.filter { it.date == date }.sumOf { it.seconds } / 60L).toInt()
    fun finishTimer(workspace: Workspace, now: Long, date: LocalDate): Workspace {
        val timer = workspace.timer ?: return workspace
        if (timer.endsAt == null || timer.remaining(now) > 0) return workspace
        val session = if (timer.mode == SessionMode.FOCUS && workspace.sessions.none { it.id == timer.id })
            FocusSession(timer.id, timer.taskId, date, timer.totalSeconds) else null
        return workspace.copy(timer = null, sessions = workspace.sessions + listOfNotNull(session))
    }
}
