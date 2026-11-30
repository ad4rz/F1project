package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.OpenF1Driver
import com.example.f1project.data.remote.OpenF1SessionResult
import com.google.gson.JsonParser
import org.junit.Assert.*
import org.junit.Test

class OpenF1MapperTest {
    private val drivers = listOf(OpenF1Driver(1, "Max VERSTAPPEN", "VER", "Red Bull Racing", null, "NED", 100))

    @Test
    fun `brak pozycji i dyskwalifikacja nie otrzymuja numeru porzadkowego`() {
        val rows = listOf(
            OpenF1SessionResult(1, null, null),
            OpenF1SessionResult(2, 0, null),
            OpenF1SessionResult(3, 1, null, dsq = true),
            OpenF1SessionResult(4, 2, null)
        )
        val mapped = OpenF1Mapper.mapResults(rows, drivers)
        assertEquals(4, mapped.size)
        assertEquals(2, mapped.first().position)
        mapped.drop(1).forEach { assertNull(it.position) }
        assertEquals("DSQ", mapped.last().timeOrStatus)
    }

    @Test
    fun `pozycja z klasyfikacji ma pierwszenstwo przed czasem SQ1`() {
        val rows = listOf(
            OpenF1SessionResult(2, 11, JsonParser.parseString("[70.0,null,null]")),
            OpenF1SessionResult(1, 1, JsonParser.parseString("[80.0,79.0,78.0]"))
        )
        val mapped = OpenF1Mapper.mapResults(rows, drivers)
        assertEquals(listOf(1, 11), mapped.map { it.position })
        assertEquals("1:18.000", mapped.first().q3)
    }

    @Test
    fun `niepoprawne czasy nie sa prezentowane jako poprawne okrazenia`() {
        val row = OpenF1SessionResult(1, 1, JsonParser.parseString("[0,\"NaN\",\"bad\"]"))
        val result = OpenF1Mapper.mapResults(listOf(row), drivers).single()
        assertNull(result.q1)
        assertNull(result.q2)
        assertNull(result.q3)
    }
}
