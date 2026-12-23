package com.example.calmpulse

import com.example.calmpulse.model.QuietPlaces
import com.example.calmpulse.model.mapsGeoUri
import com.example.calmpulse.model.mapsWebUrl
import com.example.calmpulse.model.percentEncode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The addresses sent to Google Maps. A wrong address means a button that opens nothing useful. */
class QuietPlacesTest {

    private fun query(lang: String, place: QuietPlaces) = TestStrings.text(lang, place.queryRes)

    @Test
    fun geoAddress_searchesNearTheUser_withTheEncodedPhrase() {
        assertEquals("geo:0,0?q=library", mapsGeoUri("library"))
        assertEquals("geo:0,0?q=quiet%20cafe", mapsGeoUri("quiet cafe"))
        assertEquals("geo:0,0?q=botanical%20garden", mapsGeoUri(query("en", QuietPlaces.BOTANICAL_GARDEN)))
        assertEquals("geo:0,0?q=biblioteka", mapsGeoUri(query("pl", QuietPlaces.LIBRARY)))
        assertEquals("geo:0,0?q=caf%C3%A9%20calme", mapsGeoUri(query("fr", QuietPlaces.QUIET_CAFE)))
    }

    @Test
    fun geoAddress_keepsItsStructure_onlyThePhraseIsEncoded_inEveryLanguage() {
        TestStrings.languages.forEach { lang ->
            QuietPlaces.entries.forEach {
                val geo = mapsGeoUri(query(lang, it))
                assertTrue("starts with geo:0,0?q= : $geo", geo.startsWith("geo:0,0?q="))
                // The "geo:", ",", "?" and "=" must not be percent-encoded (a whole-address encoding broke Maps).
                assertFalse("whole address encoded: $geo", geo.contains("%3A") || geo.contains("%2C") || geo.contains("%3F"))
                assertTrue("not plain ASCII: $geo", geo.all { c -> c.code in 33..126 })
            }
        }
    }

    @Test
    fun webAddress_isAFallbackForTheSameSearch() {
        assertEquals("https://www.google.com/maps/search/?api=1&query=quiet%20cafe", mapsWebUrl("quiet cafe"))
        assertEquals("https://www.google.com/maps/search/?api=1&query=ogr%C3%B3d%20botaniczny", mapsWebUrl("ogród botaniczny"))
    }

    @Test
    fun everyPlace_hasALabelADescriptionAndASearchPhrase_andNoneRepeats_inEveryLanguage() {
        TestStrings.languages.forEach { lang ->
            QuietPlaces.entries.forEach {
                assertTrue("$lang: blank phrase: $it", query(lang, it).isNotBlank())
                assertTrue("$lang: blank label: $it", TestStrings.text(lang, it.labelRes).isNotBlank())
                assertTrue("$lang: blank description: $it", TestStrings.text(lang, it.descriptionRes).isNotBlank())
            }
            val size = QuietPlaces.entries.size
            assertEquals("$lang: repeated phrase", size, QuietPlaces.entries.map { query(lang, it) }.toSet().size)
            assertEquals("$lang: repeated label", size, QuietPlaces.entries.map { TestStrings.text(lang, it.labelRes) }.toSet().size)
        }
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
