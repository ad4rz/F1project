package com.example.f1project.widget

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.concurrent.TimeUnit

private const val WIDGET_PREFS = "f1_widget_prefs"
private val lastNetworkFetch = longPreferencesKey("last_network_fetch_ms")

// Wspólny limit dla wszystkich instancji widżetu. Glance przechowuje ich treść osobno.
internal val Context.widgetRefreshStore by preferencesDataStore(
    name = WIDGET_PREFS,
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, WIDGET_PREFS)) }
)

// Sprawdzenie i zapis czasu są jedną transakcją, także przy jednoczesnych odświeżeniach.
internal suspend fun DataStore<Preferences>.reserveWidgetFetch(now: Long): Boolean {
    var allowed = false
    edit { prefs ->
        val last = prefs[lastNetworkFetch]
        if (last == null || now < last || now - last >= TimeUnit.HOURS.toMillis(1)) {
            prefs[lastNetworkFetch] = now
            allowed = true
        }
    }
    return allowed
}
