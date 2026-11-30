package com.example.f1project.ui.calendar

import com.example.f1project.domain.SessionKind
import com.example.f1project.domain.model.DomainRace
import com.example.f1project.domain.model.DomainSession
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class CalendarInitialRoundTest {
    private val clock = Clock.fixed(Instant.parse("2026-03-08T01:00:00Z"), ZoneId.of("Europe/Warsaw"))

    private fun round(n: Int, date: String?, time: String? = null) =
        DomainRace("2026", n, "GP", "", "", "", date, time, listOf(DomainSession(SessionKind.RACE, date, time)))

    @Test fun calendar_opens_at_the_current_local_race_day() {
        val rounds = listOf(round(1, "2026-03-01"), round(2, "2026-03-07", "23:30:00Z"), round(3, "2026-03-15"))
        assertEquals(1, initialRoundIndex(rounds, "2026", clock))
    }

    @Test fun calendar_uses_last_dated_round_after_the_final_race() {
        val rounds = listOf(round(1, "2026-02-01"), round(2, "2026-03-01"), round(3, null))
        assertEquals(1, initialRoundIndex(rounds, "2026", clock))
    }

    @Test fun archive_and_undated_schedules_open_at_the_first_round() {
        assertEquals(0, initialRoundIndex(listOf(round(1, "2025-03-01"), round(2, "2025-03-15")), "2025", clock))
        assertEquals(0, initialRoundIndex(listOf(round(1, null), round(2, "—")), "2026", clock))
        assertEquals(0, initialRoundIndex(emptyList(), "2026", clock))
    }
}
