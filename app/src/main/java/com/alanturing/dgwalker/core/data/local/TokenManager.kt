package com.alanturing.dgwalker.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alanturing.dgwalker.core.data.remote.dto.UserDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

@Singleton
class TokenManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_CREATED_AT_KEY = stringPreferencesKey("user_created_at")

        private val USER_STEPS_KEY = intPreferencesKey("user_steps")
        private val LAST_STEP_DATE_KEY = stringPreferencesKey("last_step_date")

        private val LAST_PROCESSED_STEPS_KEY = intPreferencesKey("last_processed_steps")
        private val PENDING_REWARD_SUMMARY_KEY = stringPreferencesKey("pending_reward_summary")

        private val USER_BIO_KEY = stringPreferencesKey("user_bio")
        private val USER_AVATAR_KEY = stringPreferencesKey("user_avatar")

        private val LAST_INCUBATOR_STEPS_KEY = intPreferencesKey("last_incubator_steps")
        private val LAST_DROP_STEPS_KEY = intPreferencesKey("last_drop_steps")

        private val SENT_REQUESTS_KEY = stringSetPreferencesKey("sent_friend_requests")
    }

    private fun getTodayDateString(): String = LocalDate.now().toString()

    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    val userStepsFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        val savedDate = preferences[LAST_STEP_DATE_KEY]
        val today = getTodayDateString()
        if ((savedDate != null) && savedDate != today) {
            0
        } else {
            preferences[USER_STEPS_KEY] ?: 0
        }
    }

    suspend fun checkAndResetIfNewDay(): Boolean {
        val today = getTodayDateString()
        var wasReset = false
        context.dataStore.edit { preferences ->
            val savedDate = preferences[LAST_STEP_DATE_KEY]
            if (savedDate != today) {
                preferences[LAST_STEP_DATE_KEY] = today
                preferences[USER_STEPS_KEY] = 0
                preferences[LAST_PROCESSED_STEPS_KEY] = 0
                preferences[LAST_INCUBATOR_STEPS_KEY] = 0
                preferences[LAST_DROP_STEPS_KEY] = 0
                wasReset = true
            }
        }
        return wasReset
    }

    suspend fun saveUserSteps(steps: Int) {
        checkAndResetIfNewDay()
        context.dataStore.edit { preferences ->
            preferences[USER_STEPS_KEY] = steps
        }
    }

    suspend fun getUserStepsSync(): Int {
        checkAndResetIfNewDay()
        return userStepsFlow.firstOrNull() ?: 0
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    suspend fun getTokenSync(): String? {
        return tokenFlow.firstOrNull()
    }

    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(USER_NAME_KEY)
            preferences.remove(USER_EMAIL_KEY)
            preferences.remove(USER_CREATED_AT_KEY)
            preferences.remove(SENT_REQUESTS_KEY)
        }
    }

    suspend fun saveUser(user: UserDto) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = user.id
            preferences[USER_NAME_KEY] = user.username
            preferences[USER_EMAIL_KEY] = user.email
            preferences[USER_CREATED_AT_KEY] = user.createdAt ?: ""
            if (user.bio != null) {
                preferences[USER_BIO_KEY] = user.bio
            }
        }
    }

    fun getUser(): Flow<UserDto?> = context.dataStore.data.map { preferences ->
        val id = preferences[USER_ID_KEY] ?: return@map null
        val username = preferences[USER_NAME_KEY] ?: ""
        val email = preferences[USER_EMAIL_KEY] ?: ""
        val createdAt = preferences[USER_CREATED_AT_KEY] ?: ""
        val bio = preferences[USER_BIO_KEY] ?: ""
        UserDto(id = id, username = username, email = email, createdAt = createdAt, bio = bio)
    }

    val pendingRewardSummaryFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PENDING_REWARD_SUMMARY_KEY]
    }

    suspend fun getLastProcessedStepsSync(): Int {
        checkAndResetIfNewDay()
        return context.dataStore.data.map { preferences ->
            preferences[LAST_PROCESSED_STEPS_KEY] ?: 0
        }.firstOrNull() ?: 0
    }

    suspend fun saveLastProcessedSteps(steps: Int) {
        context.dataStore.edit { preferences ->
            preferences[LAST_PROCESSED_STEPS_KEY] = steps
        }
    }

    suspend fun getLastIncubatorStepsSync(): Int {
        checkAndResetIfNewDay()
        return context.dataStore.data.map { preferences ->
            preferences[LAST_INCUBATOR_STEPS_KEY] ?: 0
        }.firstOrNull() ?: 0
    }

    suspend fun saveLastIncubatorSteps(steps: Int) {
        context.dataStore.edit { preferences ->
            preferences[LAST_INCUBATOR_STEPS_KEY] = steps
        }
    }

    suspend fun getLastDropStepsSync(): Int {
        checkAndResetIfNewDay()
        return context.dataStore.data.map { preferences ->
            preferences[LAST_DROP_STEPS_KEY] ?: 0
        }.firstOrNull() ?: 0
    }

    suspend fun saveLastDropSteps(steps: Int) {
        context.dataStore.edit { preferences ->
            preferences[LAST_DROP_STEPS_KEY] = steps
        }
    }

    suspend fun savePendingRewardSummary(summaryText: String) {
        context.dataStore.edit { preferences ->
            preferences[PENDING_REWARD_SUMMARY_KEY] = summaryText
        }
    }

    suspend fun clearPendingRewardSummary() {
        context.dataStore.edit { preferences ->
            preferences.remove(PENDING_REWARD_SUMMARY_KEY)
        }
    }

    val userBioFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_BIO_KEY] ?: ""
    }

    suspend fun saveUserBio(bio: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_BIO_KEY] = bio
        }
    }

    val userAvatarFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_AVATAR_KEY] ?: ""
    }

    suspend fun saveUserAvatar(avatarUrl: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_AVATAR_KEY] = avatarUrl
        }
    }

    suspend fun getSentRequests(): Set<String> {
        return context.dataStore.data.map { prefs ->
            prefs[SENT_REQUESTS_KEY] ?: emptySet()
        }.firstOrNull() ?: emptySet()
    }

    suspend fun addSentRequest(uid: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[SENT_REQUESTS_KEY] ?: emptySet()
            prefs[SENT_REQUESTS_KEY] = current + uid
        }
    }
}
