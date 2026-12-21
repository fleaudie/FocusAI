package com.fleaudie.focusai.data.di

import android.content.Context
import androidx.room.Room
import com.fleaudie.focusai.core.common.DispatcherProvider
import com.fleaudie.focusai.core.common.DefaultDispatcherProvider
import com.fleaudie.focusai.core.common.TimeProvider
import com.fleaudie.focusai.data.local.FocusDatabase
import com.fleaudie.focusai.data.network.ProxyAiProvider
import com.fleaudie.focusai.data.repository.LocalConnectionRepository
import com.fleaudie.focusai.data.repository.RoomWorkspaceRepository
import com.fleaudie.focusai.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkspaceBindings {
    @Binds @Singleton abstract fun repository(impl: RoomWorkspaceRepository): WorkspaceRepository
    @Binds @Singleton abstract fun connection(impl: LocalConnectionRepository): ConnectionRepository
    @Binds @Singleton abstract fun ai(impl: ProxyAiProvider): AiProvider
}

@Module
@InstallIn(SingletonComponent::class)
object WorkspaceModule {
    @Provides @Singleton
    fun provideDispatchers(): DispatcherProvider = DefaultDispatcherProvider()
    @Provides @Singleton
    fun provideTime(): TimeProvider = TimeProvider()

    @Provides @Singleton
    fun database(@ApplicationContext context: Context): FocusDatabase =
        Room.databaseBuilder(context, FocusDatabase::class.java, "focusai.db").build()
}
