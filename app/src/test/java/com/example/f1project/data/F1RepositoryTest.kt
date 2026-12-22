package com.example.f1project.data

import android.content.Context
import com.example.f1project.data.remote.F1ApiService
import com.example.f1project.util.raceResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class F1RepositoryTest {
    private val normal = mockk<F1ApiService>()
    private val refresh = mockk<F1ApiService>()
    private val cache = mockk<F1ApiService>()
    private val context = mockk<Context>(relaxed = true)

    private fun repository(check: () -> Boolean = { true }) =
        F1Repository(context, normal, refresh, cache, check)

    @Test
    fun `refresh wybiera serwis sieciowy`() = runTest {
        coEvery { refresh.getRaceSchedule("2025") } returns Response.success(raceResponse())
        assertTrue(repository().getRaceSchedule("2025", forceRefresh = true) is RepositoryResult.Fresh)
        coVerify(exactly = 0) { normal.getRaceSchedule(any()) }
    }

    @Test
    fun `cache only nie sprawdza sieci`() = runTest {
        coEvery { cache.getRaceSchedule("2025") } returns Response.success(raceResponse())
        val result = repository { error("Nie należy sprawdzać sieci") }
            .getRaceSchedule("2025", forceRefresh = true, cacheOnly = true)
        assertTrue(result is RepositoryResult.Cached)
        coVerify(exactly = 0) { refresh.getRaceSchedule(any()) }
    }

    @Test
    fun `blad odczytu stanu sieci uruchamia probe cache`() = runTest {
        coEvery { cache.getRaceSchedule("2025") } returns Response.success(raceResponse())
        val result = repository { throw SecurityException("permissions") }.getRaceSchedule("2025")
        assertTrue(result is RepositoryResult.Cached)
    }

    @Test
    fun `blad stanu sieci i brak cache zwraca Error zamiast rzucac wyjatek`() = runTest {
        coEvery { cache.getRaceSchedule("2025") } throws IOException("empty cache")
        val result = repository { throw SecurityException("permissions") }.getRaceSchedule("2025")
        assertTrue(result is RepositoryResult.Error)
    }

    @Test
    fun `utrata sieci podczas pobierania przywraca cache`() = runTest {
        coEvery { normal.getRaceSchedule("2025") } throws IOException("connection lost")
        coEvery { cache.getRaceSchedule("2025") } returns Response.success(raceResponse())
        assertTrue(repository().getRaceSchedule("2025") is RepositoryResult.Cached)
    }

    @Test
    fun `refresh offline nie wymusza polaczenia`() = runTest {
        coEvery { normal.getRaceSchedule("2025") } returns Response.success(raceResponse())
        assertTrue(repository { false }.getRaceSchedule("2025", forceRefresh = true) is RepositoryResult.Cached)
        coVerify(exactly = 0) { refresh.getRaceSchedule(any()) }
    }

    @Test
    fun `anulowanie nie jest zamieniane na Error ani na dane cache`() = runTest {
        val cancellation = CancellationException("cancel")
        coEvery { normal.getRaceSchedule("2025") } throws cancellation
        try {
            repository().getRaceSchedule("2025")
            fail("Oczekiwano anulowania")
        } catch (actual: CancellationException) {
            assertSame(cancellation, actual)
        }
        coVerify(exactly = 0) { cache.getRaceSchedule(any()) }
    }

    @Test
    fun `odpowiedz z dysku jest Cached takze online`() = runTest {
        val raw = okhttp3.Response.Builder()
            .request(Request.Builder().url("https://example.com").build())
            .protocol(Protocol.HTTP_1_1).code(200).message("OK").build()
        val cached = raw.newBuilder().cacheResponse(raw).build()
        coEvery { normal.getRaceSchedule("2025") } returns Response.success(raceResponse(), cached)
        assertTrue(repository().getRaceSchedule("2025") is RepositoryResult.Cached)
    }

    @Test
    fun `blad HTTP nie jest sukcesem i probuje cache`() = runTest {
        coEvery { normal.getRaceSchedule("2025") } returns
                Response.error(500, "error".toResponseBody())
        coEvery { cache.getRaceSchedule("2025") } returns Response.success(raceResponse())
        assertTrue(repository().getRaceSchedule("2025") is RepositoryResult.Cached)
    }

    @Test fun mappedScheduleRetainsRaceAndSessionData() = runTest {
        coEvery { normal.getRaceSchedule("2025") } returns Response.success(raceResponse())
        val race = repository().getRaceSchedule("2025").requireData().single()
        assertEquals(1, race.round)
        assertEquals("GP 2025", race.name)
        assertEquals("2025-03-02", race.sessions.single().date)
        assertEquals("15:00:00Z", race.sessions.single().time)
    }

    @Test fun invalidRoundsAreRejectedBeforeMapping() = runTest {
        val data = raceResponse()
        val original = data.mrData.raceTable.races.single()
        for (round in listOf("0", "bad", "1")) {
            val table = data.mrData.raceTable.copy(races = listOf(original, original.copy(round = round)))
            coEvery { normal.getRaceSchedule("2025") } returns Response.success(
                data.copy(mrData = data.mrData.copy(raceTable = table))
            )
            assertTrue(repository().getRaceSchedule("2025") is RepositoryResult.Error)
        }
    }
}
