package com.fleaudie.focusai.feature.settings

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
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts


@Composable
fun SettingsScreen(state: WorkspaceUiState, action: (WorkspaceAction) -> Unit) {
    val p = state.workspace.profile
    var profileEditor by remember { mutableStateOf(false) }
    var endpoint by remember(state.endpoint) { mutableStateOf(state.endpoint) }
    var restoreUri by remember { mutableStateOf<String?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { action(WorkspaceAction.Export(it.toString())) }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> restoreUri = uri?.toString() }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        action(WorkspaceAction.SaveProfile(p.copy(reminders = granted)))
    }
    ScreenColumn {
        PageHeading("Settings", "Profile, preferences and privacy.")
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(56.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(p.name.take(1).uppercase().ifBlank { "F" }, style = MaterialTheme.typography.headlineSmall) }
                }
                Spacer(Modifier.width(15.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.name.ifBlank { "FocusAI user" }, style = MaterialTheme.typography.titleLarge)
                    Text(p.intent, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { profileEditor = true }) { Icon(Icons.Rounded.Edit, "Edit profile") }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("Available: ${timeLabel(p.fromMinute)}–${timeLabel(p.untilMinute)}")
            Text("Focus session ${p.focusMinutes}m · daily goal ${p.dailyGoalMinutes}m", style = MaterialTheme.typography.bodySmall)
        }
        Panel {
            PanelHeading(Icons.Rounded.Palette, "Appearance")
            WrapRow {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(selected = p.theme == mode, onClick = { action(WorkspaceAction.SaveProfile(p.copy(theme = mode))) },
                        label = { Text(mode.name.lowercase().replaceFirstChar(Char::uppercase)) },
                        leadingIcon = if (p.theme == mode) { { Icon(Icons.Rounded.Check, null, Modifier.size(18.dp)) } } else null)
                }
            }
        }
        Panel {
            PanelHeading(Icons.Rounded.Notifications, "Reminders")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Task and habit reminders", style = MaterialTheme.typography.titleMedium)
                    Text("Background reminders are approximate.", style = MaterialTheme.typography.bodySmall)
                }
                Switch(p.reminders, { enabled ->
                    if (enabled && Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else action(WorkspaceAction.SaveProfile(p.copy(reminders = enabled)))
                })
            }
        }
        Panel {
            PanelHeading(Icons.Rounded.AutoAwesome, "AI connection", color = MaterialTheme.colorScheme.secondary)
            Pill(if (state.endpoint.isBlank()) "No endpoint saved" else "Endpoint saved", MaterialTheme.colorScheme.secondary)
            Text("Offline planning is always available. To connect a model, run the included local proxy or use a compatible HTTPS endpoint.")
            Field(endpoint, { endpoint = it.take(500) }, "Endpoint URL")
            Text("Debug: http://10.0.2.2:8787/rank or http://127.0.0.1:8787/rank with ADB reverse.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { action(WorkspaceAction.SaveEndpoint(endpoint.trim())) }, modifier = Modifier.fillMaxWidth()) { Text("Save connection") }
            Text("No provider key is stored in the APK. A proxy token, if needed, is entered per planning screen.", style = MaterialTheme.typography.bodySmall)
        }
        Panel {
            PanelHeading(Icons.Rounded.Lock, "Data & privacy")
            Text("Tasks, plans, habits and focus history are stored locally. Export a readable JSON backup and keep it in a private location.")
            OutlinedButton(onClick = { export.launch("FocusAI-backup.json") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.FileUpload, null); Spacer(Modifier.width(8.dp)); Text("Export backup") }
            OutlinedButton(onClick = { restore.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.FileDownload, null); Spacer(Modifier.width(8.dp)); Text("Restore backup") }
            Text("Restore replaces your current workspace after validation. Connection and active timer are not exported.", style = MaterialTheme.typography.bodySmall)
        }
        Panel {
            PanelHeading(Icons.Rounded.Info, "About FocusAI")
            Text("Plan smarter. Focus deeper.")
            Text("Version ${state.version.ifBlank { "—" }}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
    if (profileEditor) {
        var name by remember { mutableStateOf(p.name) }
        var intent by remember { mutableStateOf(p.intent) }
        var from by remember { mutableStateOf(timeLabel(p.fromMinute)) }
        var until by remember { mutableStateOf(timeLabel(p.untilMinute)) }
        var focus by remember { mutableStateOf(p.focusMinutes.toString()) }
        var goal by remember { mutableStateOf(p.dailyGoalMinutes.toString()) }
        val start = parseTime(from)
        val end = parseTime(until)
        val f = focus.toIntOrNull()?.takeIf { it in 1..180 }
        val g = goal.toIntOrNull()?.takeIf { it in 1..720 }
        EditorDialog("Edit profile", { profileEditor = false }, {
            action(WorkspaceAction.SaveProfile(p.copy(name = name.trim(), intent = intent.trim(), fromMinute = requireNotNull(start),
                untilMinute = requireNotNull(end), focusMinutes = requireNotNull(f), dailyGoalMinutes = requireNotNull(g))))
            profileEditor = false
        }, start != null && end != null && start < end && f != null && g != null) {
            Field(name, { name = it.take(100) }, "Name")
            Field(intent, { intent = it.take(300) }, "Intention")
            Field(from, { from = it.take(5) }, "Availability start (HH:MM)")
            Field(until, { until = it.take(5) }, "Availability end (HH:MM)")
            Field(focus, { focus = it.filter(Char::isDigit).take(3) }, "Focus session minutes")
            Field(goal, { goal = it.filter(Char::isDigit).take(3) }, "Daily goal minutes")
        }
    }
    restoreUri?.let { uri -> AlertDialog(onDismissRequest = { restoreUri = null }, title = { Text("Replace local data?") },
        text = { Text("Restore will replace tasks, goals, habits, plans, profile and focus history. Export a backup first if needed.") },
        confirmButton = { Button(onClick = { action(WorkspaceAction.Restore(uri)); restoreUri = null }) { Text("Restore") } },
        dismissButton = { TextButton(onClick = { restoreUri = null }) { Text("Cancel") } }) }
}
