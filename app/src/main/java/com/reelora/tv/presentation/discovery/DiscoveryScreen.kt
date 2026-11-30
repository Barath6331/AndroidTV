package com.reelora.tv.presentation.discovery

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.core.designsystem.EmptyStateView
import com.reelora.tv.core.designsystem.ErrorStateView
import com.reelora.tv.core.designsystem.GenreChip
import com.reelora.tv.core.designsystem.LoadingShimmerBox
import com.reelora.tv.core.designsystem.MissingApiKeyBanner
import com.reelora.tv.core.designsystem.MoviePosterCard
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.core.designsystem.SecondaryActionButton
import com.reelora.tv.domain.model.DiscoverCategory
import com.reelora.tv.domain.model.DiscoverSortOption
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType

@Composable
fun DiscoveryRoute(
    mediaType: MediaType,
    initialGenreId: Int? = null,
    onOpenDetails: (MediaItem) -> Unit,
    viewModel: DiscoveryViewModel = hiltViewModel()
) {
    LaunchedEffect(mediaType, initialGenreId) {
        viewModel.initialize(mediaType, initialGenreId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DiscoveryScreen(
        uiState = uiState,
        onSelectCategory = viewModel::selectCategory,
        onSelectGenre = viewModel::selectGenre,
        onSelectSort = viewModel::selectSort,
        onOpenDetails = onOpenDetails,
        onLoadMore = viewModel::loadNextPage,
        onRetry = viewModel::retry
    )
}

@Composable
fun DiscoveryScreen(
    uiState: DiscoveryUiState,
    onSelectCategory: (DiscoverCategory) -> Unit,
    onSelectGenre: (Int?) -> Unit,
    onSelectSort: (DiscoverSortOption) -> Unit,
    onOpenDetails: (MediaItem) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    val heading = if (uiState.mediaType == MediaType.MOVIE) "Discover Movies" else "Discover TV Shows"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 32.dp,
                end = ReeloraDimens.OverscanHorizontal,
                top = ReeloraDimens.OverscanVertical,
                bottom = 16.dp
            )
            .testTag("discovery_screen_${uiState.mediaType.apiValue}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = heading, style = ReeloraTypography.displayMedium)
                Text(
                    text = "Browse by category, genre, and sort order with D-pad navigation",
                    style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary)
                )
            }
        }

        if (!uiState.isTmdbConfigured) {
            Spacer(modifier = Modifier.height(14.dp))
            MissingApiKeyBanner()
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Category pills + Sort pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(DiscoverCategory.entries, key = { it.name }) { category ->
                GenreChip(
                    name = category.label,
                    selected = uiState.selectedCategory == category,
                    onClick = { onSelectCategory(category) }
                )
            }
            items(DiscoverSortOption.entries, key = { it.name }) { sort ->
                GenreChip(
                    name = "Sort: ${sort.label}",
                    selected = uiState.selectedSort == sort,
                    onClick = { onSelectSort(sort) }
                )
            }
        }

        // Genre filter bar
        if (uiState.genres.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                item(key = "all_genres") {
                    GenreChip(
                        name = "All Genres",
                        selected = uiState.selectedGenreId == null,
                        onClick = { onSelectGenre(null) }
                    )
                }
                items(uiState.genres, key = { it.id }) { genre ->
                    GenreChip(
                        name = genre.name,
                        selected = uiState.selectedGenreId == genre.id,
                        onClick = { onSelectGenre(genre.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val result = uiState.itemsResult) {
            UiResult.Loading -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = ReeloraDimens.PosterCardWidth),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(12) {
                        LoadingShimmerBox(
                            modifier = Modifier
                                .height(ReeloraDimens.PosterCardHeight),
                            shape = ReeloraShapes.Medium
                        )
                    }
                }
            }

            is UiResult.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = ReeloraDimens.PosterCardWidth),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp)
                ) {
                    itemsIndexed(
                        items = result.data,
                        key = { _, item -> "${item.mediaType.apiValue}_${item.id}" }
                    ) { index, item ->
                        if (index >= result.data.size - 5 && uiState.hasMorePages && !uiState.isLoadingMore) {
                            LaunchedEffect(result.data.size) {
                                onLoadMore()
                            }
                        }
                        MoviePosterCard(
                            item = item,
                            isInWatchlist = uiState.watchlistKeys.contains("${item.mediaType.apiValue}:${item.id}"),
                            onClick = { onOpenDetails(item) }
                        )
                    }

                    if (uiState.hasMorePages) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "load_more_footer") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isLoadingMore) {
                                    CircularProgressIndicator(color = ReeloraColors.AccentCyan)
                                } else {
                                    SecondaryActionButton(
                                        text = "Load More (${uiState.currentPage}/${uiState.totalPages})",
                                        icon = Icons.Rounded.Add,
                                        onClick = onLoadMore
                                    )
                                }
                            }
                        }
                    }
                }
            }

            UiResult.Empty -> {
                EmptyStateView(
                    title = "No matching titles",
                    subtitle = "Try another genre, category, or sort filter.",
                    icon = Icons.Rounded.Movie,
                    actionLabel = "Reset Filters",
                    onAction = {
                        onSelectGenre(null)
                        onSelectCategory(DiscoverCategory.POPULAR)
                        onSelectSort(DiscoverSortOption.POPULARITY_DESC)
                    }
                )
            }

            is UiResult.Error -> {
                ErrorStateView(
                    message = result.error.userMessage,
                    onRetry = if (result.error.isRetryable) onRetry else null,
                    requestRetryFocus = result.error.isRetryable
                )
            }
        }
    }
}
