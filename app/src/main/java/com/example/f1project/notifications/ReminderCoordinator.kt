package com.example.f1project.notifications

import android.content.Context
import com.example.f1project.R
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.UpcomingSchedule
import com.example.f1project.data.dataOrNull
import com.example.f1project.domain.ScheduledSession
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class ReminderCoordinator internal constructor(
    private val context: Context,
    private val store: NotificationSettingsStore,
    private val schedule: UpcomingSchedule,
    private val clock: Clock = Clock.systemUTC(),
    private val alarms: ReminderAlarms = ReminderAlarms(context)
) {
    private val lock = Mutex()
    val exactAllowed get() = alarms.exactAllowed

    // Zmiana przełącznika jest zatwierdzana po pierwszym poprawnym odczycie kalendarza.
    suspend fun enableSessions(enabled: Boolean): String? = lock.withLock {
        if (!enabled) {
            store.setSession(false, null)
            alarms.session(null)
            ReminderWorker.recovery(context, false)
            return@withLock null
        }
        val result = schedule.load(lead = reminderLead)
        if (result is RepositoryResult.Error) return@withLock result.message
        val event = result.dataOrNull()?.session?.pending()
        ReminderWorker.recovery(context, true)
        store.setSession(true, event)
        alarms.session(event)
        if (event == null) context.getString(R.string.awaiting_reminder_schedule) else null
    }

    suspend fun enableDaily(enabled: Boolean) = lock.withLock {
        store.setDaily(enabled)
        scheduleDaily(store.read())
    }

    suspend fun setTime(time: LocalTime) = lock.withLock {
        store.setTime(time)
        scheduleDaily(store.read())
    }

    private suspend fun scheduleDaily(settings: ReminderSettings, recoverDue: Boolean = true) {
        if (!settings.daily) {
            alarms.daily(null)
            return
        }
        val zone = ZoneId.systemDefault()
        val now = clock.instant()
        val today = now.atZone(zone).toLocalDate().atTime(settings.time)
        val due = today.atZone(zone).toInstant()
        val next = (if (due.isAfter(now)) due else today.plusDays(1).atZone(zone).toInstant()).toEpochMilli()
        alarms.daily(next)
        // Start procesu może wyprzedzić dostarczenie dzisiejszego alarmu w trybie Doze.
        if (settings.dailyAt == due.toEpochMilli() && !due.isAfter(now) && settings.lastDaily != settings.dailyAt) {
            if (recoverDue) ReminderWorker.enqueue(context, ReminderWorker.DAILY, due.toEpochMilli())
        } else if (settings.dailyAt != next) {
            store.armDaily(next)
        }
    }

    // Alarm zapisany przed zamknięciem procesu można odtworzyć także bez sieci.
    suspend fun reconcile(refresh: Boolean): Boolean = lock.withLock {
        val settings = store.read()
        scheduleDaily(settings)
        if (!settings.sessions) {
            alarms.session(null)
            ReminderWorker.recovery(context, false)
            return@withLock true
        }
        ReminderWorker.recovery(context, true)
        val now = clock.millis()
        val pending = settings.pending
        if (pending != null && pending.triggerAt > now) {
            alarms.session(pending)
            if (!refresh) return@withLock true
        } else if (pending != null) {
            if (now < pending.startsAt) NotificationHelper.session(context, pending)
            store.setSession(true, null)
        }
        val result = schedule.load(lead = reminderLead)
        if (result is RepositoryResult.Error) return@withLock false
        val next = result.dataOrNull()?.session?.pending()
        // Alarm mógł nadejść, gdy odświeżaliśmy kalendarz w tej samej sekcji krytycznej.
        val finishedAt = clock.millis()
        if (pending != null && pending.triggerAt > now && finishedAt in pending.triggerAt until pending.startsAt) {
            NotificationHelper.session(context, pending)
        }
        store.setSession(true, next)
        alarms.session(next)
        true
    }

    suspend fun deliverDaily(at: Long): Boolean = lock.withLock {
        val settings = store.read()
        scheduleDaily(settings, recoverDue = false)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(clock.withZone(zone))
        val expected = today.atTime(settings.time).atZone(zone).toInstant().toEpochMilli()
        if (!settings.daily || at != expected || settings.lastDaily == at) return@withLock true
        val result = schedule.load()
        if (result is RepositoryResult.Error) return@withLock false
        result.dataOrNull()?.let { NotificationHelper.daily(context, it) }
        store.markDaily(at)
        scheduleDaily(settings.copy(lastDaily = at), recoverDue = false)
        true
    }

    private fun ScheduledSession.pending() = PendingSession(
        dateTime.toInstant().minus(reminderLead).toEpochMilli(), kind, raceName
    )
}
