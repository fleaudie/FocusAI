package com.fleaudie.focusai.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.core.ui.*
import com.fleaudie.focusai.domain.usecase.Productivity

@Composable
fun TodayScreen(state: WorkspaceUiState, action: (WorkspaceAction) -> Unit, navigate: (String) -> Unit) {
    val w = state.workspace
    val today = state.today
    val tasks = w.tasks.filter { it.date == today || (!it.completed && it.date.isBefore(today)) }
    val completed = tasks.count { it.completed }
    val open = tasks.size - completed
    val focus = Productivity.focusMinutes(w, today)
    val habits = w.habits.filter { today.dayOfWeek.value in it.days && !today.isBefore(it.started) }
    val doneHabits = habits.count { Productivity.count(w, it, today) >= it.target }
    val blocks = w.blocks.filter { it.date == today }.sortedBy { it.start }
    val ratio = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
    ScreenColumn {
        PageHeading("Hello, ${w.profile.name.ifBlank { "there" }}", today.pretty())
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Today at a glance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (tasks.isEmpty()) "Plan your day" else if (open == 0) "All tasks done" else if (open == 1) "1 task left" else "$open tasks left",
                        style = MaterialTheme.typography.headlineMedium)
                    Text("$completed of ${tasks.size} completed", style = MaterialTheme.typography.bodySmall)
                }
                PercentageRing(ratio, 80.dp)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconTile(Icons.Rounded.Timer, color = MaterialTheme.colorScheme.secondary)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Focus time", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${durationLabel(focus)} / ${durationLabel(w.profile.dailyGoalMinutes)}", style = MaterialTheme.typography.titleMedium)
                    ProgressBar(focus.toFloat() / w.profile.dailyGoalMinutes, MaterialTheme.colorScheme.secondary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconTile(Icons.Rounded.LocalFireDepartment, color = MaterialTheme.colorScheme.tertiary)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Habits", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$doneHabits of ${habits.size} complete", style = MaterialTheme.typography.titleMedium)
                    ProgressBar(if (habits.isEmpty()) 0f else doneHabits.toFloat() / habits.size, MaterialTheme.colorScheme.tertiary)
                }
            }
        }
        WrapRow {
            Button(onClick = { navigate("Focus") }) {
                Icon(Icons.Rounded.PlayArrow, null, Modifier.size(19.dp)); Spacer(Modifier.width(6.dp)); Text("Start focus")
            }
            OutlinedButton(onClick = { navigate("Tasks") }) {
                Icon(Icons.Rounded.TaskAlt, null, Modifier.size(19.dp)); Spacer(Modifier.width(6.dp)); Text("Tasks")
            }
            OutlinedButton(onClick = { navigate("Goals") }) {
                Icon(Icons.Rounded.Flag, null, Modifier.size(19.dp)); Spacer(Modifier.width(6.dp)); Text("Goals")
            }
        }
        AiHero("Make time for your priorities.", "Turn your tasks and available hours into a realistic schedule.", "Plan my day") { navigate("Assistant") }
        SectionTitle("Today's schedule", "Calendar") { navigate("Plan") }
        if (blocks.isEmpty()) EmptyPanel(Icons.Rounded.CalendarToday, "Room to plan", "Add a time block or generate a smart plan.", "Open planner") { navigate("Plan") }
        else Panel {
            blocks.forEachIndexed { index, block ->
                val task = w.tasks.firstOrNull { it.id == block.taskId }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(timeLabel(block.start), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        Text(timeLabel(block.start + block.duration), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(Modifier.width(3.dp).height(44.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                    Column(Modifier.weight(1f)) {
                        Text(task?.title.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        Text("${block.duration} min · ${task?.category.orEmpty()}", style = MaterialTheme.typography.bodySmall)
                    }
                    Checkbox(task?.completed == true, { action(WorkspaceAction.ToggleTask(block.taskId)) })
                }
                if (index < blocks.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
        SectionTitle("Tasks to tackle", "All tasks") { navigate("Tasks") }
        if (tasks.isEmpty()) EmptyPanel(Icons.Rounded.CheckCircle, "A fresh start", "Create your first task.", "Add task") { navigate("Tasks") }
        else Panel {
            tasks.sortedWith(compareBy<Task> { it.completed }.thenByDescending { it.priority.ordinal }).take(5).forEach { task ->
                TaskRow(task, { action(WorkspaceAction.ToggleTask(task.id)) }, { navigate("Tasks") })
            }
        }
    }
}
