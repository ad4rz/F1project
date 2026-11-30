package com.example.f1project

import android.app.Application
import com.example.f1project.data.F1Repository
import com.example.f1project.data.OpenF1Repository
import com.example.f1project.data.UpcomingSchedule
import com.example.f1project.data.remote.F1Services
import com.example.f1project.notifications.*

class F1App : Application() {
    private val services by lazy { F1Services(this) }
    val repository by lazy { F1Repository(this, services.api, services.refresh, services.cacheOnly) }
    val openF1Repository by lazy { OpenF1Repository(services.openF1) }
    val schedule by lazy { UpcomingSchedule(repository) }
    val notificationSettingsStore by lazy { NotificationSettingsStore(this) }
    val reminders by lazy { ReminderCoordinator(this, notificationSettingsStore, schedule) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        ReminderWorker.enqueue(this)
    }
}
