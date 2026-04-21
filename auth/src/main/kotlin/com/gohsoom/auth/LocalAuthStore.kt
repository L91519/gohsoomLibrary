package com.gohsoom.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gohsoom.auth.model.AuthProvider
import com.gohsoom.auth.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "gohsoom_auth")

/**
 * 로컬 인증 상태 저장소 (DataStore 기반)
 *
 * Firebase 로그인 성공 후 로컬에 유저 정보를 캐싱하여
 * 앱 재시작 시 빠른 복원에 사용.
 *
 * 사용법:
 * ```
 * val store = LocalAuthStore(context)
 *
 * // 로그인 성공 후 저장
 * store.saveUser(user)
 *
 * // 현재 유저 확인
 * val user = store.getCurrentUser()
 *
 * // 로그인 상태 관찰
 * store.isLoggedInFlow.collect { isLoggedIn -> ... }
 * ```
 */
class LocalAuthStore(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ID = stringPreferencesKey("user_id")
        val EMAIL = stringPreferencesKey("email")
        val NICKNAME = stringPreferencesKey("nickname")
        val PROFILE_IMAGE_URL = stringPreferencesKey("profile_image_url")
        val PROVIDER = stringPreferencesKey("provider")
        val CREATED_AT = longPreferencesKey("created_at")
    }

    val isLoggedInFlow: Flow<Boolean> = context.authDataStore.data.map { prefs ->
        prefs[Keys.IS_LOGGED_IN] ?: false
    }

    val currentUserFlow: Flow<User?> = context.authDataStore.data.map { prefs ->
        if (prefs[Keys.IS_LOGGED_IN] == true) {
            User(
                uid = prefs[Keys.USER_ID] ?: "",
                email = prefs[Keys.EMAIL] ?: "",
                nickname = prefs[Keys.NICKNAME] ?: "",
                profileImageUrl = prefs[Keys.PROFILE_IMAGE_URL],
                provider = AuthProvider.valueOf(prefs[Keys.PROVIDER] ?: "EMAIL"),
                createdAt = prefs[Keys.CREATED_AT] ?: System.currentTimeMillis()
            )
        } else {
            null
        }
    }

    suspend fun isLoggedIn(): Boolean {
        return context.authDataStore.data.first()[Keys.IS_LOGGED_IN] ?: false
    }

    suspend fun getCurrentUser(): User? {
        val prefs = context.authDataStore.data.first()
        return if (prefs[Keys.IS_LOGGED_IN] == true) {
            User(
                uid = prefs[Keys.USER_ID] ?: "",
                email = prefs[Keys.EMAIL] ?: "",
                nickname = prefs[Keys.NICKNAME] ?: "",
                profileImageUrl = prefs[Keys.PROFILE_IMAGE_URL],
                provider = AuthProvider.valueOf(prefs[Keys.PROVIDER] ?: "EMAIL"),
                createdAt = prefs[Keys.CREATED_AT] ?: System.currentTimeMillis()
            )
        } else {
            null
        }
    }

    suspend fun saveUser(user: User) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.USER_ID] = user.uid
            prefs[Keys.EMAIL] = user.email
            prefs[Keys.NICKNAME] = user.nickname
            user.profileImageUrl?.let { prefs[Keys.PROFILE_IMAGE_URL] = it }
            prefs[Keys.PROVIDER] = user.provider.name
            prefs[Keys.CREATED_AT] = user.createdAt
        }
    }

    suspend fun updateNickname(nickname: String) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.NICKNAME] = nickname
        }
    }

    suspend fun clear() {
        context.authDataStore.edit { it.clear() }
    }
}
