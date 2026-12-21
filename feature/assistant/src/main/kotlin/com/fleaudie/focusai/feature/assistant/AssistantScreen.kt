package com.fleaudie.focusai.feature.assistant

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
fun AssistantScreen(state: WorkspaceUiState, action: (WorkspaceAction) -> Unit, navigate: (String) -> Unit) {
    val w = state.workspace
    var dateText by rememberSaveable { mutableStateOf(state.today.toString()) }
    val date = LocalDate.parse(dateText)
    var days by rememberSaveable { mutableIntStateOf(1) }
    var remote by remember { mutableStateOf(false) }
    var token by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }
    val available = w.tasks.count { !it.completed && !it.date.isAfter(date.plusDays((days - 1).toLong())) }
    val preview = state.suggestion
    var kindName by rememberSaveable { mutableStateOf(AdviceKind.BREAKDOWN.name) }
    val kind = AdviceKind.valueOf(kindName)
    var selectedTask by rememberSaveable { mutableStateOf<String?>(null) }
    ScreenColumn {
        PageHeading("Intelligent planner", "Build a schedule or get personalized suggestions.")
        Panel(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
            PanelHeading(Icons.Rounded.AutoAwesome, "Planning assistant",
                "Nothing is saved until you approve it.", MaterialTheme.colorScheme.onSecondaryContainer)
            WrapRow {
                Pill(if (state.endpoint.isBlank()) "Offline mode" else "Endpoint configured", MaterialTheme.colorScheme.onSecondaryContainer)
                if (remote && consent) Pill("AI requested", MaterialTheme.colorScheme.onSecondaryContainer)
            }
            TextButton(onClick = { navigate("Settings") }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSecondaryContainer)) {
                Icon(Icons.Rounded.Settings, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Connection settings")
            }
        }
        SectionTitle("Plan your schedule")
        Panel {
            DateSelector(date) { if (!state.generating) { dateText = it.toString(); action(WorkspaceAction.DismissPlan) } }
            WrapRow {
                listOf(1, 7).forEach { n -> FilterChip(days == n, { if (!state.generating) { days = n; action(WorkspaceAction.DismissPlan) } }, { Text(if (n == 1) "Daily" else "Weekly") }) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconTile(Icons.Rounded.CalendarMonth)
                Column(Modifier.weight(1f)) {
                    Text("Available window", style = MaterialTheme.typography.bodySmall)
                    Text("${timeLabel(w.profile.fromMinute)}–${timeLabel(w.profile.untilMinute)}", style = MaterialTheme.typography.titleMedium)
                }
            }
            Text("$available eligible tasks · includes overdue tasks", style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Use connected AI", style = MaterialTheme.typography.titleMedium)
                    Text(if (state.endpoint.isBlank()) "No endpoint configured" else "Optional opt-in · local fallback available", style = MaterialTheme.typography.bodySmall)
                }
                Switch(remote, { remote = it; consent = false }, enabled = state.endpoint.isNotBlank() && !state.generating && !state.advising)
            }
            if (remote) {
                OutlinedTextField(token, { token = it.take(500) }, modifier = Modifier.fillMaxWidth(), label = { Text("Proxy token (optional)") },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(), singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(consent, { consent = it })
                    Text("I agree to send task titles, dates, priorities, my planning preferences and relevant activity summaries to the configured endpoint.", style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(onClick = { action(WorkspaceAction.GeneratePlan(date, remote, token, days)) }, enabled = available > 0 && !state.generating && !state.advising && (!remote || consent),
                modifier = Modifier.fillMaxWidth()) {
                if (state.generating) { CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(Modifier.width(8.dp)); Text("Generating…") }
                else { Icon(Icons.Rounded.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text(if (remote) "Generate AI-assisted plan" else "Generate offline plan") }
            }
            if (available == 0) TextButton(onClick = { navigate("Tasks") }) { Text("Create tasks first") }
        }
        if (preview != null) {
            Panel {
                Pill(if (preview.isAi) "AI-assisted plan" else "Offline smart plan", if (preview.isAi) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Plan preview · ${preview.startDate?.pretty().orEmpty()}", style = MaterialTheme.typography.headlineSmall)
                Text("${preview.blocks.size} blocks · ${durationLabel(preview.blocks.sumOf { it.duration })}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(preview.reason, style = MaterialTheme.typography.bodyMedium)
                preview.blocks.forEach { b ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(timeLabel(b.start), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Column(Modifier.weight(1f)) {
                            Text(w.tasks.firstOrNull { it.id == b.taskId }?.title ?: "Task removed", style = MaterialTheme.typography.titleMedium)
                            Text("${b.date.pretty()} · ${b.duration} min", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                if (preview.unscheduled.isNotEmpty()) Text("${preview.unscheduled.size} tasks did not fit. These remain on your task list.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Applying replaces existing time blocks in the selected period. Tasks are not deleted.", style = MaterialTheme.typography.bodySmall)
                Button(onClick = { action(WorkspaceAction.ApplyPlan(preview.startDate ?: date)) }, enabled = preview.blocks.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Approve & apply") }
                OutlinedButton(onClick = { action(WorkspaceAction.DismissPlan) }, modifier = Modifier.fillMaxWidth()) { Text("Discard") }
            }
        }
        Panel {
            PanelHeading(Icons.Rounded.AutoAwesome, "Smart suggestions", "Choose the kind of help you need.")
            WrapRow {
                listOf(AdviceKind.BREAKDOWN to "Task breakdown", AdviceKind.HABITS to "Habit ideas", AdviceKind.REVIEW to "Weekly review").forEach { (k, label) ->
                    FilterChip(kind == k, { if (!state.advising) { kindName = k.name; action(WorkspaceAction.DismissAdvice) } }, { Text(label) })
                }
            }
            if (kind == AdviceKind.BREAKDOWN) {
                Text("Choose a task", style = MaterialTheme.typography.titleSmall)
                w.tasks.filterNot { it.completed }.take(30).forEach { t ->
                    FilterChip(selectedTask == t.id, { selectedTask = t.id }, { Text(t.title, maxLines = 1) })
                }
            }
            Button(onClick = { action(WorkspaceAction.GenerateAdvice(kind, selectedTask, remote, token)) },
                enabled = !state.advising && !state.generating && (!remote || consent) &&
                    (kind != AdviceKind.BREAKDOWN || w.tasks.any { it.id == selectedTask && !it.completed }),
                modifier = Modifier.fillMaxWidth()) {
                if (state.advising) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(8.dp))
                } else {
                    Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                }
                Text(if (state.advising) "Preparing…" else "Get suggestions")
            }
            state.advice?.let { advice ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Pill(if (advice.isAi) "AI-generated suggestions" else "Local suggestions", if (advice.isAi) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                advice.items.forEachIndexed { index, item ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text((index + 1).toString(), Modifier.padding(horizontal = 9.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Text(item, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        if (advice.kind == AdviceKind.HABITS) IconButton(onClick = { action(WorkspaceAction.AddSuggestedHabit(item)) }) { Icon(Icons.Rounded.Add, "Add suggested habit") }
                    }
                }
                if (advice.kind == AdviceKind.BREAKDOWN) OutlinedButton(onClick = { action(WorkspaceAction.ApplyBreakdown) }) { Text("Add checklist to task") }
                TextButton(onClick = { action(WorkspaceAction.DismissAdvice) }) { Text("Dismiss") }
            }
        }
        Panel {
            PanelHeading(Icons.Rounded.Info, "Planning rules")
            Text("Tasks are scheduled inside your availability with a five-minute buffer between blocks. Unknown task IDs or invalid AI responses trigger local fallback.")
            Text("Your data stays on your device unless you explicitly request connected AI.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
