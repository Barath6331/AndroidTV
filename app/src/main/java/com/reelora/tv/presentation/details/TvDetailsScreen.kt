package com.reelora.tv.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.reelora.tv.core.common.Formatters
import com.reelora.tv.core.common.TmdbImageUrlBuilder
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.core.designsystem.ContentRow
import com.reelora.tv.core.designsystem.ErrorStateView
import com.reelora.tv.core.designsystem.GenreChip
import com.reelora.tv.core.designsystem.LoadingShimmerBox
import com.reelora.tv.core.designsystem.MediaTypeBadge
import com.reelora.tv.core.designsystem.PrimaryActionButton
import com.reelora.tv.core.designsystem.RatingBadge
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraFocusableSurface
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.core.designsystem.SecondaryActionButton
import com.reelora.tv.domain.model.Episode
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.TvShowDetails
import java.util.Locale

@Composable
fun TvDetailsRoute(
    onPlayEpisode: (TvShowDetails, Episode?) -> Unit,
    onOpenRecommended: (MediaItem) -> Unit,
    onBack: () -> Unit,
    viewModel: TvDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TvDetailsScreen(
        uiState = uiState,
        onSelectSeason = viewModel::selectSeason,
        onOpenEpisodeDetails = viewModel::openEpisodeDetails,
        onDismissEpisodeDetails = viewModel::dismissEpisodeDetails,
        onPlayEpisode = onPlayEpisode,
        onToggleWatchlist = viewModel::toggleWatchlist,
        onOpenRecommended = onOpenRecommended,
        onRetry = viewModel::loadDetails,
        onBack = onBack
    )
}

