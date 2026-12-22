package com.ays.newsapp.common.util

object UrlUtil {

    /**
     * Cleartext HTTP is disabled in the manifest, so article links are opened over HTTPS.
     * Links that are already HTTPS, or use another scheme, are returned unchanged.
     */
    fun toHttps(url: String): String =
        if (url.startsWith("http://", ignoreCase = true)) {
            "https://" + url.substring("http://".length)
        } else {
            url
        }
}
