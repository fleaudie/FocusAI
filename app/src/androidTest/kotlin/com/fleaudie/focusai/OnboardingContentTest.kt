package com.fleaudie.focusai

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import com.fleaudie.focusai.core.designsystem.theme.FocusAITheme
import com.fleaudie.focusai.core.model.Profile
import com.fleaudie.focusai.core.ui.WorkspaceAction
import com.fleaudie.focusai.feature.onboarding.OnboardingScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingContentTest {
    @get:Rule val compose = createComposeRule()

    @Test fun usesSelectedDefaults() {
        var action: WorkspaceAction? = null
        compose.setContent { FocusAITheme { OnboardingScreen(Profile()) { action = it } } }
        compose.onNodeWithText("Make it yours").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Use defaults").performScrollTo().performClick()
        assertTrue((action as WorkspaceAction.SaveProfile).value.onboarded)
    }
}
