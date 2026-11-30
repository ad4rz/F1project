package com.example.f1project.ui

import com.example.f1project.R
import com.example.f1project.ui.UiError
import com.example.f1project.data.F1Repository
import com.example.f1project.data.RepositoryResult
import com.example.f1project.ui.calendar.CalendarViewModel
import com.example.f1project.ui.results.ResultsListViewModel
import com.example.f1project.ui.standings.StandingsViewModel
import com.example.f1project.util.MainDispatcherRule
import com.example.f1project.util.raceResponse
import com.example.f1project.util.standingsResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class SeasonRequestsTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val repository = mockk<F1Repository>()
    private val clock = Clock.fixed(Instant.parse("2026-11-16T12:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `spozniona nieanulowalna odpowiedz nie nadpisuje nowego kalendarza`() = runTest {
        coEvery { repository.getRaceSchedule("2024") } coAnswers {
            withContext(NonCancellable) { delay(1000) }
            RepositoryResult.Fresh(raceResponse("2024"))
        }
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Fresh(raceResponse())
        val vm = CalendarViewModel(repository)
        vm.loadSeason("2024")
        vm.loadSeason("2025")
        advanceUntilIdle()
        assertEquals("GP 2025", vm.uiState.value.races.single().name)
        assertFalse(vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `spozniony blad nie nadpisuje nowego kalendarza`() = runTest {
        coEvery { repository.getRaceSchedule("2024") } coAnswers {
            withContext(NonCancellable) { delay(1000) }
            RepositoryResult.Error("old error")
        }
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Fresh(raceResponse())
        val vm = CalendarViewModel(repository)
        vm.loadSeason("2024")
        vm.loadSeason("2025")
        advanceUntilIdle()
        assertNull(vm.uiState.value.error)
        assertEquals("GP 2025", vm.uiState.value.races.single().name)
    }

    @Test
    fun `spozniona klasyfikacja nie nadpisuje nowego sezonu`() = runTest {
        coEvery { repository.getDriverStandings("2024") } coAnswers {
            withContext(NonCancellable) { delay(1000) }
            RepositoryResult.Fresh(standingsResponse("2024", "10"))
        }
        coEvery { repository.getConstructorStandings("2024") } returns
                RepositoryResult.Fresh(standingsResponse("2024", "10"))
        coEvery { repository.getDriverStandings("2025") } returns RepositoryResult.Fresh(standingsResponse("2025"))
        coEvery { repository.getConstructorStandings("2025") } returns RepositoryResult.Fresh(standingsResponse("2025"))
        val vm = StandingsViewModel(repository)
        vm.loadSeason("2024")
        vm.loadSeason("2025")
        advanceUntilIdle()
        assertEquals(100.0, vm.uiState.value.drivers.single().points, 0.0)
        assertEquals(100.0, vm.uiState.value.constructors.single().points, 0.0)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `spozniona lista wynikow nie nadpisuje nowego sezonu`() = runTest {
        coEvery { repository.getRaceSchedule("2024") } coAnswers {
            withContext(NonCancellable) { delay(1000) }
            RepositoryResult.Fresh(raceResponse("2024"))
        }
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Fresh(raceResponse())
        val vm = ResultsListViewModel(repository, clock)
        vm.loadSeason("2024")
        vm.loadSeason("2025")
        advanceUntilIdle()
        assertEquals("2025", vm.uiState.value.finishedRaces.single().season)
    }

    @Test
    fun `kalendarz zachowuje dane przy bledzie refresh i wymusza odswiezenie`() = runTest {
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Fresh(raceResponse())
        coEvery { repository.getRaceSchedule("2025", forceRefresh = true) } returns RepositoryResult.Error("offline")
        val vm = CalendarViewModel(repository)
        vm.loadSeason("2025")
        vm.refresh("2025")
        assertEquals(1, vm.uiState.value.races.size)
        assertEquals(UiError(R.string.error_detail, "offline"), vm.uiState.value.error)
        assertFalse(vm.uiState.value.isRefreshing)
        coVerify(exactly = 1) { repository.getRaceSchedule("2025", forceRefresh = true) }
    }

    @Test
    fun `blad nowego sezonu nie pokazuje danych poprzedniego`() = runTest {
        coEvery { repository.getRaceSchedule("2024") } returns RepositoryResult.Fresh(raceResponse("2024"))
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Error("offline")
        val vm = CalendarViewModel(repository)
        vm.loadSeason("2024")
        vm.loadSeason("2025")
        assertTrue(vm.uiState.value.races.isEmpty())
        assertNotNull(vm.uiState.value.error)
    }

    @Test
    fun `czesciowy blad klasyfikacji jest widoczny i zachowuje druga tabele`() = runTest {
        coEvery { repository.getDriverStandings("2025") } returns RepositoryResult.Fresh(standingsResponse("2025"))
        coEvery { repository.getConstructorStandings("2025") } returns RepositoryResult.Error("timeout")
        val vm = StandingsViewModel(repository)
        vm.loadSeason("2025")
        assertEquals(1, vm.uiState.value.drivers.size)
        assertTrue(vm.uiState.value.constructors.isEmpty())
        assertEquals(UiError(R.string.standings_team_error, "timeout"), vm.uiState.value.error)
    }

    @Test
    fun `refresh listy wynikow wymusza pobranie`() = runTest {
        coEvery { repository.getRaceSchedule("2025", forceRefresh = true) } returns
                RepositoryResult.Fresh(raceResponse())
        val vm = ResultsListViewModel(repository, clock)
        vm.refresh("2025")
        assertEquals(1, vm.uiState.value.finishedRaces.size)
        assertFalse(vm.uiState.value.isRefreshing)
        coVerify(exactly = 1) { repository.getRaceSchedule("2025", forceRefresh = true) }
    }

    @Test
    fun `przyszly sezon nie jest lista zakonczonych wyscigow`() = runTest {
        coEvery { repository.getRaceSchedule("2027") } returns RepositoryResult.Fresh(raceResponse("2027"))
        val vm = ResultsListViewModel(repository, clock)
        vm.loadSeason("2027")
        assertTrue(vm.uiState.value.finishedRaces.isEmpty())
    }
}
