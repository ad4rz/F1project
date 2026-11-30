package com.example.f1project.ui.standings

import com.example.f1project.R
import com.example.f1project.ui.UiError
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.f1project.data.F1Repository
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.dataOrNull
import com.example.f1project.domain.mapper.StandingsMapper
import com.example.f1project.domain.model.DomainConstructorStanding
import com.example.f1project.domain.model.DomainDriverStanding
import com.example.f1project.util.LatestRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class StandingsUiState(
    val drivers: List<DomainDriverStanding> = emptyList(),
    val constructors: List<DomainConstructorStanding> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: UiError? = null
)

class StandingsViewModel(private val repository: F1Repository) : ViewModel() {
    private val _uiState = MutableStateFlow(StandingsUiState())
    val uiState = _uiState.asStateFlow()
    private val latestRequest = LatestRequest(viewModelScope)
    private var currentSeason: String? = null

    fun loadSeason(season: String) = fetchStandings(season)
    fun refresh(season: String) = fetchStandings(season, isRefresh = true)

    private fun fetchStandings(season: String, isRefresh: Boolean = false) {
        val previous = if (currentSeason == season) _uiState.value else StandingsUiState()
        currentSeason = season
        _uiState.value = previous.copy(
            isLoading = !isRefresh, isRefreshing = isRefresh, error = null
        )
        latestRequest.launch {
            try {
                val (driverResult, constructorResult) = coroutineScope {
                    val driversDeferred = async {
                        repository.getDriverStandings(season, forceRefresh = isRefresh)
                    }
                    val constructorsDeferred = async {
                        repository.getConstructorStandings(season, forceRefresh = isRefresh)
                    }
                    driversDeferred.await() to constructorsDeferred.await()
                }
                ensureActive()

                val drivers = driverResult.dataOrNull()?.let { response ->
                    StandingsMapper.mapDriverList(
                        response.mrData.standingsTable.standingsLists
                            .firstOrNull { it.season == season }?.driverStandings.orEmpty()
                    )
                } ?: previous.drivers
                val constructors = constructorResult.dataOrNull()?.let { response ->
                    StandingsMapper.mapConstructorList(
                        response.mrData.standingsTable.standingsLists
                            .firstOrNull { it.season == season }?.constructorStandings.orEmpty()
                    )
                } ?: previous.constructors
                val driverError = (driverResult as? RepositoryResult.Error)?.message
                val teamError = (constructorResult as? RepositoryResult.Error)?.message
                val error = when {
                    driverError != null && teamError != null -> UiError(R.string.standings_errors, driverError, teamError)
                    driverError != null -> UiError(R.string.standings_driver_error, driverError)
                    teamError != null -> UiError(R.string.standings_team_error, teamError)
                    else -> null
                }
                _uiState.value = StandingsUiState(
                    drivers = drivers,
                    constructors = constructors,
                    error = error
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

    companion object {
        fun factory(repository: F1Repository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    StandingsViewModel(repository) as T
            }
    }
}
