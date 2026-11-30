package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.*
import org.junit.Assert.*
import org.junit.Test

class ResultsMapperTest {
    private val driver = Driver("test", "Test", "Driver", "TST", "British")
    private val team = Constructor("test", "Team", "British")

    @Test
    fun `wynik z pozycja zero nie poprzedza zwyciezcy`() {
        fun result(position: String) = RaceResult("1", position, "0.5", driver, team, "0", "Finished", null)
        val rows = ResultsMapper.mapRaceResultList(listOf(result("0"), result("1")))
        assertEquals(1, rows.first().position)
        assertNull(rows.last().position)
        assertEquals(0.5, rows.last().points!!, 0.0)
    }

    @Test
    fun `niepoprawna pozycja kwalifikacji pozostaje nieznana`() {
        val result = ResultsMapper.mapQualifyingResult(QualifyingResult("bad", driver, team, null, null, null))
        assertNull(result.position)
    }
}
