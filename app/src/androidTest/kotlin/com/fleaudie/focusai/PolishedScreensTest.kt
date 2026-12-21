package com.fleaudie.focusai

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.fleaudie.focusai.core.designsystem.theme.FocusAITheme
import com.fleaudie.focusai.core.model.AdviceKind
import com.fleaudie.focusai.core.model.AdviceSuggestion
import com.fleaudie.focusai.core.model.Task
import com.fleaudie.focusai.core.model.Workspace
import com.fleaudie.focusai.core.ui.WorkspaceUiState
import com.fleaudie.focusai.feature.assistant.AssistantScreen
import com.fleaudie.focusai.feature.today.TodayScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class PolishedScreensTest {
    @get:Rule val compose = createComposeRule()

    @Test fun todayShowsRealTaskCountAndFocusNavigation() {
        val date = LocalDate.of(2026, 1, 1)
        val state = WorkspaceUiState(
            today = date,
            workspace = Workspace(tasks = listOf(Task(title = "Study Kotlin", date = date))),
        )
        var destination = ""
        compose.setContent {
            FocusAITheme { TodayScreen(state, {}, { destination = it }) }
        }
        compose.onNodeWithText("1 task left").assertIsDisplayed()
        compose.onNodeWithText("Start focus").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("Focus", destination) }
    }

    @Test fun localSuggestionsAreNotPresentedAsAi() {
        val state = WorkspaceUiState(
            advice = AdviceSuggestion(AdviceKind.BREAKDOWN, listOf("Clarify the outcome"), false),
        )
        compose.setContent {
            FocusAITheme(darkTheme = true) { AssistantScreen(state, {}, {}) }
        }
        compose.onNodeWithText("Local suggestions").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Clarify the outcome").performScrollTo().assertIsDisplayed()
    }
}
