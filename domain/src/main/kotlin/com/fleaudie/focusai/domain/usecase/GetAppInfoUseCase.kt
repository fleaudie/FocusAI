package com.fleaudie.focusai.domain.usecase

import com.fleaudie.focusai.core.model.AppInfo
import com.fleaudie.focusai.domain.repository.AppInfoRepository

class GetAppInfoUseCase(
    private val repository: AppInfoRepository,
) {

    suspend operator fun invoke(): AppInfo {
        return repository.getAppInfo()
    }
}
