package com.example.calmpulse

import com.example.calmpulse.model.QuietPlaces
import com.example.calmpulse.model.percentEncode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The addresses sent to Google Maps. A wrong address means a button that opens nothing useful. */
class QuietPlacesTest {

    @Test
    fun geoAddress_searchesNearTheUser_withTheEncodedPhrase() {
        assertEquals("geo:0,0?q=library", QuietPlaces.LIBRARY.getGeo())
        assertEquals("geo:0,0?q=park", QuietPlaces.PARK.getGeo())
        assertEquals("geo:0,0?q=quiet%20cafe", QuietPlaces.QUIET_CAFE.getGeo())
    }

    @Test
    fun geoAddress_keepsItsStructure_onlyThePhraseIsEncoded() {
        QuietPlaces.entries.forEach {
            val geo = it.getGeo()
            assertTrue("starts with geo:0,0?q= : $geo", geo.startsWith("geo:0,0?q="))
            // The "geo:", ",", "?" and "=" must not be percent-encoded (a whole-address encoding broke Maps).
            assertFalse("whole address encoded: $geo", geo.contains("%3A") || geo.contains("%2C") || geo.contains("%3F"))
            assertFalse("space left in address: $geo", geo.contains(' '))
        }
    }

    @Test
    fun webAddress_isAFallbackForTheSameSearch() {
        assertEquals("https://www.google.com/maps/search/?api=1&query=quiet%20cafe", QuietPlaces.QUIET_CAFE.getWebUrl())
        QuietPlaces.entries.forEach { assertTrue(it.getWebUrl().startsWith("https://www.google.com/maps/")) }
    }

    @Test
    fun everyPlace_hasALabelAndASearchPhrase_andNoneRepeats() {
        QuietPlaces.entries.forEach {
            assertTrue("blank phrase: $it", it.searchQuery.isNotBlank())
            assertTrue("blank label: $it", it.label.isNotBlank())
        }
        assertEquals(QuietPlaces.entries.size, QuietPlaces.entries.map { it.searchQuery }.toSet().size)
        assertEquals(QuietPlaces.entries.size, QuietPlaces.entries.map { it.label }.toSet().size)
    }

    @Test
    fun percentEncode_leavesSafeCharacters_andEncodesTheRest() {
        assertEquals("abcXYZ019-._~", "abcXYZ019-._~".percentEncode())
        assertEquals("a%20b", "a b".percentEncode())
        assertEquals("a%26b%3Dc%3Fd%2Fe", "a&b=c?d/e".percentEncode()) // characters that would break a URL
        assertEquals("%25", "%".percentEncode())
        assertEquals("", "".percentEncode())
    }

    @Test
    fun percentEncode_handlesNonAsciiAsUtf8() {
        assertEquals("caf%C3%A9", "café".percentEncode())
        assertEquals("%C5%82%C3%B3d%C5%BA", "łódź".percentEncode())
    }
}
