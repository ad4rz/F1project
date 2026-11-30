package com.example.f1project.notifications

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.f1project.domain.SessionKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Duration
import java.time.LocalTime

private val Context.reminderData by preferencesDataStore("f1_settings")
internal val reminderLead: Duration = Duration.ofMinutes(30)

data class PendingSession(val triggerAt: Long, val kind: SessionKind, val raceName: String) {
    val startsAt get() = triggerAt + reminderLead.toMillis()
}

data class ReminderSettings(
    val sessions: Boolean, val daily: Boolean, val time: LocalTime,
    val pending: PendingSession?, val lastDaily: Long?, val dailyAt: Long? = null
)

class NotificationSettingsStore(context: Context) {
    private val data = context.reminderData
    private val enabled = booleanPreferencesKey("notifications_enabled")
    private val daily = booleanPreferencesKey("daily_notifications_enabled")
    private val hour = intPreferencesKey("daily_notification_hour")
    private val minute = intPreferencesKey("daily_notification_minute")
    private val trigger = longPreferencesKey("next_session_trigger")
    private val kind = stringPreferencesKey("next_session_kind")
    private val race = stringPreferencesKey("next_session_race")
    private val dailyAt = longPreferencesKey("next_daily_trigger")
    private val lastDaily = longPreferencesKey("last_daily_delivery")

    val settings = data.data.map { prefs ->
        val eventKind = SessionKind.entries.find { it.name == prefs[kind] }
        val at = prefs[trigger]
        val name = prefs[race]
        ReminderSettings(
            prefs[enabled] ?: false, prefs[daily] ?: false,
            LocalTime.of((prefs[hour] ?: 8).coerceIn(0, 23), (prefs[minute] ?: 0).coerceIn(0, 59)),
            if (at != null && name != null && eventKind != null) PendingSession(at, eventKind, name) else null,
            prefs[lastDaily], prefs[dailyAt]
        )
    }
    suspend fun read() = settings.first()

    // Termin i opis zmieniają się razem, również przy wyłączeniu przypomnień.
    suspend fun setSession(enabledValue: Boolean, event: PendingSession?) {
        data.edit {
            it[enabled] = enabledValue
            if (event == null) {
                it.remove(trigger)
                it.remove(kind)
                it.remove(race)
            } else {
                it[trigger] = event.triggerAt
                it[kind] = event.kind.name
                it[race] = event.raceName
            }
        }
    }

    suspend fun setDaily(value: Boolean) {
        data.edit {
            it[daily] = value
            it.remove(dailyAt)
        }
    }
    suspend fun setTime(value: LocalTime) {
        data.edit {
            it.remove(dailyAt)
            it[hour] = value.hour
            it[minute] = value.minute
        }
    }
    suspend fun armDaily(at: Long) { data.edit { it[dailyAt] = at } }

    suspend fun markDaily(at: Long) { data.edit { it[lastDaily] = at } }
}
