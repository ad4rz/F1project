package com.example.f1project.ui.season

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.time.Year

class SeasonViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    val availableSeasons = (Year.now().value downTo 2000).map(Int::toString)
    val selectedSeason = savedState.getStateFlow("season", availableSeasons.first())

    fun selectSeason(season: String) {
        savedState["season"] = season
    }
}
