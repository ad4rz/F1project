package com.example.f1project.ui.calendar

import com.example.f1project.R
import com.example.f1project.ui.UiError
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.f1project.data.F1Repository
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.dataOrNull
import com.example.f1project.domain.mapper.RaceMapper
import com.example.f1project.domain.model.DomainRace
import com.example.f1project.util.LatestRequest
import com.example.f1project.util.TimeFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CalendarUiState(
    val races: List<DomainRace> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: UiError? = null
)

class CalendarViewModel(private val repository: F1Repository) : ViewModel() {
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState = _uiState.asStateFlow()
    private val latestRequest = LatestRequest(viewModelScope)
    private var currentSeason: String? = null

    fun loadSeason(season: String) = fetchSchedule(season)
    fun refresh(season: String) = fetchSchedule(season, isRefresh = true)

    private fun fetchSchedule(season: String, isRefresh: Boolean = false) {
        val previous = if (currentSeason == season) _uiState.value else CalendarUiState()
        currentSeason = season
        _uiState.value = previous.copy(
            isLoading = !isRefresh,
            isRefreshing = isRefresh,
            error = null
        )
        latestRequest.launch {
            try {
                val result = repository.getRaceSchedule(season, forceRefresh = isRefresh)
                ensureActive()
                val response = result.dataOrNull()
                _uiState.value = if (response != null) CalendarUiState(
                    races = RaceMapper.mapList(response.mrData.raceTable.races),
                ) else previous.copy(
                    isLoading = false,
                    isRefreshing = false,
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

    companion object {
        fun factory(repository: F1Repository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CalendarViewModel(repository) as T
            }
    }
}

fun formatUtcDateTime(date: String?, time: String?): String =
    TimeFormatter.formatSessionDateTime(date, time)
