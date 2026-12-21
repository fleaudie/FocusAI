package com.fleaudie.focusai.feature.tasks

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
fun TasksScreen(state: WorkspaceUiState, action: (WorkspaceAction) -> Unit) {
    val w = state.workspace
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Open") }
    var prioritySort by rememberSaveable { mutableStateOf(true) }
    var editor by remember { mutableStateOf<Task?>(null) }
    var deleting by remember { mutableStateOf<Task?>(null) }
    val filtered = w.tasks.filter {
        (filter == "All" || (filter == "Done") == it.completed) &&
            (it.title + " " + it.category + " " + it.tags + " " + it.notes).contains(search, ignoreCase = true)
    }.let { if (prioritySort) it.sortedWith(compareByDescending<Task> { t -> t.priority.ordinal }.thenBy { t -> t.date }) else it.sortedBy { t -> t.date } }
    ScreenColumn {
        PageHeading("Your tasks", "${w.tasks.count { !it.completed }} open · ${w.tasks.count { it.completed }} completed") {
            FilledIconButton(onClick = { editor = Task(title = "", date = state.today) }) { Icon(Icons.Rounded.Add, "New task") }
        }
        OutlinedTextField(
            search, { search = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Search tasks") },
            placeholder = { Text("Title, tags or category") }, singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = if (search.isNotEmpty()) { { IconButton(onClick = { search = "" }) { Icon(Icons.Rounded.Close, "Clear search") } } } else null,
            shape = MaterialTheme.shapes.medium,
        )
        WrapRow {
            listOf("Open", "All", "Done").forEach { name -> FilterChip(selected = filter == name, onClick = { filter = name }, label = { Text(name) }) }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${filtered.size} ${if (filtered.size == 1) "task" else "tasks"}", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { prioritySort = !prioritySort }) {
                Icon(Icons.Rounded.Sort, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(if (prioritySort) "By priority" else "By due date")
            }
        }
        if (filtered.isEmpty()) EmptyPanel(Icons.Rounded.TaskAlt, "No tasks here", "Create a task or adjust your filters.", "New task") { editor = Task(title = "", date = state.today) }
        filtered.forEach { task ->
            Panel {
                TaskRow(task, { action(WorkspaceAction.ToggleTask(task.id)) }, { editor = task })
                if (task.notes.isNotBlank()) Text(task.notes, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                if (task.subtasks.isNotEmpty()) {
                    Text("${task.subtasks.count { it.done }} of ${task.subtasks.size} checklist items", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ProgressBar(task.subtasks.count { it.done }.toFloat() / task.subtasks.size)
                    task.subtasks.forEach { sub ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(sub.done, { action(WorkspaceAction.ToggleSubtask(task.id, sub.id)) })
                            Text(sub.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                WrapRow {
                    if (task.repeat != Repeat.NONE) Pill(task.repeat.name.lowercase().replaceFirstChar(Char::uppercase))
                    if (task.date.isBefore(state.today) && !task.completed) Pill("Overdue", MaterialTheme.colorScheme.error)
                    IconButton(onClick = { editor = task }) { Icon(Icons.Rounded.Edit, "Edit ${task.title}") }
                    IconButton(onClick = { deleting = task }) { Icon(Icons.Rounded.DeleteOutline, "Delete ${task.title}") }
                }
            }
        }
    }
    editor?.let { TaskEditor(it, w.goals, { editor = null }) { task -> action(WorkspaceAction.SaveTask(task)); editor = null } }
    deleting?.let { task -> ConfirmDelete(task.title, { deleting = null }) { action(WorkspaceAction.DeleteTask(task.id)); deleting = null } }
}

@Composable
private fun TaskEditor(task: Task, goals: List<Goal>, dismiss: () -> Unit, save: (Task) -> Unit) {
    var title by remember { mutableStateOf(task.title) }
    var notes by remember { mutableStateOf(task.notes) }
    var category by remember { mutableStateOf(task.category) }
    var tags by remember { mutableStateOf(task.tags) }
    var date by remember { mutableStateOf(task.date.toString()) }
    var minutes by remember { mutableStateOf(task.minutes.toString()) }
    var priority by remember { mutableStateOf(task.priority) }
    var repeat by remember { mutableStateOf(task.repeat) }
    var goal by remember { mutableStateOf(task.goalId) }
    var reminder by remember { mutableStateOf(task.reminderMinute?.let(::timeLabel).orEmpty()) }
    var subs by remember { mutableStateOf(task.subtasks) }
    var newSub by remember { mutableStateOf("") }
    val parsed = runCatching { LocalDate.parse(date) }.getOrNull()?.takeIf { it.year in 2000..2100 }
    val duration = minutes.toIntOrNull()?.takeIf { it in 1..720 }
    val reminderValue = parseTime(reminder)?.takeIf { it < 1440 }
    val valid = title.isNotBlank() && parsed != null && duration != null && (reminder.isBlank() || reminderValue != null)
    EditorDialog(if (task.title.isBlank()) "New task" else "Edit task", dismiss, {
        save(task.copy(title = title.trim(), notes = notes.trim(), category = category.ifBlank { "Personal" }, tags = tags,
            date = requireNotNull(parsed), minutes = requireNotNull(duration), priority = priority, repeat = repeat,
            goalId = goal, reminderMinute = reminderValue, subtasks = subs))
    }, valid) {
        Field(title, { title = it.take(200) }, "Task name")
        Field(notes, { notes = it.take(4000) }, "Notes", false)
        Field(category, { category = it.take(80) }, "Category")
        Field(tags, { tags = it.take(200) }, "Tags (comma separated)")
        Field(date, { date = it.take(10) }, "Due date (YYYY-MM-DD)")
        Field(minutes, { minutes = it.filter(Char::isDigit).take(3) }, "Estimated minutes (1–720)")
        Text("Priority", style = MaterialTheme.typography.titleSmall)
        WrapRow {
            Priority.entries.forEach { p -> FilterChip(priority == p, { priority = p }, { Text(p.name.lowercase()) }) }
        }
        Text("Repeat", style = MaterialTheme.typography.titleSmall)
        WrapRow {
            Repeat.entries.forEach { r -> FilterChip(repeat == r, { repeat = r }, { Text(r.name.lowercase()) }) }
        }
        Field(reminder, { reminder = it.take(5) }, "Reminder (HH:MM, optional)")
        Text("Linked goal", style = MaterialTheme.typography.titleSmall)
        FilterChip(goal == null, { goal = null }, { Text("None") })
        goals.forEach { g -> FilterChip(goal == g.id, { goal = g.id }, { Text(g.title, maxLines = 1) }) }
        Text("Subtasks", style = MaterialTheme.typography.titleSmall)
        subs.forEach { s ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(s.done, { done -> subs = subs.map { if (it.id == s.id) it.copy(done = done) else it } })
                Text(s.title, Modifier.weight(1f))
                IconButton(onClick = { subs = subs.filterNot { it.id == s.id } }) { Icon(Icons.Rounded.Close, "Remove subtask") }
            }
        }
        Field(newSub, { newSub = it.take(200) }, "New subtask")
        OutlinedButton(onClick = { subs = subs + Subtask(title = newSub.trim()); newSub = "" }, enabled = newSub.isNotBlank() && subs.size < 100) { Text("Add subtask") }
    }
}
