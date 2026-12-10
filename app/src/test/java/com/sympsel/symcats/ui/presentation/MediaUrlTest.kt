package com.sympsel.symcats.ui.presentation

import com.sympsel.symcats.BuildConfig
import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaUrlTest {
    @Test
    fun relativeUploadPathUsesBackendOrigin() {
        val baseUri = URI(BuildConfig.API_BASE_URL)
        assertEquals(
            "${baseUri.scheme}://${baseUri.rawAuthority}/uploads/2026/12/photo.webp",
            resolveMediaUrl("/uploads/2026/12/photo.webp")
        )
    }

    @Test
    fun absoluteUrlIsPreserved() {
        assertEquals(
            "https://cdn.example.com/avatar.png",
            resolveMediaUrl("https://cdn.example.com/avatar.png")
        )
    }

    @Test
    fun blankAndInvalidValuesReturnNull() {
        assertNull(resolveMediaUrl(null))
        assertNull(resolveMediaUrl("uploads/photo.png"))
    }
}
