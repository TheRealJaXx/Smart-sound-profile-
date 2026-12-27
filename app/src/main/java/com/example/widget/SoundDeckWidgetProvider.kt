package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent

/**
 * Horizontal 5-profile bar widget (Loud, Mid, Soft, Vibe, Off).
 */
class SoundDeckWidgetProvider : AppWidgetProvider() {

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
