package com.reelora.tv.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.core.designsystem.ContentRow
import com.reelora.tv.core.designsystem.ContinueWatchingCard
import com.reelora.tv.core.designsystem.FeaturedHeroBanner
import com.reelora.tv.core.designsystem.GenreChip
import com.reelora.tv.core.designsystem.LoadingShimmerBox
import com.reelora.tv.core.designsystem.MissingApiKeyBanner
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.WatchProgress

@Composable
fun HomeRoute(
    onOpenDetails: (MediaItem) -> Unit,
    onWatchNow: (MediaItem) -> Unit,
    onResumeWatching: (WatchProgress) -> Unit,
    onBrowseGenre: (Genre) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onSelectHeroIndex = viewModel::selectHeroIndex,
        onWatchNow = onWatchNow,
        onMoreInfo = onOpenDetails,
        onToggleWatchlist = viewModel::toggleWatchlist,
        onResumeWatching = onResumeWatching,
        onBrowseGenre = onBrowseGenre,
        onRetrySection = viewModel::retrySection
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSelectHeroIndex: (Int) -> Unit,
    onWatchNow: (MediaItem) -> Unit,
    onMoreInfo: (MediaItem) -> Unit,
    onToggleWatchlist: (MediaItem) -> Unit,
    onResumeWatching: (WatchProgress) -> Unit,
    onBrowseGenre: (Genre) -> Unit,
    onRetrySection: (HomeSectionKey) -> Unit
) {
    val heroFocusRequester = remember { FocusRequester() }
    val heroItems = uiState.feed.heroItems

    LaunchedEffect(heroItems.isNotEmpty()) {
        if (heroItems.isNotEmpty()) {
            kotlinx.coroutines.delay(50L)
            runCatching { heroFocusRequester.requestFocus() }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            start = 32.dp,
            end = ReeloraDimens.OverscanHorizontal,
            top = ReeloraDimens.OverscanVertical,
            bottom = 48.dp
        ),
        verticalArrangement = Arrangement.spacedBy(ReeloraDimens.SectionSpacing)
    ) {
        if (!uiState.feed.isTmdbConfigured) {
            item(key = "missing_api_key_banner") {
                MissingApiKeyBanner()
            }
        }

        // Featured Hero Banner
        item(key = "hero_banner") {
            if (heroItems.isNotEmpty()) {
                FeaturedHeroBanner(
                    items = heroItems,
                    selectedIndex = uiState.feed.selectedHeroIndex,
                    genreLookup = uiState.feed.genreLookup,
                    watchlistKeys = uiState.watchlistKeys,
                    onSelectIndex = onSelectHeroIndex,
                    onWatchNow = onWatchNow,
                    onMoreInfo = onMoreInfo,
                    onToggleWatchlist = onToggleWatchlist,
                    primaryButtonFocusRequester = heroFocusRequester
                )
            } else if (uiState.feed.trendingToday is UiResult.Loading) {
                LoadingShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(352.dp),
                    shape = ReeloraShapes.Large
                )
            }
        }

        // Continue Watching (profile-specific)
        if (uiState.continueWatching.isNotEmpty()) {
            item(key = "continue_watching") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Continue Watching",
                        style = ReeloraTypography.headlineMedium,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(ReeloraDimens.CardSpacing),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("continue_watching_row")
                    ) {
                        items(
                            items = uiState.continueWatching,
                            key = { "${it.mediaType.apiValue}_${it.contentId}_${it.seasonNumber}_${it.episodeNumber}" }
                        ) { progress ->
                            ContinueWatchingCard(
                                progress = progress,
                                onResumeClick = { onResumeWatching(progress) }
                            )
                        }
                    }
                }
            }
        }

        // 1. Trending Today
        item(key = "trending_today") {
            ContentRow(
                title = "Trending Today",
                result = uiState.feed.trendingToday,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.TRENDING_TODAY) },
                rowTestTag = "row_trending_today"
            )
        }

        // 2. Trending This Week
        item(key = "trending_week") {
            ContentRow(
                title = "Trending This Week",
                result = uiState.feed.trendingWeek,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.TRENDING_WEEK) }
            )
        }

        // 3. Latest Movies
        item(key = "latest_movies") {
            ContentRow(
                title = "Latest Movies",
                result = uiState.feed.latestMovies,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.LATEST_MOVIES) }
            )
        }

        // 4. Popular Movies
        item(key = "popular_movies") {
            ContentRow(
                title = "Popular Movies",
                result = uiState.feed.popularMovies,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.POPULAR_MOVIES) }
            )
        }

        // 5. Popular TV Shows
        item(key = "popular_tv") {
            ContentRow(
                title = "Popular TV Shows",
                result = uiState.feed.popularTvShows,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.POPULAR_TV) }
            )
        }

        // 6. Ongoing TV Shows
        item(key = "ongoing_tv") {
            ContentRow(
                title = "Ongoing TV Shows",
                result = uiState.feed.ongoingTvShows,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.ONGOING_TV) }
            )
        }

        // 7. Airing Today
        item(key = "airing_today") {
            ContentRow(
                title = "Airing Today",
                result = uiState.feed.airingTodayTvShows,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.AIRING_TODAY) }
            )
        }

        // 8. Upcoming Movies
        item(key = "upcoming_movies") {
            ContentRow(
                title = "Upcoming Movies",
                result = uiState.feed.upcomingMovies,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.UPCOMING_MOVIES) }
            )
        }

        // 9. Top Rated Movies
        item(key = "top_rated_movies") {
            ContentRow(
                title = "Top Rated Movies",
                result = uiState.feed.topRatedMovies,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.TOP_RATED_MOVIES) }
            )
        }

        // 10. Top Rated TV Shows
        item(key = "top_rated_tv") {
            ContentRow(
                title = "Top Rated TV Shows",
                result = uiState.feed.topRatedTvShows,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.TOP_RATED_TV) }
            )
        }

        // 11. Browse by Genres
        if (uiState.feed.browseGenres.isNotEmpty()) {
            item(key = "browse_by_genres") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Browse by Genres",
                        style = ReeloraTypography.headlineMedium,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 6.dp),
                        modifier = Modifier.testTag("browse_genres_row")
                    ) {
                        items(uiState.feed.browseGenres, key = { it.id }) { genre ->
                            GenreChip(
                                name = genre.name,
                                onClick = { onBrowseGenre(genre) }
                            )
                        }
                    }
                }
            }
        }

        // 12. Recommended Movies
        item(key = "recommended_movies") {
            ContentRow(
                title = "Recommended Movies",
                result = uiState.feed.recommendedMovies,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.RECOMMENDED_MOVIES) }
            )
        }

        // 13. Recommended TV Shows
        item(key = "recommended_tv") {
            ContentRow(
                title = "Recommended TV Shows",
                result = uiState.feed.recommendedTvShows,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = { onRetrySection(HomeSectionKey.RECOMMENDED_TV) }
            )
        }

        // 14. My List
        item(key = "my_list_row") {
            val myListItems = remember(uiState.myList) { uiState.myList.map { it.toMediaItem() } }
            val myListResult: UiResult<List<MediaItem>> = if (myListItems.isEmpty()) {
                UiResult.Empty
            } else {
                UiResult.Success(myListItems)
            }
            ContentRow(
                title = "My List",
                result = myListResult,
                watchlistKeys = uiState.watchlistKeys,
                onItemClick = onMoreInfo,
                onRetry = {},
                rowTestTag = "row_my_list"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Catalogue metadata & artwork powered by TMDB",
                style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted)
            )
        }
    }
}
