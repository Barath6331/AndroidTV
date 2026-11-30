package com.reelora.tv

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.core.database.ReeloraDatabase
import com.reelora.tv.core.designsystem.ReeloraTheme
import com.reelora.tv.data.local.entity.ProfileEntity
import com.reelora.tv.data.local.entity.WatchlistEntity
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.MovieDetails
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.model.WatchlistItem
import com.reelora.tv.presentation.details.MovieDetailsScreen
import com.reelora.tv.presentation.details.MovieDetailsUiState
import com.reelora.tv.presentation.home.HomeFeedState
import com.reelora.tv.presentation.home.HomeScreen
import com.reelora.tv.presentation.home.HomeUiState
import com.reelora.tv.presentation.profile.ProfileEditorState
import com.reelora.tv.presentation.profile.ProfileSelectionScreen
import com.reelora.tv.presentation.profile.ProfileSelectionUiState
import com.reelora.tv.presentation.search.SearchScreen
import com.reelora.tv.presentation.search.SearchUiState
import com.reelora.tv.presentation.splash.SplashScreen
import com.reelora.tv.presentation.watchlist.WatchlistScreen
import com.reelora.tv.presentation.watchlist.WatchlistUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ReeloraComposeAndDbInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun splashScreen_rendersBrandAndTriggersCompletion() {
        var completed = false
        composeRule.setContent {
            ReeloraTheme {
                SplashScreen(
                    onFinished = { completed = true },
                    splashDurationMs = 200L
                )
            }
        }

        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeRule.onNodeWithText("REELORA").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 2_000L) { completed }
        assertTrue(completed)
    }

    @Test
    fun profileSelection_createAndSelectProfile_dpadFriendly() {
        var openedEditor = false
        var selected: UserProfile? = null
        val profile = UserProfile(1L, "Cinema Fan", "nebula", 1000L)

        composeRule.setContent {
            ReeloraTheme {
                ProfileSelectionScreen(
                    uiState = ProfileSelectionUiState(
                        profiles = listOf(profile),
                        isLoading = false,
                        editor = ProfileEditorState(isVisible = false)
                    ),
                    onSelectProfile = { selected = it },
                    onToggleManageMode = {},
                    onOpenCreateProfile = { openedEditor = true },
                    onOpenEditProfile = {},
                    onRequestDeleteProfile = {},
                    onConfirmDeleteProfile = {},
                    onCancelDeleteProfile = {},
                    onEditorNameChanged = {},
                    onEditorAvatarSelected = {},
                    onEditorPreferCaptionsChanged = {},
                    onEditorAutoplayNextChanged = {},
                    onSaveEditorProfile = {},
                    onCloseEditor = {}
                )
            }
        }

        composeRule.onNodeWithTag("profile_selection_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Cinema Fan").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 2_000L) {
            runCatching {
                composeRule.onNodeWithTag("profile_card_1").assertIsFocused()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("profile_card_1").performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        assertEquals(profile, selected)

        composeRule.onNodeWithTag("add_profile_button").performClick()
        assertTrue(openedEditor)
    }

    @Test
    fun homeScreen_displaysHeroBannerAndRows() {
        val sample = MediaItem(27205, MediaType.MOVIE, "Inception", "Dream heist", null, null, 8.4, "2010", listOf(28))
        var watchClicked = false

        composeRule.setContent {
            ReeloraTheme {
                HomeScreen(
                    uiState = HomeUiState(
                        activeProfile = UserProfile(1L, "Alex", "nebula", 1L),
                        feed = HomeFeedState(
                            isTmdbConfigured = true,
                            genreLookup = mapOf(28 to Genre(28, "Action")),
                            trendingToday = UiResult.Success(listOf(sample)),
                            popularMovies = UiResult.Success(listOf(sample))
                        )
                    ),
                    onSelectHeroIndex = {},
                    onWatchNow = { watchClicked = true },
                    onMoreInfo = {},
                    onToggleWatchlist = {},
                    onResumeWatching = {},
                    onBrowseGenre = {},
                    onRetrySection = {}
                )
            }
        }

        composeRule.onNodeWithTag("featured_hero_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_watch_now_button").performClick()
        assertTrue(watchClicked)
    }

    @Test
    fun searchScreen_acceptsQueryAndDisplaysResults() {
        var latestQuery = ""
        val resultItem = MediaItem(438631, MediaType.MOVIE, "Dune", "Arrakis", null, null, 8.0, "2021")

        composeRule.setContent {
            ReeloraTheme {
                SearchScreen(
                    uiState = SearchUiState(
                        query = "Dune",
                        hasSearched = true,
                        results = UiResult.Success(listOf(resultItem))
                    ),
                    onQueryChanged = { latestQuery = it },
                    onSubmitSearch = {},
                    onSelectTab = {},
                    onClearSearch = {},
                    onRetry = {},
                    onOpenDetails = {}
                )
            }
        }

        composeRule.onNodeWithTag("search_input").performTextInput(" Part Two")
        assertTrue(latestQuery.contains("Part Two"))
        composeRule.onNodeWithTag("search_results_grid").assertIsDisplayed()
    }

    @Test
    fun movieDetails_and_watchlist_buttonsWork() {
        var playCalled = false
        var watchlistToggled = false
        val details = MovieDetails(
            id = 550,
            title = "Fight Club",
            tagline = "Mischief. Mayhem. Soap.",
            overview = "An insomniac office worker forms an underground club.",
            posterPath = null,
            backdropPath = null,
            releaseDate = "1999-10-15",
            runtimeMinutes = 139,
            voteAverage = 8.4,
            voteCount = 28000,
            originalLanguage = "en",
            genres = listOf(Genre(18, "Drama")),
            productionCompanies = emptyList(),
            status = "Released",
            cast = emptyList(),
            crew = emptyList(),
            recommendations = emptyList()
        )

        composeRule.setContent {
            ReeloraTheme {
                MovieDetailsScreen(
                    uiState = MovieDetailsUiState(
                        movieId = 550,
                        detailsResult = UiResult.Success(details),
                        isInWatchlist = false
                    ),
                    onPlay = { playCalled = true },
                    onToggleWatchlist = { watchlistToggled = true },
                    onOpenRecommended = {},
                    onRetry = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("movie_play_button").performClick()
        composeRule.onNodeWithTag("movie_watchlist_button").performClick()
        assertTrue(playCalled)
        assertTrue(watchlistToggled)
    }

    @Test
    fun watchlistScreen_rendersSavedItemAndRemoveButton() {
        var removed = false
        val entry = WatchlistItem(1L, 550, MediaType.MOVIE, "Fight Club", null, null, 8.4, "1999", 1L)

        composeRule.setContent {
            ReeloraTheme {
                WatchlistScreen(
                    uiState = WatchlistUiState(
                        activeProfile = UserProfile(1L, "Alex", "nebula", 1L),
                        allItems = listOf(entry),
                        filteredItems = listOf(entry)
                    ),
                    onSelectFilter = {},
                    onOpenDetails = {},
                    onRemoveItem = { removed = true },
                    onExploreHome = {}
                )
            }
        }

        composeRule.onNodeWithTag("watchlist_grid").assertIsDisplayed()
        composeRule.onNodeWithTag("remove_watchlist_550").performClick()
        assertTrue(removed)
    }

    @Test
    fun roomInMemoryDatabase_instrumentedVerification() = runTest {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ReeloraDatabase::class.java
        ).allowMainThreadQueries().build()

        try {
            val profileId = db.profileDao().insertProfile(
                ProfileEntity(name = "TV User", avatarId = "nebula", createdAt = 1L)
            )
            db.watchlistDao().insertWatchlistItem(
                WatchlistEntity(
                    profileId = profileId,
                    contentId = 999,
                    mediaType = "tv",
                    title = "Andor",
                    posterPath = null,
                    backdropPath = null,
                    voteAverage = 8.4,
                    releaseDate = "2022",
                    addedAt = 1L
                )
            )
            val saved = db.watchlistDao().observeWatchlist(profileId).first()
            assertEquals(1, saved.size)
            assertEquals("Andor", saved.first().title)
        } finally {
            db.close()
        }
    }
}
