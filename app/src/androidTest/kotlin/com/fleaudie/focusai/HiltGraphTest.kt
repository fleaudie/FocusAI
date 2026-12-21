package com.fleaudie.focusai

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.focusai.data.reminders.WorkerDependencies
import dagger.hilt.android.EntryPointAccessors
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HiltGraphTest {
    @Test fun repositoryIsSingleton() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val entry = EntryPointAccessors.fromApplication(context, WorkerDependencies::class.java)
        assertSame(entry.workspaceRepository(), entry.workspaceRepository())
    }
}
