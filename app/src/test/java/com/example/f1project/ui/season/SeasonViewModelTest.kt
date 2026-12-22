package com.example.f1project.ui.season

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class SeasonViewModelTest {
    @Test fun selectionSurvivesViewModelRecreation() {
        val handle = SavedStateHandle()
        val vm = SeasonViewModel(handle)
        assertEquals(vm.availableSeasons.first(), vm.selectedSeason.value)
        vm.selectSeason("2008")
        assertEquals("2008", SeasonViewModel(handle).selectedSeason.value)
    }
}
