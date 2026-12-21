package com.fleaudie.focusai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.focusai.domain.usecase.GetAppInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AppViewModel @Inject constructor(
    private val getAppInfoUseCase: GetAppInfoUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AppUiState>(
        AppUiState.Loading,
    )

    val uiState: StateFlow<AppUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadAppInfo()
    }

    fun onAction(action: AppAction) {
        when (action) {
            AppAction.Retry -> loadAppInfo()
        }
    }

    private fun loadAppInfo() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _uiState.value = AppUiState.Loading

            try {
                val appInfo = getAppInfoUseCase()

                _uiState.value = AppUiState.Success(
                    appInfo = appInfo,
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = AppUiState.Error
            }
        }
    }
}
