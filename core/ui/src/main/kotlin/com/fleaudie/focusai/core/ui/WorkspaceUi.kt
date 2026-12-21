package com.fleaudie.focusai.core.ui

import com.fleaudie.focusai.core.model.*
import java.time.LocalDate

data class WorkspaceUiState(
    val workspace: Workspace = Workspace(),
    val loaded: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val today: LocalDate = LocalDate.now(),
    val now: Long = System.currentTimeMillis(),
    val endpoint: String = "",
    val suggestion: PlanSuggestion? = null,
    val generating: Boolean = false,
    val advice: AdviceSuggestion? = null,
    val advising: Boolean = false,
    val version: String = "",
)

sealed interface WorkspaceAction {
    data class SaveProfile(val value: Profile) : WorkspaceAction
    data class SaveTask(val value: Task) : WorkspaceAction
    data class DeleteTask(val id: String) : WorkspaceAction
    data class ToggleTask(val id: String) : WorkspaceAction
    data class ToggleSubtask(val taskId: String, val subtaskId: String) : WorkspaceAction
    data class SaveHabit(val habit: Habit) : WorkspaceAction
    data class DeleteHabit(val id: String) : WorkspaceAction
    data class CheckHabit(val id: String, val date: LocalDate, val delta: Int) : WorkspaceAction
    data class SaveGoal(val goal: Goal) : WorkspaceAction
    data class DeleteGoal(val id: String) : WorkspaceAction
    data class SaveBlock(val block: PlanBlock) : WorkspaceAction
    data class DeleteBlock(val id: String) : WorkspaceAction
    data class GeneratePlan(val date: LocalDate, val useAi: Boolean, val token: String = "", val days: Int = 1) : WorkspaceAction
    data class ApplyPlan(val date: LocalDate) : WorkspaceAction
    data object DismissPlan : WorkspaceAction
    data class GenerateAdvice(val kind: AdviceKind, val taskId: String?, val remote: Boolean, val token: String) : WorkspaceAction
    data object ApplyBreakdown : WorkspaceAction
    data class AddSuggestedHabit(val title: String) : WorkspaceAction
    data object DismissAdvice : WorkspaceAction
    data class StartTimer(val mode: SessionMode, val minutes: Int, val taskId: String?) : WorkspaceAction
    data object PauseTimer : WorkspaceAction
    data object ResumeTimer : WorkspaceAction
    data object CancelTimer : WorkspaceAction
    data class SaveEndpoint(val endpoint: String) : WorkspaceAction
    data class Export(val uri: String) : WorkspaceAction
    data class Restore(val uri: String) : WorkspaceAction
    data object ClearMessage : WorkspaceAction
    data object Retry : WorkspaceAction
}
