package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.audio.SoundProfile

fun SoundProfile.iconVector(): ImageVector = when (this) {
    SoundProfile.LOUD -> Icons.AutoMirrored.Rounded.VolumeUp
    SoundProfile.MID -> Icons.AutoMirrored.Rounded.VolumeDown
    SoundProfile.SOFT -> Icons.AutoMirrored.Rounded.VolumeMute
    SoundProfile.VIBRATE -> Icons.Rounded.Vibration
    SoundProfile.OFF -> Icons.AutoMirrored.Rounded.VolumeOff
}
