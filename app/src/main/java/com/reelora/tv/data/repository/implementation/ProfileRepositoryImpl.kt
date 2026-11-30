package com.reelora.tv.data.repository.implementation

import com.reelora.tv.core.common.IoDispatcher
import com.reelora.tv.core.datastore.ProfileSessionStore
import com.reelora.tv.data.local.dao.ProfileDao
import com.reelora.tv.data.local.entity.ProfileEntity
import com.reelora.tv.data.mapper.toDomain
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.repository.ProfileRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val profileDao: ProfileDao,
    private val sessionStore: ProfileSessionStore,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ProfileRepository {

    companion object {
        const val MAX_PROFILES = 5
        const val MAX_PROFILE_NAME_LENGTH = 24
    }

    override val profiles: Flow<List<UserProfile>> =
        profileDao.observeAllProfiles().map { list -> list.map { it.toDomain() } }

    override val activeProfileId: Flow<Long?> = sessionStore.activeProfileId

    @OptIn(ExperimentalCoroutinesApi::class)
    override val activeProfile: Flow<UserProfile?> = activeProfileId.flatMapLatest { id ->
        if (id == null) {
            flowOf(null)
        } else {
            profileDao.observeProfileById(id).map { it?.toDomain() }
        }
    }

    override suspend fun getProfileCount(): Int = withContext(ioDispatcher) {
        profileDao.getProfileCount()
    }

    override suspend fun getProfileById(profileId: Long): UserProfile? = withContext(ioDispatcher) {
        profileDao.getProfileById(profileId)?.toDomain()
    }

    override suspend fun createProfile(
        name: String,
        avatarId: String,
        preferCaptions: Boolean,
        autoplayNext: Boolean
    ): Result<UserProfile> = withContext(ioDispatcher) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Profile name cannot be empty."))
        }
        if (trimmed.length > MAX_PROFILE_NAME_LENGTH) {
            return@withContext Result.failure(
                IllegalArgumentException("Profile name must be $MAX_PROFILE_NAME_LENGTH characters or fewer.")
            )
        }
        val currentCount = profileDao.getProfileCount()
        if (currentCount >= MAX_PROFILES) {
            return@withContext Result.failure(
                IllegalStateException("Maximum of $MAX_PROFILES profiles reached.")
            )
        }
        val entity = ProfileEntity(
            name = trimmed,
            avatarId = avatarId,
            createdAt = System.currentTimeMillis(),
            preferCaptions = preferCaptions,
            autoplayNext = autoplayNext
        )
        val newId = profileDao.insertProfile(entity)
        Result.success(entity.copy(id = newId).toDomain())
    }

    override suspend fun updateProfile(
        profileId: Long,
        name: String,
        avatarId: String,
        preferCaptions: Boolean,
        autoplayNext: Boolean
    ): Result<UserProfile> = withContext(ioDispatcher) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Profile name cannot be empty."))
        }
        if (trimmed.length > MAX_PROFILE_NAME_LENGTH) {
            return@withContext Result.failure(
                IllegalArgumentException("Profile name must be $MAX_PROFILE_NAME_LENGTH characters or fewer.")
            )
        }
        val existing = profileDao.getProfileById(profileId)
            ?: return@withContext Result.failure(NoSuchElementException("Profile not found."))
        val updated = existing.copy(
            name = trimmed,
            avatarId = avatarId,
            preferCaptions = preferCaptions,
            autoplayNext = autoplayNext
        )
        profileDao.updateProfile(updated)
        Result.success(updated.toDomain())
    }

    override suspend fun deleteProfile(profileId: Long): Result<Unit> = withContext(ioDispatcher) {
        val existing = profileDao.getProfileById(profileId)
            ?: return@withContext Result.failure(NoSuchElementException("Profile not found."))
        profileDao.deleteProfileById(existing.id)
        Result.success(Unit)
    }

    override suspend fun selectActiveProfile(profileId: Long) {
        withContext(ioDispatcher) {
            val profile = profileDao.getProfileById(profileId)
            if (profile != null) {
                sessionStore.setActiveProfileId(profileId)
            }
        }
    }

    override suspend fun clearActiveProfileSelection() {
        withContext(ioDispatcher) {
            sessionStore.clearActiveProfileId()
        }
    }

    override suspend fun clearProfileData(profileId: Long) {
        withContext(ioDispatcher) {
            profileDao.clearAllDataForProfile(profileId)
        }
    }
}
