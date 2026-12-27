package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.ProfilePreset
import com.example.audio.SoundProfile
import com.example.ui.SoundDeckUiState
import com.example.ui.WidgetPreviewStyle
import com.example.ui.components.VolumeChannelCard
import com.example.ui.components.WidgetPreviewCard
import com.example.ui.components.iconVector
import com.example.ui.theme.accentColor
import com.example.ui.theme.solidPillColor

@Composable
fun ConsoleScreen(
    uiState: SoundDeckUiState,
    isDark: Boolean,
    onSelectProfile: (SoundProfile) -> Unit,
    onRingChange: (Int) -> Unit,
    onNotificationChange: (Int) -> Unit,
    onMediaChange: (Int) -> Unit,
    onSaveToProfile: () -> Unit,
    onPreviewStyleChange: (WidgetPreviewStyle) -> Unit,
    onPinWidget: () -> Unit,
    onGrantDndAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                ConsoleHeader(
                    activeProfile = uiState.detectedProfile,
                    alarmPercent = uiState.liveVolume.alarmPercent,
                    isDark = isDark,
                    modifier = Modifier.widthIn(max = if (isWideLayout) 1040.dp else 600.dp),
                )
            }

            item {
                AnimatedVisibility(visible = !uiState.liveVolume.hasDndAccess) {
                    DndNoticeCard(
                        onGrantClick = onGrantDndAccess,
                        modifier = Modifier.widthIn(max = if (isWideLayout) 1040.dp else 600.dp),
                    )
                }
            }

            if (isWideLayout) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1040.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1.05f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            WidgetPreviewCard(
                                activeProfile = uiState.detectedProfile,
                                liveVolume = uiState.liveVolume,
                                widgetThemeMode = uiState.settings.widgetThemeMode,
                                showWidgetLabels = uiState.settings.showWidgetLabels,
                                previewStyle = uiState.previewStyle,
                                onPreviewStyleChange = onPreviewStyleChange,
                                onSelectProfile = onSelectProfile,
                                onPinWidget = onPinWidget,
                            )
                            ProfileSelectorDeck(
                                uiState = uiState,
                                isDark = isDark,
                                onSelectProfile = onSelectProfile,
                            )
                        }

                        VolumeChannelCard(
                            activeProfile = uiState.detectedProfile,
                            liveVolume = uiState.liveVolume,
                            isDark = isDark,
                            showSaveAction = uiState.isLiveDivergedFromPreset,
                            onRingChange = onRingChange,
                            onNotificationChange = onNotificationChange,
                            onMediaChange = onMediaChange,
                            onSaveToProfile = onSaveToProfile,
                            modifier = Modifier.weight(0.95f),
                        )
                    }
                }
            } else {
                item {
                    WidgetPreviewCard(
                        activeProfile = uiState.detectedProfile,
                        liveVolume = uiState.liveVolume,
                        widgetThemeMode = uiState.settings.widgetThemeMode,
                        showWidgetLabels = uiState.settings.showWidgetLabels,
                        previewStyle = uiState.previewStyle,
                        onPreviewStyleChange = onPreviewStyleChange,
                        onSelectProfile = onSelectProfile,
                        onPinWidget = onPinWidget,
                        modifier = Modifier.widthIn(max = 600.dp),
                    )
                }

                item {
                    ProfileSelectorDeck(
                        uiState = uiState,
                        isDark = isDark,
                        onSelectProfile = onSelectProfile,
                        modifier = Modifier.widthIn(max = 600.dp),
                    )
                }

                item {
                    VolumeChannelCard(
                        activeProfile = uiState.detectedProfile,
                        liveVolume = uiState.liveVolume,
                        isDark = isDark,
                        showSaveAction = uiState.isLiveDivergedFromPreset,
                        onRingChange = onRingChange,
                        onNotificationChange = onNotificationChange,
                        onMediaChange = onMediaChange,
                        onSaveToProfile = onSaveToProfile,
                        modifier = Modifier.widthIn(max = 600.dp),
                    )
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ConsoleHeader(
    activeProfile: SoundProfile,
    alarmPercent: Int,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeAccent = activeProfile.accentColor(isDark)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "SoundDeck",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(activeAccent),
                )
            }
            Text(
                text = "${activeProfile.displayLabel} · ${activeProfile.subtitle}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.width(10.dp))

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.testTag("header_alarm_badge"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = "Alarms untouched",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(14.dp),
                )
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "$alarmPercent%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun DndNoticeCard(
    onGrantClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.DoNotDisturbOn,
                contentDescription = "Do Not Disturb access required",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Enable full Silent (Off)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Grant Do Not Disturb access so Off silences ringers completely.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onGrantClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("grant_dnd_banner_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = "Allow",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun ProfileSelectorDeck(
    uiState: SoundDeckUiState,
    isDark: Boolean,
    onSelectProfile: (SoundProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Sound Profiles",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Ring · Notif · Media",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(SoundProfile.LOUD, SoundProfile.MID, SoundProfile.SOFT).forEach { profile ->
                    ProfileTile(
                        profile = profile,
                        preset = uiState.settings.presetFor(profile),
                        selected = uiState.detectedProfile == profile,
                        isDark = isDark,
                        onClick = { onSelectProfile(profile) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(SoundProfile.VIBRATE, SoundProfile.OFF).forEach { profile ->
                    ProfileTile(
                        profile = profile,
                        preset = uiState.settings.presetFor(profile),
                        selected = uiState.detectedProfile == profile,
                        isDark = isDark,
                        onClick = { onSelectProfile(profile) },
                        wide = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileTile(
    profile: SoundProfile,
    preset: ProfilePreset,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    wide: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) profile.solidPillColor() else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "profile_tile_bg_${profile.id}",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "profile_tile_fg_${profile.id}",
    )
    val secondaryColor = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
    val dotAccent = if (selected) Color.White else profile.accentColor(isDark)

    Surface(
        modifier = modifier
            .heightIn(min = if (wide) 68.dp else 102.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("profile_tile_${profile.id}"),
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        if (wide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) Color.White.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surface,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = profile.iconVector(),
                        contentDescription = profile.displayLabel,
                        tint = dotAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.displayLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        maxLines = 1,
                    )
                    Text(
                        text = "Media ${preset.mediaPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                        maxLines = 1,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    imageVector = profile.iconVector(),
                    contentDescription = profile.displayLabel,
                    tint = dotAccent,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = profile.displayLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                )
                Spacer(Modifier.height(6.dp))
                MiniChannelBars(
                    ringPercent = preset.ringPercent,
                    notifPercent = preset.notificationPercent,
                    mediaPercent = preset.mediaPercent,
                    barColor = dotAccent,
                    trackColor = if (selected) Color.White.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                )
            }
        }
    }
}

@Composable
private fun MiniChannelBars(
    ringPercent: Int,
    notifPercent: Int,
    mediaPercent: Int,
    barColor: Color,
    trackColor: Color,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(18.dp),
    ) {
        listOf(ringPercent, notifPercent, mediaPercent).forEach { value ->
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(trackColor),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((18f * (value.coerceIn(0, 100) / 100f)).coerceAtLeast(2f).dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(barColor),
                )
            }
        }
    }
}
