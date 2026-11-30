package com.reelora.tv.core.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reelora.tv.core.designsystem.ProfileAvatarIcon
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraEmblem
import com.reelora.tv.core.designsystem.ReeloraFocusableSurface
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.domain.model.UserProfile

@Composable
fun TvNavigationRail(
    currentRoute: String?,
    activeProfile: UserProfile?,
    onNavigate: (TopLevelDestination) -> Unit,
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var railHasFocus by remember { mutableStateOf(false) }
    val width by animateDpAsState(
        targetValue = if (railHasFocus) ReeloraDimens.RailExpandedWidth else ReeloraDimens.RailCollapsedWidth,
        animationSpec = tween(durationMillis = 180),
        label = "rail_width"
    )

    Column(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        ReeloraColors.SurfaceRail,
                        ReeloraColors.SurfaceRail.copy(alpha = 0.96f)
                    )
                )
            )
            .border(width = 1.dp, color = ReeloraColors.BorderSubtle)
            .onFocusChanged { focusState ->
                railHasFocus = focusState.hasFocus
            }
            .padding(horizontal = 12.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // REELORA brand header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReeloraEmblem(size = 34.dp, glowAlpha = 0.35f)
            AnimatedVisibility(
                visible = railHasFocus,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(100))
            ) {
                Text(
                    text = "REELORA",
                    style = ReeloraTypography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.5.sp,
                        color = ReeloraColors.TextPrimary
                    ),
                    modifier = Modifier.padding(start = 12.dp),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Active profile pill
        if (activeProfile != null) {
            RailProfileItem(
                profile = activeProfile,
                expanded = railHasFocus,
                onClick = onSwitchProfile
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        // Main destinations
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TopLevelDestination.entries.forEach { destination ->
                val isSelected = currentRoute == destination.route
                RailNavItem(
                    icon = destination.icon(),
                    label = destination.label,
                    selected = isSelected,
                    expanded = railHasFocus,
                    onClick = { onNavigate(destination) },
                    testTag = "nav_rail_${destination.name.lowercase()}"
                )
            }
        }
    }
}

@Composable
private fun RailProfileItem(
    profile: UserProfile,
    expanded: Boolean,
    onClick: () -> Unit
) {
    ReeloraFocusableSurface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nav_rail_profile"),
        shape = ReeloraShapes.Medium,
        containerColor = ReeloraColors.SurfaceCard.copy(alpha = 0.7f),
        focusedContainerColor = ReeloraColors.SurfaceCardFocused,
        borderColor = ReeloraColors.BorderSubtle,
        focusedBorderColor = ReeloraColors.BorderFocused,
        focusedScale = 1.03f
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileAvatarIcon(
                avatarId = profile.avatarId,
                size = 34.dp,
                isFocused = isFocused
            )
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(100))
            ) {
                Column(modifier = Modifier.padding(start = 10.dp)) {
                    Text(
                        text = profile.name,
                        style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Switch Profile",
                        style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.AccentCyan),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun RailNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    ReeloraFocusableSurface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(testTag),
        shape = ReeloraShapes.Small,
        containerColor = if (selected) ReeloraColors.SurfaceCardFocused else Color.Transparent,
        focusedContainerColor = ReeloraColors.AccentViolet,
        borderColor = if (selected) ReeloraColors.AccentViolet.copy(alpha = 0.6f) else Color.Transparent,
        focusedBorderColor = ReeloraColors.AccentCyan,
        focusedScale = 1.03f
    ) { isFocused ->
        val contentColor = when {
            isFocused -> ReeloraColors.TextPrimary
            selected -> ReeloraColors.AccentVioletBright
            else -> ReeloraColors.TextSecondary
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected && !isFocused) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(22.dp)
                        .background(ReeloraColors.AccentCyan, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(100))
            ) {
                Text(
                    text = label,
                    style = ReeloraTypography.labelLarge.copy(
                        color = contentColor,
                        fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium
                    ),
                    modifier = Modifier.padding(start = 14.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun TopLevelDestination.icon(): ImageVector = when (this) {
    TopLevelDestination.HOME -> Icons.Rounded.Home
    TopLevelDestination.MOVIES -> Icons.Rounded.Movie
    TopLevelDestination.TV_SHOWS -> Icons.Rounded.LiveTv
    TopLevelDestination.SEARCH -> Icons.Rounded.Search
    TopLevelDestination.MY_LIST -> Icons.Rounded.Bookmark
    TopLevelDestination.SETTINGS -> Icons.Rounded.Settings
}
