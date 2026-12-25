package com.example.browser

import android.net.Uri

object UrlResolver {
    const val HOME_URL = "https://www.google.com"
    private const val SEARCH_HOST = "www.google.com"

    /**
     * Resolves user input from the address bar into a valid HTTPS URL or a Google Search URL.
     * Mirrors the behavior of the original MiniBrowser Flutter logic while keeping HTTPS safe.
     */
    fun resolve(rawInput: String): String? {
        val text = rawInput.trim()
        if (text.isEmpty()) return null

        val hasSpaces = text.contains(' ')
        return when {
            text.startsWith("https://", ignoreCase = true) -> {
                val parsed = Uri.parse(text)
                if (!parsed.host.isNullOrBlank()) parsed.toString() else HOME_URL
            }
            text.startsWith("http://", ignoreCase = true) -> {
                // Upgrade cleartext HTTP to HTTPS to comply with usesCleartextTraffic="false".
                val upgraded = "https://" + text.removePrefix("http://").removePrefix("HTTP://")
                val parsed = Uri.parse(upgraded)
                if (!parsed.host.isNullOrBlank()) parsed.toString() else HOME_URL
            }
            !hasSpaces && text.contains('.') && !text.startsWith(".") && !text.endsWith(".") -> {
                "https://$text"
            }
            else -> {
                Uri.Builder()
                    .scheme("https")
                    .authority(SEARCH_HOST)
                    .appendPath("search")
                    .appendQueryParameter("q", text)
                    .build()
                    .toString()
            }
        }
    }

    fun extractHost(url: String): String {
        return runCatching {
            val host = Uri.parse(url).host.orEmpty()
            host.removePrefix("www.")
        }.getOrDefault("")
    }

    fun isSecure(url: String): Boolean {
        return url.startsWith("https://", ignoreCase = true)
    }
}
