package com.example.f1project.data

import com.example.f1project.util.schedule
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class UpcomingScheduleTest {
    private val repo = mockk<F1Repository>()
    private fun at(instant: String) = UpcomingSchedule(repo, Clock.fixed(Instant.parse(instant), ZoneOffset.UTC))

    @Test fun afterTheFinalRaceUsesNextYearAndPreservesCacheOrigin() = runTest {
        coEvery { repo.getRaceSchedule("2025") } returns RepositoryResult.Fresh(schedule())
        coEvery { repo.getRaceSchedule("2026") } returns RepositoryResult.Cached(schedule("2026"))
        val result = at("2025-12-20T10:00:00Z").load()
        assertTrue(result is RepositoryResult.Cached)
        assertEquals("GP 2026", result.dataOrNull()?.race?.raceName)
    }

    @Test fun unpublishedJanuaryAndFollowingSeasonAreAnEmptyCalendar() = runTest {
        coEvery { repo.getRaceSchedule("2026") } returns RepositoryResult.Fresh(emptyList())
        coEvery { repo.getRaceSchedule("2027") } returns RepositoryResult.Error("404", 404)
        val result = at("2026-01-01T00:00:00Z").load()
        assertTrue(result is RepositoryResult.Fresh)
        assertNull(result.dataOrNull()?.session)
        coVerify(exactly = 1) { repo.getRaceSchedule("2027") }
    }

    @Test fun networkFailureDoesNotBecomeAnEmptyCalendar() = runTest {
        val failure = RepositoryResult.Error("HTTP 503", 503)
        coEvery { repo.getRaceSchedule("2026") } returns failure
        assertEquals(failure, at("2026-01-01T00:00:00Z").load())
        coVerify(exactly = 0) { repo.getRaceSchedule("2027") }
    }

    @Test fun currentCalendarDoesNotFetchAnotherSeason() = runTest {
        coEvery { repo.getRaceSchedule("2025") } returns RepositoryResult.Fresh(schedule())
        assertEquals("GP 2025", at("2025-01-01T00:00:00Z").load().dataOrNull()?.race?.raceName)
        coVerify(exactly = 0) { repo.getRaceSchedule("2026") }
    }
}
