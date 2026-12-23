package com.example

import com.example.data.RemoteMessageParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RemoteMessageParserTest {

    @Test
    fun parsesLiveWuazePayloadWithTrailingComma() {
        val sample = """
            {
              "id": "msg_001",
              "active": true,
              "message_ar": "مرحبا بكم في التطبيق، يرجى التحقق من إعدادات الموقع الجغرافي للحصول على أدق مواقيت الصلاة.",
            }
        """.trimIndent()

        val parsed = RemoteMessageParser.parse(sample, nowMillis = 2000L)
        assertNotNull(parsed)
        assertEquals("msg_001", parsed!!.id)
        assertTrue(parsed.isActive)
        assertEquals(
            "مرحبا بكم في التطبيق، يرجى التحقق من إعدادات الموقع الجغرافي للحصول على أدق مواقيت الصلاة.",
            parsed.messageAr
        )
        assertEquals("true", parsed.fields["active"])
    }

    @Test
    fun respectsActiveFalseFlag() {
        val sample = """{"id": "msg_002", "active": false, "message_ar": "مخفي"}"""
        val parsed = RemoteMessageParser.parse(sample)
        assertNotNull(parsed)
        assertFalse(parsed!!.isActive)
    }

    @Test
    fun solvesInfinityFreeAesChallengeCorrectly() {
        val html = """
            <html><body><script type="text/javascript" src="/aes.js" ></script><script>
            var a=toNumbers("f655ba9d09a112d4968c63579db590b4"),b=toNumbers("98344c2eee86c3994890592585b49f80"),c=toNumbers("a4893fd86b5f6ad6626e76686edab616");
            document.cookie="__test="+toHex(slowAES.decrypt(c,2,a,b))+"; max-age=21600; path=/";
            location.href="https://eclipse-solaire-tunisie.wuaze.com/message.json?i=1";
            </script></body></html>
        """.trimIndent()

        val solution = RemoteMessageParser.solveAesChallenge(
            html = html,
            fallbackUrl = "https://eclipse-solaire-tunisie.wuaze.com/message.json?i=1"
        )
        assertNotNull(solution)
        assertEquals("__test=6e98c0ac557cee6cd6f35fb9b4c1cc4b", solution!!.cookieHeader)
        assertEquals("https://eclipse-solaire-tunisie.wuaze.com/message.json?i=1", solution.redirectUrl)
    }

    @Test
    fun rejectsHtmlOrInvalidPayloadGracefully() {
        assertNull(RemoteMessageParser.parse("<html><body>Error 503</body></html>"))
        assertNull(RemoteMessageParser.parse(""))
        assertNull(RemoteMessageParser.parse("{invalid json"))
    }
}
