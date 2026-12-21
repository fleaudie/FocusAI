package com.fleaudie.focusai.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.core.common.DefaultDispatcherProvider
import com.fleaudie.focusai.data.local.FocusDatabase
import com.fleaudie.focusai.data.repository.RoomWorkspaceRepository
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkspaceRepositoryTest {
    private lateinit var db: FocusDatabase
    private lateinit var repository: RoomWorkspaceRepository

    @Before fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, FocusDatabase::class.java).build()
        repository = RoomWorkspaceRepository(db, DefaultDispatcherProvider())
    }

    @After fun close() = db.close()

    @Test fun persistAndRestore() = runBlocking {
        val task = Task(title = "Study", date = LocalDate.of(2026, 12, 21), subtasks = listOf(Subtask(title = "Practice")))
        repository.update { it.copy(tasks = listOf(task)) }
        assertEquals(task, repository.snapshot().tasks.single())
        val backup = repository.export()
        repository.update { Workspace() }
        assertTrue(repository.snapshot().tasks.isEmpty())
        repository.restore(backup)
        assertEquals(task, repository.snapshot().tasks.single())
    }

    @Test fun invalidRestoreDoesNotReplaceData() = runBlocking {
        val task = Task(title = "Keep me", date = LocalDate.of(2026, 12, 21))
        repository.update { it.copy(tasks = listOf(task)) }
        assertTrue(runCatching { repository.restore("""{"schemaVersion":999}""") }.isFailure)
        assertEquals(task, repository.snapshot().tasks.single())
    }

    @Test fun invalidUpdateIsAtomic() = runBlocking {
        val task = Task(title = "Keep me", date = LocalDate.of(2026, 12, 21))
        repository.update { it.copy(tasks = listOf(task)) }
        assertTrue(runCatching { repository.update { it.copy(tasks = listOf(task.copy(minutes = -1))) } }.isFailure)
        assertEquals(task, repository.snapshot().tasks.single())
    }

    @Test fun duplicateSubtaskIdsAreRejectedAtomically() = runBlocking {
        val task = Task(title = "Keep me", date = LocalDate.of(2026, 12, 21), subtasks = listOf(Subtask(title = "Practice")))
        repository.update { it.copy(tasks = listOf(task)) }
        val duplicate = task.copy(subtasks = List(2) { task.subtasks.single() })
        assertTrue(runCatching { repository.update { it.copy(tasks = listOf(duplicate)) } }.isFailure)
        assertEquals(task, repository.snapshot().tasks.single())
    }

    @Test fun oversizedRestoreDoesNotReplaceData() = runBlocking {
        val task = Task(title = "Keep me", date = LocalDate.of(2026, 12, 21))
        repository.update { it.copy(tasks = listOf(task)) }
        assertTrue(runCatching { repository.restore("x".repeat(MAX_BACKUP_BYTES + 1)) }.isFailure)
        assertEquals(task, repository.snapshot().tasks.single())
    }
}
