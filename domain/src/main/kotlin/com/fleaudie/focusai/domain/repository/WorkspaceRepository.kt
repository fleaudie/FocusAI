package com.fleaudie.focusai.domain.repository

import com.fleaudie.focusai.core.model.*
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface WorkspaceRepository {
    val workspace: Flow<Workspace>
    suspend fun snapshot(): Workspace
    suspend fun update(transform: (Workspace) -> Workspace)
    suspend fun export(): String
    suspend fun restore(json: String)
}

interface AiProvider {
    suspend fun advise(endpoint: String, token: String, kind: AdviceKind, context: String): List<String>
    suspend fun rank(endpoint: String, token: String, profile: Profile, tasks: List<Task>, date: LocalDate): AiRanking
}
