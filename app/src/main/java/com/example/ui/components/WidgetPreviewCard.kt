package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Alarm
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.LiveVolumeState
import com.example.audio.SoundProfile
import com.example.audio.WidgetThemeMode
import com.example.ui.WidgetPreviewStyle
import com.example.ui.theme.AlarmSafeDarkContent
import com.example.ui.theme.AlarmSafeLightContent
import com.example.ui.theme.WidgetDarkBg
import com.example.ui.theme.WidgetDarkInk
import com.example.ui.theme.WidgetDarkPill
import com.example.ui.theme.WidgetLightBg
import com.example.ui.theme.WidgetLightInk
import com.example.ui.theme.WidgetLightPill
import com.example.ui.theme.solidPillColor

@Composable
fun WidgetPreviewCard(
    activeProfile: SoundProfile,
    liveVolume: LiveVolumeState,
    widgetThemeMode: WidgetThemeMode,
    showWidgetLabels: Boolean,
    previewStyle: WidgetPreviewStyle,
    onPreviewStyleChange: (WidgetPreviewStyle) -> Unit,
    onSelectProfile: (SoundProfile) -> Unit,
    onPinWidget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val systemDark = isSystemInDarkTheme()
    val widgetIsDark = when (widgetThemeMode) {
        WidgetThemeMode.DARK -> true
        WidgetThemeMode.LIGHT -> false
        WidgetThemeMode.SYSTEM -> systemDark
    }

    val backdropRes = if (widgetIsDark) {
        R.drawable.img_widget_backdrop_dark_1798393617681
    } else {
        R.drawable.img_widget_backdrop_clean_1798393616284
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(backdropRes)
    } else {
        null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row + style toggle pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Home Widget Preview",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Tap any profile to switch live",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        WidgetPreviewStyle.entries.forEach { style ->
                            val selected = style == previewStyle
                            val chipBg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "preview_style_bg",
                            )
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(chipBg)
                                    .clickable { onPreviewStyleChange(style) }
                                    .padding(horizontal = 12.dp)
                                    .testTag("preview_style_${style.name.lowercase()}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelSmall,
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
            }

            Spacer(Modifier.height(14.dp))

            // Wallpaper stage hosting the live interactive widget mockup
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (previewStyle == WidgetPreviewStyle.BAR) 136.dp else 212.dp)
                    .clip(RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = backdropRes,
                    contentDescription = "Home screen wallpaper preview backdrop",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                // Soft decorative launcher dots at the bottom to ground the home screen feel
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == 1) 14.dp else 5.dp, 5.dp)
                                .clip(CircleShape)
                                .background(
                                    (if (widgetIsDark) Color.White else Color.Black)
                                        .copy(alpha = if (index == 1) 0.55f else 0.22f),
                                ),
                        )
                    }
                }

                AnimatedContent(
                    targetState = previewStyle,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "widget_preview_switch",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                ) { style ->
                    when (style) {
                        WidgetPreviewStyle.BAR -> BarWidgetMockup(
                            activeProfile = activeProfile,
                            widgetIsDark = widgetIsDark,
                            showLabels = showWidgetLabels,
                            onSelectProfile = onSelectProfile,
                        )
                        WidgetPreviewStyle.COMPACT -> CompactWidgetMockup(
                            activeProfile = activeProfile,
                            liveVolume = liveVolume,
                            widgetIsDark = widgetIsDark,
                            onSelectProfile = onSelectProfile,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onPinWidget,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("pin_widget_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddToHomeScreen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Add ${previewStyle.label} Widget to Home",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun BarWidgetMockup(
    activeProfile: SoundProfile,
    widgetIsDark: Boolean,
    showLabels: Boolean,
    onSelectProfile: (SoundProfile) -> Unit,
) {
    val bg = if (widgetIsDark) WidgetDarkBg else WidgetLightBg
    val border = if (widgetIsDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.10f)
    val inactivePill = if (widgetIsDark) WidgetDarkPill else WidgetLightPill
    val inactiveInk = if (widgetIsDark) WidgetDarkInk else WidgetLightInk

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SoundProfile.entries.forEach { profile ->
                val isActive = profile == activeProfile
                val pillColor by animateColorAsState(
                    targetValue = if (isActive) profile.solidPillColor() else inactivePill,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "bar_pill_${profile.id}",
                )
                val inkColor = if (isActive) Color.White else inactiveInk

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(pillColor)
                        .clickable { onSelectProfile(profile) }
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                        .testTag("widget_preview_bar_${profile.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = profile.iconVector(),
                        contentDescription = profile.displayLabel,
                        tint = inkColor,
                        modifier = Modifier.size(20.dp),
                    )
                    if (showLabels) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = profile.shortLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactWidgetMockup(
    activeProfile: SoundProfile,
    liveVolume: LiveVolumeState,
    widgetIsDark: Boolean,
    onSelectProfile: (SoundProfile) -> Unit,
) {
    val bg = if (widgetIsDark) WidgetDarkBg else WidgetLightBg
    val border = if (widgetIsDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.10f)
    val inactivePill = if (widgetIsDark) WidgetDarkPill else WidgetLightPill
    val primaryInk = if (widgetIsDark) Color(0xFFF2F4F7) else Color(0xFF1A1D21)
    val secondaryInk = if (widgetIsDark) Color(0xFF9AA3AE) else Color(0xFF5E6670)
    val badgeInk = if (widgetIsDark) AlarmSafeDarkContent else AlarmSafeLightContent

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeProfile.displayLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryInk,
                        maxLines = 1,
                    )
                    Text(
                        text = when (activeProfile) {
                            SoundProfile.OFF -> "Silent · Media ${liveVolume.mediaPercent}%"
                            SoundProfile.VIBRATE -> "Vibrate · Media ${liveVolume.mediaPercent}%"
                            else -> "Ring ${liveVolume.ringPercent}% · Notif ${liveVolume.notificationPercent}% · Media ${liveVolume.mediaPercent}%"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeInk.copy(alpha = 0.15f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = "Alarms untouched",
                            tint = badgeInk,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Alarms safe",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeInk,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                listOf(SoundProfile.LOUD, SoundProfile.MID, SoundProfile.SOFT).forEach { profile ->
                    CompactWidgetPill(
                        profile = profile,
                        isActive = profile == activeProfile,
                        inactivePill = inactivePill,
                        inactiveInk = primaryInk,
                        horizontal = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectProfile(profile) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                listOf(SoundProfile.VIBRATE, SoundProfile.OFF).forEach { profile ->
                    CompactWidgetPill(
                        profile = profile,
                        isActive = profile == activeProfile,
                        inactivePill = inactivePill,
                        inactiveInk = primaryInk,
                        horizontal = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectProfile(profile) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactWidgetPill(
    profile: SoundProfile,
    isActive: Boolean,
    inactivePill: Color,
    inactiveInk: Color,
    horizontal: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val pillColor by animateColorAsState(
        targetValue = if (isActive) profile.solidPillColor() else inactivePill,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "compact_pill_${profile.id}",
    )
    val ink = if (isActive) Color.White else inactiveInk

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(pillColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("widget_preview_compact_${profile.id}"),
        contentAlignment = Alignment.Center,
    ) {
        if (horizontal) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = profile.iconVector(),
                    contentDescription = profile.displayLabel,
                    tint = ink,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = profile.displayLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ink,
                    maxLines = 1,
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = profile.iconVector(),
                    contentDescription = profile.displayLabel,
                    tint = ink,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = profile.shortLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ink,
                    maxLines = 1,
                )
            }
        }
    }
}
