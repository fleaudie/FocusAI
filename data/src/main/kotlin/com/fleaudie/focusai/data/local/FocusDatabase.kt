package com.fleaudie.focusai.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "workspace_records", primaryKeys = ["kind", "key"])
data class WorkspaceRecord(val kind: String, val key: String, val payload: String)

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM workspace_records ORDER BY kind, `key`")
    fun observe(): Flow<List<WorkspaceRecord>>

    @Query("SELECT * FROM workspace_records ORDER BY kind, `key`")
    suspend fun read(): List<WorkspaceRecord>

    @Upsert
    suspend fun upsert(records: List<WorkspaceRecord>)

    @Delete
    suspend fun delete(records: List<WorkspaceRecord>)
}

@Database(entities = [WorkspaceRecord::class], version = 1, exportSchema = false)
abstract class FocusDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
}
