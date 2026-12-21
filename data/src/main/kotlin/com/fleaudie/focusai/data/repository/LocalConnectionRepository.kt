package com.fleaudie.focusai.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import com.fleaudie.focusai.data.network.AiEndpointPolicy
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fleaudie.focusai.domain.repository.ConnectionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.map

private val Context.connectionStore by preferencesDataStore(name = "connection_preferences")

class LocalConnectionRepository @Inject constructor(@ApplicationContext private val context: Context) : ConnectionRepository {
    private val key = stringPreferencesKey("endpoint")
    override val endpoint = context.connectionStore.data.map { it[key].orEmpty() }
    override suspend fun saveEndpoint(value: String) {
        val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val endpoint = if (value.isBlank()) "" else AiEndpointPolicy.parse(value, debuggable).toString()
        require(endpoint.length <= 500)
        context.connectionStore.edit { it[key] = endpoint }
    }
}
