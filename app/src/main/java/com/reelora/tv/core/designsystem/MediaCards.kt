package com.reelora.tv.core.designsystem

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.reelora.tv.core.common.Formatters
import com.reelora.tv.core.common.TmdbImageUrlBuilder
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.WatchProgress

@Composable
fun MoviePosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isInWatchlist: Boolean = false
) {
    val posterUrl = TmdbImageUrlBuilder.posterUrl(item.posterPath)
    val ratingText = Formatters.formatRating(item.voteAverage)
    val yearText = Formatters.formatYear(item.releaseDate)

    Column(
        modifier = modifier.width(ReeloraDimens.PosterCardWidth)
    ) {
        ReeloraFocusableSurface(
            onClick = onClick,
            modifier = Modifier
                .width(ReeloraDimens.PosterCardWidth)
                .height(ReeloraDimens.PosterCardHeight)
                .testTag("poster_card_${item.mediaType.apiValue}_${item.id}"),
            shape = ReeloraShapes.Medium,
            containerColor = ReeloraColors.SurfaceCard,
            focusedContainerColor = ReeloraColors.SurfaceCardFocused,
            focusedScale = 1.07f
        ) { isFocused ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (posterUrl != null) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    PosterFallbackArtwork(title = item.title)
                }

                // Bottom gradient for legibility
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ReeloraColors.ScrimDark)
                            )
                        )
                )

                // Rating badge
                if (ratingText != null) {
                    RatingBadge(
                        rating = ratingText,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }

                // Watchlist indicator
                if (isInWatchlist) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .size(26.dp)
                            .background(ReeloraColors.AccentViolet, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "In My List",
                            tint = ReeloraColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (isFocused) {
                    MediaTypeBadge(
                        label = item.mediaType.displayLabel,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            style = ReeloraTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (yearText != null) {
            Text(
                text = yearText,
                style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted),
                maxLines = 1
            )
        }
    }
}

@Composable
fun ContinueWatchingCard(
    progress: WatchProgress,
    onResumeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageUrl = TmdbImageUrlBuilder.backdropUrl(
        progress.backdropPath ?: progress.posterPath,
        TmdbImageUrlBuilder.BackdropSize.W780
    )
    val remaining = Formatters.formatRemainingDuration(progress.positionMs, progress.durationMs)
    val subtitle = buildString {
        if (progress.mediaType == MediaType.TV &&
            progress.seasonNumber != null &&
            progress.episodeNumber != null
        ) {
            append("S${progress.seasonNumber} E${progress.episodeNumber}")
            if (!progress.episodeTitle.isNullOrBlank()) {
                append(" • ${progress.episodeTitle}")
            }
        } else {
            append(progress.mediaType.displayLabel)
        }
        if (remaining != null) {
            append(" • $remaining")
        }
    }

    ReeloraFocusableSurface(
        onClick = onResumeClick,
        modifier = modifier
            .width(ReeloraDimens.LandscapeCardWidth)
            .height(ReeloraDimens.LandscapeCardHeight)
            .testTag("continue_watching_card_${progress.contentId}"),
        shape = ReeloraShapes.Medium,
        focusedScale = 1.05f
    ) { isFocused ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = progress.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                PosterFallbackArtwork(title = progress.title)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ReeloraColors.BackgroundDeep.copy(alpha = 0.4f),
                                ReeloraColors.BackgroundDeep.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            // Play icon badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(34.dp)
                    .background(
                        if (isFocused) ReeloraColors.AccentViolet else ReeloraColors.SurfaceOverlay,
                        CircleShape
                    )
                    .border(
                        1.dp,
                        if (isFocused) ReeloraColors.AccentCyan else ReeloraColors.BorderSubtle,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Resume",
                    tint = ReeloraColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Text(
                    text = progress.title,
                    style = ReeloraTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.AccentCyan),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.progressFraction.coerceIn(0.03f, 1f))
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(ReeloraColors.AccentViolet, ReeloraColors.AccentCyan)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedHeroBanner(
    items: List<MediaItem>,
    selectedIndex: Int,
    genreLookup: Map<Int, Genre>,
    watchlistKeys: Set<String>,
    onSelectIndex: (Int) -> Unit,
    onWatchNow: (MediaItem) -> Unit,
    onMoreInfo: (MediaItem) -> Unit,
    onToggleWatchlist: (MediaItem) -> Unit,
    primaryButtonFocusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    val activeItem = items.getOrNull(selectedIndex) ?: items.firstOrNull() ?: return
    val isInWatchlist = watchlistKeys.contains("${activeItem.mediaType.apiValue}:${activeItem.id}")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(352.dp)
            .clip(ReeloraShapes.Large)
            .background(ReeloraColors.BackgroundElevated)
            .border(1.dp, ReeloraColors.BorderSubtle, ReeloraShapes.Large)
            .testTag("featured_hero_banner")
    ) {
        Crossfade(
            targetState = activeItem,
            animationSpec = tween(durationMillis = 380),
            label = "hero_crossfade"
        ) { item ->
            val backdropUrl = TmdbImageUrlBuilder.backdropUrl(
                item.backdropPath ?: item.posterPath,
                TmdbImageUrlBuilder.BackdropSize.W1280
            )
            Box(modifier = Modifier.fillMaxSize()) {
                if (backdropUrl != null) {
                    AsyncImage(
                        model = backdropUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                // Cinematic horizontal + vertical scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ReeloraColors.BackgroundDeep.copy(alpha = 0.96f),
                                    ReeloraColors.BackgroundDeep.copy(alpha = 0.78f),
                                    ReeloraColors.BackgroundDeep.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ReeloraColors.BackgroundDeep.copy(alpha = 0.86f)
                                )
                            )
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.68f)
                .padding(start = 32.dp, bottom = 26.dp, top = 24.dp, end = 16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MediaTypeBadge(label = "Featured ${activeItem.mediaType.displayLabel}")
                Formatters.formatRating(activeItem.voteAverage)?.let { rating ->
                    RatingBadge(rating = rating)
                }
                Formatters.formatYear(activeItem.releaseDate)?.let { year ->
                    Text(
                        text = year,
                        style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextSecondary)
                    )
                }
                val genreNames = activeItem.genreIds
                    .mapNotNull { genreLookup[it]?.name }
                    .take(2)
                if (genreNames.isNotEmpty()) {
                    Text(
                        text = "• ${genreNames.joinToString(" / ")}",
                        style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.TextSecondary),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = activeItem.title,
                style = ReeloraTypography.displayLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (activeItem.overview.isNotBlank()) {
                Text(
                    text = activeItem.overview,
                    style = ReeloraTypography.bodyLarge.copy(color = ReeloraColors.TextSecondary),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryActionButton(
                    text = "Watch Now",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = { onWatchNow(activeItem) },
                    modifier = (if (primaryButtonFocusRequester != null) {
                        Modifier.focusRequester(primaryButtonFocusRequester)
                    } else {
                        Modifier
                    }).testTag("hero_watch_now_button")
                )
                SecondaryActionButton(
                    text = "More Info",
                    icon = Icons.Rounded.Info,
                    onClick = { onMoreInfo(activeItem) },
                    modifier = Modifier.testTag("hero_more_info_button")
                )
                SecondaryActionButton(
                    text = if (isInWatchlist) "In My List" else "Add to My List",
                    icon = if (isInWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                    isActive = isInWatchlist,
                    onClick = { onToggleWatchlist(activeItem) },
                    modifier = Modifier.testTag("hero_watchlist_button")
                )
            }
        }

        // Carousel switcher controls on bottom-right
        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 24.dp, bottom = 26.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReeloraFocusableSurface(
                    onClick = {
                        val prev = if (selectedIndex <= 0) items.lastIndex else selectedIndex - 1
                        onSelectIndex(prev)
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Previous featured",
                            tint = ReeloraColors.TextPrimary
                        )
                    }
                }

                items.forEachIndexed { idx, _ ->
                    val isSelected = idx == selectedIndex
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 22.dp else 8.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) ReeloraColors.AccentCyan else ReeloraColors.TextMuted.copy(alpha = 0.5f)
                            )
                    )
                }

                ReeloraFocusableSurface(
                    onClick = {
                        val next = (selectedIndex + 1) % items.size
                        onSelectIndex(next)
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Next featured",
                            tint = ReeloraColors.TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContentRow(
    title: String,
    result: UiResult<List<MediaItem>>,
    watchlistKeys: Set<String>,
    onItemClick: (MediaItem) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    rowTestTag: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = ReeloraTypography.headlineMedium,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        when (result) {
            UiResult.Loading -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(ReeloraDimens.CardSpacing),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(6) {
                        LoadingShimmerBox(
                            modifier = Modifier
                                .width(ReeloraDimens.PosterCardWidth)
                                .height(ReeloraDimens.PosterCardHeight),
                            shape = ReeloraShapes.Medium
                        )
                    }
                }
            }

            is UiResult.Success -> {
                LazyRow(
                    modifier = if (rowTestTag != null) Modifier.testTag(rowTestTag) else Modifier,
                    horizontalArrangement = Arrangement.spacedBy(ReeloraDimens.CardSpacing),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                ) {
                    itemsIndexed(
                        items = result.data,
                        key = { _, item -> "${item.mediaType.apiValue}_${item.id}" }
                    ) { _, item ->
                        val key = "${item.mediaType.apiValue}:${item.id}"
                        MoviePosterCard(
                            item = item,
                            isInWatchlist = watchlistKeys.contains(key),
                            onClick = { onItemClick(item) }
                        )
                    }
                }
            }

            UiResult.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ReeloraColors.SurfaceCard.copy(alpha = 0.5f), ReeloraShapes.Medium)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "No titles available in $title right now.",
                        style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextMuted)
                    )
                }
            }

            is UiResult.Error -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ReeloraColors.SurfaceCard.copy(alpha = 0.7f), ReeloraShapes.Medium)
                        .border(1.dp, ReeloraColors.ErrorRose.copy(alpha = 0.4f), ReeloraShapes.Medium)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = result.error.userMessage,
                        style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary),
                        modifier = Modifier.weight(1f)
                    )
                    if (result.error.isRetryable) {
                        Spacer(modifier = Modifier.width(12.dp))
                        SecondaryActionButton(
                            text = "Retry",
                            icon = Icons.Rounded.Refresh,
                            onClick = onRetry
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterFallbackArtwork(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        ReeloraColors.SurfaceCard,
                        Color(0xFF1D173A)
                    )
                )
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.Movie,
                contentDescription = null,
                tint = ReeloraColors.AccentVioletBright.copy(alpha = 0.7f),
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.TextSecondary),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
