package com.fleaudie.focusai.domain.usecase

import com.fleaudie.focusai.core.model.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PlannerEngineTest {
    private val day = LocalDate.of(2026, 12, 21)
    private val profile = Profile(fromMinute = 540, untilMinute = 600)
    private fun task(id: String, minutes: Int, priority: Priority = Priority.NORMAL, date: LocalDate = day) =
        Task(id = id, title = id, date = date, minutes = minutes, priority = priority)

    @Test fun prioritiesAndBreaks() {
        val w = Workspace(profile, tasks = listOf(task("low", 25, Priority.LOW), task("high", 25, Priority.HIGH)))
        val result = PlannerEngine.generate(w, day)
        assertEquals(listOf("high", "low"), result.blocks.map { it.taskId })
        assertEquals(listOf(540, 570), result.blocks.map { it.start })
        assertTrue(result.unscheduled.isEmpty())
        assertTrue(PlannerEngine.validBlocks(result.blocks, w))
    }

    @Test fun noOverbooking() {
        val w = Workspace(profile, tasks = listOf(task("a", 60), task("b", 1, Priority.LOW)))
        val result = PlannerEngine.generate(w, day)
        assertEquals(listOf("a"), result.blocks.map { it.taskId })
        assertEquals(listOf("b"), result.unscheduled)
    }

    @Test fun incompleteFutureTasksExcludedFromDaily() {
        val w = Workspace(profile, tasks = listOf(task("future", 25, date = day.plusDays(1)), task("done", 25).copy(completed = true)))
        assertTrue(PlannerEngine.generate(w, day).blocks.isEmpty())
    }

    @Test fun invalidAiFallsBack() {
        val w = Workspace(profile, tasks = listOf(task("a", 20), task("b", 20)))
        val result = PlannerEngine.generate(w, day, AiRanking(listOf("a", "unknown"), "invalid"))
        assertFalse(result.isAi)
        assertEquals(setOf("a","b"), result.blocks.map { it.taskId }.toSet())
    }

    @Test fun validAiOrder() {
        val w = Workspace(profile, tasks = listOf(task("a", 20), task("b", 20)))
        val result = PlannerEngine.generate(w, day, AiRanking(listOf("b", "a"), "Model ordering"))
        assertTrue(result.isAi)
        assertEquals("b", result.blocks.first().taskId)
    }

    @Test fun weeklyPlanUsesMultipleDays() {
        val w = Workspace(profile, tasks = listOf(task("a", 60), task("b", 60, date = day.plusDays(1))))
        val result = PlannerEngine.generate(w, day, days = 7)
        assertEquals(listOf(day, day.plusDays(1)), result.blocks.map { it.date })
        assertEquals(7, result.days)
        assertTrue(PlannerEngine.validBlocks(result.blocks, w))
    }

    @Test fun overlappingBlocksRejected() {
        val w = Workspace(tasks = listOf(task("a", 30), task("b", 40)))
        val blocks = listOf(PlanBlock(taskId = "a", date = day, start = 540, duration = 30),
            PlanBlock(taskId = "b", date = day, start = 550, duration = 40))
        assertFalse(PlannerEngine.validBlocks(blocks, w))
    }

    @Test fun unknownTaskRejected() {
        assertFalse(PlannerEngine.validBlocks(listOf(PlanBlock(taskId = "unknown", date = day, start = 540, duration = 30)), Workspace()))
    }
}
