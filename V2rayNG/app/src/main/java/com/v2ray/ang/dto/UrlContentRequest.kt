package com.v2ray.ang.dto

data class UrlContentRequest(
    val url: String?,
    val timeout: Int = 15000,
    val httpPort: Int = 0,
    val proxyUsername: String? = null,
    val proxyPassword: String? = null,
    val userAgent: String? = null,
    val requestHeaders: String? = null,
    /** Device headers sent to the subscription's own host; the subscription's custom headers override them. */
    val deviceHeaders: Map<String, String> = emptyMap()
)