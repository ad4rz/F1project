package com.example.f1project.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.f1project.F1App
import com.example.f1project.R
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.requireData
import com.example.f1project.data.dataOrNull
import com.example.f1project.domain.mapper.ProfileMapper
import com.example.f1project.domain.model.DomainDriverProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.f1project.util.LatestRequest

data class DriverProfileUiState(
    val profile: DomainDriverProfile? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    // null oznacza brak dostępnych punktów klasyfikacji, a nie zero punktów.
    val partialData: Boolean = false,
    val seasonPoints: Double? = null
)

class DriverProfileViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = (application as F1App).repository
    private val openF1Repository = (application as F1App).openF1Repository
    private val driverId: String = checkNotNull(savedStateHandle["driverId"])
    private val season: String = checkNotNull(savedStateHandle["season"])

    private val _uiState = MutableStateFlow(DriverProfileUiState())
    val uiState = _uiState.asStateFlow()

    private val latestRequest = LatestRequest(viewModelScope)

    init { loadProfile() }

    fun loadProfile() {
        latestRequest.launch {
            _uiState.value = DriverProfileUiState(isLoading = true)
            try {
                coroutineScope {
                    val detailDeferred = async { repository.getDriverDetail(driverId) }
                    val resultsDeferred = async {
                        repository.getDriverSeasonResults(season, driverId)
                    }
                    val standingsDeferred = async { repository.getDriverStandings(season) }
                    val qualifyingDeferred = async {
                        repository.getDriverSeasonQualifying(season, driverId)
                    }
                    val sprintsDeferred = async {
                        repository.getDriverSeasonSprints(season, driverId)
                    }
                    // Dane uzupełniające nie blokują pierwszego wyświetlenia profilu.
                    val sprintQualifyingDeferred = async {
                        openF1Repository.getSprintQualifyingForSeason(repository, season)
                    }

                    val detail = detailDeferred.await().requireData().mrData.driverTable.drivers.firstOrNull()
                        ?: throw java.io.IOException(getApplication<Application>().getString(R.string.profile_driver_missing))
                    val standing = standingsDeferred.await().requireData().mrData.standingsTable.standingsLists
                        .firstOrNull { it.season == season }
                        ?.driverStandings
                        ?.firstOrNull { it.driver.driverId == driverId }

                    val points = standing?.points?.toDoubleOrNull()?.takeIf { it.isFinite() }
                    val team = standing?.constructors?.firstOrNull()?.name.orEmpty()

                    val races = resultsDeferred.await().requireData().mrData.raceTable.races
                    if (races.any { it.results.isNullOrEmpty() }) {
                        throw java.io.IOException(getApplication<Application>().getString(R.string.profile_incomplete))
                    }
                    val qualifying = qualifyingDeferred.await()
                    val sprints = sprintsDeferred.await()
                    val qualifyingRaces = qualifying.dataOrNull()
                        ?.mrData?.raceTable?.races.orEmpty()
                    val sprintRaces = sprints.dataOrNull()
                        ?.mrData?.raceTable?.races.orEmpty()

                    fun withStandingPoints(profile: DomainDriverProfile): DomainDriverProfile =
                        if (points == null) profile else profile.copy(
                            seasonStats = profile.seasonStats.copy(points = points)
                        )

                    val profile = withStandingPoints(ProfileMapper.mapDriverProfile(
                        detail, team, races, qualifyingRaces, sprintRaces
                    ))

                    _uiState.value = DriverProfileUiState(
                        profile = profile,
                        isLoading = false,
                        partialData = qualifying is RepositoryResult.Error || sprints is RepositoryResult.Error,
                        seasonPoints = points
                    )

                    val sprintQualifying = sprintQualifyingDeferred.await()
                    if (sprintQualifying.isNotEmpty()) {
                        // Ponowne mapowanie nie może nadpisać punktów klasyfikacji.
                        val enriched = withStandingPoints(ProfileMapper.mapDriverProfile(
                            detail, team, races, qualifyingRaces, sprintRaces, sprintQualifying
                        ))
                        _uiState.value = _uiState.value.copy(profile = enriched)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = DriverProfileUiState(
                    isLoading = false, error = (e as? java.io.IOException)?.message
                        ?: getApplication<Application>().getString(R.string.profile_error)
                )
            }
        }
    }
}
