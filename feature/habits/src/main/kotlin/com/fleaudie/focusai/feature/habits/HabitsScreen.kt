package com.fleaudie.focusai.feature.habits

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
fun HabitsScreen(state: WorkspaceUiState, action: (WorkspaceAction) -> Unit) {
    val w = state.workspace
    var dateText by rememberSaveable { mutableStateOf(state.today.toString()) }
    val date = LocalDate.parse(dateText)
    var editor by remember { mutableStateOf<Habit?>(null) }
    var delete by remember { mutableStateOf<Habit?>(null) }
    val scheduled = w.habits.filter { date.dayOfWeek.value in it.days && !date.isBefore(it.started) }
    val completed = scheduled.count { Productivity.count(w, it, date) >= it.target }
    ScreenColumn {
        PageHeading("Small wins", "Track your daily habits.") {
            FilledIconButton(onClick = { editor = Habit(title = "", started = state.today) }) { Icon(Icons.Rounded.Add, "New habit") }
        }
        Panel {
            DateSelector(date) { dateText = it.coerceAtMost(state.today).toString() }
            val ratio = if (scheduled.isEmpty()) 0f else completed.toFloat() / scheduled.size
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("$completed of ${scheduled.size} completed", style = MaterialTheme.typography.headlineMedium)
                    Text("Scheduled habits", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PercentageRing(ratio, 74.dp, MaterialTheme.colorScheme.tertiary)
            }
        }
        if (w.habits.isEmpty()) EmptyPanel(Icons.Rounded.LocalFireDepartment, "Start something good", "Try reading, stretching or practicing a new skill.", "Create habit") { editor = Habit(title = "", started = state.today) }
        w.habits.forEach { habit ->
            val count = Productivity.count(w, habit, date)
            val available = habit in scheduled
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Rounded.LocalFireDepartment, color = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(habit.title, style = MaterialTheme.typography.titleLarge)
                        if (habit.description.isNotBlank()) Text(habit.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
                WrapRow {
                    Pill("${Productivity.streak(w, habit, state.today)} streak", MaterialTheme.colorScheme.tertiary)
                    Pill("Best ${Productivity.longest(w, habit, state.today)}")
                    Pill("${(Productivity.consistency(w, habit, state.today)*100).toInt()}% / 30d")
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    repeat(7) { i ->
                        val day = state.today.minusDays((6-i).toLong())
                        val hit = Productivity.count(w, habit, day) >= habit.target
                        Column(Modifier.weight(1f).heightIn(min = 48.dp).clickable(onClickLabel = "Select ${day.pretty()}") { dateText = day.toString() }.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(day.dayOfWeek.name.take(1), style = MaterialTheme.typography.labelSmall)
                            Surface(Modifier.size(32.dp), shape = CircleShape,
                                color = if (hit) MaterialTheme.colorScheme.tertiaryContainer else if (day == date) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (hit) Icon(Icons.Rounded.Check, "Completed ${day.pretty()}", Modifier.size(16.dp), MaterialTheme.colorScheme.tertiary)
                                    else Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
                ProgressBar(count.toFloat() / habit.target, MaterialTheme.colorScheme.tertiary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (available) "$count / ${habit.target} · ${date.pretty()}" else "Not scheduled", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    OutlinedIconButton(onClick = { action(WorkspaceAction.CheckHabit(habit.id, date, -1)) }, enabled = available && count > 0) { Icon(Icons.Rounded.Remove, "Remove check-in") }
                    FilledIconButton(onClick = { action(WorkspaceAction.CheckHabit(habit.id, date, 1)) }, enabled = available && count < habit.target) { Icon(Icons.Rounded.Add, "Check in") }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { editor = habit }) { Text("Edit") }
                    IconButton(onClick = { delete = habit }) { Icon(Icons.Rounded.DeleteOutline, "Delete habit") }
                }
            }
        }
    }
    editor?.let { h ->
        var title by remember { mutableStateOf(h.title) }
        var description by remember { mutableStateOf(h.description) }
        var target by remember { mutableStateOf(h.target.toString()) }
        var days by remember { mutableStateOf(h.days) }
        var reminder by remember { mutableStateOf(h.reminderMinute?.let(::timeLabel).orEmpty()) }
        val n = target.toIntOrNull()?.takeIf { it in 1..100 }
        val r = parseTime(reminder)?.takeIf { it < 1440 }
        EditorDialog(if (h.title.isBlank()) "New habit" else "Edit habit", { editor = null }, {
            action(WorkspaceAction.SaveHabit(h.copy(title = title.trim(), description = description, target = requireNotNull(n), days = days, reminderMinute = r)))
            editor = null
        }, title.isNotBlank() && n != null && days.isNotEmpty() && (reminder.isBlank() || r != null)) {
            Field(title, { title = it.take(200) }, "Habit name")
            Field(description, { description = it.take(1000) }, "Why it matters", false)
            Field(target, { target = it.filter(Char::isDigit).take(3) }, "Daily target (1–100)")
            Text("Scheduled days")
            listOf(listOf(1,2,3,4), listOf(5,6,7)).forEach { line ->
                WrapRow {
                    line.forEach { day -> FilterChip(day in days, { days = if (day in days) days - day else days + day },
                        { Text(java.time.DayOfWeek.of(day).name.take(3)) }) }
                }
            }
            Field(reminder, { reminder = it.take(5) }, "Reminder (HH:MM, optional)")
        }
    }
    delete?.let { h -> ConfirmDelete(h.title, { delete = null }) { action(WorkspaceAction.DeleteHabit(h.id)); delete = null } }
}
