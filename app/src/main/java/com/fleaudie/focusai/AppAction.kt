package com.fleaudie.focusai

sealed interface AppAction {

    data object Retry : AppAction
}
