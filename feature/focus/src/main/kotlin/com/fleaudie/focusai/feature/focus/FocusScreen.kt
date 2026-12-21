package com.fleaudie.focusai.feature.focus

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.core.ui.*
import com.fleaudie.focusai.domain.usecase.Productivity
import java.time.LocalDate



@Composable
fun FocusScreen(state: WorkspaceUiState, action: (WorkspaceAction) -> Unit) {
    val w = state.workspace
    val timer = w.timer
    var modeName by rememberSaveable { mutableStateOf(SessionMode.FOCUS.name) }
    val mode = SessionMode.valueOf(modeName)
    var minutes by rememberSaveable { mutableStateOf(w.profile.focusMinutes.toString()) }
    var taskId by rememberSaveable { mutableStateOf<String?>(null) }
    var choosing by remember { mutableStateOf(false) }
    var cancel by remember { mutableStateOf(false) }
    val parsedMinutes = minutes.toIntOrNull()?.takeIf { it in 1..180 }
    val remaining = timer?.remaining(state.now) ?: ((parsedMinutes ?: 25) * 60L)
    val max = timer?.totalSeconds ?: remaining
    val progress = if (max == 0L) 0f else remaining.toFloat() / max
    ScreenColumn {
        PageHeading("Deep focus", "Focus sessions and restorative breaks.")
        if (timer == null) {
            WrapRow {
                listOf(SessionMode.FOCUS to "Focus", SessionMode.SHORT_BREAK to "Short break", SessionMode.LONG_BREAK to "Long break").forEach { (m, label) ->
                    FilterChip(mode == m, { modeName = m.name; minutes = when (m) { SessionMode.FOCUS -> w.profile.focusMinutes; SessionMode.SHORT_BREAK -> 5; SessionMode.LONG_BREAK -> 15 }.toString() }, { Text(label) })
                }
            }
        }
        val activeMode = timer?.mode ?: mode
        val ringColor = if (activeMode == SessionMode.FOCUS) Color(0xFFB7B8FF) else Color(0xFF79E0D0)
        val clock = String.format(java.util.Locale.ROOT, "%02d:%02d", remaining / 60, remaining % 60)
        val linkedTaskId = if (timer != null) timer.taskId else taskId
        val status = if (timer == null) "Ready to start" else if (timer.endsAt != null) "In progress" else "Paused"
        Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color(0xFF111626), contentColor = Color.White) {
            Column(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF222A45), Color(0xFF111626)))).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Surface(shape = CircleShape, color = ringColor.copy(alpha = .12f)) {
                    Text(activeMode.name.lowercase().replace('_', ' ').replaceFirstChar(Char::uppercase),
                        Modifier.padding(horizontal = 13.dp, vertical = 6.dp), color = ringColor, style = MaterialTheme.typography.labelMedium)
                }
                BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val largeText = LocalDensity.current.fontScale > 1.35f || maxWidth < 220.dp
                    if (largeText) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProgressRing(progress, Modifier.size(100.dp), color = ringColor, track = Color(0xFF394057), thickness = 9.dp) {
                                Icon(Icons.Rounded.Timer, null, tint = ringColor, modifier = Modifier.size(32.dp))
                            }
                            Text(clock, color = Color.White, style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"))
                            Text(status, color = Color(0xFFC5C9DF), style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        ProgressRing(progress, Modifier.widthIn(max = 260.dp).fillMaxWidth().aspectRatio(1f),
                            color = ringColor, track = Color(0xFF394057), thickness = 10.dp) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(clock, color = Color.White, style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"))
                                Text(status, color = Color(0xFFC5C9DF), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Text(if (activeMode == SessionMode.FOCUS) w.tasks.firstOrNull { it.id == linkedTaskId }?.title ?: "Uninterrupted time" else "Take a break",
                    color = Color.White, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                if (timer == null) Button(
                    onClick = { action(WorkspaceAction.StartTimer(mode, requireNotNull(parsedMinutes), if (mode == SessionMode.FOCUS) taskId else null)) },
                    enabled = parsedMinutes != null, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ringColor, contentColor = Color(0xFF141728)),
                ) {
                    Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("Start session")
                } else {
                    Button(
                        onClick = { action(if (timer.endsAt == null) WorkspaceAction.ResumeTimer else WorkspaceAction.PauseTimer) },
                        modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = ringColor, contentColor = Color(0xFF141728)),
                    ) {
                        Icon(if (timer.endsAt == null) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, null)
                        Spacer(Modifier.width(6.dp)); Text(if (timer.endsAt == null) "Resume" else "Pause")
                    }
                    OutlinedButton(onClick = { cancel = true }, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFF74809D))) { Text("End") }
                }
            }
        }
        if (timer == null) {
            Panel {
                Field(minutes, { minutes = it.filter(Char::isDigit).take(3) }, "Session length (1–180 min)")
                if (mode == SessionMode.FOCUS) OutlinedButton(onClick = { choosing = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Link, null); Spacer(Modifier.width(8.dp)); Text(w.tasks.firstOrNull { it.id == taskId }?.title ?: "Link a task")
                }
            }
        }
        val focus = Productivity.focusMinutes(w, state.today)
        Panel {
            PanelHeading(Icons.Rounded.TrackChanges, "Daily focus goal", color = MaterialTheme.colorScheme.tertiary)
            Text(durationLabel(focus) + " / " + durationLabel(w.profile.dailyGoalMinutes), style = MaterialTheme.typography.headlineMedium)
            ProgressBar(focus.toFloat() / w.profile.dailyGoalMinutes)
        }
        SectionTitle("Recent sessions")
        if (w.sessions.isEmpty()) EmptyPanel(Icons.Rounded.Timer, "Your first session awaits", "Completed focus sessions appear here.")
        else Panel {
            w.sessions.sortedByDescending { it.date }.take(20).forEach { session ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Rounded.CheckCircle, color = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(w.tasks.firstOrNull { it.id == session.taskId }?.title ?: "Focus session", style = MaterialTheme.typography.titleMedium)
                        Text(session.date.pretty(), style = MaterialTheme.typography.bodySmall)
                    }
                    Text(durationLabel((session.seconds / 60).toInt()), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    if (choosing) AlertDialog(onDismissRequest = { choosing = false }, title = { Text("Link a task") }, text = {
        Column(Modifier.heightIn(max = 340.dp).verticalScroll(rememberScrollState())) {
            TextButton(onClick = { taskId = null; choosing = false }) { Text("No task") }
            w.tasks.filterNot { it.completed }.forEach { task -> TextButton(onClick = { taskId = task.id; choosing = false }) { Text(task.title) } }
        }
    }, confirmButton = { TextButton(onClick = { choosing = false }) { Text("Close") } })
    if (cancel) AlertDialog(onDismissRequest = { cancel = false }, title = { Text("End this session?") },
        text = { Text("An unfinished session won't be counted in your focus history.") },
        confirmButton = { TextButton(onClick = { action(WorkspaceAction.CancelTimer); cancel = false }) { Text("End session") } },
        dismissButton = { TextButton(onClick = { cancel = false }) { Text("Continue") } })
}
