package com.reelora.tv.presentation.watchlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reelora.tv.core.designsystem.EmptyStateView
import com.reelora.tv.core.designsystem.GenreChip
import com.reelora.tv.core.designsystem.MoviePosterCard
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.core.designsystem.SecondaryActionButton
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.WatchlistItem

@Composable
fun WatchlistRoute(
    onOpenDetails: (MediaItem) -> Unit,
    onExploreHome: () -> Unit,
    viewModel: WatchlistViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WatchlistScreen(
        uiState = uiState,
        onSelectFilter = viewModel::selectFilter,
        onOpenDetails = onOpenDetails,
        onRemoveItem = viewModel::removeFromWatchlist,
        onExploreHome = onExploreHome
    )
}

@Composable
fun WatchlistScreen(
    uiState: WatchlistUiState,
    onSelectFilter: (WatchlistFilter) -> Unit,
    onOpenDetails: (MediaItem) -> Unit,
    onRemoveItem: (WatchlistItem) -> Unit,
    onExploreHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 32.dp,
                end = ReeloraDimens.OverscanHorizontal,
                top = ReeloraDimens.OverscanVertical,
                bottom = 16.dp
            )
            .testTag("watchlist_screen")
    ) {
        Text(text = "My List", style = ReeloraTypography.displayMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = uiState.activeProfile?.let {
                "Saved movies and TV shows for ${it.name} (${uiState.allItems.size} items)"
            } ?: "Profile watchlist",
            style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WatchlistFilter.entries.forEach { filter ->
                GenreChip(
                    name = filter.label,
                    selected = uiState.selectedFilter == filter,
                    onClick = { onSelectFilter(filter) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (uiState.filteredItems.isEmpty()) {
            Spacer(modifier = Modifier.weight(0.5f))
            EmptyStateView(
                title = if (uiState.allItems.isEmpty()) "Your watchlist is empty" else "No items in this category",
                subtitle = "Add movies or TV series from Home, Discovery, or Details to keep them handy here.",
                icon = Icons.Rounded.BookmarkBorder,
                actionLabel = if (uiState.allItems.isEmpty()) "Browse Home" else "Show All",
                onAction = {
                    if (uiState.allItems.isEmpty()) onExploreHome() else onSelectFilter(WatchlistFilter.ALL)
                }
            )
            Spacer(modifier = Modifier.weight(1f))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = ReeloraDimens.PosterCardWidth),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
                modifier = Modifier.testTag("watchlist_grid")
            ) {
                items(
                    items = uiState.filteredItems,
                    key = { "${it.profileId}_${it.mediaType.apiValue}_${it.contentId}" }
                ) { entry ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MoviePosterCard(
                            item = entry.toMediaItem(),
                            isInWatchlist = true,
                            onClick = { onOpenDetails(entry.toMediaItem()) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SecondaryActionButton(
                            text = "Remove",
                            icon = Icons.Rounded.DeleteOutline,
                            onClick = { onRemoveItem(entry) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("remove_watchlist_${entry.contentId}")
                        )
                    }
                }
            }
        }
    }
}
