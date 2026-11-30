package com.example.f1project.ui.profile

import androidx.lifecycle.SavedStateHandle
import com.example.f1project.F1App
import com.example.f1project.data.*
import com.example.f1project.data.remote.*
import com.example.f1project.util.MainDispatcherRule
import com.example.f1project.util.standingsResponse
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DriverProfileViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val app = mockk<F1App>()
    private val repo = mockk<F1Repository>()
    private val openF1 = mockk<OpenF1Repository>()
    private val args = SavedStateHandle(mapOf("driverId" to "test", "season" to "2025"))

    @Before fun givenProfile() {
        every { app.repository } returns repo
        every { app.openF1Repository } returns openF1
        val driver = DriverDetail("test", "Test", "Driver", null, "British", null, null, null)
        coEvery { repo.getDriverDetail("test") } returns RepositoryResult.Fresh(
            ApiDriverDetailResponse(MRDataDriverDetail(DriverDetailTable(listOf(driver)))))
        coEvery { repo.getDriverStandings("2025") } returns RepositoryResult.Fresh(standingsResponse("2025", "0"))
        coEvery { repo.getDriverSeasonResults("2025", "test") } returns RepositoryResult.Fresh(
            ApiDriverResultsResponse(MRDataDriverResults(DriverResultsTable("2025", emptyList()))))
        coEvery { repo.getDriverSeasonQualifying("2025", "test") } returns RepositoryResult.Error("qualifying")
        coEvery { repo.getDriverSeasonSprints("2025", "test") } returns RepositoryResult.Error("sprint")
        coEvery { openF1.getSprintQualifyingForSeason(repo, "2025") } returns emptyMap()
    }

    @Test fun failedResultsNeverCreateAProfileWithZeroWins() = runTest {
        coEvery { repo.getDriverSeasonResults("2025", "test") } returns RepositoryResult.Error("results offline")
        val state = DriverProfileViewModel(app, args).uiState.value
        assertNull(state.profile)
        assertEquals("results offline", state.error)
    }

    @Test fun failedStandingsShowAnErrorAndRetryCanRecover() = runTest {
        coEvery { repo.getDriverStandings("2025") } returnsMany listOf(
            RepositoryResult.Error("standings offline"), RepositoryResult.Fresh(standingsResponse("2025", "0")))
        val vm = DriverProfileViewModel(app, args)
        assertEquals("standings offline", vm.uiState.value.error)
        assertNull(vm.uiState.value.profile)
        vm.loadProfile()
        assertEquals(0.0, vm.uiState.value.seasonPoints!!, 0.0)
        assertEquals(0, vm.uiState.value.profile!!.seasonStats.wins)
        assertTrue(vm.uiState.value.partialData)
    }
}
