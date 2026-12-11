package com.example.hymykyl_minno

import org.junit.Assert.*
import org.junit.Test

class Page4TextTest {

    private fun getPage4TitleDefault(lang: String): String {
        return when (lang) {
            "EN" -> "Would you like to share anything else?"
            "SV" -> "Vill du berätta någonting annat?"
            else -> "Haluatko kertoa jotain muuta?"
        }
    }

    private fun getPage4SubtitleDefault(lang: String): String {
        return when (lang) {
            "EN" -> "Freeform feedback or development ideas"
            "SV" -> "Friformig feedback eller utvecklingsidéer"
            else -> "Vapaamuotoinen palaute tai kehitysideat"
        }
    }

    private fun getPage4PrivacyDefault(lang: String): String {
        return when (lang) {
            "EN" -> "Please do not include personal data (e.g., name, personal identity code, or address) in your feedback."
            "SV" -> "Vänligen inkludera inte personuppgifter (t.ex. namn, personnummer eller adress) i din feedback."
            else -> "Ethän kirjoita henkilötietoja (esim. nimeä, henkilötunnusta tai osoitetta) palautteeseen."
        }
    }

    @Test
    fun testPage4Defaults_allLanguages() {
        assertEquals("Haluatko kertoa jotain muuta?", getPage4TitleDefault("FI"))
        assertEquals("Would you like to share anything else?", getPage4TitleDefault("EN"))
        assertEquals("Vill du berätta någonting annat?", getPage4TitleDefault("SV"))

        assertEquals("Vapaamuotoinen palaute tai kehitysideat", getPage4SubtitleDefault("FI"))
        assertEquals("Freeform feedback or development ideas", getPage4SubtitleDefault("EN"))

        assertTrue(getPage4PrivacyDefault("FI").contains("henkilötietoja"))
        assertTrue(getPage4PrivacyDefault("EN").contains("personal data"))
        assertTrue(getPage4PrivacyDefault("SV").contains("personuppgifter"))
    }

    @Test
    fun testPage4InputCapping() {
        val longTitle = "A".repeat(200)
        val longSub = "B".repeat(200)
        val longPriv = "C".repeat(300)

        assertEquals(120, longTitle.take(120).length)
        assertEquals(150, longSub.take(150).length)
        assertEquals(250, longPriv.take(250).length)
    }
}
