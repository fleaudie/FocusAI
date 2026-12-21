package com.fleaudie.focusai.feature.planner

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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.core.ui.*
import com.fleaudie.focusai.domain.usecase.Productivity
import java.time.LocalDate



@Composable
fun PlannerScreen(state: WorkspaceUiState, action: (WorkspaceAction) -> Unit, navigate: (String) -> Unit) {
    val w = state.workspace
    var dateText by rememberSaveable { mutableStateOf(state.today.toString()) }
    val date = LocalDate.parse(dateText)
    var mode by rememberSaveable { mutableStateOf("Week") }
    var edit by remember { mutableStateOf<PlanBlock?>(null) }
    val blocks = w.blocks.filter { it.date == date }.sortedBy { it.start }
    ScreenColumn {
        PageHeading("Plan your time", "Your schedule and time blocks.") {
            IconButton(onClick = { navigate("Tasks") }) { Icon(Icons.Rounded.List, "All tasks") }
        }
        WrapRow {
            listOf("Day", "Week", "Month").forEach { FilterChip(mode == it, { mode = it }, { Text(it) }) }
        }
        Panel {
            DateSelector(date) { dateText = it.toString() }
            if (mode == "Week") {
                val first = date.minusDays((date.dayOfWeek.value - 1).toLong())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(7) { i ->
                        val day = first.plusDays(i.toLong())
                        Surface(Modifier.weight(1f).heightIn(min = 52.dp).semantics {
                            contentDescription = day.pretty()
                            selected = day == date
                        }.clickable { dateText = day.toString() }, shape = MaterialTheme.shapes.small,
                            color = if (day == date) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow) {
                            Column(Modifier.padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(day.dayOfWeek.name.take(1), style = MaterialTheme.typography.labelSmall, color = if (day == date) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, color = if (day == date) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                if (w.blocks.any { it.date == day }) Box(Modifier.size(5.dp).background(if (day == date) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary, CircleShape))
                                else Spacer(Modifier.size(5.dp))
                            }
                        }
                    }
                }
            }
            if (mode == "Month") {
                val first = date.withDayOfMonth(1)
                Text(first.month.name.lowercase().replaceFirstChar(Char::uppercase) + " " + first.year, style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth()) { listOf("M","T","W","T","F","S","S").forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall) } }
                val offset = first.dayOfWeek.value - 1
                repeat((offset + date.lengthOfMonth() + 6) / 7) { week ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) { weekday ->
                            val n = week * 7 + weekday - offset + 1
                            if (n !in 1..date.lengthOfMonth()) Spacer(Modifier.weight(1f).height(48.dp))
                            else {
                                val day = first.withDayOfMonth(n)
                                Surface(Modifier.weight(1f).heightIn(min = 48.dp).semantics { contentDescription = day.pretty(); selected = day == date }.clickable { dateText = day.toString() }, shape = MaterialTheme.shapes.small,
                                    color = if (day == date) MaterialTheme.colorScheme.primaryContainer else Color.Transparent) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                        Text(n.toString(), style = MaterialTheme.typography.bodyMedium)
                                        if (w.blocks.any { it.date == day }) Box(Modifier.size(4.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                                    }
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { dateText = date.minusMonths(1).toString() }) { Text("Previous") }
                    TextButton(onClick = { dateText = date.plusMonths(1).toString() }) { Text("Next") }
                }
            }
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconTile(Icons.Rounded.Timer)
                Column(Modifier.weight(1f)) {
                    Text("Scheduled", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(durationLabel(blocks.sumOf { it.duration }), style = MaterialTheme.typography.headlineMedium)
                }
                Text("${blocks.size} blocks", style = MaterialTheme.typography.labelMedium)
            }
            ProgressBar(blocks.sumOf { it.duration }.toFloat() / (w.profile.untilMinute - w.profile.fromMinute).coerceAtLeast(1))
            Text("Compared with your daily available minutes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        WrapRow {
            FilledTonalButton(onClick = { navigate("Assistant") }) { Icon(Icons.Rounded.AutoAwesome, null); Spacer(Modifier.width(6.dp)); Text("Generate smart plan") }
            OutlinedButton(onClick = { navigate("Tasks") }) { Text("Manage tasks") }
        }
        SectionTitle("Timeline", "Add block") {
            val task = w.tasks.firstOrNull { !it.completed }
            if (task == null) navigate("Tasks") else edit = PlanBlock(taskId = task.id, date = date, start = w.profile.fromMinute, duration = task.minutes)
        }
        if (blocks.isEmpty()) EmptyPanel(Icons.Rounded.EventNote, "Nothing scheduled", "Add a block manually or generate a smart plan.", "Smart plan") { navigate("Assistant") }
        else blocks.forEach { block ->
            val task = w.tasks.firstOrNull { it.id == block.taskId }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.widthIn(min = 48.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(timeLabel(block.start), style = MaterialTheme.typography.labelLarge)
                    Text(timeLabel(block.start + block.duration), style = MaterialTheme.typography.labelSmall)
                }
                Panel(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconTile(if (task?.completed == true) Icons.Rounded.CheckCircle else Icons.Rounded.EventNote,
                            color = if (task?.completed == true) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary, size = 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text(task?.title.orEmpty(), style = MaterialTheme.typography.titleMedium)
                            Text("${block.duration} min · ${task?.category.orEmpty()}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    WrapRow {
                        TextButton(onClick = { action(WorkspaceAction.ToggleTask(block.taskId)) }) { Text(if (task?.completed == true) "Reopen" else "Complete") }
                        IconButton(onClick = { edit = block }) { Icon(Icons.Rounded.Edit, "Edit time block") }
                        IconButton(onClick = { action(WorkspaceAction.DeleteBlock(block.id)) }) { Icon(Icons.Rounded.Close, "Remove time block") }
                    }
                }
            }
        }
    }
    edit?.let { block ->
        var selected by remember(block.id) { mutableStateOf(block.taskId) }
        var start by remember(block.id) { mutableStateOf(timeLabel(block.start)) }
        var duration by remember(block.id) { mutableStateOf(block.duration.toString()) }
        val minute = parseTime(start)?.takeIf { it < 1440 }
        val length = duration.toIntOrNull()?.takeIf { it in 1..720 }
        val valid = minute != null && length != null && minute + length <= 1440 &&
            blocks.none { it.id != block.id && minute < it.start + it.duration && minute + length > it.start }
        EditorDialog("Time block", { edit = null }, {
            action(WorkspaceAction.SaveBlock(block.copy(taskId = selected, start = requireNotNull(minute), duration = requireNotNull(length))))
            edit = null
        }, valid) {
            Text("Choose task", style = MaterialTheme.typography.titleSmall)
            w.tasks.filter { !it.completed || it.id == selected }.forEach { FilterChip(selected == it.id, { selected = it.id }, { Text(it.title, maxLines = 1) }) }
            Field(start, { start = it.take(5) }, "Start (HH:MM)")
            Field(duration, { duration = it.filter(Char::isDigit).take(3) }, "Minutes")
            if (!valid) Text("Enter a valid, non-overlapping time block.", color = MaterialTheme.colorScheme.error)
        }
    }
}
