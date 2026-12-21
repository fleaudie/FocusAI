package com.fleaudie.focusai.data.network

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** The same URL policy applies when saving settings and when sending data. */
internal object AiEndpointPolicy {
    private val emulatorHosts = setOf("10.0.2.2", "127.0.0.1", "localhost")

    fun parse(value: String, debuggable: Boolean): HttpUrl {
        require(value.length in 1..500 && value == value.trim()) { "Invalid endpoint." }
        val url = requireNotNull(value.toHttpUrlOrNull()) { "Invalid endpoint." }
        require(url.username.isEmpty() && url.password.isEmpty() && url.query == null && url.fragment == null) {
            "Credentials, queries and fragments are not allowed in an endpoint."
        }
        require(url.isHttps || (debuggable && url.scheme == "http" && url.host in emulatorHosts)) {
            "HTTPS is required outside debug loopback connections."
        }
        return url
    }
}
