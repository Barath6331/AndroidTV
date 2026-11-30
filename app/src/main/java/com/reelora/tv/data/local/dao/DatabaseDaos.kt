package com.reelora.tv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.reelora.tv.data.local.entity.ProfileEntity
import com.reelora.tv.data.local.entity.RecentActivityEntity
import com.reelora.tv.data.local.entity.WatchProgressEntity
import com.reelora.tv.data.local.entity.WatchlistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY created_at ASC")
    fun observeAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun getProfileCount(): Int

    @Query("SELECT * FROM profiles WHERE id = :profileId")
    suspend fun getProfileById(profileId: Long): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE id = :profileId")
    fun observeProfileById(profileId: Long): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Long)

    @Query("DELETE FROM watchlist WHERE profile_id = :profileId")
    suspend fun deleteWatchlistForProfile(profileId: Long)

    @Query("DELETE FROM watch_progress WHERE profile_id = :profileId")
    suspend fun deleteWatchProgressForProfile(profileId: Long)

    @Query("DELETE FROM recent_activity WHERE profile_id = :profileId")
    suspend fun deleteRecentActivityForProfile(profileId: Long)

    @Transaction
    suspend fun clearAllDataForProfile(profileId: Long) {
        deleteWatchlistForProfile(profileId)
        deleteWatchProgressForProfile(profileId)
        deleteRecentActivityForProfile(profileId)
    }
}

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE profile_id = :profileId ORDER BY added_at DESC")
    fun observeWatchlist(profileId: Long): Flow<List<WatchlistEntity>>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM watchlist WHERE profile_id = :profileId AND content_id = :contentId AND media_type = :mediaType)"
    )
    fun observeIsInWatchlist(profileId: Long, contentId: Int, mediaType: String): Flow<Boolean>

    @Query(
        "SELECT * FROM watchlist WHERE profile_id = :profileId AND content_id = :contentId AND media_type = :mediaType LIMIT 1"
    )
    suspend fun getWatchlistItem(profileId: Long, contentId: Int, mediaType: String): WatchlistEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWatchlistItem(item: WatchlistEntity): Long

    @Query(
        "DELETE FROM watchlist WHERE profile_id = :profileId AND content_id = :contentId AND media_type = :mediaType"
    )
    suspend fun deleteWatchlistItem(profileId: Long, contentId: Int, mediaType: String)
}

@Dao
interface WatchProgressDao {
    @Query(
        "SELECT * FROM watch_progress WHERE profile_id = :profileId AND is_completed = 0 AND position_ms > 0 ORDER BY last_watched_at DESC"
    )
    fun observeContinueWatching(profileId: Long): Flow<List<WatchProgressEntity>>

    @Query(
        "SELECT * FROM watch_progress WHERE profile_id = :profileId AND content_key = :contentKey LIMIT 1"
    )
    suspend fun getProgress(profileId: Long, contentKey: String): WatchProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: WatchProgressEntity)

    @Query(
        "DELETE FROM watch_progress WHERE profile_id = :profileId AND content_id = :contentId AND media_type = :mediaType"
    )
    suspend fun deleteProgressForContent(profileId: Long, contentId: Int, mediaType: String)
}

@Dao
interface RecentActivityDao {
    @Query(
        "SELECT * FROM recent_activity WHERE profile_id = :profileId ORDER BY viewed_at DESC LIMIT :limit"
    )
    fun observeRecentActivity(profileId: Long, limit: Int): Flow<List<RecentActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentActivity(activity: RecentActivityEntity)
}
