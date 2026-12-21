package com.fleaudie.focusai.data.network

import java.io.IOException
import okhttp3.MediaType
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import okio.BufferedSource
import org.junit.Assert.*
import org.junit.Test

class AiSecurityTest {
    @Test fun httpsAllowedInRelease() {
        assertEquals("https://example.com/rank", AiEndpointPolicy.parse("https://example.com/rank", false).toString())
    }

    @Test fun bothEmulatorAddressesWorkOnlyInDebug() {
        listOf("10.0.2.2", "127.0.0.1", "localhost").forEach { host ->
            val value = "http://$host:8787/rank"
            assertEquals(host, AiEndpointPolicy.parse(value, true).host)
            assertTrue(runCatching { AiEndpointPolicy.parse(value, false) }.isFailure)
        }
    }

    @Test fun rejectsUnsafeEndpointValues() {
        listOf(
            "http://example.com/rank",
            "http://127.0.0.1.example.com:8787/rank",
            "http://127.0.0.1:8787@example.com/rank",
            "https://user:secret@example.com/rank",
            "https://example.com/rank?token=value",
            "https://example.com/rank#fragment",
            "not-a-url",
        ).forEach { value ->
            assertTrue(runCatching { AiEndpointPolicy.parse(value, true) }.isFailure)
        }
    }

    @Test fun acceptsEmptyAndSmallBodiesWithoutConsumingTheData() {
        "".toResponseBody().use { checkAiResponseSize(it) }
        "hello".toResponseBody().use {
            checkAiResponseSize(it)
            assertEquals("hello", it.string())
        }
    }

    @Test fun enforcesLimitOnDeclaredAndUnknownLengthBodies() {
        val allowed = ByteArray(MAX_AI_RESPONSE_BYTES.toInt())
        allowed.toResponseBody().use { checkAiResponseSize(it) }
        val oversized = ByteArray(MAX_AI_RESPONSE_BYTES.toInt() + 1)
        oversized.toResponseBody().use {
            assertTrue(runCatching { checkAiResponseSize(it) }.exceptionOrNull() is IOException)
        }
        val chunked = object : ResponseBody() {
            private val buffer = Buffer().write(oversized)
            override fun contentType(): MediaType? = null
            override fun contentLength(): Long = -1L
            override fun source(): BufferedSource = buffer
        }
        chunked.use {
            assertTrue(runCatching { checkAiResponseSize(it) }.exceptionOrNull() is IOException)
        }
    }
}
