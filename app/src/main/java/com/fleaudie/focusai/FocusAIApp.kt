package com.fleaudie.focusai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fleaudie.focusai.core.designsystem.theme.FocusAITheme
import com.fleaudie.focusai.core.model.AppInfo

@Composable
fun FocusAIApp(
    uiState: AppUiState,
    onAction: (AppAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(
                space = 12.dp,
                alignment = Alignment.CenterVertically,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            when (uiState) {
                AppUiState.Loading -> {
                    CircularProgressIndicator()
                }

                is AppUiState.Success -> {
                    Text(
                        text = stringResource(
                            R.string.app_version_format,
                            uiState.appInfo.versionName,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                AppUiState.Error -> {
                    Text(
                        text = stringResource(
                            R.string.app_info_error,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )

                    Button(
                        onClick = {
                            onAction(AppAction.Retry)
                        },
                    ) {
                        Text(
                            text = stringResource(R.string.retry),
                        )
                    }
                }
            }
        }
    }
}

private val PreviewAppInfo = AppInfo(
    applicationId = "com.fleaudie.focusai.debug",
    versionName = "0.1.0-debug",
    versionCode = 1L,
    isDebuggable = true,
)

@Preview(
    name = "Light Theme",
    showBackground = true,
)
@Composable
private fun FocusAIAppLightPreview() {
    FocusAITheme(darkTheme = false) {
        FocusAIApp(
            uiState = AppUiState.Success(PreviewAppInfo),
            onAction = {},
        )
    }
}

@Preview(
    name = "Dark Theme",
    showBackground = true,
)
@Composable
private fun FocusAIAppDarkPreview() {
    FocusAITheme(darkTheme = true) {
        FocusAIApp(
            uiState = AppUiState.Success(PreviewAppInfo),
            onAction = {},
        )
    }
}

@Preview(
    name = "Loading State",
    showBackground = true,
)
@Composable
private fun FocusAIAppLoadingPreview() {
    FocusAITheme {
        FocusAIApp(
            uiState = AppUiState.Loading,
            onAction = {},
        )
    }
}

@Preview(
    name = "Error State",
    showBackground = true,
)
@Composable
private fun FocusAIAppErrorPreview() {
    FocusAITheme {
        FocusAIApp(
            uiState = AppUiState.Error,
            onAction = {},
        )
    }
}
