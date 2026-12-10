package com.sympsel.symcats.ui.presentation

import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaUrlTest {
    private val baseUrl = "http://127.0.0.1:8080/api/v1/"

    @Test
    fun relativeUploadPathUsesBackendOrigin() {
        val baseUri = URI(baseUrl)
        assertEquals(
            "${baseUri.scheme}://${baseUri.rawAuthority}/uploads/2026/12/photo.webp",
            resolveMediaUrl("/uploads/2026/12/photo.webp", baseUrl)
        )
    }

    @Test
    fun absoluteUrlIsPreserved() {
        assertEquals(
            "https://cdn.example.com/avatar.png",
            resolveMediaUrl("https://cdn.example.com/avatar.png", baseUrl)
        )
    }

    @Test
    fun blankAndInvalidValuesReturnNull() {
        assertNull(resolveMediaUrl(null, baseUrl))
        assertNull(resolveMediaUrl("uploads/photo.png", baseUrl))
    }
}
