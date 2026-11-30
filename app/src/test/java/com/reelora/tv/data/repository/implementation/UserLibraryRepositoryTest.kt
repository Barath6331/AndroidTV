package com.reelora.tv.data.repository.implementation

import com.reelora.tv.data.local.dao.RecentActivityDao
import com.reelora.tv.data.local.dao.WatchProgressDao
import com.reelora.tv.data.local.dao.WatchlistDao
import com.reelora.tv.data.local.entity.WatchProgressEntity
import com.reelora.tv.data.local.entity.WatchlistEntity
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.WatchProgress
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserLibraryRepositoryTest {

    private val watchlistDao: WatchlistDao = mockk(relaxed = true)
    private val watchProgressDao: WatchProgressDao = mockk(relaxed = true)
    private val recentActivityDao: RecentActivityDao = mockk(relaxed = true)
    private val dispatcher = StandardTestDispatcher()

    private fun createRepo() =
        UserLibraryRepositoryImpl(watchlistDao, watchProgressDao, recentActivityDao, dispatcher)

    @Test
    fun `toggleWatchlist adds when absent and removes when present`() = runTest(dispatcher) {
        val repo = createRepo()
        val media = MediaItem(
            id = 550,
            mediaType = MediaType.MOVIE,
            title = "Fight Club",
            overview = "",
            posterPath = "/fc.jpg",
            backdropPath = null,
            voteAverage = 8.4,
            releaseDate = "1999-10-15"
        )

        coEvery { watchlistDao.getWatchlistItem(1L, 550, "movie") } returns null
        val added = repo.toggleWatchlist(1L, media)
        assertTrue(added)
        coVerify { watchlistDao.insertWatchlistItem(match { it.profileId == 1L && it.contentId == 550 }) }

        coEvery { watchlistDao.getWatchlistItem(1L, 550, "movie") } returns WatchlistEntity(
            id = 10L,
            profileId = 1L,
            contentId = 550,
            mediaType = "movie",
            title = "Fight Club",
            posterPath = "/fc.jpg",
            backdropPath = null,
            voteAverage = 8.4,
            releaseDate = "1999-10-15",
            addedAt = 1L
        )
        val removed = repo.toggleWatchlist(1L, media)
        assertFalse(removed)
        coVerify { watchlistDao.deleteWatchlistItem(1L, 550, "movie") }
    }

    @Test
    fun `saveWatchProgress marks near-end playback as completed and resets position`() = runTest(dispatcher) {
        val repo = createRepo()
        val captured = slot<WatchProgressEntity>()
        coEvery { watchProgressDao.upsertProgress(capture(captured)) } returns Unit

        repo.saveWatchProgress(
            WatchProgress(
                profileId = 2L,
                contentId = 100,
                mediaType = MediaType.MOVIE,
                title = "Sample",
                posterPath = null,
                backdropPath = null,
                positionMs = 29_000L,
                durationMs = 30_000L,
                isCompleted = false,
                lastWatchedAt = 1234L
            )
        )

        assertTrue(captured.captured.isCompleted)
        assertEquals(0L, captured.captured.positionMs)
        assertEquals("movie:100", captured.captured.contentKey)
    }
}
