package com.example

import com.example.data.RemoteMessageParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RemoteMessageParserTest {

    @Test
    fun parsesAllFieldsIncludingNumericIdAndArabicMessage() {
        val sample = """
            {"id": 42, "message_ar": "مرحبا بكم في مسجد النور", "message_fr": "Bienvenue", "updated_at": "2026-12-22"}
        """.trimIndent()

        val parsed = RemoteMessageParser.parse(sample, nowMillis = 1000L)
        assertNotNull(parsed)
        assertEquals("42", parsed!!.id)
        assertEquals("مرحبا بكم في مسجد النور", parsed.messageAr)
        assertEquals("Bienvenue", parsed.fields["message_fr"])
        assertEquals("2026-12-22", parsed.fields["updated_at"])
        assertEquals(1000L, parsed.fetchedAtMillis)
    }

    @Test
    fun stripsUtf8BomAndHandlesStringId() {
        val sample = "\uFEFF{\"id\":\"msg-7\",\"message_ar\":\"  تنبيه هام  \"}"
        val parsed = RemoteMessageParser.parse(sample)
        assertNotNull(parsed)
        assertEquals("msg-7", parsed!!.id)
        assertEquals("تنبيه هام", parsed.messageAr)
    }

    @Test
    fun rejectsHtmlOrInvalidPayloadGracefully() {
        assertNull(RemoteMessageParser.parse("<html><body>Error 503</body></html>"))
        assertNull(RemoteMessageParser.parse(""))
        assertNull(RemoteMessageParser.parse("{invalid json"))
    }
}
