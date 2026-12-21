package com.fleaudie.focusai

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.core.view.WindowCompat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fleaudie.focusai.core.designsystem.theme.FocusAITheme
import com.fleaudie.focusai.core.model.ThemeMode
import com.fleaudie.focusai.core.ui.*
import com.fleaudie.focusai.feature.today.TodayScreen
import com.fleaudie.focusai.feature.tasks.TasksScreen
import com.fleaudie.focusai.feature.planner.PlannerScreen
import com.fleaudie.focusai.feature.habits.HabitsScreen
import com.fleaudie.focusai.feature.focus.FocusScreen
import com.fleaudie.focusai.feature.goals.GoalsScreen
import com.fleaudie.focusai.feature.insights.InsightsScreen
import com.fleaudie.focusai.feature.assistant.AssistantScreen
import com.fleaudie.focusai.feature.onboarding.OnboardingScreen
import com.fleaudie.focusai.feature.settings.SettingsScreen

private data class Destination(val name: String, val icon: ImageVector)
private val destinations = listOf(
    Destination("Today", Icons.Rounded.Home),
    Destination("Plan", Icons.Rounded.CalendarMonth),
    Destination("Focus", Icons.Rounded.Timer),
    Destination("Habits", Icons.Rounded.LocalFireDepartment),
    Destination("Insights", Icons.Rounded.Insights),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceRoute(vm: WorkspaceViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val action = vm::onAction
    val dark = when (state.workspace.profile.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val activity = LocalActivity.current
    SideEffect {
        activity?.window?.let { window ->
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    var route by rememberSaveable { mutableStateOf("Today") }
    var prior by rememberSaveable { mutableStateOf("Today") }
    val primary = destinations.any { it.name == route }
    fun navigate(target: String) {
        if (target != route) { prior = if (primary) route else prior; route = target }
    }
    BackHandler(route != "Today" && state.workspace.profile.onboarded) { route = if (primary) "Today" else prior }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let { text -> snackbar.showSnackbar(text); action(WorkspaceAction.ClearMessage) }
    }
    FocusAITheme(darkTheme = dark) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                if (state.loaded && state.error == null && state.workspace.profile.onboarded) {
                    TopAppBar(
                        title = {
                            if (primary) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BrandMark(size = 34.dp)
                                    Text("focusai.", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                                }
                            } else Text(route, style = MaterialTheme.typography.titleLarge)
                        },
                        navigationIcon = {
                            if (!primary) IconButton(onClick = { route = prior }) { Icon(Icons.Rounded.ArrowBack, "Back") }
                        },
                        actions = {
                            if (primary) {
                                IconButton(onClick = { navigate("Assistant") }) { Icon(Icons.Rounded.AutoAwesome, "Intelligent planner", tint = MaterialTheme.colorScheme.primary) }
                                IconButton(onClick = { navigate("Settings") }) { Icon(Icons.Rounded.Settings, "Settings") }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    )
                }
            },
            bottomBar = {
                if (state.loaded && state.error == null && state.workspace.profile.onboarded && primary) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                            destinations.forEach { d ->
                                NavigationBarItem(
                                    selected = route == d.name,
                                    onClick = { navigate(d.name) },
                                    icon = { Icon(d.icon, null, Modifier.size(24.dp)) },
                                    label = { Text(d.name, style = MaterialTheme.typography.labelSmall, maxLines = 2) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when {
                    !state.loaded -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    state.error != null -> Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error.orEmpty())
                        Button(onClick = { action(WorkspaceAction.Retry) }) { Text("Retry") }
                    }
                    !state.workspace.profile.onboarded -> OnboardingScreen(state.workspace.profile, action)
                    else -> Crossfade(targetState = route, label = "screen") { destination ->
                        when (destination) {
                            "Today" -> TodayScreen(state, action, ::navigate)
                            "Tasks" -> TasksScreen(state, action)
                            "Plan" -> PlannerScreen(state, action, ::navigate)
                            "Habits" -> HabitsScreen(state, action)
                            "Focus" -> FocusScreen(state, action)
                            "Goals" -> GoalsScreen(state, action, ::navigate)
                            "Insights" -> InsightsScreen(state, ::navigate)
                            "Assistant" -> AssistantScreen(state, action, ::navigate)
                            "Settings" -> SettingsScreen(state, action)
                            else -> TodayScreen(state, action, ::navigate)
                        }
                    }
                }
            }
        }
    }
}
