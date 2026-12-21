package com.fleaudie.focusai.domain.repository

import com.fleaudie.focusai.core.model.AppInfo

interface AppInfoRepository {

    suspend fun getAppInfo(): AppInfo
}
