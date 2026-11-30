package com.example.f1project.domain

import com.example.f1project.data.remote.Session
import com.example.f1project.domain.mapper.RaceMapper
import com.example.f1project.domain.model.DomainSession
import com.example.f1project.util.raceResponse
import org.junit.Assert.*
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

class SessionsTest {
    private val clock = Clock.fixed(Instant.parse("2025-03-02T12:00:00Z"), ZoneOffset.UTC)
    private val dto = raceResponse().mrData.raceTable.races.single()

    @Test fun sortsByInstantAndFindsRaceByKind() {
        val race = RaceMapper.map(dto.copy(
            firstPractice = Session(dto.date, "12:00:00Z"),
            sprintQualifying = Session(dto.date, "13:20:00+01:00"),
            secondPractice = Session(dto.date, "12:40:00Z")
        ))
        val next = nextSessions(listOf(race), clock)
        assertEquals(SessionKind.SPRINT_QUALIFYING, next.session?.kind)
        assertTrue(next.race!!.isRace)
        assertEquals(SessionKind.PRACTICE_2, nextSessions(listOf(race), clock, Duration.ofMinutes(30)).session?.kind)
    }

    @Test fun historicalRaceCanOpenWithoutInventingATime() {
        val race = RaceMapper.map(dto.copy(season = "2001", date = "2001-03-04", time = null))
        val session = race.sessions.single()
        assertEquals("race", session.kind.resultKey)
        assertTrue(session.resultsAvailable(clock))
        assertNull(nextSessions(listOf(race), clock).session)
    }

    @Test fun dateOnlyOnTheSameDayAndInvalidDatesAreNotFinished() {
        assertFalse(DomainSession(SessionKind.RACE, dto.date, null).resultsAvailable(clock))
        assertFalse(DomainSession(SessionKind.RACE, "bad", "13:00:00Z").resultsAvailable(clock))
        val race = RaceMapper.map(dto.copy(time = "bad"))
        assertNull(nextSessions(listOf(race), clock).race)
    }

    @Test fun alarmExactlyAtCutoffIsNotScheduledTwice() {
        val race = RaceMapper.map(dto.copy(time = "12:30:00Z"))
        assertNotNull(nextSessions(listOf(race), clock).session)
        assertNull(nextSessions(listOf(race), clock, Duration.ofMinutes(30)).session)
    }
}
