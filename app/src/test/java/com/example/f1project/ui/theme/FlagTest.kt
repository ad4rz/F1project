package com.example.f1project.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class FlagTest {
    @Test fun countryCodesDoNotCollideWithDriverAcronyms() {
        assertEquals("🇨🇴", getFlag("COL"))
        assertEquals("🇷🇺", getFlag("RUS"))
        assertEquals("🇵🇱", getFlag("Polish"))
        assertEquals("🇵🇱", getFlag("pl"))
        assertEquals("", getFlag("??"))
    }
}
