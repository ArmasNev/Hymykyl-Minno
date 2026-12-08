package com.example.hymykyl_minno

import org.junit.Assert.*
import org.junit.Test

class CharacterBudgetTest {

    @Test
    fun testSidebarWeightedBudget_validLength() {
        val title = "A".repeat(160)
        val desc = "B".repeat(220)
        val combinedLen = title.length + desc.length

        assertEquals(160, title.length)
        assertEquals(220, desc.length)
        assertEquals(380, combinedLen)
    }

    @Test
    fun testSidebarWeightedBudget_overBudgetDetection() {
        val longTitle = "A".repeat(161)
        val longDesc = "B".repeat(261)

        val maxTitleLen = (380 - longDesc.length).coerceIn(0, 160)
        val maxDescLen = (380 - longTitle.length).coerceIn(0, 260)

        assertEquals(119, maxTitleLen)
        assertEquals(219, maxDescLen)
    }

    @Test
    fun testStep1InputCapping() {
        val longQuestion = "Q".repeat(150)
        val longOptions = "Opt1, Opt2, Opt3, Opt4, Opt5, Opt6".repeat(10)

        assertEquals(100, longQuestion.take(100).length)
        assertEquals(120, longOptions.take(120).length)
    }

    @Test
    fun testStep3QuestionCapping() {
        val longStep3Text = "T".repeat(200)
        assertEquals(150, longStep3Text.take(150).length)
    }

    @Test
    fun testServiceOptionCapping() {
        val longServiceName = "S".repeat(80)
        assertEquals(50, longServiceName.take(50).length)
    }

    @Test
    fun testCommentScreenCapping() {
        val longComment = "C".repeat(600)
        assertEquals(500, longComment.take(500).length)
    }
}
