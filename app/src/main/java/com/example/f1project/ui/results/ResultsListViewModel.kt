package com.example.f1project.ui.results

import com.example.f1project.R
import com.example.f1project.ui.UiError
import com.example.f1project.domain.resultsAvailable
import com.example.f1project.domain.model.DomainRace
import com.example.f1project.domain.mapper.RaceMapper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.f1project.data.F1Repository
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.dataOrNull
import com.example.f1project.data.remote.Race
import com.example.f1project.util.LatestRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Clock
import java.time.LocalDate

data class ResultsListUiState(
    val finishedRaces: List<DomainRace> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: UiError? = null
)

class ResultsListViewModel(
    private val repository: F1Repository,
    private val clock: Clock = Clock.systemUTC()
) : ViewModel() {
    private val _uiState = MutableStateFlow(ResultsListUiState())
    val uiState = _uiState.asStateFlow()
    private val latestRequest = LatestRequest(viewModelScope)
    private var currentSeason: String? = null

    fun loadSeason(season: String) = fetchFinishedRaces(season)
    fun refresh(season: String) = fetchFinishedRaces(season, isRefresh = true)

    private fun fetchFinishedRaces(season: String, isRefresh: Boolean = false) {
        val previous = if (currentSeason == season) _uiState.value else ResultsListUiState()
        currentSeason = season
        _uiState.value = previous.copy(
            isLoading = !isRefresh, isRefreshing = isRefresh, error = null
        )
        latestRequest.launch {
            try {
                val result = repository.getRaceSchedule(season, forceRefresh = isRefresh)
                ensureActive()
                val response = result.dataOrNull()
                _uiState.value = if (response != null) ResultsListUiState(
                    finishedRaces = filterFinished(response.mrData.raceTable.races, season),
                ) else previous.copy(
                    isLoading = false, isRefreshing = false,
                    error = UiError(R.string.error_detail, (result as RepositoryResult.Error).message)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                _uiState.value = previous.copy(
                    isLoading = false, isRefreshing = false,
                    error = UiError(R.string.error_read_data)
                )
            }
        }
    }

    private fun filterFinished(races: List<Race>, season: String): List<DomainRace> {
        val year = season.toIntOrNull() ?: return emptyList()
        val currentYear = LocalDate.now(clock).year
        val calendar = RaceMapper.mapList(races)
        val available = when {
            year < currentYear -> calendar
            year > currentYear -> emptyList()
            else -> calendar.filter { race -> race.sessions.any { it.resultsAvailable(clock) } }
        }
        return available.sortedByDescending { it.round }
    }

    companion object {
        fun factory(repository: F1Repository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ResultsListViewModel(repository) as T
            }
    }
}
