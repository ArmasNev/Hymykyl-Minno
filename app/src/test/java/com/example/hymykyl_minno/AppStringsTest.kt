package com.example.hymykyl_minno

import com.example.hymykyl_minno.ui.localization.AppStrings
import org.junit.Assert.*
import org.junit.Test

class AppStringsTest {

    @Test
    fun testStepIndicator_localization() {
        assertEquals("Vaihe 1 / 4", AppStrings.stepIndicator(1, "FI"))
        assertEquals("Step 1 / 4", AppStrings.stepIndicator(1, "EN"))
        assertEquals("Steg 1 / 4", AppStrings.stepIndicator(1, "SV"))
    }

    @Test
    fun testBtnNext_localization() {
        assertEquals("Jatka", AppStrings.btnNext("FI"))
        assertEquals("Next", AppStrings.btnNext("EN"))
        assertEquals("Fortsätt", AppStrings.btnNext("SV"))
    }

    @Test
    fun testBtnBack_localization() {
        assertEquals("Takaisin", AppStrings.btnBack("FI"))
        assertEquals("Back", AppStrings.btnBack("EN"))
        assertEquals("Tillbaka", AppStrings.btnBack("SV"))
    }

    @Test
    fun testLocalizedServiceName_forServiceKeys() {
        assertEquals("Suun terveydenhuolto", AppStrings.localizedServiceName("SERVICE_1", "FI"))
        assertEquals("Oral Health Care", AppStrings.localizedServiceName("SERVICE_1", "EN"))
        assertEquals("Munhälsovård", AppStrings.localizedServiceName("SERVICE_1", "SV"))

        assertEquals("Matalan kynnyksen palvelut", AppStrings.localizedServiceName("SERVICE_8", "FI"))
        assertEquals("Low-Threshold Services", AppStrings.localizedServiceName("SERVICE_8", "EN"))
        assertEquals("Lågsköskeltjänster", AppStrings.localizedServiceName("SERVICE_8", "SV"))
    }

    @Test
    fun testDetailedTitle_localization() {
        assertEquals("Vielä muutama kysymys palvelusta Aikuisneuvola.", AppStrings.detailedTitle("Aikuisneuvola", "FI"))
        assertEquals("A few more questions about Adult Health Clinic.", AppStrings.detailedTitle("Adult Health Clinic", "EN"))
        assertEquals("Några frågor till om Vuxenrådgivning.", AppStrings.detailedTitle("Vuxenrådgivning", "SV"))
    }
}
