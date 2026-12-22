package com.example.f1project.widget

import android.content.Context
import androidx.core.content.edit
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.work.*
import com.example.f1project.F1App
import com.example.f1project.R
import com.example.f1project.data.dataOrNull
import com.example.f1project.domain.NextSessions
import com.example.f1project.ui.label
import com.example.f1project.util.TimeFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.TimeUnit

class F1WidgetUpdateWorker(private val context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val manager = GlanceAppWidgetManager(context)
            val ids = manager.getGlanceIds(F1Widget::class.java)
            if (ids.isEmpty()) {
                cancel(context)
                return Result.success()
            }
            val next = refreshLock.withLock { readSchedule() }
            for (id in ids) {
                updateAppWidgetState(context, id) { prefs ->
                    prefs[F1WidgetKeys.KEY_IS_LOADING] = "false"
                    prefs[F1WidgetKeys.KEY_UNAVAILABLE] = next == null
                    if (next == null && prefs[F1WidgetKeys.KEY_SESSION_NAME] != null) return@updateAppWidgetState
                    prefs[F1WidgetKeys.KEY_SESSION_NAME] = next?.session?.let { context.getString(it.kind.label) }
                        ?: context.getString(if (next == null) R.string.widget_unavailable else R.string.no_session)
                    prefs[F1WidgetKeys.KEY_SESSION_RACE_NAME] = next?.session?.raceName.orEmpty()
                    prefs[F1WidgetKeys.KEY_SESSION_DATE] = TimeFormatter.formatDateLong(next?.session?.dateTime)
                    prefs[F1WidgetKeys.KEY_SESSION_TIME] = TimeFormatter.formatTime(next?.session?.dateTime)
                    prefs[F1WidgetKeys.KEY_RACE_NAME] = next?.race?.raceName ?: context.getString(R.string.no_race)
                    prefs[F1WidgetKeys.KEY_RACE_DATE] = TimeFormatter.formatDateLong(next?.race?.dateTime)
                    prefs[F1WidgetKeys.KEY_RACE_TIME] = TimeFormatter.formatTime(next?.race?.dateTime)
                }
                F1Widget().update(context, id)
            }
            if (next == null) Result.retry() else Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: java.io.IOException) {
            Result.retry()
        }
    }

    // Po wyczyszczeniu dysku ograniczamy próby sieciowe widżetu do jednej na godzinę.
    private suspend fun readSchedule(): NextSessions? {
        val schedule = (context.applicationContext as F1App).schedule
        schedule.load(cacheOnly = true).dataOrNull()?.let { return it }
        val prefs = context.getSharedPreferences("f1_widget_prefs", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val elapsed = now - prefs.getLong("last_network_fetch_ms", 0L)
        if (elapsed in 0 until TimeUnit.HOURS.toMillis(1)) return null
        prefs.edit { putLong("last_network_fetch_ms", now) }
        return schedule.load().dataOrNull()
    }

    companion object {
        private val refreshLock = Mutex()
        private const val PERIODIC = "f1_widget_update"
        private const val IMMEDIATE = "f1_widget_immediate"

        fun schedule(context: Context) {
            val work = PeriodicWorkRequestBuilder<F1WidgetUpdateWorker>(30, TimeUnit.MINUTES)
                .setInitialDelay(30, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, work)
        }

        fun refresh(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(IMMEDIATE, ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<F1WidgetUpdateWorker>().build())
        }

        fun cancel(context: Context) {
            val manager = WorkManager.getInstance(context)
            manager.cancelUniqueWork(PERIODIC)
            manager.cancelUniqueWork(IMMEDIATE)
        }
    }
}
