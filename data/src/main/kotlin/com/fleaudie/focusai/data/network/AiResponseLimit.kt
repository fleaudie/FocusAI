package com.fleaudie.focusai.data.network

import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody

internal const val MAX_AI_RESPONSE_BYTES = 128_000L

/**
 * Runs before Retrofit's body converter (also for non-2xx responses).
 * Checking the Okio buffer does not consume bytes needed by the converter.
 */
internal class AiResponseLimit : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        try {
            response.body?.let(::checkAiResponseSize)
            return response
        } catch (e: IOException) {
            response.close()
            throw e
        }
    }
}

internal fun checkAiResponseSize(body: ResponseBody) {
    if (body.contentLength() > MAX_AI_RESPONSE_BYTES ||
        body.source().request(MAX_AI_RESPONSE_BYTES + 1L)
    ) {
        throw IOException("AI response is too large.")
    }
}
