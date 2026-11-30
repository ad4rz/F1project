package com.example.f1project.ui.settings

import android.app.Application
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1project.F1App
import com.example.f1project.R
import com.example.f1project.data.dataOrNull
import com.example.f1project.domain.NextSessions
import com.example.f1project.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalTime

data class SettingsUiState(
    val notificationsEnabled: Boolean = false, val dailyNotificationsEnabled: Boolean = false,
    val dailyNotificationHour: Int = 8, val dailyNotificationMinute: Int = 0,
    val isLoading: Boolean = true, val canScheduleExactAlarms: Boolean = true,
    val hasNotificationPermission: Boolean = true, val testNotificationSent: Boolean = false,
    val message: String? = null, val saving: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as F1App
    private val state = MutableStateFlow(SettingsUiState())
    val uiState = state.asStateFlow()

    init {
        refreshPermissions()
        viewModelScope.launch {
            app.notificationSettingsStore.settings.collect { prefs ->
                state.update { it.copy(notificationsEnabled = prefs.sessions, dailyNotificationsEnabled = prefs.daily,
                    dailyNotificationHour = prefs.time.hour, dailyNotificationMinute = prefs.time.minute, isLoading = false) }
            }
        }
    }

    fun refreshPermissions() {
        state.update { it.copy(canScheduleExactAlarms = app.reminders.exactAllowed,
            hasNotificationPermission = NotificationManagerCompat.from(app).areNotificationsEnabled()) }
    }

    private fun save(block: suspend () -> String?) {
        if (state.value.saving) return
        state.update { it.copy(saving = true, message = null) }
        viewModelScope.launch {
            val message = try { block() } catch (_: IOException) { app.getString(R.string.save_failed) }
            state.update { it.copy(saving = false, message = message) }
        }
    }

    fun toggleNotifications(enabled: Boolean) = save { app.reminders.enableSessions(enabled) }
    fun toggleDailyNotifications(enabled: Boolean) = save {
        app.reminders.enableDaily(enabled)
        null
    }
    fun setDailyNotificationTime(hour: Int, minute: Int) = save {
        app.reminders.setTime(LocalTime.of(hour, minute))
        null
    }

    fun sendTestNotification() = save {
        val next = app.schedule.load().dataOrNull() ?: NextSessions()
        val sessionShown = NotificationHelper.testSession(app, next.session)
        val dailyShown = NotificationHelper.daily(app, next, test = true)
        val sent = sessionShown && dailyShown
        state.update { it.copy(testNotificationSent = sent) }
        if (sent) null else app.getString(R.string.test_blocked)
    }

    fun clearTestFlag() { state.update { it.copy(testNotificationSent = false) } }
}
