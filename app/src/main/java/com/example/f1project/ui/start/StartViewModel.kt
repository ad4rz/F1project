package com.example.f1project.ui.start

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1project.F1App
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.dataOrNull
import com.example.f1project.domain.NextSessions
import com.example.f1project.util.LatestRequest
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class StartUiState(
    val next: NextSessions = NextSessions(), val isLoading: Boolean = true,
    val isRefreshing: Boolean = false, val error: String? = null
)

class StartViewModel(application: Application) : AndroidViewModel(application) {
    private val schedule = (application as F1App).schedule
    private val latest = LatestRequest(viewModelScope)
    private val state = MutableStateFlow(StartUiState())
    val uiState = state.asStateFlow()

    init { load() }

    fun refresh() = load(refresh = true)

    fun load(refresh: Boolean = false) {
        latest.launch {
            state.value = state.value.copy(isRefreshing = refresh, error = null)
            val result = schedule.load(refresh = refresh)
            ensureActive()
            state.value = StartUiState(
                next = result.dataOrNull() ?: NextSessions(),
                isLoading = false, error = (result as? RepositoryResult.Error)?.message
            )
        }
    }
}
