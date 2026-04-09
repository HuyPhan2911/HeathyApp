package com.example.fitapp.data.repository

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class UserPreferences(
    val gymModeEnabled: Boolean = false,
    val useMetricSystem: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val language: String = "vi"
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val dataStore = PreferenceDataStoreFactory.create(
        produceFile = { context.preferencesDataStoreFile("ironfit_preferences") }
    )

    val preferencesFlow: Flow<UserPreferences> = dataStore.data.map { preferences ->
        UserPreferences(
            gymModeEnabled = preferences[Keys.GYM_MODE] ?: false,
            useMetricSystem = preferences[Keys.METRIC_SYSTEM] ?: true,
            notificationsEnabled = preferences[Keys.NOTIFICATIONS] ?: true,
            language = preferences[Keys.LANGUAGE] ?: "vi"
        )
    }

    suspend fun getLastAuthenticatedUid(): String {
        return dataStore.data.first()[Keys.LAST_AUTHENTICATED_UID].orEmpty()
    }

    suspend fun setGymModeEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.GYM_MODE] = enabled }
    }

    suspend fun setMetricSystemEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.METRIC_SYSTEM] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setLanguage(language: String) {
        dataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setLastAuthenticatedUid(uid: String) {
        dataStore.edit { it[Keys.LAST_AUTHENTICATED_UID] = uid }
    }

    private object Keys {
        val GYM_MODE = booleanPreferencesKey("gym_mode_enabled")
        val METRIC_SYSTEM = booleanPreferencesKey("metric_system_enabled")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val LAST_AUTHENTICATED_UID = stringPreferencesKey("last_authenticated_uid")
    }
}
