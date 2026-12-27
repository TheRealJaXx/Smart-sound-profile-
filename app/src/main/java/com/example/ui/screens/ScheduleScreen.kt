package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.SoundProfile
import com.example.scheduler.SoundSchedule
import com.example.ui.SoundDeckUiState
import com.example.ui.components.ScheduleEditorDialog
import com.example.ui.components.iconVector
import com.example.ui.theme.accentColor
import com.example.ui.theme.solidPillColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleScreen(
    uiState: SoundDeckUiState,
    isDark: Boolean,
    onSaveSchedule: (SoundSchedule) -> Unit,
    onToggleSchedule: (String, Boolean) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    var editingSchedule by remember { mutableStateOf<SoundSchedule?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
        ScheduleEditorDialog(
            initial = null,
            isDark = isDark,
            onDismiss = { showCreateDialog = false },
            onSave = { schedule ->
                onSaveSchedule(schedule)
                showCreateDialog = false
            },
        )
    }

    editingSchedule?.let { existing ->
        ScheduleEditorDialog(
            initial = existing,
            isDark = isDark,
            onDismiss = { editingSchedule = null },
            onSave = { updated ->
                onSaveSchedule(updated)
                editingSchedule = null
            },
            onDelete = { id ->
                onDeleteSchedule(id)
                editingSchedule = null
            },
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                ScheduleHeader(
                    nextUpcoming = uiState.nextUpcomingSchedule,
                    is24Hour = is24Hour,
                    isDark = isDark,
                    modifier = Modifier.widthIn(max = 680.dp),
                )
            }

            item {
                AnimatedVisibility(visible = !uiState.canScheduleExactAlarms && uiState.schedules.isNotEmpty()) {
                    ExactAlarmBanner(
                        onAllowClick = onOpenExactAlarmSettings,
                        modifier = Modifier.widthIn(max = 680.dp),
                    )
                }
            }

            if (uiState.schedules.isEmpty()) {
                item {
                    EmptyScheduleCard(
                        isDark = isDark,
                        onQuickAdd = { template ->
                            editingSchedule = template
                        },
                        modifier = Modifier.widthIn(max = 680.dp),
                    )
                }
            } else {
                items(uiState.schedules, key = { it.id }) { schedule ->
                    ScheduleRuleCard(
                        schedule = schedule,
                        is24Hour = is24Hour,
                        isDark = isDark,
                        onToggle = { enabled -> onToggleSchedule(schedule.id, enabled) },
                        onClick = { editingSchedule = schedule },
                        modifier = Modifier.widthIn(max = 680.dp),
                    )
                }

                item {
                    QuickTemplateStrip(
                        isDark = isDark,
                        onPickTemplate = { template -> editingSchedule = template },
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .padding(top = 4.dp),
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showCreateDialog = true },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add schedule",
                )
            },
            text = { Text("Add Rule") },
            containerColor = MaterialTheme.colorScheme.onBackground,
            contentColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_schedule_fab"),
        )
    }
}

@Composable
private fun ScheduleHeader(
    nextUpcoming: Pair<SoundSchedule, Long>?,
    is24Hour: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Schedule",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Automatically switch profiles at your chosen times. Alarms stay untouched.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (nextUpcoming != null) {
            val (schedule, triggerMillis) = nextUpcoming
            val accent = schedule.profile.accentColor(isDark)
            val relative = SoundSchedule.formatNextRunRelative(triggerMillis, is24Hour)
            Spacer(Modifier.height(2.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.testTag("next_schedule_pill"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = schedule.profile.iconVector(),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Next: ${schedule.profile.displayLabel} · $relative",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExactAlarmBanner(
    onAllowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = "Exact timing permission",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Allow exact timing",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Without it, Android may delay switches by a few minutes to save battery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onAllowClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("grant_exact_alarm_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
            ) {
                Text("Allow")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyScheduleCard(
    isDark: Boolean,
    onQuickAdd: (SoundSchedule) -> Unit,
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
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = "No schedules yet",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = "No schedules yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Tap a starter routine below or use Add Rule to switch your ringers, notifications, and media automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            QuickTemplateStrip(
                isDark = isDark,
                onPickTemplate = onQuickAdd,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickTemplateStrip(
    isDark: Boolean,
    onPickTemplate: (SoundSchedule) -> Unit,
    modifier: Modifier = Modifier,
) {
    val starters = remember {
        listOf(
            Triple(
                Icons.Rounded.WbSunny,
                "Morning · 7:30",
                SoundSchedule(label = "Morning", profile = SoundProfile.LOUD, hour = 7, minute = 30, daysOfWeek = SoundSchedule.EVERY_DAY),
            ),
            Triple(
                Icons.Rounded.WorkOutline,
                "Work · 9:00",
                SoundSchedule(label = "Work hours", profile = SoundProfile.MID, hour = 9, minute = 0, daysOfWeek = SoundSchedule.WEEKDAYS),
            ),
            Triple(
                Icons.Rounded.Bedtime,
                "Night · 22:30",
                SoundSchedule(label = "Bedtime", profile = SoundProfile.OFF, hour = 22, minute = 30, daysOfWeek = SoundSchedule.EVERY_DAY),
            ),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Quick start templates",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            starters.forEach { (icon, title, template) ->
                TemplateChip(
                    icon = icon,
                    title = title,
                    accent = template.profile.accentColor(isDark),
                    onClick = { onPickTemplate(template) },
                )
            }
        }
    }
}

@Composable
private fun TemplateChip(
    icon: ImageVector,
    title: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ScheduleRuleCard(
    schedule: SoundSchedule,
    is24Hour: Boolean,
    isDark: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = schedule.profile.accentColor(isDark)
    val contentAlpha = if (schedule.enabled) 1f else 0.55f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("schedule_card_${schedule.id}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (schedule.enabled) accent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(contentAlpha),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (schedule.enabled) schedule.profile.solidPillColor() else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = schedule.profile.iconVector(),
                            contentDescription = schedule.profile.displayLabel,
                            tint = if (schedule.enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = schedule.formattedTime(is24Hour),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "${schedule.label} · ${schedule.profile.displayLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Switch(
                    checked = schedule.enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("schedule_switch_${schedule.id}"),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(contentAlpha),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SoundSchedule.ALL_DAYS_ORDER.forEach { day ->
                        val active = day in schedule.daysOfWeek
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = SoundSchedule.dayInitial(day),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        }
                    }
                }

                Text(
                    text = schedule.daysSummary(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
