package com.fleaudie.focusai.feature.onboarding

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
fun OnboardingScreen(profile: Profile, action: (WorkspaceAction) -> Unit) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var intent by rememberSaveable { mutableStateOf(profile.intent) }
    var from by rememberSaveable { mutableStateOf(timeLabel(profile.fromMinute)) }
    var until by rememberSaveable { mutableStateOf(timeLabel(profile.untilMinute)) }
    var focus by rememberSaveable { mutableStateOf(profile.focusMinutes.toString()) }
    var goal by rememberSaveable { mutableStateOf(profile.dailyGoalMinutes.toString()) }
    val start = parseTime(from)
    val end = parseTime(until)
    val focusValue = focus.toIntOrNull()?.takeIf { it in 1..180 }
    val goalValue = goal.toIntOrNull()?.takeIf { it in 1..720 }
    val valid = start != null && end != null && start < end && focusValue != null && goalValue != null
    ScreenColumn {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BrandMark(size = 56.dp)
            Text("focusai.", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
        Text("Make time for what matters.", style = MaterialTheme.typography.displayMedium)
        Text("FocusAI brings your tasks, habits and focus sessions together in a plan that works for you.", style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Panel {
            PanelHeading(Icons.Rounded.Person, "Make it yours")
            Field(name, { name = it.take(100) }, "Your name (optional)")
            Text("What are you working towards?", style = MaterialTheme.typography.titleSmall)
            WrapRow {
                listOf("Study smarter", "Build better habits", "Deep work", "Learn a new skill").forEach { item ->
                    FilterChip(intent == item, { intent = item }, { Text(item) })
                }
            }
            Field(intent, { intent = it.take(300) }, "Your primary intention")
        }
        Panel {
            PanelHeading(Icons.Rounded.Schedule, "Your daily rhythm")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Field(from, { from = it.take(5) }, "From (HH:MM)", modifier = Modifier.weight(1f))
                Field(until, { until = it.take(5) }, "Until (HH:MM)", modifier = Modifier.weight(1f))
            }
            Field(focus, { focus = it.filter(Char::isDigit).take(3) }, "Focus session minutes")
            Field(goal, { goal = it.filter(Char::isDigit).take(3) }, "Daily focus goal (minutes)")
            if (!valid) Text("Enter valid times and durations.", color = MaterialTheme.colorScheme.error)
        }
        Button(onClick = { action(WorkspaceAction.SaveProfile(profile.copy(name = name.trim(), intent = intent.trim(),
            fromMinute = requireNotNull(start), untilMinute = requireNotNull(end), focusMinutes = requireNotNull(focusValue),
            dailyGoalMinutes = requireNotNull(goalValue), onboarded = true))) }, enabled = valid, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text("Let's get started"); Spacer(Modifier.width(10.dp)); Icon(Icons.Rounded.ArrowForward, null)
        }
        TextButton(onClick = { action(WorkspaceAction.SaveProfile(profile.copy(onboarded = true))) }, modifier = Modifier.fillMaxWidth()) { Text("Use defaults") }
        Text("Local-first. No account required.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}
