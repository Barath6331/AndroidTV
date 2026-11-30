package com.reelora.tv.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.reeloraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "reelora_preferences"
)

@Singleton
class ProfileSessionStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private object Keys {
        val ACTIVE_PROFILE_ID = longPreferencesKey("active_profile_id")
    }

    val activeProfileId: Flow<Long?> = context.reeloraDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_PROFILE_ID]?.takeIf { it > 0L }
    }

    suspend fun setActiveProfileId(profileId: Long) {
        context.reeloraDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROFILE_ID] = profileId
        }
    }

    suspend fun clearActiveProfileId() {
        context.reeloraDataStore.edit { prefs ->
            prefs.remove(Keys.ACTIVE_PROFILE_ID)
        }
    }
}
