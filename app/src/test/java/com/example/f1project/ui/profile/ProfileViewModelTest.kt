package com.example.f1project.ui.profile

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.example.f1project.R
import com.example.f1project.data.F1Repository
import com.example.f1project.data.OpenF1Repository
import com.example.f1project.data.remote.*
import com.example.f1project.domain.model.DomainConstructorProfile
import com.example.f1project.domain.model.DomainDriverProfile
import com.example.f1project.domain.model.DomainResult
import com.example.f1project.ui.UiError
import com.example.f1project.util.MainDispatcherRule
import com.example.f1project.util.standingsResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ProfileViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val context = mockk<Context>()
    private val api = mockk<F1ApiService>()
    private val repo = F1Repository(context, api, api, api) { true }
    private val openF1 = mockk<OpenF1Repository>()
    private val driver = Driver("test", "Test", "Driver", "British")
    private val team = Constructor("test", "Team", "British")
    private val result = RaceResult("1", "1", "25", driver, team, "2", "Finished", null)
    private val races = listOf(SeasonResult("1", "GP", listOf(result)))
    private val positions = mapOf(1 to listOf(
        DomainResult(3, "Test DRIVER", "Team", "test", "GBR", null, null, null, null, null)
    ))

    private fun viewModel(idKey: String = "driverId") = ProfileViewModel(
        repo, openF1, SavedStateHandle(mapOf(idKey to "test", "season" to "2025"))
    )

    private fun ProfileViewModel.content() = uiState.value as ProfileUiState.Content

    @Before fun givenProfile() {
        every { context.getString(R.string.error_network) } returns "offline"
        every { context.getString(R.string.profile_incomplete) } returns "incomplete"
        val detail = DriverDetail("test", "Test", "Driver", null, "British")
        coEvery { api.getDriverDetail("test") } returns Response.success(
            ApiDriverDetailResponse(MRDataDriverDetail(DriverDetailTable(listOf(detail)))))
        val constructor = ConstructorDetail("test", "Team", "British")
        coEvery { api.getConstructorDetail("test") } returns Response.success(
            ApiConstructorDetailResponse(MRDataConstructorDetail(ConstructorDetailTable(listOf(constructor)))))
        coEvery { api.getDriverStandings("2025") } returns Response.success(standingsResponse("2025", "0"))
        coEvery { api.getConstructorStandings("2025") } returns Response.success(standingsResponse("2025", "17.5"))
        coEvery { api.getSeasonResults("2025", any(), "test") } returns Response.success(
            ApiSeasonResultsResponse(MRDataSeasonResults(SeasonResultsTable("2025", races))))
        coEvery { api.getSeasonQualifying("2025", any(), "test") } throws IOException()
        coEvery { api.getSeasonSprints("2025", any(), "test") } throws IOException()
        coEvery { openF1.getSprintQualifyingForSeason(repo, "2025") } returns emptyMap()
    }

    @Test fun failedResultsNeverCreateAProfileWithZeroWins() = runTest {
        coEvery { api.getSeasonResults("2025", "drivers", "test") } throws IOException()
        assertEquals(ProfileUiState.Error(UiError(R.string.error_detail, "offline")), viewModel().uiState.value)
    }

    @Test fun failedStandingsShowAnErrorAndRetryCanRecover() = runTest {
        coEvery { api.getDriverStandings("2025") } throws IOException()
        val vm = viewModel()
        assertEquals(ProfileUiState.Error(UiError(R.string.error_detail, "offline")), vm.uiState.value)
        coEvery { api.getDriverStandings("2025") } returns Response.success(standingsResponse("2025", "0"))
        vm.loadProfile()
        assertEquals(0.0, vm.content().profile.seasonStats.points!!, 0.0)
        assertEquals(1, vm.content().profile.seasonStats.wins)
        assertTrue(vm.content().partialData)
    }

    @Test fun missingPointsAreDifferentFromAnOfficialZero() = runTest {
        coEvery { api.getDriverStandings("2025") } returns Response.success(standingsResponse("2024", "100"))
        assertNull(viewModel().content().profile.seasonStats.points)
    }

    @Test fun missingTeamStandingDoesNotSumIndividualResults() = runTest {
        coEvery { api.getConstructorStandings("2025") } returns Response.success(standingsResponse("2025", "NaN"))
        assertNull(viewModel("constructorId").content().profile.seasonStats.points)
    }

    @Test fun rejectsRaceResultsFromAnotherSeason() = runTest {
        coEvery { api.getSeasonResults("2025", "drivers", "test") } returns Response.success(
            ApiSeasonResultsResponse(MRDataSeasonResults(SeasonResultsTable("2024", races))))
        assertEquals(ProfileUiState.Error(UiError(R.string.error_detail, "incomplete")), viewModel().uiState.value)
    }

    @Test fun delayedSprintQualifyingKeepsOfficialDriverPoints() = runTest {
        val deferred = CompletableDeferred<Map<Int, List<DomainResult>>>()
        coEvery { openF1.getSprintQualifyingForSeason(repo, "2025") } coAnswers { deferred.await() }
        val vm = viewModel()
        val initial = vm.content().profile as DomainDriverProfile
        assertNull(initial.raceResults.single().sprintQualifyingPosition)
        assertEquals(0.0, initial.seasonStats.points!!, 0.0)
        deferred.complete(positions)
        val enriched = vm.content().profile as DomainDriverProfile
        assertEquals(3, enriched.raceResults.single().sprintQualifyingPosition)
        assertEquals(0.0, enriched.seasonStats.points!!, 0.0)
    }

    @Test fun teamUsesConstructorEndpointsAndKeepsFractionalPoints() = runTest {
        coEvery { openF1.getSprintQualifyingForSeason(repo, "2025") } returns positions
        val state = viewModel("constructorId").content()
        val profile = state.profile as DomainConstructorProfile
        assertEquals(17.5, profile.seasonStats.points!!, 0.0)
        assertEquals(3, profile.raceResults.single().driver1.sprintQualifyingPosition)
        coVerify(exactly = 1) { api.getSeasonResults("2025", "constructors", "test") }
        coVerify(exactly = 0) { api.getDriverStandings(any()) }
    }

    @Test fun failureOfOptionalSourceDoesNotDiscardTheProfile() = runTest {
        coEvery { openF1.getSprintQualifyingForSeason(repo, "2025") } throws IOException()
        assertTrue(viewModel().content().profile is DomainDriverProfile)
    }

    @Test fun emptyOptionalResponsesAreCompleteAndDifferentFromNetworkErrors() = runTest {
        coEvery { api.getSeasonQualifying("2025", "drivers", "test") } returns Response.success(
            ApiSeasonQualifyingResponse(MRDataSeasonQualifying(SeasonQualifyingTable(emptyList()))))
        coEvery { api.getSeasonSprints("2025", "drivers", "test") } returns Response.success(
            ApiSeasonSprintResponse(MRDataSeasonSprint(SeasonSprintTable(emptyList()))))
        assertFalse(viewModel().content().partialData)
    }

    @Test fun missingRaceRowsAreAnError() = runTest {
        val missing = listOf(SeasonResult("1", "GP", null))
        coEvery { api.getSeasonResults("2025", "drivers", "test") } returns Response.success(
            ApiSeasonResultsResponse(MRDataSeasonResults(SeasonResultsTable("2025", missing))))
        assertEquals(ProfileUiState.Error(UiError(R.string.error_detail, "incomplete")), viewModel().uiState.value)
    }
}
