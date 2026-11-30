package com.reelora.tv.data.repository.implementation

import com.reelora.tv.core.datastore.ProfileSessionStore
import com.reelora.tv.data.local.dao.ProfileDao
import com.reelora.tv.data.local.entity.ProfileEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileRepositoryTest {

    private val profileDao: ProfileDao = mockk(relaxed = true)
    private val sessionStore: ProfileSessionStore = mockk(relaxed = true)
    private val dispatcher = StandardTestDispatcher()

    private fun createRepo(): ProfileRepositoryImpl =
        ProfileRepositoryImpl(profileDao, sessionStore, dispatcher)

    @Test
    fun `createProfile validates blank names and enforces max 5 profiles`() = runTest(dispatcher) {
        every { profileDao.observeAllProfiles() } returns flowOf(emptyList())
        every { sessionStore.activeProfileId } returns flowOf(null)
        val repo = createRepo()

        val blankResult = repo.createProfile("   ", "nebula")
        assertTrue(blankResult.isFailure)

        coEvery { profileDao.getProfileCount() } returns 5
        val limitResult = repo.createProfile("Sixth", "nebula")
        assertTrue(limitResult.isFailure)

        coEvery { profileDao.getProfileCount() } returns 2
        coEvery { profileDao.insertProfile(any()) } returns 3L
        val success = repo.createProfile("  Alex ", "prism", preferCaptions = true, autoplayNext = false)
        assertTrue(success.isSuccess)
        assertEquals(3L, success.getOrThrow().id)
        assertEquals("Alex", success.getOrThrow().name)
        assertTrue(success.getOrThrow().preferCaptions)
    }

    @Test
    fun `selectActiveProfile stores id only when profile exists`() = runTest(dispatcher) {
        every { profileDao.observeAllProfiles() } returns flowOf(emptyList())
        every { sessionStore.activeProfileId } returns flowOf(1L)
        val repo = createRepo()

        coEvery { profileDao.getProfileById(99L) } returns null
        repo.selectActiveProfile(99L)
        coVerify(exactly = 0) { sessionStore.setActiveProfileId(99L) }

        coEvery { profileDao.getProfileById(1L) } returns ProfileEntity(1L, "Alex", "nebula", 100L)
        repo.selectActiveProfile(1L)
        coVerify(exactly = 1) { sessionStore.setActiveProfileId(1L) }
    }

    @Test
    fun `profiles flow maps entities to domain`() = runTest(dispatcher) {
        every { profileDao.observeAllProfiles() } returns flowOf(
            listOf(ProfileEntity(1L, "Director", "cinema", 500L))
        )
        every { sessionStore.activeProfileId } returns flowOf(1L)
        val repo = createRepo()

        val list = repo.profiles.first()
        assertEquals(1, list.size)
        assertEquals("Director", list.first().name)
    }
}
