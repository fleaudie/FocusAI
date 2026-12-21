package com.fleaudie.focusai.data.network

import android.content.Context
import android.content.pm.ApplicationInfo
import com.fleaudie.focusai.core.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import com.fleaudie.focusai.domain.repository.AiProvider
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import com.fleaudie.focusai.core.common.DispatcherProvider
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Streaming
import retrofit2.http.Url

interface PlanningApi {
    @Streaming
    @POST
    suspend fun rank(@Url url: String, @Header("Authorization") auth: String?, @Body request: RequestBody): ResponseBody
}

class ProxyAiProvider @Inject constructor(
    private val dispatchers: DispatcherProvider,
    @ApplicationContext private val context: Context,
) : AiProvider {
    private val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    private val api = Retrofit.Builder()
        .baseUrl("https://localhost/")
        .client(
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(85, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .callTimeout(90, TimeUnit.SECONDS)
                .followRedirects(false)
                .followSslRedirects(false)
                .addInterceptor(AiResponseLimit())
                .build()
        )
        .build()
        .create(PlanningApi::class.java)

    override suspend fun rank(endpoint: String, token: String, profile: Profile, tasks: List<Task>, date: LocalDate): AiRanking =
        withContext(dispatchers.io) {
            require(tasks.size in 1..100)
            val payload = JSONObject().put("schemaVersion", 1).put("date", date.toString())
                .put("intent", profile.intent).put("availableMinutes", profile.untilMinute - profile.fromMinute)
                .put("focusMinutes", profile.focusMinutes).put("tasks", JSONArray(tasks.map {
                    JSONObject().put("id", it.id).put("title", it.title).put("minutes", it.minutes)
                        .put("priority", it.priority.name).put("due", it.date.toString())
                }))
            val json = request(endpoint, token, payload)
            require(json.opt("schemaVersion") == 1)
            val ids = json.getJSONArray("orderedIds")
            require(ids.length() == tasks.size)
            val ordered = (0 until ids.length()).map { index ->
                requireNotNull(ids.get(index) as? String) { "Invalid task ID." }
            }
            require(ordered.size == tasks.size && ordered.toSet() == tasks.map(Task::id).toSet())
            val reason = requireNotNull(json.get("reason") as? String).trim()
            require(reason.isNotBlank() && reason.length <= 500)
            AiRanking(ordered, reason)
        }

    override suspend fun advise(endpoint: String, token: String, kind: AdviceKind, context: String): List<String> =
        withContext(dispatchers.io) {
            val json = request(endpoint, token, JSONObject().put("schemaVersion", 1).put("operation", "advice")
                .put("kind", kind.name).put("context", context.take(2000)))
            require(json.opt("schemaVersion") == 1)
            val items = json.getJSONArray("items")
            require(items.length() in 1..5)
            (0 until items.length()).map { index ->
                requireNotNull(items.get(index) as? String) { "Invalid suggestion." }.trim()
            }.also {
                require(it.all { text -> text.isNotBlank() && text.length <= 200 } && it.distinct().size == it.size)
            }
        }

    private suspend fun request(endpoint: String, token: String, payload: JSONObject): JSONObject {
        val url = AiEndpointPolicy.parse(endpoint, debuggable)
        require(token.length <= 500 && token.none { it == '\r' || it == '\n' })
        val response = api.rank(
            url.toString(), token.takeIf { it.isNotBlank() }?.let { "Bearer $it" },
            payload.toString().toRequestBody("application/json".toMediaType()),
        )
        return response.use {
            val source = it.source()
            require(!source.request(MAX_AI_RESPONSE_BYTES + 1L)) { "Response too large." }
            JSONObject(source.readUtf8())
        }
    }
}
