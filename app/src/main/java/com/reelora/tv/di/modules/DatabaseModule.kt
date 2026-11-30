package com.reelora.tv.di.modules

import android.content.Context
import androidx.room.Room
import com.reelora.tv.core.database.ReeloraDatabase
import com.reelora.tv.data.local.dao.ProfileDao
import com.reelora.tv.data.local.dao.RecentActivityDao
import com.reelora.tv.data.local.dao.WatchProgressDao
import com.reelora.tv.data.local.dao.WatchlistDao
import com.reelora.tv.data.repository.implementation.ProfileRepositoryImpl
import com.reelora.tv.data.repository.implementation.UserLibraryRepositoryImpl
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.domain.repository.UserLibraryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideReeloraDatabase(
        @ApplicationContext context: Context
    ): ReeloraDatabase {
        return Room.databaseBuilder(
            context,
            ReeloraDatabase::class.java,
            ReeloraDatabase.DATABASE_NAME
        )
            .addMigrations(ReeloraDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideProfileDao(database: ReeloraDatabase): ProfileDao = database.profileDao()

    @Provides
    fun provideWatchlistDao(database: ReeloraDatabase): WatchlistDao = database.watchlistDao()

    @Provides
    fun provideWatchProgressDao(database: ReeloraDatabase): WatchProgressDao =
        database.watchProgressDao()

    @Provides
    fun provideRecentActivityDao(database: ReeloraDatabase): RecentActivityDao =
        database.recentActivityDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class LocalRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindUserLibraryRepository(impl: UserLibraryRepositoryImpl): UserLibraryRepository
}
