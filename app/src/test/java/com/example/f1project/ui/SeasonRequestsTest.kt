package com.example.f1project.ui

import com.example.f1project.R
import com.example.f1project.data.F1Repository
import com.example.f1project.data.RepositoryResult
import com.example.f1project.domain.SessionKind
import com.example.f1project.domain.model.DomainSession
import com.example.f1project.ui.season.ScheduleViewModel
import com.example.f1project.ui.standings.StandingsViewModel
import com.example.f1project.util.MainDispatcherRule
import com.example.f1project.util.schedule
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
            RepositoryResult.Fresh(schedule("2024"))
        }
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Fresh(schedule())
        val vm = ScheduleViewModel(repository)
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
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Fresh(schedule())
        val vm = ScheduleViewModel(repository)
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
        assertEquals(100.0, vm.uiState.value.drivers.single().points!!, 0.0)
        assertEquals(100.0, vm.uiState.value.constructors.single().points!!, 0.0)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `spozniona lista wynikow nie nadpisuje nowego sezonu`() = runTest {
        coEvery { repository.getRaceSchedule("2024") } coAnswers {
            withContext(NonCancellable) { delay(1000) }
            RepositoryResult.Fresh(schedule("2024"))
        }
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Fresh(schedule())
        val vm = ScheduleViewModel(repository, resultsOnly = true, clock = clock)
        vm.loadSeason("2024")
        vm.loadSeason("2025")
        advanceUntilIdle()
        assertEquals("2025", vm.uiState.value.races.single().season)
    }

    @Test
    fun `kalendarz zachowuje dane przy bledzie refresh i wymusza odswiezenie`() = runTest {
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Fresh(schedule())
        coEvery { repository.getRaceSchedule("2025", forceRefresh = true) } returns RepositoryResult.Error("offline")
        val vm = ScheduleViewModel(repository)
        vm.loadSeason("2025")
        vm.loadSeason("2025", refresh = true)
        assertEquals(1, vm.uiState.value.races.size)
        assertEquals(UiError(R.string.error_detail, "offline"), vm.uiState.value.error)
        assertFalse(vm.uiState.value.isRefreshing)
        coVerify(exactly = 1) { repository.getRaceSchedule("2025", forceRefresh = true) }
    }

    @Test
    fun `blad nowego sezonu nie pokazuje danych poprzedniego`() = runTest {
        coEvery { repository.getRaceSchedule("2024") } returns RepositoryResult.Fresh(schedule("2024"))
        coEvery { repository.getRaceSchedule("2025") } returns RepositoryResult.Error("offline")
        val vm = ScheduleViewModel(repository)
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
                RepositoryResult.Fresh(schedule())
        val vm = ScheduleViewModel(repository, resultsOnly = true, clock = clock)
        vm.loadSeason("2025", refresh = true)
        assertEquals(1, vm.uiState.value.races.size)
        assertFalse(vm.uiState.value.isRefreshing)
        coVerify(exactly = 1) { repository.getRaceSchedule("2025", forceRefresh = true) }
    }

    @Test
    fun `przyszly sezon nie jest lista zakonczonych wyscigow`() = runTest {
        coEvery { repository.getRaceSchedule("2027") } returns RepositoryResult.Fresh(schedule("2027"))
        val vm = ScheduleViewModel(repository, resultsOnly = true, clock = clock)
        vm.loadSeason("2027")
        assertTrue(vm.uiState.value.races.isEmpty())
    }

    @Test fun calendarAndResultsKeepSeparateListsForTheSameSeason() = runTest {
        val first = schedule("2026").single()
        val second = first.copy(round = 2)
        val future = first.copy(round = 3, sessions = listOf(
            DomainSession(SessionKind.RACE, "2026-12-01", "12:00:00Z")
        ))
        coEvery { repository.getRaceSchedule("2026") } returns
            RepositoryResult.Fresh(listOf(first, second, future))
        val calendar = ScheduleViewModel(repository, clock = clock)
        val results = ScheduleViewModel(repository, resultsOnly = true, clock = clock)
        calendar.loadSeason("2026")
        results.loadSeason("2026")
        assertEquals(listOf(1, 2, 3), calendar.uiState.value.races.map { it.round })
        assertEquals(listOf(2, 1), results.uiState.value.races.map { it.round })
    }
}
