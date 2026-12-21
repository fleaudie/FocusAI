package com.fleaudie.focusai.domain.usecase

import com.fleaudie.focusai.core.model.AppInfo
import com.fleaudie.focusai.domain.repository.AppInfoRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAppInfoUseCaseTest {
    @Test fun forwardsRepositoryValue() = runTest {
        val expected = AppInfo("example", "1.0", 1L, true)
        val repository = object : AppInfoRepository {
            override suspend fun getAppInfo() = expected
        }
        assertEquals(expected, GetAppInfoUseCase(repository)())
    }
}
