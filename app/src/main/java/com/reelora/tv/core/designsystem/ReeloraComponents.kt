package com.reelora.tv.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface as TvSurface

/**
 * Shared D-pad focusable container built on Compose for TV [TvSurface] for reliable
 * DPAD_CENTER, Enter, and pointer/click handling across Android TV and touch devices.
 */
@Composable
fun ReeloraFocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = ReeloraShapes.Medium,
    containerColor: Color = ReeloraColors.SurfaceCard,
    focusedContainerColor: Color = ReeloraColors.SurfaceCardFocused,
    borderColor: Color = ReeloraColors.BorderSubtle,
    focusedBorderColor: Color = ReeloraColors.BorderFocused,
    focusedScale: Float = 1.05f,
    enabled: Boolean = true,
    onFocusChangedCallback: ((Boolean) -> Unit)? = null,
    content: @Composable (isFocused: Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    LaunchedEffect(isFocused) {
        onFocusChangedCallback?.invoke(isFocused)
    }

    TvSurface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        interactionSource = interactionSource,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            contentColor = ReeloraColors.TextPrimary,
            focusedContainerColor = focusedContainerColor,
            focusedContentColor = ReeloraColors.TextPrimary,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = ReeloraColors.TextMuted
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = focusedScale),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, borderColor),
                shape = shape
            ),
            focusedBorder = Border(
                border = BorderStroke(ReeloraDimens.FocusBorderWidth, focusedBorderColor),
                shape = shape
            )
        )
    ) {
        content(isFocused)
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    ReeloraFocusableSurface(
        onClick = onClick,
        modifier = modifier,
        shape = ReeloraShapes.Pill,
        containerColor = ReeloraColors.AccentViolet,
        focusedContainerColor = ReeloraColors.AccentVioletBright,
        borderColor = Color.Transparent,
        focusedBorderColor = ReeloraColors.AccentCyan,
        focusedScale = 1.06f,
        enabled = enabled
    ) { isFocused ->
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isFocused) ReeloraColors.BackgroundDeep else ReeloraColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = ReeloraTypography.labelLarge.copy(
                    color = if (isFocused) ReeloraColors.BackgroundDeep else ReeloraColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isActive: Boolean = false,
    enabled: Boolean = true
) {
    ReeloraFocusableSurface(
        onClick = onClick,
        modifier = modifier,
        shape = ReeloraShapes.Pill,
        containerColor = if (isActive) ReeloraColors.AccentCyanSoft else ReeloraColors.SurfaceCard,
        focusedContainerColor = ReeloraColors.SurfaceCardFocused,
        borderColor = if (isActive) ReeloraColors.AccentCyan else ReeloraColors.BorderSubtle,
        focusedBorderColor = ReeloraColors.AccentCyan,
        focusedScale = 1.05f,
        enabled = enabled
    ) { isFocused ->
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = when {
                        isFocused -> ReeloraColors.AccentCyan
                        isActive -> ReeloraColors.AccentCyan
                        else -> ReeloraColors.TextPrimary
                    },
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = ReeloraTypography.labelLarge.copy(
                    color = if (isFocused) ReeloraColors.TextPrimary else ReeloraColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RatingBadge(
    rating: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(ReeloraColors.SurfaceOverlay, ReeloraShapes.ExtraSmall)
            .border(1.dp, ReeloraColors.BorderSubtle, ReeloraShapes.ExtraSmall)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = "Rating",
            tint = ReeloraColors.RatingGold,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = rating,
            style = ReeloraTypography.labelMedium.copy(
                color = ReeloraColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun MediaTypeBadge(
    label: String,
    modifier: Modifier = Modifier,
    accentColor: Color = ReeloraColors.AccentCyan
) {
    Box(
        modifier = modifier
            .background(accentColor.copy(alpha = 0.16f), ReeloraShapes.ExtraSmall)
            .border(1.dp, accentColor.copy(alpha = 0.5f), ReeloraShapes.ExtraSmall)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = ReeloraTypography.labelSmall.copy(
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun GenreChip(
    name: String,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onClick == null) {
        Box(
            modifier = modifier
                .background(ReeloraColors.SurfaceCard, ReeloraShapes.Pill)
                .border(1.dp, ReeloraColors.BorderSubtle, ReeloraShapes.Pill)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = name,
                style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.TextSecondary),
                maxLines = 1
            )
        }
    } else {
        ReeloraFocusableSurface(
            onClick = onClick,
            modifier = modifier,
            shape = ReeloraShapes.Pill,
            containerColor = if (selected) ReeloraColors.AccentViolet else ReeloraColors.SurfaceCard,
            focusedContainerColor = if (selected) ReeloraColors.AccentVioletBright else ReeloraColors.SurfaceCardFocused,
            borderColor = if (selected) ReeloraColors.AccentVioletBright else ReeloraColors.BorderSubtle,
            focusedBorderColor = ReeloraColors.AccentCyan,
            focusedScale = 1.05f
        ) { isFocused ->
            Text(
                text = name,
                style = ReeloraTypography.labelMedium.copy(
                    color = when {
                        selected && isFocused -> ReeloraColors.BackgroundDeep
                        selected -> ReeloraColors.TextPrimary
                        isFocused -> ReeloraColors.TextPrimary
                        else -> ReeloraColors.TextSecondary
                    },
                    fontWeight = if (selected || isFocused) FontWeight.SemiBold else FontWeight.Medium
                ),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                maxLines = 1
            )
        }
    }
}

@Composable
fun LoadingShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = ReeloraShapes.Medium
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            ReeloraColors.SurfaceCard,
            ReeloraColors.SurfaceCardFocused,
            ReeloraColors.SurfaceCard
        ),
        start = Offset(translateAnim, 0f),
        end = Offset(translateAnim + 320f, 160f)
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    requestRetryFocus: Boolean = false
) {
    val retryFocusRequester = remember { FocusRequester() }
    LaunchedEffect(requestRetryFocus, onRetry) {
        if (requestRetryFocus && onRetry != null) {
            retryFocusRequester.requestFocus()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = ReeloraColors.ErrorRose,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Something went wrong",
            style = ReeloraTypography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = ReeloraTypography.bodyLarge,
            color = ReeloraColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.7f)
        )
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(20.dp))
            PrimaryActionButton(
                text = "Retry",
                icon = Icons.Rounded.Refresh,
                onClick = onRetry,
                modifier = Modifier
                    .focusRequester(retryFocusRequester)
                    .testTag("error_retry_button")
            )
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ReeloraColors.AccentVioletBright,
            modifier = Modifier.size(52.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = ReeloraTypography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = ReeloraTypography.bodyLarge,
            color = ReeloraColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.68f)
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            PrimaryActionButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun MissingApiKeyBanner(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ReeloraColors.ErrorRose.copy(alpha = 0.14f), ReeloraShapes.Medium)
            .border(1.dp, ReeloraColors.ErrorRose.copy(alpha = 0.5f), ReeloraShapes.Medium)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = ReeloraColors.RatingGold,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "TMDB API Key Required",
                style = ReeloraTypography.titleMedium.copy(
                    color = ReeloraColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Add TMDB_API_KEY=your_api_key to local.properties and rebuild to load live movie and TV metadata.",
                style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary)
            )
        }
    }
}
