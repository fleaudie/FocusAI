package com.fleaudie.focusai

import com.fleaudie.focusai.core.model.AppInfo

sealed interface AppUiState {

    data object Loading : AppUiState

    data class Success(
        val appInfo: AppInfo,
    ) : AppUiState

    data object Error : AppUiState
}
