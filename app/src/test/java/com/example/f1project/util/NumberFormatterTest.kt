package com.example.f1project.util

import org.junit.Assert.assertEquals
import org.junit.Test

class NumberFormatterTest {
    @Test
    fun `punkty ulamkowe nie sa obcinane`() {
        assertEquals("12,5", formatPoints(12.5))
        assertEquals("12", formatPoints(12.0))
        assertEquals("0,5", formatPoints(0.5))
        assertEquals("0", formatPoints(0.0))
        assertEquals("—", formatPoints(null))
        assertEquals("—", formatPoints(Double.NaN))
    }
}
