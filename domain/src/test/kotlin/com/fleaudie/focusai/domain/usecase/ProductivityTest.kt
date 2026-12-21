package com.fleaudie.focusai.domain.usecase

import com.fleaudie.focusai.core.model.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class ProductivityTest {
    private val day = LocalDate.of(2026, 12, 21)

    @Test fun recurrenceIsIdempotent() {
        val task = Task(id = "a", title = "Read", date = day, repeat = Repeat.DAILY)
        val first = Productivity.completeTask(Workspace(tasks = listOf(task)), task.id, day)
        assertEquals(2, first.tasks.size)
        assertEquals(day.plusDays(1), first.tasks.first { it.id != "a" }.date)
        val reopened = Productivity.completeTask(first, task.id, day)
        val completed = Productivity.completeTask(reopened, task.id, day)
        assertEquals(2, completed.tasks.size)
    }

    @Test fun weeklyRecurrenceSkipsPastOccurrences() {
        val task = Task(title = "Review", date = day.minusWeeks(3), repeat = Repeat.WEEKLY)
        val result = Productivity.completeTask(Workspace(tasks = listOf(task)), task.id, day)
        assertEquals(day.plusWeeks(1), result.tasks.first { it.id != task.id }.date)
    }

    @Test fun streakIgnoresUnscheduledDays() {
        val habit = Habit(id = "h", title = "Read", days = setOf(1, 5), started = day.minusDays(3))
        val w = Workspace(habits = listOf(habit), logs = listOf(HabitLog(habit.id, day.minusDays(3), 1), HabitLog(habit.id, day, 1)))
        assertEquals(2, Productivity.streak(w, habit, day))
        assertEquals(2, Productivity.longest(w, habit, day))
        assertEquals(1f, Productivity.consistency(w, habit, day), 0f)
    }

    @Test fun incompleteTodayDoesNotEraseCurrentStreak() {
        val h = Habit(id = "h", title = "Read", started = day.minusDays(1), target = 2)
        val w = Workspace(habits = listOf(h), logs = listOf(HabitLog(h.id, day.minusDays(1), 2)))
        assertEquals(1, Productivity.streak(w, h, day))
    }

    @Test fun timerCanRecoverAfterProcessDeath() {
        val t = ActiveTimer(id = "timer", totalSeconds = 60, endsAt = 60000)
        val w = Workspace(timer = t)
        assertEquals(30L, t.remaining(30000))
        val result = Productivity.finishTimer(w, 60000, day)
        assertNull(result.timer)
        assertEquals(60L, result.sessions.single().seconds)
        assertEquals(1, Productivity.finishTimer(result, 70000, day).sessions.size)
    }

    @Test fun breaksAreNotCountedAsFocus() {
        val t = ActiveTimer(mode = SessionMode.SHORT_BREAK, totalSeconds = 300, endsAt = 300000)
        val result = Productivity.finishTimer(Workspace(timer = t), 300000, day)
        assertTrue(result.sessions.isEmpty())
        assertNull(result.timer)
    }

    @Test fun pausedTimerRemainsPaused() {
        val t = ActiveTimer(totalSeconds = 300, remainingSeconds = 200)
        assertEquals(200L, t.remaining(500000))
        assertEquals(t, Productivity.finishTimer(Workspace(timer = t), 500000, day).timer)
    }
}
