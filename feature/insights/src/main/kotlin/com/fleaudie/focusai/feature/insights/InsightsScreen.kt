package com.fleaudie.focusai.feature.insights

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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.core.ui.*
import com.fleaudie.focusai.domain.usecase.Productivity
import java.time.LocalDate



@Composable
fun InsightsScreen(state: WorkspaceUiState, navigate: (String) -> Unit) {
    val w = state.workspace
    var period by rememberSaveable { mutableIntStateOf(7) }
    val dates = (0 until period).map { state.today.minusDays((period - 1 - it).toLong()) }
    val minutes = dates.map { Productivity.focusMinutes(w, it) }
    val done = w.tasks.count { it.completed && it.completedOn?.let { day -> day in dates } == true }
    val total = minutes.sum()
    val previous = dates.map { Productivity.focusMinutes(w, it.minusDays(period.toLong())) }.sum()
    val consistency = if (w.habits.isEmpty()) 0 else (w.habits.map { Productivity.consistency(w, it, state.today, period) }.average() * 100).toInt()
    ScreenColumn {
        PageHeading("Your momentum", "Focus, tasks and habit consistency.")
        WrapRow {
            listOf(7, 30).forEach { n -> FilterChip(period == n, { period = n }, { Text("Last $n days") }) }
        }
        val focusDetail = "${if (total - previous >= 0) "+" else ""}${total - previous}m vs prior period"
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 340.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.35f) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Metric("Focus time", durationLabel(total), focusDetail, icon = Icons.Rounded.Timer)
                    Metric("Tasks done", done.toString(), "Last $period days", icon = Icons.Rounded.TaskAlt, color = MaterialTheme.colorScheme.tertiary)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Metric("Focus time", durationLabel(total), focusDetail, Modifier.weight(1f), Icons.Rounded.Timer)
                    Metric("Tasks done", done.toString(), "Last $period days", Modifier.weight(1f), Icons.Rounded.TaskAlt, MaterialTheme.colorScheme.tertiary)
                }
            }
        }
        Panel {
            PanelHeading(Icons.Rounded.BarChart, "Focus activity", if (period == 7) "Minutes per day" else "Minutes per five days")
            val grouped = if (period == 7) minutes else minutes.chunked(5).map { it.sum() }
            val peak = grouped.maxOrNull()?.coerceAtLeast(1) ?: 1
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.Bottom) {
                grouped.forEachIndexed { i, value ->
                    val label = if (period == 7) dates[i].dayOfWeek.name.take(2) else dates[i * 5].dayOfMonth.toString()
                    val rangeLabel = if (period == 7) dates[i].pretty() else "${dates[i * 5].pretty()} – ${dates[(i * 5 + 4).coerceAtMost(dates.lastIndex)].pretty()}"
                    Column(Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = "$rangeLabel: $value focus minutes" },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(value.toString(), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        Box(Modifier.fillMaxWidth().height(120.dp).background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small),
                            contentAlignment = Alignment.BottomCenter) {
                            val height by androidx.compose.animation.core.animateFloatAsState(value.toFloat() / peak, label = "bar")
                            if (value > 0) Box(Modifier.fillMaxWidth().fillMaxHeight(height.coerceIn(0f, 1f)).background(
                                MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small))
                        }
                        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (period == 30) Text("Each bar starts on the labeled day of the month.", style = MaterialTheme.typography.bodySmall)
        }
        Panel {
            PanelHeading(Icons.Rounded.LocalFireDepartment, "Habit consistency", "Last $period days", MaterialTheme.colorScheme.tertiary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PercentageRing(consistency / 100f, 90.dp, MaterialTheme.colorScheme.tertiary)
                Column(Modifier.weight(1f)) {
                    Text("Average consistency", style = MaterialTheme.typography.titleMedium)
                    Text("Across tracked habits", style = MaterialTheme.typography.bodySmall)
                }
            }
            w.habits.forEach {
                Text(it.title, style = MaterialTheme.typography.titleSmall)
                ProgressBar(Productivity.consistency(w, it, state.today, period), MaterialTheme.colorScheme.tertiary)
            }
        }
        Panel {
            Text("30-day focus heatmap", style = MaterialTheme.typography.titleLarge)
            val days = (0 until 30).map { state.today.minusDays((29-it).toLong()) }
            days.chunked(7).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    row.forEach { day ->
                        val value = Productivity.focusMinutes(w, day)
                        val fraction = value.toFloat() / w.profile.dailyGoalMinutes
                        val strong = fraction >= .75f
                        val cell = when {
                            value == 0 -> MaterialTheme.colorScheme.surfaceVariant
                            strong -> MaterialTheme.colorScheme.primary
                            fraction >= .35f -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = .12f)
                        }
                        Box(Modifier.weight(1f).heightIn(min = 34.dp).background(cell, MaterialTheme.shapes.extraSmall)
                            .semantics { contentDescription = "${day.pretty()}: $value focus minutes" },
                            contentAlignment = Alignment.Center) {
                            Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.labelSmall,
                                color = if (strong) MaterialTheme.colorScheme.onPrimary else if (fraction >= .35f) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    repeat(7 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("None", style = MaterialTheme.typography.labelSmall)
                listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.primary.copy(alpha = .12f),
                    MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary).forEach { color ->
                    Box(Modifier.size(16.dp).background(color, MaterialTheme.shapes.extraSmall))
                }
                Text("More", style = MaterialTheme.typography.labelSmall)
            }
            Text("Relative to your daily focus goal.", style = MaterialTheme.typography.bodySmall)
        }
        Panel {
            PanelHeading(Icons.Rounded.Insights, "Your review", "Local activity summary")
            Text(if (total == 0) "Start a focus session to discover your working rhythm." else if (total >= previous) "Your recorded focus time is holding steady or growing. Keep plans realistic." else "This period has less focus time than the previous one. Try planning a smaller, achievable workload.")
            Text("Calculated from local activity, not generated by AI.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { navigate("Goals") }) { Text("Review goals") }
        }
    }
}