@Composable
fun TvDetailsScreen(
    uiState: TvDetailsUiState,
    onSelectSeason: (Int) -> Unit,
    onOpenEpisodeDetails: (Episode) -> Unit,
    onDismissEpisodeDetails: () -> Unit,
    onPlayEpisode: (TvShowDetails, Episode?) -> Unit,
    onToggleWatchlist: () -> Unit,
    onOpenRecommended: (MediaItem) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReeloraColors.BackgroundDeep)
            .testTag("tv_details_screen")
    ) {
        when (val result = uiState.detailsResult) {
            UiResult.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ReeloraColors.AccentCyan)
                }
            }

            is UiResult.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(ReeloraDimens.OverscanHorizontal, ReeloraDimens.OverscanVertical)
                ) {
                    SecondaryActionButton(
                        text = "Back",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        onClick = onBack
                    )
                    Spacer(Modifier.weight(1f))
                    ErrorStateView(
                        message = result.error.userMessage,
                        onRetry = if (result.error.isRetryable) onRetry else null,
                        requestRetryFocus = result.error.isRetryable
                    )
                    Spacer(Modifier.weight(1f))
                }
            }

            UiResult.Empty -> {
                ErrorStateView(message = "TV show details unavailable.", onRetry = onRetry)
            }

            is UiResult.Success -> {
                val show = result.data
                val playFocusRequester = remember { FocusRequester() }
                LaunchedEffect(show.id) {
                    runCatching { playFocusRequester.requestFocus() }
                }

                val backdropUrl = TmdbImageUrlBuilder.backdropUrl(
                    show.backdropPath ?: show.posterPath,
                    TmdbImageUrlBuilder.BackdropSize.W1280
                )
                val posterUrl = TmdbImageUrlBuilder.posterUrl(show.posterPath)

                if (backdropUrl != null) {
                    AsyncImage(
                        model = backdropUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(430.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(430.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ReeloraColors.BackgroundDeep.copy(alpha = 0.45f),
                                        ReeloraColors.BackgroundDeep.copy(alpha = 0.88f),
                                        ReeloraColors.BackgroundDeep
                                    )
                                )
                            )
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = ReeloraDimens.OverscanHorizontal,
                        vertical = ReeloraDimens.OverscanVertical
                    ),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item(key = "tv_header") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SecondaryActionButton(
                                text = "Back",
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                onClick = onBack
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(28.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(194.dp)
                                        .height(290.dp)
                                        .clip(ReeloraShapes.Large)
                                        .background(ReeloraColors.SurfaceCard)
                                        .border(1.dp, ReeloraColors.BorderSubtle, ReeloraShapes.Large)
                                ) {
                                    if (posterUrl != null) {
                                        AsyncImage(
                                            model = posterUrl,
                                            contentDescription = show.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MediaTypeBadge(label = "TV Series")
                                        Formatters.formatRating(show.voteAverage)?.let { RatingBadge(it) }
                                        show.firstAirDate?.let {
                                            Text(
                                                text = it,
                                                style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextSecondary)
                                            )
                                        }
                                        Text(
                                            text = "• ${show.numberOfSeasons} Seasons • ${show.numberOfEpisodes} Episodes",
                                            style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextSecondary)
                                        )
                                        show.originalLanguage?.let { lang ->
                                            Text(
                                                text = "• ${lang.uppercase(Locale.US)}",
                                                style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.AccentCyan)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(text = show.name, style = ReeloraTypography.displayLarge)

                                    if (show.genres.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            show.genres.take(4).forEach { genre ->
                                                GenreChip(name = genre.name)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = show.overview,
                                        style = ReeloraTypography.bodyLarge.copy(color = ReeloraColors.TextSecondary)
                                    )

                                    Spacer(modifier = Modifier.height(18.dp))
                                    val firstEp = (uiState.episodesResult as? UiResult.Success)?.data?.firstOrNull()
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        PrimaryActionButton(
                                            text = "Play Sample Stream",
                                            icon = Icons.Rounded.PlayArrow,
                                            onClick = { onPlayEpisode(show, firstEp) },
                                            modifier = Modifier
                                                .focusRequester(playFocusRequester)
                                                .testTag("tv_play_button")
                                        )
                                        SecondaryActionButton(
                                            text = if (uiState.isInWatchlist) "Remove from My List" else "Add to My List",
                                            icon = if (uiState.isInWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                                            isActive = uiState.isInWatchlist,
                                            onClick = onToggleWatchlist,
                                            modifier = Modifier.testTag("tv_watchlist_button")
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Sample playback notice: TMDB provides episode metadata. Video playback uses REELORA's reference sample MP4 stream.",
                                        style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted)
                                    )
                                }
                            }
                        }
                    }

                    // Seasons selector
                    if (show.seasons.isNotEmpty()) {
                        item(key = "seasons_selector") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Seasons & Episodes",
                                    style = ReeloraTypography.headlineMedium,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    items(show.seasons, key = { it.id }) { season ->
                                        GenreChip(
                                            name = "${season.name} (${season.episodeCount})",
                                            selected = season.seasonNumber == uiState.selectedSeasonNumber,
                                            onClick = { onSelectSeason(season.seasonNumber) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Episodes list
                    when (val epResult = uiState.episodesResult) {
                        UiResult.Loading -> {
                            item(key = "episodes_loading") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    repeat(3) {
                                        LoadingShimmerBox(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(104.dp),
                                            shape = ReeloraShapes.Medium
                                        )
                                    }
                                }
                            }
                        }

                        is UiResult.Success -> {
                            items(
                                items = epResult.data,
                                key = { "ep_${it.seasonNumber}_${it.episodeNumber}_${it.id}" }
                            ) { episode ->
                                EpisodeRowCard(
                                    episode = episode,
                                    onClick = { onOpenEpisodeDetails(episode) }
                                )
                            }
                        }

                        UiResult.Empty -> {
                            item(key = "episodes_empty") {
                                Text(
                                    text = "No episodes listed for Season ${uiState.selectedSeasonNumber}.",
                                    style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextMuted)
                                )
                            }
                        }

                        is UiResult.Error -> {
                            item(key = "episodes_error") {
                                ErrorStateView(
                                    message = epResult.error.userMessage,
                                    onRetry = { onSelectSeason(uiState.selectedSeasonNumber) }
                                )
                            }
                        }
                    }

                    if (show.cast.isNotEmpty()) {
                        item(key = "tv_cast") {
                            CastRowSection(cast = show.cast)
                        }
                    }

                    if (show.recommendations.isNotEmpty()) {
                        item(key = "tv_recommendations") {
                            ContentRow(
                                title = "Similar Series",
                                result = UiResult.Success(show.recommendations),
                                watchlistKeys = emptySet(),
                                onItemClick = onOpenRecommended,
                                onRetry = {}
                            )
                        }
                    }
                }

                // Episode details overlay
                uiState.selectedEpisodeForSheet?.let { episode ->
                    EpisodeDetailsModal(
                        showName = show.name,
                        episode = episode,
                        onPlaySample = {
                            onDismissEpisodeDetails()
                            onPlayEpisode(show, episode)
                        },
                        onDismiss = onDismissEpisodeDetails
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeRowCard(
    episode: Episode,
    onClick: () -> Unit
) {
    val stillUrl = TmdbImageUrlBuilder.stillUrl(episode.stillPath)
    ReeloraFocusableSurface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("episode_card_${episode.episodeNumber}"),
        shape = ReeloraShapes.Medium,
        focusedScale = 1.02f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(176.dp)
                    .height(100.dp)
                    .clip(ReeloraShapes.Small)
                    .background(ReeloraColors.BackgroundElevated),
                contentAlignment = Alignment.Center
            ) {
                if (stillUrl != null) {
                    AsyncImage(
                        model = stillUrl,
                        contentDescription = episode.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.LiveTv,
                        contentDescription = null,
                        tint = ReeloraColors.TextMuted,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "E${episode.episodeNumber}",
                        style = ReeloraTypography.labelLarge.copy(
                            color = ReeloraColors.AccentCyan,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    episode.airDate?.let {
                        Text(
                            text = it,
                            style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted)
                        )
                    }
                    Formatters.formatRuntimeMinutes(episode.runtimeMinutes)?.let {
                        Text(
                            text = "• $it",
                            style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted)
                        )
                    }
                    Formatters.formatRating(episode.voteAverage)?.let { RatingBadge(it) }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = episode.name,
                    style = ReeloraTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = episode.overview,
                    style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EpisodeDetailsModal(
    showName: String,
    episode: Episode,
    onPlaySample: () -> Unit,
    onDismiss: () -> Unit
) {
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(episode.id) {
        runCatching { playFocus.requestFocus() }
    }
    val stillUrl = TmdbImageUrlBuilder.stillUrl(episode.stillPath, TmdbImageUrlBuilder.StillSize.ORIGINAL)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReeloraColors.ScrimDark)
            .testTag("episode_details_modal"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.66f)
                .background(ReeloraColors.BackgroundElevated, ReeloraShapes.Large)
                .border(1.5.dp, ReeloraColors.AccentViolet.copy(alpha = 0.7f), ReeloraShapes.Large)
                .padding(28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaTypeBadge(label = "$showName • S${episode.seasonNumber} E${episode.episodeNumber}")
                SecondaryActionButton(
                    text = "Close",
                    icon = Icons.Rounded.Close,
                    onClick = onDismiss
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (stillUrl != null) {
                AsyncImage(
                    model = stillUrl,
                    contentDescription = episode.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(ReeloraShapes.Medium)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(text = episode.name, style = ReeloraTypography.headlineLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                episode.airDate?.let {
                    Text(text = "Aired: $it", style = ReeloraTypography.labelMedium)
                }
                Formatters.formatRuntimeMinutes(episode.runtimeMinutes)?.let {
                    Text(text = "Runtime: $it", style = ReeloraTypography.labelMedium)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = episode.overview,
                style = ReeloraTypography.bodyLarge.copy(color = ReeloraColors.TextSecondary)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Testing Playback Notice: This button plays REELORA's reference sample MP4 stream (sample-30s.mp4) rather than a copyrighted episode broadcast.",
                style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.RatingGold)
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                PrimaryActionButton(
                    text = "Play Sample Stream",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onPlaySample,
                    modifier = Modifier.focusRequester(playFocus)
                )
                SecondaryActionButton(
                    text = "Back to Episodes",
                    onClick = onDismiss
                )
            }
        }
    }
}
