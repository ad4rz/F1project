package com.example.f1project.notifications

import android.content.Context
import androidx.work.*
import com.example.f1project.F1App
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.util.concurrent.TimeUnit

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun getForegroundInfo() = ForegroundInfo(3001, NotificationHelper.background(applicationContext))

    override suspend fun doWork(): Result {
        val reminders = (applicationContext as F1App).reminders
        return try {
            val action = inputData.getString(ACTION)
            val ready = when (action) {
                DAILY -> reminders.deliverDaily(inputData.getLong(AT, 0L))
                else -> reminders.reconcile(action == REFRESH)
            }
            when {
                ready -> Result.success()
                action == SYNC -> {
                    enqueue(applicationContext, REFRESH)
                    Result.success()
                }
                else -> Result.retry()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.retry()
        }
    }

    companion object {
        private const val ACTION = "action"
        private const val AT = "at"
        const val SYNC = "sync"
        const val DAILY = "daily"
        const val SESSION = "session"
        private const val REFRESH = "refresh"
        private const val RECOVERY = "f1_reminder_recovery"

        fun enqueue(context: Context, action: String = SYNC, at: Long = 0L) {
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInputData(workDataOf(ACTION to action, AT to at))
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST).build()
            WorkManager.getInstance(context).enqueueUniqueWork("f1_reminder_${action}_$at", ExistingWorkPolicy.KEEP, request)
        }

        fun recovery(context: Context, enabled: Boolean) {
            val manager = WorkManager.getInstance(context)
            if (!enabled) {
                manager.cancelUniqueWork(RECOVERY)
                return
            }
            val work = PeriodicWorkRequestBuilder<ReminderWorker>(12, TimeUnit.HOURS)
                .setInitialDelay(12, TimeUnit.HOURS)
                .setInputData(workDataOf(ACTION to REFRESH)).build()
            manager.enqueueUniquePeriodicWork(RECOVERY, ExistingPeriodicWorkPolicy.KEEP, work)
        }
    }
}
