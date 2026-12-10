package com.example

import com.example.ui.theme.containsArabicOrUrdu
import com.example.ui.theme.detectResponseLanguageLabel
import com.example.ui.theme.isPredominantlyRtl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun arabicOrUrduDetection_identifiesScriptsCorrectly() {
        assertTrue(containsArabicOrUrdu("وضو کا مسنون طریقہ"))
        assertTrue(containsArabicOrUrdu("Prayer and وضو rulings"))
        assertFalse(containsArabicOrUrdu("What are the pillars of Salah?"))
    }

    @Test
    fun predominantRtlDetection_balancesMixedText() {
        assertTrue(isPredominantlyRtl("نماز کے فرائض قرآن و سنت کی روشنی میں"))
        assertTrue(isPredominantlyRtl("قرآن (Quran) اور سنت کا بیان"))
        assertFalse(isPredominantlyRtl("In Hanafi Fiqh, Wudu (وضو) has four fard acts."))
        assertFalse(isPredominantlyRtl("What is the ruling on Zakat?"))
    }

    @Test
    fun responseLanguageLabel_distinguishesUrduArabicEnglish() {
        assertEquals("اردو", detectResponseLanguageLabel("نماز میں خشوع و خضوع کے آداب اور سنتیں"))
        assertEquals("العربية", detectResponseLanguageLabel("أركان الوضوء في الفقه الحنفي وشروطه"))
        assertEquals("English", detectResponseLanguageLabel("The obligatory acts of Wudu according to Hanafi Fiqh."))
    }
}
