package com.example.f1project.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1project.R
import com.example.f1project.data.F1Repository
import com.example.f1project.data.OpenF1Repository
import com.example.f1project.data.ProfileType
import com.example.f1project.domain.model.DomainProfile
import com.example.f1project.ui.UiError
import com.example.f1project.util.LatestRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException

internal sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Error(val message: UiError) : ProfileUiState
    data class Content(
        val profile: DomainProfile,
        val partialData: Boolean,
        // Brak oficjalnej klasyfikacji różni się od zera zdobytych punktów.
        val seasonPoints: Double?
    ) : ProfileUiState
}

internal class ProfileViewModel(
    private val repository: F1Repository,
    private val openF1: OpenF1Repository,
    args: SavedStateHandle
) : ViewModel() {
    private val season = checkNotNull(args.get<String>("season"))
    private val driverId = args.get<String>("driverId")
    private val id = driverId ?: checkNotNull(args.get<String>("constructorId"))
    val type = if (driverId != null) ProfileType.DRIVER else ProfileType.CONSTRUCTOR

    private val latest = LatestRequest(viewModelScope)
    private val state = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState = state.asStateFlow()

    init { loadProfile() }

    fun loadProfile() {
        latest.launch {
            state.value = ProfileUiState.Loading
            try {
                loadWithSprintQualifying()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                val message = (e as? IOException)?.message
                state.value = ProfileUiState.Error(
                    if (message != null) UiError(R.string.error_detail, message)
                    else UiError(R.string.profile_error)
                )
            }
        }
    }

    private suspend fun loadWithSprintQualifying() = coroutineScope {
        val sprintQualifying = async {
            try {
                openF1.getSprintQualifyingForSeason(repository, season)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Awaria uzupełniającego źródła nie może usunąć profilu z Jolpica.
                emptyMap()
            }
        }
        val data = repository.getProfile(type, id, season)
        ensureActive()
        val content = ProfileUiState.Content(data.toProfile(), data.partialData, data.seasonPoints)
        state.value = content

        val positions = sprintQualifying.await()
        ensureActive()
        if (positions.isNotEmpty()) state.value = content.copy(profile = data.toProfile(positions))
    }
}
