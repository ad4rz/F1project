package com.example.f1project.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.f1project.MainActivity
import com.example.f1project.R
import com.example.f1project.domain.NextSessions
import com.example.f1project.domain.ScheduledSession
import com.example.f1project.ui.label
import com.example.f1project.util.TimeFormatter
import java.time.Duration
import java.time.ZonedDateTime

object NotificationHelper {
    private const val SESSION = "f1_sessions"
    private const val DAILY = "f1_daily"
    private const val BACKGROUND = "f1_sync"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannels(listOf(
            NotificationChannel(SESSION, context.getString(R.string.channel_sessions), NotificationManager.IMPORTANCE_HIGH),
            NotificationChannel(DAILY, context.getString(R.string.channel_daily), NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(BACKGROUND, context.getString(R.string.channel_sync), NotificationManager.IMPORTANCE_LOW)
        ))
    }

    private fun builder(context: Context, channel: String): NotificationCompat.Builder {
        val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val tap = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return NotificationCompat.Builder(context, channel).setSmallIcon(R.drawable.ic_notification_flag)
            .setContentIntent(tap).setAutoCancel(true).setOnlyAlertOnce(true)
    }

    fun background(context: Context): Notification = builder(context, BACKGROUND)
        .setContentTitle(context.getString(R.string.sync_schedule)).setOngoing(true).setSilent(true).build()

    fun session(context: Context, event: PendingSession) {
        val minutes = ((event.startsAt - System.currentTimeMillis()) / 60_000.0).let { kotlin.math.ceil(it).toInt().coerceAtLeast(1) }
        val title = context.getString(R.string.session_alert, context.getString(event.kind.label), minutes)
        post(context, "session_${event.triggerAt}", 1001, builder(context, SESSION)
            .setContentTitle(title).setContentText(event.raceName).setPriority(NotificationCompat.PRIORITY_HIGH))
    }

    fun testSession(context: Context, next: ScheduledSession?): Boolean =
        post(context, "test_session", 1002, builder(context, SESSION)
            .setContentTitle(context.getString(R.string.test_title))
            .setContentText(next?.let { context.getString(R.string.test_session, context.getString(it.kind.label), it.raceName) }
                ?: context.getString(R.string.test_body)))

    fun daily(context: Context, next: NextSessions, test: Boolean = false): Boolean {
        fun line(event: ScheduledSession): String = context.getString(R.string.daily_line,
            context.getString(event.kind.label), event.raceName,
            TimeFormatter.formatCountdown(context, Duration.between(ZonedDateTime.now(), event.dateTime)))
        val lines = listOfNotNull(next.session, next.race).distinct().map(::line)
        if (!test && lines.isEmpty()) return false
        val title = context.getString(if (test) R.string.test_title else R.string.channel_daily)
        val body = lines.ifEmpty { listOf(context.getString(R.string.test_body)) }
        val style = NotificationCompat.InboxStyle()
        body.forEach { style.addLine(it) }
        return post(context, if (test) "test" else "daily", 2000, builder(context, DAILY)
            .setContentTitle(title).setContentText(body.first()).setStyle(style))
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun post(context: Context, tag: String, id: Int, builder: NotificationCompat.Builder): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        val notification = builder.build()
        if (Build.VERSION.SDK_INT >= 26 &&
            manager.getNotificationChannel(notification.channelId)?.importance == NotificationManager.IMPORTANCE_NONE) return false
        return try {
            manager.notify(tag, id, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
