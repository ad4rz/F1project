package com.example.f1project.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class F1WidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = F1Widget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        F1WidgetUpdateWorker.schedule(context)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        if (appWidgetIds.isNotEmpty()) F1WidgetUpdateWorker.refresh(context)
    }

    override fun onDisabled(context: Context) {
        F1WidgetUpdateWorker.cancel(context)
        super.onDisabled(context)
    }
}
