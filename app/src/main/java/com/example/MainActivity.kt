package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.SoundDeckEvent
import com.example.ui.SoundDeckViewModel
import com.example.ui.screens.ConsoleScreen
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.theme.SoundDeckTheme
import com.example.widget.SoundDeckWidgetUpdater

private enum class SoundDeckDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    CONSOLE(
        label = "Console",
        selectedIcon = Icons.Rounded.GraphicEq,
        unselectedIcon = Icons.Rounded.GraphicEq,
        testTag = "nav_console",
    ),
    SCHEDULE(
        label = "Schedule",
        selectedIcon = Icons.Rounded.Schedule,
        unselectedIcon = Icons.Outlined.Schedule,
        testTag = "nav_schedule",
    ),
    CUSTOMIZE(
        label = "Customize",
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_customize",
    ),
}

class MainActivity : ComponentActivity() {

    private val viewModel: SoundDeckViewModel by viewModels()

    private val volumeChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshFromSystem()
            context?.let { SoundDeckWidgetUpdater.updateAllWidgets(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDark = isSystemInDarkTheme()
            SoundDeckTheme(darkTheme = isDark) {
                SoundDeckApp(
                    viewModel = viewModel,
                    isDark = isDark,
                    onOpenDndSettings = { openNotificationPolicySettings() },
                    onOpenExactAlarmSettings = { openExactAlarmSettings() },
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction("android.media.VOLUME_CHANGED_ACTION")
        }
        ContextCompat.registerReceiver(
            this,
            volumeChangeReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshFromSystem()
        SoundDeckWidgetUpdater.updateAllWidgets(this)
    }

    override fun onStop() {
        runCatching { unregisterReceiver(volumeChangeReceiver) }
        super.onStop()
    }

    private fun openNotificationPolicySettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        } else {
            Intent(Settings.ACTION_SOUND_SETTINGS)
        }
        runCatching { startActivity(intent) }
    }

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:$packageName")
            }
            runCatching { startActivity(intent) }
        }
    }
}

@Composable
private fun SoundDeckApp(
    viewModel: SoundDeckViewModel,
    isDark: Boolean,
    onOpenDndSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentDestination by rememberSaveable { mutableStateOf(SoundDeckDestination.CONSOLE) }

    if (currentDestination != SoundDeckDestination.CONSOLE) {
        BackHandler {
            currentDestination = SoundDeckDestination.CONSOLE
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is SoundDeckEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.showGrantDndAction) "Allow" else null,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed && event.showGrantDndAction) {
                        onOpenDndSettings()
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        SoundDeckDestination.entries.forEach { destination ->
                            val selected = currentDestination == destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = destination },
                                modifier = Modifier.testTag(destination.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = destination.label,
                                    )
                                },
                                label = { Text(destination.label) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        SoundDeckDestination.entries.forEach { destination ->
                            val selected = currentDestination == destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = destination },
                                modifier = Modifier.testTag(destination.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = destination.label,
                                    )
                                },
                                label = { Text(destination.label) },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentDestination) {
                        SoundDeckDestination.CONSOLE -> ConsoleScreen(
                            uiState = uiState,
                            isDark = isDark,
                            onSelectProfile = viewModel::selectProfile,
                            onRingChange = viewModel::setLiveRingPercent,
                            onNotificationChange = viewModel::setLiveNotificationPercent,
                            onMediaChange = viewModel::setLiveMediaPercent,
                            onSaveToProfile = viewModel::saveCurrentLevelsToActiveProfile,
                            onPreviewStyleChange = viewModel::setPreviewStyle,
                            onPinWidget = { viewModel.requestPinWidget(uiState.previewStyle) },
                            onGrantDndAccess = onOpenDndSettings,
                        )

                        SoundDeckDestination.SCHEDULE -> ScheduleScreen(
                            uiState = uiState,
                            isDark = isDark,
                            onSaveSchedule = viewModel::saveSchedule,
                            onToggleSchedule = viewModel::toggleSchedule,
                            onDeleteSchedule = viewModel::deleteSchedule,
                            onOpenExactAlarmSettings = onOpenExactAlarmSettings,
                        )

                        SoundDeckDestination.CUSTOMIZE -> CustomizeScreen(
                            uiState = uiState,
                            isDark = isDark,
                            onWidgetThemeChange = viewModel::setWidgetThemeMode,
                            onShowLabelsChange = viewModel::setShowWidgetLabels,
                            onHapticsChange = viewModel::setHapticsEnabled,
                            onUpdatePreset = viewModel::updatePreset,
                            onTestProfile = viewModel::selectProfile,
                            onResetDefaults = viewModel::resetAllPresets,
                            onGrantDndAccess = onOpenDndSettings,
                        )
                    }
                }
            }
        }
    }
}
