package com.fleaudie.focusai.feature.goals

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.core.ui.*
import com.fleaudie.focusai.domain.usecase.Productivity
import java.time.LocalDate



@Composable
fun GoalsScreen(state: WorkspaceUiState, action: (WorkspaceAction) -> Unit, navigate: (String) -> Unit) {
    val w = state.workspace
    var editor by remember { mutableStateOf<Goal?>(null) }
    var delete by remember { mutableStateOf<Goal?>(null) }
    ScreenColumn {
        PageHeading("Your direction", "Track progress toward your goals.") {
            FilledIconButton(onClick = { editor = Goal(title = "", due = state.today.plusMonths(1)) }) { Icon(Icons.Rounded.Add, "New goal") }
        }
        if (w.goals.isEmpty()) EmptyPanel(Icons.Rounded.Flag, "Set your first goal", "Give your tasks a purpose by linking them to a goal.", "New goal") { editor = Goal(title = "", due = state.today.plusMonths(1)) }
        w.goals.forEach { goal ->
            val tasks = w.tasks.filter { it.goalId == goal.id }
            val completed = tasks.count { it.completed }
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Rounded.Flag)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(goal.title, style = MaterialTheme.typography.titleLarge)
                        Text("Due ${goal.due.pretty()}", style = MaterialTheme.typography.bodySmall)
                    }

                }
                if (goal.description.isNotBlank()) Text(goal.description)
                val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("$completed / ${tasks.size} tasks completed", style = MaterialTheme.typography.titleMedium)
                        ProgressBar(progress)
                    }
                    PercentageRing(progress, 62.dp)
                }
                tasks.take(5).forEach { TaskRow(it, { action(WorkspaceAction.ToggleTask(it.id)) }, { navigate("Tasks") }) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                WrapRow {
                    TextButton(onClick = { navigate("Tasks") }) { Text("Manage linked tasks") }
                    TextButton(onClick = { editor = goal }) { Text("Edit goal") }
                    IconButton(onClick = { delete = goal }) { Icon(Icons.Rounded.DeleteOutline, "Delete goal") }
                }
            }
        }
    }
    editor?.let { g ->
        var title by remember { mutableStateOf(g.title) }
        var description by remember { mutableStateOf(g.description) }
        var due by remember { mutableStateOf(g.due.toString()) }
        val day = runCatching { LocalDate.parse(due) }.getOrNull()?.takeIf { it.year in 2000..2100 }
        EditorDialog(if (g.title.isBlank()) "New goal" else "Edit goal", { editor = null }, {
            action(WorkspaceAction.SaveGoal(g.copy(title = title.trim(), description = description, due = requireNotNull(day)))); editor = null
        }, title.isNotBlank() && day != null) {
            Field(title, { title = it.take(200) }, "Goal")
            Field(description, { description = it.take(2000) }, "Description", false)
            Field(due, { due = it.take(10) }, "Target date (YYYY-MM-DD)")
        }
    }
    delete?.let { g -> ConfirmDelete(g.title, { delete = null }) { action(WorkspaceAction.DeleteGoal(g.id)); delete = null } }
}
