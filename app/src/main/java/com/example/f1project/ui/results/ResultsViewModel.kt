package com.example.f1project.ui.results

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.f1project.F1App
import com.example.f1project.R
import com.example.f1project.data.OpenF1Result
import com.example.f1project.data.requireData
import com.example.f1project.domain.SessionKind
import com.example.f1project.domain.mapper.ResultsMapper
import com.example.f1project.domain.model.DomainResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

data class ResultsUiState(
    val title: String? = null, val results: List<DomainResult> = emptyList(),
    val isLoading: Boolean = true, val error: String? = null
)

class ResultsViewModel(application: Application, args: SavedStateHandle) : AndroidViewModel(application) {
    private val app = application as F1App
    private val season = args.get<String>("season").orEmpty()
    private val round = args.get<String>("round").orEmpty()
    private val location = args.get<String>("location").orEmpty()
    private val date = args.get<String>("date")
    val kind = SessionKind.entries.firstOrNull { it.resultKey != null && it.resultKey == args.get<String>("sessionType") }
    private val state = MutableStateFlow(ResultsUiState())
    val uiState = state.asStateFlow()

    init {
        viewModelScope.launch {
            state.value = try {
                when (kind) {
                    SessionKind.RACE, SessionKind.SPRINT -> {
                        val sprint = kind == SessionKind.SPRINT
                        val result = if (sprint) app.repository.getSprintResults(season, round)
                            else app.repository.getRaceResults(season, round)
                        val race = result.requireData().mrData.raceTable.races?.firstOrNull()
                        val rows = if (sprint) race?.sprintResults else race?.results
                        resultState(race?.raceName, ResultsMapper.mapRaceResultList(rows.orEmpty()))
                    }
                    SessionKind.QUALIFYING -> {
                        val race = app.repository.getQualifyingResults(season, round).requireData()
                            .mrData.raceTable.races.firstOrNull()
                        resultState(race?.raceName, ResultsMapper.mapQualifyingResultList(race?.qualifyingResults.orEmpty()))
                    }
                    SessionKind.SPRINT_QUALIFYING -> sprintQualifying()
                    else -> ResultsUiState(isLoading = false, error = app.getString(R.string.invalid_session))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                ResultsUiState(isLoading = false, error = e.message ?: app.getString(R.string.error_read_data))
            }
        }
    }

    private fun resultState(title: String?, rows: List<DomainResult>) = ResultsUiState(
        title = title, results = rows, isLoading = false,
        error = if (rows.isEmpty()) app.getString(R.string.no_results) else null
    )

    private suspend fun sprintQualifying(): ResultsUiState {
        val year = season.toIntOrNull()
        val number = round.toIntOrNull()
        if (year == null || number == null) return ResultsUiState(isLoading = false, error = app.getString(R.string.invalid_session))
        return when (val result = app.openF1Repository.getSprintQualifyingResults(year, number, location, date)) {
            is OpenF1Result.Success -> resultState(app.getString(R.string.sprint_title, location), result.data)
            is OpenF1Result.Error -> ResultsUiState(isLoading = false, error = app.getString(result.messageId, result.detail))
        }
    }
}
