package com.example.f1project.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) =
        ReminderWorker.enqueue(context, ReminderWorker.SESSION, intent.getLongExtra(ReminderAlarms.EXTRA_TRIGGER, 0L))
}

class DailyNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) =
        ReminderWorker.enqueue(context, ReminderWorker.DAILY, intent.getLongExtra(ReminderAlarms.EXTRA_TRIGGER, 0L))
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = ReminderWorker.enqueue(context)
}
