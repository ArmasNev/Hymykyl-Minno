package com.example.hymykyl_minno

import org.junit.Assert.*
import org.junit.Test

class CsvExportSanitizerTest {

    private fun sanitizeCsvField(value: String): String {
        var cleaned = value.replace("\n", " ").replace(",", ";").replace("\"", "\"\"")
        if (cleaned.startsWith("=") || cleaned.startsWith("+") || cleaned.startsWith("-") || cleaned.startsWith("@")) {
            cleaned = "'$cleaned"
        }
        return cleaned
    }

    @Test
    fun testFormulaInjection_prependsSingleQuote() {
        assertEquals("'=SUM(A1:A10)", sanitizeCsvField("=SUM(A1:A10)"))
        assertEquals("'+4512345678", sanitizeCsvField("+4512345678"))
        assertEquals("'-100", sanitizeCsvField("-100"))
        assertEquals("'@echo off", sanitizeCsvField("@echo off"))
    }

    @Test
    fun testNormalText_unmodified() {
        assertEquals("Erittäin hyvä palvelu!", sanitizeCsvField("Erittäin hyvä palvelu!"))
        assertEquals("Opiskelija", sanitizeCsvField("Opiskelija"))
    }

    @Test
    fun testNewlineAndCommaReplacement() {
        val input = "Rivi 1\nRivi 2, osa B"
        val expected = "Rivi 1 Rivi 2; osa B"
        assertEquals(expected, sanitizeCsvField(input))
    }

    @Test
    fun testDoubleQuoteEscaping() {
        val input = "Hän sanoi \"Hei\""
        val expected = "Hän sanoi \"\"Hei\"\""
        assertEquals(expected, sanitizeCsvField(input))
    }
}
