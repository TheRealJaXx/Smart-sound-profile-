package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import com.example.MainActivity
import com.example.R
import com.example.audio.SoundController
import com.example.audio.SoundProfile
import com.example.audio.SoundProfileRepository
import com.example.audio.WidgetThemeMode

object SoundDeckWidgetUpdater {

    const val ACTION_SET_PROFILE = "com.example.action.SET_SOUND_PROFILE"
    const val EXTRA_PROFILE_ID = "extra_profile_id"

    private data class ProfileViews(
        val profile: SoundProfile,
        val containerId: Int,
        val iconId: Int,
        val labelId: Int,
        val activeBgRes: Int,
        val requestCode: Int,
    )

    private val profileMappings = listOf(
        ProfileViews(SoundProfile.LOUD, R.id.btn_profile_loud, R.id.icon_profile_loud, R.id.label_profile_loud, R.drawable.bg_pill_loud, 101),
        ProfileViews(SoundProfile.MID, R.id.btn_profile_mid, R.id.icon_profile_mid, R.id.label_profile_mid, R.drawable.bg_pill_mid, 102),
        ProfileViews(SoundProfile.SOFT, R.id.btn_profile_soft, R.id.icon_profile_soft, R.id.label_profile_soft, R.drawable.bg_pill_soft, 103),
        ProfileViews(SoundProfile.VIBRATE, R.id.btn_profile_vibrate, R.id.icon_profile_vibrate, R.id.label_profile_vibrate, R.drawable.bg_pill_vibrate, 104),
        ProfileViews(SoundProfile.OFF, R.id.btn_profile_off, R.id.icon_profile_off, R.id.label_profile_off, R.drawable.bg_pill_off, 105),
    )

    fun handleProfileAction(context: Context, intent: Intent) {
        val profileId = intent.getStringExtra(EXTRA_PROFILE_ID) ?: return
        val profile = SoundProfile.fromId(profileId) ?: return
        val repo = SoundProfileRepository.getInstance(context)
        val controller = SoundController(context)
        val settings = repo.getSettingsSnapshot()

        val result = controller.applyProfile(
            profile = profile,
            preset = settings.presetFor(profile),
            triggerHaptic = settings.hapticsEnabled,
        )
        repo.setActiveProfile(profile)

        if (result.needsDndPermission) {
            Toast.makeText(
                context.applicationContext,
                context.getString(R.string.dnd_missing_toast),
                Toast.LENGTH_SHORT,
            ).show()
        }

        updateAllWidgets(context)
    }

    fun updateAllWidgets(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context)

        val barComponent = ComponentName(context, SoundDeckWidgetProvider::class.java)
        val barIds = appWidgetManager.getAppWidgetIds(barComponent)
        if (barIds.isNotEmpty()) {
            val views = buildRemoteViews(context, R.layout.widget_sound_deck_bar, isCompact = false, receiverClass = SoundDeckWidgetProvider::class.java)
            barIds.forEach { id -> appWidgetManager.updateAppWidget(id, views) }
        }

        val compactComponent = ComponentName(context, SoundDeckCompactWidgetProvider::class.java)
        val compactIds = appWidgetManager.getAppWidgetIds(compactComponent)
        if (compactIds.isNotEmpty()) {
            val views = buildRemoteViews(context, R.layout.widget_sound_deck_compact, isCompact = true, receiverClass = SoundDeckCompactWidgetProvider::class.java)
            compactIds.forEach { id -> appWidgetManager.updateAppWidget(id, views) }
        }
    }

    private fun buildRemoteViews(
        context: Context,
        layoutResId: Int,
        isCompact: Boolean,
        receiverClass: Class<*>,
    ): RemoteViews {
        val repo = SoundProfileRepository.getInstance(context)
        val controller = SoundController(context)
        val settings = repo.getSettingsSnapshot()
        val live = controller.readLiveVolumeState()
        val activeProfile = controller.detectMatchingProfile(live, settings)

        val isDark = when (settings.widgetThemeMode) {
            WidgetThemeMode.DARK -> true
            WidgetThemeMode.LIGHT -> false
            WidgetThemeMode.SYSTEM -> {
                val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                uiMode == Configuration.UI_MODE_NIGHT_YES
            }
        }

        val views = RemoteViews(context.packageName, layoutResId)
        views.setInt(R.id.widget_root, "setBackgroundResource", if (isDark) R.drawable.bg_widget_dark else R.drawable.bg_widget_light)

        val inactiveBg = if (isDark) R.drawable.bg_pill_inactive_dark else R.drawable.bg_pill_inactive_light
        val inactiveInk = if (isDark) Color.parseColor("#D6DCE3") else Color.parseColor("#2B3038")
        val activeInk = Color.WHITE

        profileMappings.forEach { mapping ->
            val isActive = mapping.profile == activeProfile
            views.setInt(
                mapping.containerId,
                "setBackgroundResource",
                if (isActive) mapping.activeBgRes else inactiveBg,
            )
            views.setInt(mapping.iconId, "setColorFilter", if (isActive) activeInk else inactiveInk)
            views.setTextColor(mapping.labelId, if (isActive) activeInk else inactiveInk)
            views.setViewVisibility(
                mapping.labelId,
                if (settings.showWidgetLabels || isCompact) View.VISIBLE else View.GONE,
            )

            val actionIntent = Intent(context, receiverClass).apply {
                action = ACTION_SET_PROFILE
                putExtra(EXTRA_PROFILE_ID, mapping.profile.id)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                mapping.requestCode + (if (isCompact) 100 else 0),
                actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(mapping.containerId, pendingIntent)
        }

        if (isCompact) {
            val primaryInk = if (isDark) Color.parseColor("#F2F4F7") else Color.parseColor("#1A1D21")
            val secondaryInk = if (isDark) Color.parseColor("#9AA3AE") else Color.parseColor("#5E6670")
            val badgeInk = if (isDark) Color.parseColor("#3CC4B0") else Color.parseColor("#187366")

            views.setTextViewText(R.id.widget_active_title, activeProfile.displayLabel)
            views.setTextColor(R.id.widget_active_title, primaryInk)

            val summary = when (activeProfile) {
                SoundProfile.OFF -> "Silent · Media ${live.mediaPercent}%"
                SoundProfile.VIBRATE -> "Vibrate · Media ${live.mediaPercent}%"
                else -> "Ring ${live.ringPercent}% · Notif ${live.notificationPercent}% · Media ${live.mediaPercent}%"
            }
            views.setTextViewText(R.id.widget_levels_summary, summary)
            views.setTextColor(R.id.widget_levels_summary, secondaryInk)
            views.setTextColor(R.id.widget_alarm_text, badgeInk)

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                900,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_header, openAppPendingIntent)
        }

        return views
    }
}
