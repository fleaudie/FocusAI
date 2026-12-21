package com.fleaudie.focusai.data.repository

import androidx.room.withTransaction
import com.fleaudie.focusai.core.model.Workspace
import com.fleaudie.focusai.data.local.*
import com.fleaudie.focusai.domain.repository.WorkspaceRepository
import javax.inject.Inject
import com.fleaudie.focusai.core.common.DispatcherProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomWorkspaceRepository @Inject constructor(private val database: FocusDatabase, private val dispatchers: DispatcherProvider) : WorkspaceRepository {
    private val dao = database.workspaceDao()
    private fun decode(rows: List<WorkspaceRecord>): Workspace =
        WorkspaceCodec.decode(rows.map { Record(it.kind, it.key, it.payload) })

    override val workspace: Flow<Workspace> = dao.observe().map(::decode).distinctUntilChanged().flowOn(dispatchers.io)

    override suspend fun snapshot(): Workspace = withContext(dispatchers.io) { decode(dao.read()) }

    override suspend fun update(transform: (Workspace) -> Workspace) {
        withContext(dispatchers.io) {
            database.withTransaction {
                val old = dao.read()
                val next = transform(decode(old))
                WorkspaceCodec.validate(next)
                val rows = WorkspaceCodec.encode(next).map { WorkspaceRecord(it.kind, it.key, it.json) }
                val byKey = rows.associateBy { it.kind to it.key }
                val oldByKey = old.associateBy { it.kind to it.key }
                val deleted = old.filter { (it.kind to it.key) !in byKey }
                val changed = rows.filter { oldByKey[it.kind to it.key] != it }
                if (deleted.isNotEmpty()) dao.delete(deleted)
                if (changed.isNotEmpty()) dao.upsert(changed)
                Unit
            }
        }
    }

    override suspend fun export(): String = withContext(dispatchers.io) { WorkspaceCodec.backup(snapshot()) }
    override suspend fun restore(json: String) {
        val restored = withContext(dispatchers.io) { WorkspaceCodec.parseBackup(json) }
        update { restored }
    }
}
