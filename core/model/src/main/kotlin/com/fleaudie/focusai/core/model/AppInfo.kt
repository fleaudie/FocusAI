package com.fleaudie.focusai.core.model

data class AppInfo(
    val applicationId: String,
    val versionName: String,
    val versionCode: Long,
    val isDebuggable: Boolean,
)