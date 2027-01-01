// Copyright (c) 2026 Lumora (LumoraPlayer) - original work, noncommercial licence. Do not rename, rebrand, reskin, or replace Lumora's name, logo, or app identity.
package com.lumora.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ProtocolException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class SchemeFallbackTest {

    @Test
    fun `alternate scheme keeps port path and query untouched`() {
        assertEquals(
            "http://bestpessoal.example:8080/get.php?username=u&password=p&type=m3u_plus",
            alternateSchemeUrl("https://bestpessoal.example:8080/get.php?username=u&password=p&type=m3u_plus")
        )
        assertEquals(
            "https://panel.example/player_api.php?username=u",
            alternateSchemeUrl("http://panel.example/player_api.php?username=u")
        )
        assertEquals("http://host.example/", alternateSchemeUrl("HTTPS://host.example/"))
    }

    @Test
    fun `alternate scheme ignores non-http urls`() {
        assertNull(alternateSchemeUrl("content://provider/doc"))
        assertNull(alternateSchemeUrl("rtmp://example/live/stream"))
        assertNull(alternateSchemeUrl("host.example:8080"))
    }

    @Test
    fun `plain http server behind an https request is a scheme mismatch`() {
        assertTrue(shouldRetryWithAlternateScheme(SSLException("Unsupported or unrecognized SSL message")))
        assertTrue(shouldRetryWithAlternateScheme(SSLHandshakeException("Unrecognized SSL message, plaintext connection?")))
        assertTrue(shouldRetryWithAlternateScheme(ProtocolException("Unexpected status line: HTTP/1.1 400 Bad Request")))
    }

    @Test
    fun `certificate failures and ordinary errors are not downgraded`() {
        assertFalse(shouldRetryWithAlternateScheme(SSLHandshakeException("PKIX path building failed: unable to find valid certification path")))
        assertFalse(shouldRetryWithAlternateScheme(SSLException("Trust anchor for certification path not found")))
        assertFalse(shouldRetryWithAlternateScheme(IOException("connection reset")))
        assertFalse(shouldRetryWithAlternateScheme(null))
    }

    @Test
    fun `only 400 is treated as a wrong-scheme http status`() {
        assertTrue(isSchemeMismatchHttpStatus(400))
        assertFalse(isSchemeMismatchHttpStatus(401))
        assertFalse(isSchemeMismatchHttpStatus(403))
        assertFalse(isSchemeMismatchHttpStatus(404))
        assertFalse(isSchemeMismatchHttpStatus(null))
    }
}
