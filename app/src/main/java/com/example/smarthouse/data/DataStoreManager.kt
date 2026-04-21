package com.example.smarthouse.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.smarthouse.screens.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_house_cache")

class DataStoreManager(private val context: Context) {

    companion object {
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val EMAIL_KEY = stringPreferencesKey("email")
        private val ADDRESS_KEY = stringPreferencesKey("address")
        private val AVATAR_KEY = stringPreferencesKey("avatar")
        private val DEVICES_KEY = stringPreferencesKey("devices")
        private val ROOMS_KEY = stringPreferencesKey("rooms")
        private val USERS_KEY = stringPreferencesKey("users")
    }

    // Сохранение данных пользователя
    suspend fun saveUserProfile(user: UserProfile) {
        context.dataStore.edit { preferences ->
            preferences[USERNAME_KEY] = user.username
            preferences[EMAIL_KEY] = user.email
            preferences[ADDRESS_KEY] = user.address
            preferences[AVATAR_KEY] = user.avatarUrl ?: ""
        }
    }

    fun getUserProfile(): Flow<UserProfile> {
        return context.dataStore.data.map { preferences ->
            UserProfile(
                username = preferences[USERNAME_KEY] ?: "",
                email = preferences[EMAIL_KEY] ?: "",
                address = preferences[ADDRESS_KEY] ?: "",
                avatarUrl = preferences[AVATAR_KEY]?.takeIf { it.isNotEmpty() }
            )
        }
    }

    suspend fun saveDevices(devicesJson: String) {
        context.dataStore.edit { preferences ->
            preferences[DEVICES_KEY] = devicesJson
        }
    }

    suspend fun getDevices(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[DEVICES_KEY]
    }

    // Сохранение комнат
    suspend fun saveRooms(roomsJson: String) {
        context.dataStore.edit { preferences ->
            preferences[ROOMS_KEY] = roomsJson
        }
    }

    suspend fun getRooms(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[ROOMS_KEY]
    }

    suspend fun clearCache() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}