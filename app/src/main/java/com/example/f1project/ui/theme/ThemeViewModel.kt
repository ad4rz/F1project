package com.example.f1project.ui.theme

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.themeDataStore by preferencesDataStore(name = "theme_prefs")
private val KEY_IS_DARK = booleanPreferencesKey("is_dark_theme")

class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val store = application.themeDataStore
    val isDarkTheme = store.data
        .map { it[KEY_IS_DARK] ?: true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            store.edit { it[KEY_IS_DARK] = enabled }
        }
    }
}
