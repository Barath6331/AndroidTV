package com.reelora.tv.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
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
import com.reelora.tv.core.designsystem.PrimaryActionButton
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.core.designsystem.SecondaryActionButton
import com.reelora.tv.domain.model.MediaItem

@Composable
fun SearchRoute(
    onOpenDetails: (MediaItem) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreen(
        uiState = uiState,
        onQueryChanged = viewModel::onQueryChanged,
        onSubmitSearch = viewModel::submitSearch,
        onSelectTab = viewModel::selectTab,
        onClearSearch = viewModel::clearSearch,
        onRetry = viewModel::retry,
        onOpenDetails = onOpenDetails
    )
}

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChanged: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onSelectTab: (SearchFilterTab) -> Unit,
    onClearSearch: () -> Unit,
    onRetry: () -> Unit,
    onOpenDetails: (MediaItem) -> Unit
) {
    val searchFocusRequester = remember { FocusRequester() }
    val suggestions = remember {
        listOf("Inception", "Dune", "Breaking Bad", "Interstellar", "Stranger Things", "Oppenheimer")
    }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(50L)
        runCatching { searchFocusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 32.dp,
                end = ReeloraDimens.OverscanHorizontal,
                top = ReeloraDimens.OverscanVertical,
                bottom = 16.dp
            )
            .testTag("search_screen")
    ) {
        Text(text = "Search REELORA", style = ReeloraTypography.displayMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Find movies and TV series using your TV remote or quick suggestions",
            style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary)
        )

        if (!uiState.isTmdbConfigured) {
            Spacer(modifier = Modifier.height(12.dp))
            MissingApiKeyBanner()
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChanged,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ReeloraColors.AccentCyan
                    )
                },
                placeholder = { Text("Search movies, TV shows, franchises...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReeloraColors.AccentCyan,
                    unfocusedBorderColor = ReeloraColors.BorderSubtle,
                    focusedTextColor = ReeloraColors.TextPrimary,
                    unfocusedTextColor = ReeloraColors.TextPrimary,
                    cursorColor = ReeloraColors.AccentCyan,
                    focusedContainerColor = ReeloraColors.SurfaceCard,
                    unfocusedContainerColor = ReeloraColors.BackgroundElevated
                ),
                shape = ReeloraShapes.Medium,
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_input")
            )
            Spacer(modifier = Modifier.width(12.dp))
            PrimaryActionButton(
                text = "Search",
                icon = Icons.Rounded.Search,
                onClick = onSubmitSearch,
                modifier = Modifier
                    .focusRequester(searchFocusRequester)
                    .testTag("search_submit_button")
            )
            if (uiState.query.isNotEmpty()) {
                Spacer(modifier = Modifier.width(10.dp))
                SecondaryActionButton(
                    text = "Clear",
                    icon = Icons.Rounded.Clear,
                    onClick = onClearSearch,
                    modifier = Modifier.testTag("search_clear_button")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filter tabs + quick suggestion chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(SearchFilterTab.entries, key = { it.name }) { tab ->
                GenreChip(
                    name = tab.label,
                    selected = uiState.selectedTab == tab,
                    onClick = { onSelectTab(tab) }
                )
            }
            items(suggestions, key = { "sug_$it" }) { suggestion ->
                GenreChip(
                    name = suggestion,
                    selected = uiState.query.equals(suggestion, ignoreCase = true),
                    onClick = {
                        onQueryChanged(suggestion)
                        onSubmitSearch()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (!uiState.hasSearched && uiState.query.isBlank()) {
            EmptyStateView(
                title = "Start exploring",
                subtitle = "Enter a movie or show title above, or select one of the suggested searches.",
                icon = Icons.Rounded.Search
            )
        } else {
            when (val result = uiState.results) {
                UiResult.Loading -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = ReeloraDimens.PosterCardWidth),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(10) {
                            LoadingShimmerBox(
                                modifier = Modifier.height(ReeloraDimens.PosterCardHeight),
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
                        contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
                        modifier = Modifier.testTag("search_results_grid")
                    ) {
                        items(
                            items = result.data,
                            key = { "${it.mediaType.apiValue}_${it.id}" }
                        ) { item ->
                            MoviePosterCard(
                                item = item,
                                isInWatchlist = uiState.watchlistKeys.contains("${item.mediaType.apiValue}:${item.id}"),
                                onClick = { onOpenDetails(item) }
                            )
                        }
                    }
                }

                UiResult.Empty -> {
                    EmptyStateView(
                        title = "No results for \"${uiState.query.trim()}\"",
                        subtitle = "Check the spelling or switch between All, Movies, and TV Shows.",
                        icon = Icons.Rounded.SearchOff,
                        actionLabel = "Clear Search",
                        onAction = onClearSearch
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
}
