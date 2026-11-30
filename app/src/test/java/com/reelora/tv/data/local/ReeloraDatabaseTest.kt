package com.reelora.tv.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.reelora.tv.core.database.ReeloraDatabase
import com.reelora.tv.data.local.dao.ProfileDao
import com.reelora.tv.data.local.dao.WatchProgressDao
import com.reelora.tv.data.local.dao.WatchlistDao
import com.reelora.tv.data.local.entity.ProfileEntity
import com.reelora.tv.data.local.entity.WatchProgressEntity
import com.reelora.tv.data.local.entity.WatchlistEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ReeloraDatabaseTest {

    private lateinit var database: ReeloraDatabase
    private lateinit var profileDao: ProfileDao
    private lateinit var watchlistDao: WatchlistDao
    private lateinit var progressDao: WatchProgressDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ReeloraDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        profileDao = database.profileDao()
        watchlistDao = database.watchlistDao()
        progressDao = database.watchProgressDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `profile creation, update, and cascade deletion work consistently`() = runTest {
        val id1 = profileDao.insertProfile(ProfileEntity(name = "Alex", avatarId = "nebula", createdAt = 100L))
        val id2 = profileDao.insertProfile(ProfileEntity(name = "Guest", avatarId = "volt", createdAt = 200L))

        val loaded = profileDao.getProfileById(id1)!!
        assertEquals("Alex", loaded.name)

        profileDao.updateProfile(loaded.copy(name = "Alex Updated"))
        assertEquals("Alex Updated", profileDao.getProfileById(id1)?.name)

        watchlistDao.insertWatchlistItem(
            WatchlistEntity(
                profileId = id1,
                contentId = 550,
                mediaType = "movie",
                title = "Fight Club",
                posterPath = null,
                backdropPath = null,
                voteAverage = 8.4,
                releaseDate = "1999",
                addedAt = 10L
            )
        )
        watchlistDao.insertWatchlistItem(
            WatchlistEntity(
                profileId = id2,
                contentId = 680,
                mediaType = "movie",
                title = "Pulp Fiction",
                posterPath = null,
                backdropPath = null,
                voteAverage = 8.5,
                releaseDate = "1994",
                addedAt = 20L
            )
        )

        // Strict profile isolation
        assertEquals(1, watchlistDao.observeWatchlist(id1).first().size)
        assertEquals("Fight Club", watchlistDao.observeWatchlist(id1).first().first().title)
        assertEquals("Pulp Fiction", watchlistDao.observeWatchlist(id2).first().first().title)

        // Delete profile 1 -> cascades watchlist for profile 1 without touching profile 2
        profileDao.deleteProfileById(id1)
        assertNull(profileDao.getProfileById(id1))
        assertTrue(watchlistDao.observeWatchlist(id1).first().isEmpty())
        assertEquals(1, watchlistDao.observeWatchlist(id2).first().size)
    }

    @Test
    fun `watchlist prevents duplicate entries per profile`() = runTest {
        val profileId = profileDao.insertProfile(ProfileEntity(name = "Viewer", avatarId = "prism", createdAt = 10L))
        val item = WatchlistEntity(
            profileId = profileId,
            contentId = 27205,
            mediaType = "movie",
            title = "Inception",
            posterPath = null,
            backdropPath = null,
            voteAverage = 8.4,
            releaseDate = "2010",
            addedAt = 100L
        )

        val firstInsert = watchlistDao.insertWatchlistItem(item)
        val duplicateInsert = watchlistDao.insertWatchlistItem(item.copy(addedAt = 200L))

        assertTrue(firstInsert > 0L)
        assertEquals(-1L, duplicateInsert)
        assertEquals(1, watchlistDao.observeWatchlist(profileId).first().size)

        watchlistDao.deleteWatchlistItem(profileId, 27205, "movie")
        assertTrue(watchlistDao.observeWatchlist(profileId).first().isEmpty())
    }

    @Test
    fun `watch progress updates and hides completed items from Continue Watching`() = runTest {
        val p1 = profileDao.insertProfile(ProfileEntity(name = "P1", avatarId = "nebula", createdAt = 1L))
        val p2 = profileDao.insertProfile(ProfileEntity(name = "P2", avatarId = "aurora", createdAt = 2L))

        progressDao.upsertProgress(
            WatchProgressEntity(
                profileId = p1,
                contentKey = "movie:10",
                contentId = 10,
                mediaType = "movie",
                title = "Sample Movie",
                posterPath = null,
                backdropPath = null,
                seasonNumber = null,
                episodeNumber = null,
                episodeTitle = null,
                positionMs = 12_000L,
                durationMs = 30_000L,
                isCompleted = false,
                lastWatchedAt = 100L
            )
        )
        progressDao.upsertProgress(
            WatchProgressEntity(
                profileId = p2,
                contentKey = "movie:20",
                contentId = 20,
                mediaType = "movie",
                title = "Other Profile Movie",
                posterPath = null,
                backdropPath = null,
                seasonNumber = null,
                episodeNumber = null,
                episodeTitle = null,
                positionMs = 8_000L,
                durationMs = 30_000L,
                isCompleted = false,
                lastWatchedAt = 150L
            )
        )

        assertEquals(1, progressDao.observeContinueWatching(p1).first().size)
        assertEquals(12_000L, progressDao.getProgress(p1, "movie:10")?.positionMs)

        // Mark completed -> excluded from Continue Watching for P1, P2 unaffected
        progressDao.upsertProgress(
            progressDao.getProgress(p1, "movie:10")!!.copy(positionMs = 0L, isCompleted = true, lastWatchedAt = 200L)
        )
        assertTrue(progressDao.observeContinueWatching(p1).first().isEmpty())
        assertEquals(1, progressDao.observeContinueWatching(p2).first().size)
    }
}
