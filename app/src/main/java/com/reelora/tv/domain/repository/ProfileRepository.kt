package com.reelora.tv.domain.repository

import com.reelora.tv.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    val profiles: Flow<List<UserProfile>>
    val activeProfileId: Flow<Long?>
    val activeProfile: Flow<UserProfile?>

    suspend fun getProfileCount(): Int
    suspend fun getProfileById(profileId: Long): UserProfile?
    suspend fun createProfile(
        name: String,
        avatarId: String,
        preferCaptions: Boolean = false,
        autoplayNext: Boolean = true
    ): Result<UserProfile>

    suspend fun updateProfile(
        profileId: Long,
        name: String,
        avatarId: String,
        preferCaptions: Boolean,
        autoplayNext: Boolean
    ): Result<UserProfile>

    suspend fun deleteProfile(profileId: Long): Result<Unit>
    suspend fun selectActiveProfile(profileId: Long)
    suspend fun clearActiveProfileSelection()
    suspend fun clearProfileData(profileId: Long)
}
