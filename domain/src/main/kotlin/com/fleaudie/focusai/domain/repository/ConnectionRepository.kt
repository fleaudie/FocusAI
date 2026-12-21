package com.fleaudie.focusai.domain.repository

import kotlinx.coroutines.flow.Flow

interface ConnectionRepository {
    val endpoint: Flow<String>
    suspend fun saveEndpoint(value: String)
}
