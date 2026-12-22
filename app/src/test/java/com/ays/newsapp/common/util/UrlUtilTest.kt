package com.ays.newsapp.common.util

import org.junit.Assert.assertEquals
import org.junit.Test

class UrlUtilTest {

    @Test
    fun toHttps_upgradesHttpLinks() {
        assertEquals("https://example.com/a?b=c", UrlUtil.toHttps("http://example.com/a?b=c"))
    }

    @Test
    fun toHttps_isCaseInsensitiveAboutTheScheme() {
        assertEquals("https://example.com", UrlUtil.toHttps("HTTP://example.com"))
    }

    @Test
    fun toHttps_leavesHttpsLinksAlone() {
        assertEquals("https://example.com", UrlUtil.toHttps("https://example.com"))
    }

    @Test
    fun toHttps_leavesOtherSchemesAlone() {
        assertEquals("about:blank", UrlUtil.toHttps("about:blank"))
    }

    @Test
    fun toHttps_onlyChangesTheScheme() {
        assertEquals(
            "https://example.com/redirect?to=http://other.com",
            UrlUtil.toHttps("http://example.com/redirect?to=http://other.com")
        )
    }
}
