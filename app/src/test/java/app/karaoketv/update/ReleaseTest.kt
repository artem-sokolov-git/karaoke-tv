/** Проверка разбора выпуска и сравнения версий. */
package app.karaoketv.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseTest {
    @Test
    fun readsVersionNotesAndApk() {
        val json = """
            {"tag_name": "v0.4.0", "body": "- **QR-код** для ошибок\r\n\r\n* Вступление", "assets": [
                {"name": "checksums.txt", "browser_download_url": "https://example.com/checksums.txt"},
                {"name": "karaoke-tv-0.4.0.apk", "browser_download_url": "https://example.com/app.apk"}
            ]}
        """
        assertEquals(Release("0.4.0", "• QR-код для ошибок\n• Вступление", "https://example.com/app.apk"), parseRelease(json))
    }

    @Test
    fun ignoresReleaseWithoutApk() {
        assertNull(parseRelease("""{"tag_name": "v0.4.0", "body": null, "assets": []}"""))
    }

    @Test
    fun comparesVersionsAsNumbers() {
        assertTrue(isNewer("0.10.0", "0.9.0"))
        assertTrue(isNewer("1.0", "0.9.9"))
        assertTrue(isNewer("0.4.0.1", "0.4.0"))
        assertFalse(isNewer("0.4.0", "0.4.0"))
        assertFalse(isNewer("0.4", "0.4.0"))
        assertFalse(isNewer("0.3.9", "0.4.0"))
    }
}
