package com.fleaudie.focusai.di

import com.fleaudie.focusai.domain.repository.AppInfoRepository
import com.fleaudie.focusai.domain.usecase.GetAppInfoUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideGetAppInfoUseCase(
        repository: AppInfoRepository,
    ): GetAppInfoUseCase {
        return GetAppInfoUseCase(repository)
    }
}
