package com.example.hymykyl_minno

import org.junit.Assert.*
import org.junit.Test

class OptionMappingTest {

    private fun mapOptionToFinnish(
        chosenOption: String,
        optionsCurrentLang: String,
        optionsFi: String
    ): String {
        val currentList = optionsCurrentLang.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val fiList = optionsFi.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val chosenIndex = currentList.indexOfFirst { it.equals(chosenOption.trim(), ignoreCase = true) }

        return if (chosenIndex in fiList.indices) {
            fiList[chosenIndex]
        } else {
            chosenOption.trim()
        }
    }

    @Test
    fun testEnglishToFinnishOptionMapping() {
        val optionsFi = "Opiskelija, Henkilökunta, Ulkopuolinen"
        val optionsEn = "Student, Staff, External Client"

        assertEquals("Opiskelija", mapOptionToFinnish("Student", optionsEn, optionsFi))
        assertEquals("Henkilökunta", mapOptionToFinnish("Staff", optionsEn, optionsFi))
        assertEquals("Ulkopuolinen", mapOptionToFinnish("External Client", optionsEn, optionsFi))
    }

    @Test
    fun testSwedishToFinnishOptionMapping() {
        val optionsFi = "Ensimmäistä kertaa, Silloin tällöin, Säännöllisesti"
        val optionsSv = "Första gången, Då och då, Regelbundet"

        assertEquals("Ensimmäistä kertaa", mapOptionToFinnish("Första gången", optionsSv, optionsFi))
        assertEquals("Silloin tällöin", mapOptionToFinnish("Då och då", optionsSv, optionsFi))
        assertEquals("Säännöllisesti", mapOptionToFinnish("Regelbundet", optionsSv, optionsFi))
    }

    @Test
    fun testOutOfBoundsIndex_returnsRawChoice() {
        val optionsFi = "Opiskelija, Henkilökunta"
        val optionsEn = "Student, Staff, Guest, Other"

        assertEquals("Opiskelija", mapOptionToFinnish("Student", optionsEn, optionsFi))
        assertEquals("Guest", mapOptionToFinnish("Guest", optionsEn, optionsFi))
    }
}
