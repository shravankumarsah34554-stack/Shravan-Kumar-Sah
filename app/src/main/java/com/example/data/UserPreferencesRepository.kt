package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "grand_gt_prefs"
)

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val notificationsEnabled: Boolean = true,
    val seenNotificationCount: Int = 0
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SEEN_NOTIFICATION_COUNT = intPreferencesKey("seen_notification_count")
    }

    val preferences: Flow<UserPreferences> = context.applicationContext.userPreferencesDataStore.data
        .map { prefs ->
            UserPreferences(
                language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                seenNotificationCount = prefs[Keys.SEEN_NOTIFICATION_COUNT] ?: 0
            )
        }

    suspend fun setLanguage(language: AppLanguage) {
        context.applicationContext.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.applicationContext.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun markNotificationsSeen(count: Int) {
        context.applicationContext.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.SEEN_NOTIFICATION_COUNT] = count
        }
    }
}
