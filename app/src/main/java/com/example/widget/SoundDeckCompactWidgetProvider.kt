package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent

/**
 * Compact 3x2 deck widget showing active status, alarms-safe badge, and quick toggles.
 */
class SoundDeckCompactWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        SoundDeckWidgetUpdater.updateAllWidgets(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            SoundDeckWidgetUpdater.ACTION_SET_PROFILE -> {
                SoundDeckWidgetUpdater.handleProfileAction(context, intent)
            }
            "android.media.RINGER_MODE_CHANGED",
            "android.media.VOLUME_CHANGED_ACTION",
            -> {
                SoundDeckWidgetUpdater.updateAllWidgets(context)
            }
        }
    }
}
