package com.example.f1project.ui.standings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1project.R
import com.example.f1project.data.F1Repository
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.dataOrNull
import com.example.f1project.domain.mapper.StandingsMapper
import com.example.f1project.domain.model.DomainConstructorStanding
import com.example.f1project.domain.model.DomainDriverStanding
import com.example.f1project.ui.UiError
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

    fun loadSeason(season: String, refresh: Boolean = false) {
        val previous = if (currentSeason == season) _uiState.value else StandingsUiState()
        currentSeason = season
        _uiState.value = previous.copy(
            isLoading = !refresh, isRefreshing = refresh, error = null
        )
        latestRequest.launch {
            try {
                val (driverResult, constructorResult) = coroutineScope {
                    val driversDeferred = async {
                        repository.getDriverStandings(season, forceRefresh = refresh)
                    }
                    val constructorsDeferred = async {
                        repository.getConstructorStandings(season, forceRefresh = refresh)
                    }
                    driversDeferred.await() to constructorsDeferred.await()
                }
                ensureActive()

                val drivers = driverResult.dataOrNull()?.let { response ->
                    StandingsMapper.mapDriverList(
                        response.standingsFor(season)?.driverStandings.orEmpty()
                    )
                } ?: previous.drivers
                val constructors = constructorResult.dataOrNull()?.let { response ->
                    StandingsMapper.mapConstructorList(
                        response.standingsFor(season)?.constructorStandings.orEmpty()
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
}
