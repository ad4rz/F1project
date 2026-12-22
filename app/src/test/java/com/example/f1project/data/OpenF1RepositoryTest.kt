package com.example.f1project.data

import com.example.f1project.data.remote.*
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OpenF1RepositoryTest {
    private val api = mockk<OpenF1ApiService>()
    private fun session(key: Int, location: String?, date: String = "2025-03-21") =
        OpenF1Session(key, "Sprint Qualifying", 2025, location, null, "${date}T07:00:00Z")
    private val driver = OpenF1Driver(1, "Max VERSTAPPEN", "Red Bull Racing", "NED", 10)

    @Test
    fun `brak dopasowania nie wybiera ostatniej sesji`() {
        val repo = OpenF1Repository(api)
        assertNull(repo.pickSession(listOf(session(10, "Shanghai")), "Unknown", null))
        assertNull(repo.pickSession(listOf(session(10, null)), "Shanghai", null))
        assertNull(repo.pickSession(listOf(session(10, "Shanghai")), "", null))
    }

    @Test
    fun `data sesji identyfikuje weekend bez indeksowania numerem rundy`() {
        val repo = OpenF1Repository(api)
        val expected = session(20, "Miami", "2025-05-02")
        assertEquals(expected, repo.pickSession(listOf(session(10, "Shanghai"), expected), "Miami Gardens", "2025-05-02"))
        assertNull(repo.pickSession(listOf(expected), "Miami Gardens", "2025-05-03"))
    }

    @Test
    fun `niejednoznaczne dopasowanie nie wybiera przypadkowego weekendu`() {
        val repo = OpenF1Repository(api)
        assertNull(repo.pickSession(listOf(session(10, "Shanghai"), session(11, "Shanghai")), "Shanghai", null))
    }

    @Test
    fun `pusta klasyfikacja nie tworzy zgadywanych wynikow`() = runTest {
        coEvery { api.getAllSessions(2025) } returns listOf(session(10, "Shanghai"))
        coEvery { api.getSessionResult(10, any()) } returns emptyList()
        val repo = OpenF1Repository(api, elapsedMillis = { testScheduler.currentTime })
        assertTrue(repo.getSprintQualifyingResults(2025, 2, "Shanghai") is OpenF1Result.Error)
        coVerify(exactly = 0) { api.getDrivers(any(), any()) }
    }

    @Test
    fun `anulowanie OpenF1 jest propagowane`() = runTest {
        val cancellation = CancellationException("cancel")
        coEvery { api.getAllSessions(2025) } throws cancellation
        try {
            OpenF1Repository(api).getSprintQualifyingResults(2025, 2, "Shanghai")
            fail("Oczekiwano anulowania")
        } catch (actual: CancellationException) {
            assertSame(cancellation, actual)
        }
    }

    @Test
    fun `cache nie myli sesji z tym samym numerem rundy i wygasa`() = runTest {
        coEvery { api.getAllSessions(2025) } returns listOf(session(10, "Shanghai"), session(20, "Miami", "2025-05-02"))
        coEvery { api.getSessionResult(any(), any()) } returns listOf(OpenF1SessionResult(1, 1, null))
        coEvery { api.getDrivers(any(), any()) } returns listOf(driver)
        val repo = OpenF1Repository(api, elapsedMillis = { testScheduler.currentTime })
        assertTrue(repo.getSprintQualifyingResults(2025, 2, "Shanghai") is OpenF1Result.Success)
        assertTrue(repo.getSprintQualifyingResults(2025, 2, "Shanghai") is OpenF1Result.Success)
        coVerify(exactly = 1) { api.getSessionResult(10, any()) }
        assertTrue(repo.getSprintQualifyingResults(2025, 2, "Miami") is OpenF1Result.Success)
        coVerify(exactly = 1) { api.getSessionResult(20, any()) }
        advanceTimeBy(300_001)
        assertTrue(repo.getSprintQualifyingResults(2025, 2, "Shanghai") is OpenF1Result.Success)
        coVerify(exactly = 2) { api.getSessionResult(10, any()) }
        coVerify(exactly = 2) { api.getAllSessions(2025) }
    }

    @Test fun yearsBeforeSprintQualifyingNeedNoExtraScheduleRequest() = runTest {
        val repository = mockk<F1Repository>()
        val results = OpenF1Repository(api).getSprintQualifyingForSeason(repository, "2022")
        assertTrue(results.isEmpty())
        coVerify(exactly = 0) { repository.getRaceSchedule(any()) }
    }
}
