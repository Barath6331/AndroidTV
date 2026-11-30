package com.reelora.tv.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.reelora.tv.data.local.dao.ProfileDao
import com.reelora.tv.data.local.dao.RecentActivityDao
import com.reelora.tv.data.local.dao.WatchProgressDao
import com.reelora.tv.data.local.dao.WatchlistDao
import com.reelora.tv.data.local.entity.ProfileEntity
import com.reelora.tv.data.local.entity.RecentActivityEntity
import com.reelora.tv.data.local.entity.WatchProgressEntity
import com.reelora.tv.data.local.entity.WatchlistEntity

@Database(
    entities = [
        ProfileEntity::class,
        WatchlistEntity::class,
        WatchProgressEntity::class,
        RecentActivityEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ReeloraDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun watchProgressDao(): WatchProgressDao
    abstract fun recentActivityDao(): RecentActivityDao

    companion object {
        const val DATABASE_NAME = "reelora_tv.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Reserved schema migration hook for future database upgrades.
            }
        }
    }
}
