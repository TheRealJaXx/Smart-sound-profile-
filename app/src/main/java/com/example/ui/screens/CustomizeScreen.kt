package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.ProfilePreset
import com.example.audio.SoundProfile
import com.example.audio.WidgetThemeMode
import com.example.ui.SoundDeckUiState
import com.example.ui.components.iconVector
import com.example.ui.theme.accentColor

@Composable
fun CustomizeScreen(
    uiState: SoundDeckUiState,
    isDark: Boolean,
    onWidgetThemeChange: (WidgetThemeMode) -> Unit,
    onShowLabelsChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onUpdatePreset: (SoundProfile, ProfilePreset) -> Unit,
    onTestProfile: (SoundProfile) -> Unit,
    onResetDefaults: () -> Unit,
    onGrantDndAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
            ) {
                Text(
                    text = "Customize",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Tune your widget look and preset levels. Alarms are always excluded.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Widget appearance preferences
        item {
            WidgetAppearanceCard(
                themeMode = uiState.settings.widgetThemeMode,
                showLabels = uiState.settings.showWidgetLabels,
                hapticsEnabled = uiState.settings.hapticsEnabled,
                onThemeChange = onWidgetThemeChange,
                onShowLabelsChange = onShowLabelsChange,
                onHapticsChange = onHapticsChange,
                modifier = Modifier.widthIn(max = 680.dp),
            )
        }

        // Permissions & setup guide
        item {
            PermissionsAndGuideCard(
                hasDndAccess = uiState.liveVolume.hasDndAccess,
                onGrantDndAccess = onGrantDndAccess,
                modifier = Modifier.widthIn(max = 680.dp),
            )
        }

        // Section header for profile presets
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Profile Presets",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Saved values apply whenever you tap the widget",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                TextButton(
                    onClick = onResetDefaults,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("reset_presets_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Reset")
                }
            }
        }

        items(SoundProfile.entries, key = { it.id }) { profile ->
            PresetEditorCard(
                profile = profile,
                preset = uiState.settings.presetFor(profile),
                isDark = isDark,
                onPresetChange = { updated -> onUpdatePreset(profile, updated) },
                onTestClick = { onTestProfile(profile) },
                modifier = Modifier.widthIn(max = 680.dp),
            )
        }

        item {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WidgetAppearanceCard(
    themeMode: WidgetThemeMode,
    showLabels: Boolean,
    hapticsEnabled: Boolean,
    onThemeChange: (WidgetThemeMode) -> Unit,
    onShowLabelsChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Widget Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Segmented Theme Mode selector
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    WidgetThemeMode.entries.forEach { mode ->
                        val selected = mode == themeMode
                        val bg by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "theme_mode_bg_${mode.id}",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .clickable { onThemeChange(mode) }
                                .testTag("widget_theme_${mode.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ToggleRow(
                title = "Show labels on Bar widget",
                subtitle = "Hide text for an ultra-minimal icon strip",
                checked = showLabels,
                testTag = "toggle_widget_labels",
                onCheckedChange = onShowLabelsChange,
            )

            ToggleRow(
                title = "Tactile haptic tick",
                subtitle = "Subtle pulse when switching profiles",
                checked = hapticsEnabled,
                testTag = "toggle_haptics",
                onCheckedChange = onHapticsChange,
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun PermissionsAndGuideCard(
    hasDndAccess: Boolean,
    onGrantDndAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = if (hasDndAccess) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Silent Mode Access",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                text = if (hasDndAccess) {
                    "Do Not Disturb access is enabled. SoundDeck can switch cleanly between Loud, Mid, Soft, Vibrate, and Off without ever touching your alarms."
                } else {
                    "Android requires Do Not Disturb access to switch the ringer to Off (Silent) and back again. Alarms remain protected."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (hasDndAccess) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Permission granted",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Access granted",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            } else {
                Button(
                    onClick = onGrantDndAccess,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("grant_dnd_settings_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                    ),
                ) {
                    Text("Grant Do Not Disturb Access")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "Manual Widget Setup",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "1. Long-press an empty area of your home screen.\n2. Tap Widgets and find SoundDeck.\n3. Drag SoundDeck Bar (4×1) or Deck (3×2) onto any page and resize to fit.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PresetEditorCard(
    profile: SoundProfile,
    preset: ProfilePreset,
    isDark: Boolean,
    onPresetChange: (ProfilePreset) -> Unit,
    onTestClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = profile.accentColor(isDark)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("preset_card_${profile.id}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = profile.iconVector(),
                            contentDescription = profile.displayLabel,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = profile.displayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = profile.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                OutlinedButton(
                    onClick = onTestClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_preset_${profile.id}"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Apply",
                        color = accent,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            if (profile.controlsRingAndNotifVolume) {
                PresetSlider(
                    label = "Ringer",
                    valuePercent = preset.ringPercent,
                    accent = accent,
                    testTag = "preset_${profile.id}_ring",
                    onChange = { onPresetChange(preset.copy(ringPercent = it)) },
                )
                PresetSlider(
                    label = "Notifications",
                    valuePercent = preset.notificationPercent,
                    accent = accent,
                    testTag = "preset_${profile.id}_notif",
                    onChange = { onPresetChange(preset.copy(notificationPercent = it)) },
                )
            } else {
                Text(
                    text = if (profile == SoundProfile.VIBRATE) {
                        "Ringer & notifications switch to Vibrate."
                    } else {
                        "Ringer & notifications switch to Silent."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            PresetSlider(
                label = "Media",
                valuePercent = preset.mediaPercent,
                accent = accent,
                testTag = "preset_${profile.id}_media",
                onChange = { onPresetChange(preset.copy(mediaPercent = it)) },
            )
        }
    }
}

@Composable
private fun PresetSlider(
    label: String,
    valuePercent: Int,
    accent: Color,
    testTag: String,
    onChange: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "$valuePercent%",
                style = MaterialTheme.typography.labelMedium,
                color = accent,
            )
        }
        Slider(
            value = valuePercent.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 0f..100f,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        )
    }
}
