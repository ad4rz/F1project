package com.example.f1project.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

internal class ReminderAlarms(private val context: Context) {
    private val manager = context.getSystemService(AlarmManager::class.java)
    val exactAllowed get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()

    fun session(event: PendingSession?) = set(NotificationReceiver::class.java, 1001, event?.triggerAt)
    fun daily(at: Long?) = set(DailyNotificationReceiver::class.java, 9999, at)

    // Te same odbiorniki i kody pozwalają zastąpić alarmy ze starszych wersji.
    private fun set(receiver: Class<*>, code: Int, at: Long?) {
        val intent = Intent(context, receiver).putExtra(EXTRA_TRIGGER, at ?: 0L)
        if (at == null) {
            val existing = PendingIntent.getBroadcast(context, code, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            if (existing != null) {
                manager.cancel(existing)
                existing.cancel()
            }
            return
        }
        val pending = PendingIntent.getBroadcast(context, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (exactAllowed) {
            try {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                return
            } catch (_: SecurityException) {
                // Dostęp mógł zostać cofnięty pomiędzy sprawdzeniem a ustawieniem alarmu.
            }
        }
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
    }

    companion object { const val EXTRA_TRIGGER = "trigger_ms" }
}
