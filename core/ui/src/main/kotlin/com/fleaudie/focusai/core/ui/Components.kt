package com.fleaudie.focusai.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fleaudie.focusai.core.model.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun LocalDate.pretty(): String = format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH))
fun timeLabel(minute: Int): String = String.format(Locale.ROOT, "%02d:%02d", minute / 60, minute % 60)
fun durationLabel(minutes: Int): String = if (minutes < 60) "${minutes}m" else "${minutes / 60}h ${minutes % 60}m"
fun parseTime(value: String): Int? {
    val parts = value.trim().split(":")
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    return if (hour in 0..23 && minute in 0..59) hour * 60 + minute else if (hour == 24 && minute == 0) 1440 else null
}

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = { content(); Spacer(Modifier.height(16.dp)) },
        )
    }
}

@Composable
fun PageHeading(title: String, subtitle: String, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        action?.invoke()
    }
}

@Composable
fun SectionTitle(title: String, actionLabel: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).semantics { heading() })
        if (actionLabel != null) TextButton(onClick = onAction) { Text(actionLabel) }
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, containerColor: Color = MaterialTheme.colorScheme.surface, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun EmptyPanel(icon: ImageVector, title: String, text: String, button: String? = null, onClick: () -> Unit = {}) {
    Panel {
        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            IconTile(icon, size = 56.dp)
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            if (button != null) Button(onClick = onClick) { Text(button) }
        }
    }
}

@Composable
fun Pill(text: String, color: Color = MaterialTheme.colorScheme.primary) {
    Surface(shape = MaterialTheme.shapes.small, color = color.copy(alpha = .10f)) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = color, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun ProgressBar(value: Float, color: Color = MaterialTheme.colorScheme.primary) {
    val safe = value.coerceIn(0f, 1f)
    val progress by androidx.compose.animation.core.animateFloatAsState(safe, label = "progress")
    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp),
        color = color, trackColor = MaterialTheme.colorScheme.surfaceVariant)
}

@Composable
fun Metric(
    label: String, value: String, detail: String, modifier: Modifier = Modifier,
    icon: ImageVector? = null, color: Color = MaterialTheme.colorScheme.primary,
) {
    Panel(modifier) {
        if (icon != null) IconTile(icon, color = color, size = 38.dp)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun TaskRow(task: Task, onToggle: () -> Unit, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClickLabel = "Open task", onClick = onOpen).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Checkbox(checked = task.completed, onCheckedChange = { onToggle() })
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                textDecoration = if (task.completed) androidx.compose.ui.text.style.TextDecoration.LineThrough else null)
            Text("${task.category} · ${task.minutes} min · ${task.date.pretty()}", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (task.priority == Priority.HIGH && !task.completed) Pill("High priority", MaterialTheme.colorScheme.error)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Field(value: String, onChange: (String) -> Unit, label: String, singleLine: Boolean = true, modifier: Modifier = Modifier) {
    OutlinedTextField(value, onChange, modifier.fillMaxWidth(), label = { Text(label) }, singleLine = singleLine,
        shape = MaterialTheme.shapes.medium)
}

@Composable
fun EditorDialog(title: String, onDismiss: () -> Unit, onSave: () -> Unit, valid: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }, confirmButton = { Button(onClick = onSave, enabled = valid) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
fun DateSelector(date: LocalDate, onDate: (LocalDate) -> Unit) {
    var input by remember(date) { mutableStateOf(date.toString()) }
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        IconButton(onClick = { onDate(date.minusDays(1)) }) { Icon(Icons.Rounded.ChevronLeft, "Previous day") }
        TextButton(onClick = { open = true }, modifier = Modifier.weight(1f)) { Text(date.pretty(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
        IconButton(onClick = { onDate(date.plusDays(1)) }) { Icon(Icons.Rounded.ChevronRight, "Next day") }
    }
    if (open) {
        val parsed = runCatching { LocalDate.parse(input) }.getOrNull()?.takeIf { it.year in 2000..2100 }
        EditorDialog("Choose date", { open = false }, { parsed?.let(onDate); open = false }, parsed != null) {
            Field(input, { input = it }, "YYYY-MM-DD")
        }
    }
}

@Composable
fun ConfirmDelete(title: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Delete $title?") },
        text = { Text("This action cannot be undone.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Delete", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
fun AiHero(title: String, subtitle: String, button: String, onClick: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge, modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF22234E), contentColor = Color.White,
    ) {
        Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF20234B), Color(0xFF393673), Color(0xFF5541A0))))) {
            Canvas(Modifier.matchParentSize()) {
                val center = Offset(size.width * 0.94f, size.height * 0.10f)
                for (i in 1..3) {
                    drawCircle(Color.White.copy(alpha = 0.10f), radius = size.minDimension * (0.34f + i * 0.16f),
                        center = center, style = Stroke(1.dp.toPx()))
                }
                drawCircle(Color(0xFFD4C9FF).copy(alpha = 0.8f), radius = 3.dp.toPx(),
                    center = Offset(size.width * 0.87f, size.height * 0.47f))
            }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    IconTile(Icons.Rounded.AutoAwesome, color = Color(0xFFE0D8FF), size = 36.dp)
                    Text("Intelligent planner", color = Color(0xFFE0D8FF), style = MaterialTheme.typography.labelMedium)
                }
                Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE5E2F9))
                Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF373080))) {
                    Text(button); Spacer(Modifier.width(6.dp)); Icon(Icons.Rounded.ArrowForward, null, Modifier.size(18.dp))
                }
            }
        }
    }
}
