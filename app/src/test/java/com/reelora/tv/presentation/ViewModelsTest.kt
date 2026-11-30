package com.reelora.tv.presentation

import app.cash.turbine.test
import com.reelora.tv.core.common.AppError
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.PagedResult
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.model.WatchlistItem
import com.reelora.tv.domain.repository.MediaRepository
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.domain.repository.UserLibraryRepository
import com.reelora.tv.presentation.profile.ProfileNavigationEvent
import com.reelora.tv.presentation.profile.ProfileViewModel
import com.reelora.tv.presentation.search.SearchFilterTab
import com.reelora.tv.presentation.search.SearchViewModel
import com.reelora.tv.presentation.watchlist.WatchlistFilter
import com.reelora.tv.presentation.watchlist.WatchlistViewModel
import com.reelora.tv.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profile = UserProfile(1L, "Cinema Fan", "nebula", 1000L)

    @Test
    fun `ProfileViewModel validates editor and emits NavigateToHome on select`() = runTest {
        val profileRepo: ProfileRepository = mockk(relaxed = true)
        every { profileRepo.profiles } returns flowOf(listOf(profile))
        val vm = ProfileViewModel(profileRepo)

        vm.uiState.test {
            val initial = expectMostRecentItem()
            assertEquals(1, initial.profiles.size)

            vm.openCreateProfile()
            val withEditor = awaitItem()
            assertTrue(withEditor.editor.isVisible)

            vm.saveEditorProfile() // blank name -> validationError
            val withError = awaitItem()
            assertTrue(withError.editor.validationError != null)
            cancelAndIgnoreRemainingEvents()
        }

        vm.events.test {
            vm.selectProfile(profile)
            assertEquals(ProfileNavigationEvent.NavigateToHome, awaitItem())
            coVerify { profileRepo.selectActiveProfile(1L) }
        }
    }

    @Test
    fun `SearchViewModel filters by tab and handles error and clear`() = runTest {
        val mediaRepo: MediaRepository = mockk(relaxed = true)
        val profileRepo: ProfileRepository = mockk(relaxed = true)
        val libraryRepo: UserLibraryRepository = mockk(relaxed = true)

        every { mediaRepo.isTmdbConfigured() } returns true
        every { profileRepo.activeProfileId } returns flowOf(1L)
        every { libraryRepo.observeWatchlist(1L) } returns flowOf(emptyList())

        val sampleMovie = MediaItem(1, MediaType.MOVIE, "Dune", "", null, null, 8.2, "2021")
        coEvery { mediaRepo.searchMulti("Dune", 1) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleMovie)))
        coEvery { mediaRepo.searchMovies("Dune", 1) } returns UiResult.Error(AppError.Timeout)

        val vm = SearchViewModel(mediaRepo, profileRepo, libraryRepo)

        vm.uiState.test {
            awaitItem() // initial
            vm.onQueryChanged("Dune")
            vm.submitSearch()

            val successState = expectMostRecentItem()
            assertTrue(successState.results is UiResult.Success)
            assertEquals("Dune", (successState.results as UiResult.Success).data.first().title)

            vm.selectTab(SearchFilterTab.MOVIES)
            val errorState = expectMostRecentItem()
            assertEquals(UiResult.Error(AppError.Timeout), errorState.results)

            vm.clearSearch()
            val cleared = expectMostRecentItem()
            assertEquals("", cleared.query)
            assertEquals(UiResult.Empty, cleared.results)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `WatchlistViewModel filters movies and tv shows per profile`() = runTest {
        val profileRepo: ProfileRepository = mockk(relaxed = true)
        val libraryRepo: UserLibraryRepository = mockk(relaxed = true)

        every { profileRepo.activeProfile } returns flowOf(profile)
        every { profileRepo.activeProfileId } returns flowOf(1L)
        every { libraryRepo.observeWatchlist(1L) } returns flowOf(
            listOf(
                WatchlistItem(1L, 10, MediaType.MOVIE, "Movie A", null, null, 8.0, "2023", 1L),
                WatchlistItem(1L, 20, MediaType.TV, "Show B", null, null, 8.5, "2024", 2L)
            )
        )

        val vm = WatchlistViewModel(profileRepo, libraryRepo)
        vm.uiState.test {
            val all = expectMostRecentItem()
            assertEquals(2, all.filteredItems.size)

            vm.selectFilter(WatchlistFilter.TV_SHOWS)
            val onlyTv = expectMostRecentItem()
            assertEquals(1, onlyTv.filteredItems.size)
            assertEquals("Show B", onlyTv.filteredItems.first().title)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
