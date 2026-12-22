package com.example.f1project.ui.season

import com.example.f1project.R
import com.example.f1project.data.F1Repository
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.remote.Session
import com.example.f1project.domain.mapper.RaceMapper
import com.example.f1project.ui.UiError
import com.example.f1project.util.MainDispatcherRule
import com.example.f1project.util.raceResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: F1Repository
    private lateinit var viewModel: ScheduleViewModel

    @Before
    fun setUp() {
        repository = mockk()
        viewModel = ScheduleViewModel(repository)
    }

    @Test
    fun `loadSeason zwraca liste wyscigow`() = runTest {
        coEvery { repository.getRaceSchedule("2025") } returns
                RepositoryResult.Fresh(buildSchedule())

        viewModel.loadSeason("2025")

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(1, state.races.size)
        assertEquals("Bahrain Grand Prix", state.races[0].name)
        assertEquals("Bahrain International Circuit", state.races[0].circuitName)
        assertEquals("Bahrain", state.races[0].country)
    }

    @Test
    fun `loadSeason ustawia error gdy brak danych i polaczenia`() = runTest {
        coEvery { repository.getRaceSchedule("2025") } returns
                RepositoryResult.Error("Timeout")

        viewModel.loadSeason("2025")

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.races.isEmpty())
        assertEquals(UiError(R.string.error_detail, "Timeout"), state.error)
    }

    @Test
    fun `loadSeason mapuje sesje wyscigu poprawnie`() = runTest {
        coEvery { repository.getRaceSchedule("2025") } returns
                RepositoryResult.Fresh(buildSchedule())

        viewModel.loadSeason("2025")

        val race = viewModel.uiState.value.races.first()
        assertTrue(race.sessions.any { it.kind == com.example.f1project.domain.SessionKind.PRACTICE_1 })
        assertTrue(race.sessions.any { it.isRace })
    }

    @Test
    fun `loadSeason pokazuje zapisany kalendarz`() = runTest {
        coEvery { repository.getRaceSchedule("2025") } returns
                RepositoryResult.Cached(buildSchedule())

        viewModel.loadSeason("2025")

        assertEquals("Bahrain Grand Prix", viewModel.uiState.value.races.single().name)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `loadSeason dla roznych sezonow zwraca rozne dane`() = runTest {
        coEvery { repository.getRaceSchedule("2024") } returns
                RepositoryResult.Fresh(buildSchedule(raceName = "Abu Dhabi Grand Prix 2024"))
        coEvery { repository.getRaceSchedule("2025") } returns
                RepositoryResult.Fresh(buildSchedule(raceName = "Bahrain Grand Prix 2025"))

        viewModel.loadSeason("2024")
        assertEquals("Abu Dhabi Grand Prix 2024", viewModel.uiState.value.races[0].name)

        viewModel.loadSeason("2025")
        assertEquals("Bahrain Grand Prix 2025", viewModel.uiState.value.races[0].name)
    }

    @Test
    fun `loadSeason poprawnie mapuje numer rundy na Int`() = runTest {
        coEvery { repository.getRaceSchedule("2025") } returns
                RepositoryResult.Fresh(buildSchedule(round = "5"))

        viewModel.loadSeason("2025")

        assertEquals(5, viewModel.uiState.value.races[0].round)
    }

    private fun buildSchedule(raceName: String = "Bahrain Grand Prix", round: String = "1") =
        RaceMapper.mapList(listOf(raceResponse(name = raceName).mrData.raceTable.races.single().let {
            it.copy(
                round = round,
                circuit = it.circuit.copy(circuitName = "Bahrain International Circuit"),
                firstPractice = Session("2025-02-28", "11:30:00Z"),
                qualifying = Session("2025-03-01", "15:00:00Z")
            )
        }))
}
