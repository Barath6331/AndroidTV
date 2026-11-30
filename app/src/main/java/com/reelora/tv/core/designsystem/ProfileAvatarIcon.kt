package com.reelora.tv.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ProfileAvatarPreset(
    val id: String,
    val label: String,
    val startColor: Color,
    val endColor: Color,
    val icon: ImageVector
)

object ProfileAvatars {
    val presets: List<ProfileAvatarPreset> = listOf(
        ProfileAvatarPreset(
            id = "nebula",
            label = "Nebula",
            startColor = Color(0xFF7C3AED),
            endColor = Color(0xFF22D3EE),
            icon = Icons.Rounded.AutoAwesome
        ),
        ProfileAvatarPreset(
            id = "prism",
            label = "Prism",
            startColor = Color(0xFF0EA5E9),
            endColor = Color(0xFF6366F1),
            icon = Icons.Rounded.Diamond
        ),
        ProfileAvatarPreset(
            id = "cinema",
            label = "Director",
            startColor = Color(0xFFEC4899),
            endColor = Color(0xFF8B5CF6),
            icon = Icons.Rounded.MovieFilter
        ),
        ProfileAvatarPreset(
            id = "aurora",
            label = "Aurora",
            startColor = Color(0xFF10B981),
            endColor = Color(0xFF06B6D4),
            icon = Icons.Rounded.Explore
        ),
        ProfileAvatarPreset(
            id = "volt",
            label = "Volt",
            startColor = Color(0xFFF59E0B),
            endColor = Color(0xFFEF4444),
            icon = Icons.Rounded.Bolt
        ),
        ProfileAvatarPreset(
            id = "midnight",
            label = "Midnight",
            startColor = Color(0xFF3B82F6),
            endColor = Color(0xFF1D4ED8),
            icon = Icons.Rounded.NightlightRound
        ),
        ProfileAvatarPreset(
            id = "stage",
            label = "Stage",
            startColor = Color(0xFFA855F7),
            endColor = Color(0xFFF43F5E),
            icon = Icons.Rounded.TheaterComedy
        ),
        ProfileAvatarPreset(
            id = "studio",
            label = "Studio",
            startColor = Color(0xFF14B8A6),
            endColor = Color(0xFF3B82F6),
            icon = Icons.Rounded.LiveTv
        )
    )

    fun byId(id: String): ProfileAvatarPreset =
        presets.firstOrNull { it.id == id } ?: presets.first()
}

@Composable
fun ProfileAvatarIcon(
    avatarId: String,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    isFocused: Boolean = false
) {
    val preset = ProfileAvatars.byId(avatarId)
    val borderColor = if (isFocused) ReeloraColors.BorderFocused else Color.White.copy(alpha = 0.16f)
    val borderWidth = if (isFocused) 3.dp else 1.5.dp

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(preset.startColor, preset.endColor)
                )
            )
            .border(width = borderWidth, color = borderColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = this.size.minDimension * 0.34f
            )
        }
        Icon(
            imageVector = preset.icon,
            contentDescription = preset.label,
            tint = ReeloraColors.TextPrimary,
            modifier = Modifier.size(size * 0.46f)
        )
    }
}
