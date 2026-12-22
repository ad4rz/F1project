package com.example.f1project.ui.season

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1project.R
import com.example.f1project.data.F1Repository
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.requireData
import com.example.f1project.domain.model.DomainRace
import com.example.f1project.domain.resultsAvailable
import com.example.f1project.ui.UiError
import com.example.f1project.util.LatestRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Clock
import java.time.Year

data class ScheduleUiState(
    val races: List<DomainRace> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: UiError? = null
)

// Każda zakładka ma własną instancję powiązaną z wpisem w nawigacji.
class ScheduleViewModel(
    private val repository: F1Repository,
    private val resultsOnly: Boolean = false,
    private val clock: Clock = Clock.systemUTC()
) : ViewModel() {
    private val state = MutableStateFlow(ScheduleUiState())
    val uiState = state.asStateFlow()
    private val latest = LatestRequest(viewModelScope)
    private var currentSeason: String? = null

    fun loadSeason(season: String, refresh: Boolean = false) {
        val previous = if (currentSeason == season) state.value.races else emptyList()
        currentSeason = season
        state.value = ScheduleUiState(previous, isLoading = !refresh, isRefreshing = refresh)
        latest.launch {
            val next = try {
                val result = repository.getRaceSchedule(season, forceRefresh = refresh)
                if (result is RepositoryResult.Error) {
                    ScheduleUiState(previous, error = UiError(R.string.error_detail, result.message))
                } else {
                    val races = result.requireData()
                    ScheduleUiState(if (resultsOnly) finishedRaces(races, season) else races)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ScheduleUiState(previous, error = UiError(R.string.error_read_data))
            }
            ensureActive()
            state.value = next
        }
    }

    private fun finishedRaces(races: List<DomainRace>, season: String): List<DomainRace> {
        val year = season.toIntOrNull() ?: return emptyList()
        val currentYear = Year.now(clock).value
        val available = when {
            year < currentYear -> races
            year > currentYear -> emptyList()
            else -> races.filter { race -> race.sessions.any { it.resultsAvailable(clock) } }
        }
        return available.sortedByDescending { it.round }
    }
}
