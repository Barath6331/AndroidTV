package com.reelora.tv.presentation

import app.cash.turbine.test
import com.reelora.tv.core.common.AppError
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.MovieDetails
import com.reelora.tv.domain.model.PagedResult
import com.reelora.tv.domain.model.TvShowDetails
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.repository.MediaRepository
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.domain.repository.UserLibraryRepository
import com.reelora.tv.presentation.home.HomeSectionKey
import com.reelora.tv.presentation.home.HomeViewModel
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
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profile = UserProfile(1L, "Barath", "nebula", 100L)
    private val sampleMovie = MediaItem(101, MediaType.MOVIE, "Interstellar", "Space", null, null, 8.7, "2014", listOf(878))
    private val sampleShow = MediaItem(202, MediaType.TV, "Severance", "Lumon", null, null, 8.8, "2022", listOf(18))

    @Test
    fun `HomeViewModel loads sections, selects hero, toggles watchlist, and retries failed section`() = runTest {
        val mediaRepo: MediaRepository = mockk(relaxed = true)
        val profileRepo: ProfileRepository = mockk(relaxed = true)
        val libraryRepo: UserLibraryRepository = mockk(relaxed = true)

        every { mediaRepo.isTmdbConfigured() } returns true
        every { profileRepo.activeProfile } returns flowOf(profile)
        every { profileRepo.activeProfileId } returns flowOf(1L)
        every { libraryRepo.observeContinueWatching(1L) } returns flowOf(emptyList())
        every { libraryRepo.observeWatchlist(1L) } returns flowOf(emptyList())

        coEvery { mediaRepo.getMovieGenres() } returns UiResult.Success(listOf(Genre(878, "Sci-Fi")))
        coEvery { mediaRepo.getTvGenres() } returns UiResult.Success(listOf(Genre(18, "Drama")))
        coEvery { mediaRepo.getTrendingDay(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleMovie, sampleShow)))
        coEvery { mediaRepo.getTrendingWeek(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleMovie)))
        coEvery { mediaRepo.getNowPlayingMovies(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleMovie)))
        coEvery { mediaRepo.getPopularMovies(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleMovie)))
        coEvery { mediaRepo.getPopularTvShows(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleShow)))
        coEvery { mediaRepo.getOnTheAirTvShows(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleShow)))
        coEvery { mediaRepo.getAiringTodayTvShows(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleShow)))
        coEvery { mediaRepo.getUpcomingMovies(any()) } returns UiResult.Error(AppError.Timeout)
        coEvery { mediaRepo.getTopRatedMovies(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleMovie)))
        coEvery { mediaRepo.getTopRatedTvShows(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleShow)))
        coEvery { mediaRepo.getMovieDetails(any()) } returns UiResult.Success(
            MovieDetails(
                id = 101,
                title = "Interstellar",
                tagline = null,
                overview = "Space",
                posterPath = null,
                backdropPath = null,
                releaseDate = "2014",
                runtimeMinutes = 169,
                voteAverage = 8.7,
                voteCount = 1000,
                originalLanguage = "en",
                genres = emptyList(),
                productionCompanies = emptyList(),
                status = "Released",
                cast = emptyList(),
                crew = emptyList(),
                recommendations = listOf(sampleMovie)
            )
        )
        coEvery { mediaRepo.getTvShowDetails(any()) } returns UiResult.Success(
            TvShowDetails(
                id = 202,
                name = "Severance",
                tagline = null,
                overview = "Lumon",
                posterPath = null,
                backdropPath = null,
                firstAirDate = "2022",
                numberOfSeasons = 2,
                numberOfEpisodes = 19,
                voteAverage = 8.8,
                voteCount = 800,
                originalLanguage = "en",
                genres = emptyList(),
                status = "Returning Series",
                seasons = emptyList(),
                cast = emptyList(),
                recommendations = listOf(sampleShow)
            )
        )

        val vm = HomeViewModel(mediaRepo, profileRepo, libraryRepo)

        vm.uiState.test {
            val loaded = expectMostRecentItem()
            assertEquals(2, loaded.feed.heroItems.size)
            assertTrue(loaded.feed.upcomingMovies is UiResult.Error)

            vm.selectHeroIndex(1)
            val heroMoved = awaitItem()
            assertEquals(1, heroMoved.feed.selectedHeroIndex)

            vm.toggleWatchlist(sampleMovie)
            coVerify { libraryRepo.toggleWatchlist(1L, sampleMovie) }

            coEvery { mediaRepo.getUpcomingMovies(any()) } returns UiResult.Success(PagedResult(1, 1, listOf(sampleMovie)))
            vm.retrySection(HomeSectionKey.UPCOMING_MOVIES)
            val retried = expectMostRecentItem()
            assertTrue(retried.feed.upcomingMovies is UiResult.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
