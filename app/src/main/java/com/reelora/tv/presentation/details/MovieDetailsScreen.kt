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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
import com.reelora.tv.core.designsystem.MediaTypeBadge
import com.reelora.tv.core.designsystem.PrimaryActionButton
import com.reelora.tv.core.designsystem.RatingBadge
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.core.designsystem.SecondaryActionButton
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MovieDetails
import java.util.Locale

@Composable
fun MovieDetailsRoute(
    onPlayMovie: (MovieDetails) -> Unit,
    onOpenRecommended: (MediaItem) -> Unit,
    onBack: () -> Unit,
    viewModel: MovieDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshSavedProgress()
    }

    MovieDetailsScreen(
        uiState = uiState,
        onPlay = onPlayMovie,
        onToggleWatchlist = viewModel::toggleWatchlist,
        onOpenRecommended = onOpenRecommended,
        onRetry = viewModel::loadDetails,
        onBack = onBack
    )
}

@Composable
fun MovieDetailsScreen(
    uiState: MovieDetailsUiState,
    onPlay: (MovieDetails) -> Unit,
    onToggleWatchlist: () -> Unit,
    onOpenRecommended: (MediaItem) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReeloraColors.BackgroundDeep)
            .testTag("movie_details_screen")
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
                ErrorStateView(message = "Movie details unavailable.", onRetry = onRetry)
            }

            is UiResult.Success -> {
                val movie = result.data
                val playFocusRequester = remember { FocusRequester() }
                LaunchedEffect(movie.id) {
                    runCatching { playFocusRequester.requestFocus() }
                }

                val backdropUrl = TmdbImageUrlBuilder.backdropUrl(
                    movie.backdropPath ?: movie.posterPath,
                    TmdbImageUrlBuilder.BackdropSize.W1280
                )
                val posterUrl = TmdbImageUrlBuilder.posterUrl(movie.posterPath)

                // Ambient backdrop
                if (backdropUrl != null) {
                    AsyncImage(
                        model = backdropUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(440.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(440.dp)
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(440.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ReeloraColors.BackgroundDeep.copy(alpha = 0.94f),
                                        ReeloraColors.BackgroundDeep.copy(alpha = 0.5f),
                                        Color.Transparent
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
                    verticalArrangement = Arrangement.spacedBy(26.dp)
                ) {
                    item(key = "header") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SecondaryActionButton(
                                text = "Back",
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                onClick = onBack,
                                modifier = Modifier.testTag("details_back_button")
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(28.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                // Poster
                                Box(
                                    modifier = Modifier
                                        .width(200.dp)
                                        .height(300.dp)
                                        .clip(ReeloraShapes.Large)
                                        .background(ReeloraColors.SurfaceCard)
                                        .border(1.dp, ReeloraColors.BorderSubtle, ReeloraShapes.Large)
                                ) {
                                    if (posterUrl != null) {
                                        AsyncImage(
                                            model = posterUrl,
                                            contentDescription = movie.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                // Metadata & Actions
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MediaTypeBadge(label = "Movie")
                                        Formatters.formatRating(movie.voteAverage)?.let { RatingBadge(it) }
                                        movie.releaseDate?.let {
                                            Text(
                                                text = it,
                                                style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextSecondary)
                                            )
                                        }
                                        Formatters.formatRuntimeMinutes(movie.runtimeMinutes)?.let {
                                            Text(
                                                text = "• $it",
                                                style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextSecondary)
                                            )
                                        }
                                        movie.originalLanguage?.let { lang ->
                                            Text(
                                                text = "• ${lang.uppercase(Locale.US)}",
                                                style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.AccentCyan)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = movie.title,
                                        style = ReeloraTypography.displayLarge
                                    )

                                    movie.tagline?.let { tagline ->
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "\"$tagline\"",
                                            style = ReeloraTypography.titleMedium.copy(
                                                fontStyle = FontStyle.Italic,
                                                color = ReeloraColors.AccentVioletBright
                                            )
                                        )
                                    }

                                    if (movie.genres.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            movie.genres.take(4).forEach { genre ->
                                                GenreChip(name = genre.name)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = movie.overview,
                                        style = ReeloraTypography.bodyLarge.copy(color = ReeloraColors.TextSecondary)
                                    )

                                    if (movie.crew.isNotEmpty() || movie.productionCompanies.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        val directors = movie.crew
                                            .filter { it.job == "Director" }
                                            .joinToString(", ") { it.name }
                                        if (directors.isNotEmpty()) {
                                            Text(
                                                text = "Directed by $directors",
                                                style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextPrimary)
                                            )
                                        }
                                        if (movie.productionCompanies.isNotEmpty()) {
                                            Text(
                                                text = "Production: ${movie.productionCompanies.take(3).joinToString(" • ")}",
                                                style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.TextMuted)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))
                                    val playLabel = if (uiState.savedProgress != null) {
                                        "Resume (${Formatters.formatPlaybackTime(uiState.savedProgress.positionMs)})"
                                    } else {
                                        "Play"
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PrimaryActionButton(
                                            text = playLabel,
                                            icon = Icons.Rounded.PlayArrow,
                                            onClick = { onPlay(movie) },
                                            modifier = Modifier
                                                .focusRequester(playFocusRequester)
                                                .testTag("movie_play_button")
                                        )
                                        SecondaryActionButton(
                                            text = if (uiState.isInWatchlist) "Remove from My List" else "Add to My List",
                                            icon = if (uiState.isInWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                                            isActive = uiState.isInWatchlist,
                                            onClick = onToggleWatchlist,
                                            modifier = Modifier.testTag("movie_watchlist_button")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Note: TMDB provides movie metadata only. Playback opens REELORA's native Media3 sample MP4 stream.",
                                        style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted)
                                    )
                                }
                            }
                        }
                    }

                    if (movie.cast.isNotEmpty()) {
                        item(key = "cast") {
                            CastRowSection(cast = movie.cast)
                        }
                    }

                    if (movie.recommendations.isNotEmpty()) {
                        item(key = "recommendations") {
                            ContentRow(
                                title = "More Like This",
                                result = UiResult.Success(movie.recommendations),
                                watchlistKeys = emptySet(),
                                onItemClick = onOpenRecommended,
                                onRetry = {}
                            )
                        }
                    }
                }
            }
        }
    }
}
