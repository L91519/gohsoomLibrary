package com.gohsoom.auth

import android.util.Log
import com.gohsoom.auth.model.AuthProvider
import com.gohsoom.auth.model.AuthState
import com.gohsoom.auth.model.User
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Firebase 인증 관리자
 *
 * 사용법:
 * ```
 * val authManager = FirebaseAuthManager()
 * val result = authManager.signInWithEmail("email@test.com", "password")
 * ```
 */
class FirebaseAuthManager(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isLoggedIn: Boolean
        get() = currentUser != null

    val userId: String?
        get() = currentUser?.uid

    init {
        // 초기 상태 설정
        val user = auth.currentUser
        _authState.value = if (user != null) {
            AuthState.LoggedIn(user.toUser())
        } else {
            AuthState.LoggedOut
        }
    }

    /**
     * 이메일/비밀번호 로그인
     */
    suspend fun signInWithEmail(email: String, password: String): Result<User> {
        _authState.value = AuthState.Loading
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user?.toUser()
                ?: return Result.failure(Exception("로그인 실패"))
            _authState.value = AuthState.LoggedIn(user)
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "signInWithEmail failed: ${e.message}", e)
            _authState.value = AuthState.Error(e.message ?: "로그인 실패")
            Result.failure(e)
        }
    }

    /**
     * 이메일/비밀번호 회원가입
     */
    suspend fun signUpWithEmail(email: String, password: String): Result<User> {
        _authState.value = AuthState.Loading
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user?.toUser()
                ?: return Result.failure(Exception("회원가입 실패"))
            _authState.value = AuthState.LoggedIn(user)
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "signUpWithEmail failed: ${e.message}", e)
            _authState.value = AuthState.Error(e.message ?: "회원가입 실패")
            Result.failure(e)
        }
    }

    /**
     * OAuth Credential로 로그인 (Google, Apple 등)
     *
     * 사용법:
     * ```
     * // Google Sign-In 결과에서 credential 얻은 후
     * val credential = GoogleAuthProvider.getCredential(idToken, null)
     * authManager.signInWithCredential(credential, AuthProvider.GOOGLE)
     * ```
     */
    suspend fun signInWithCredential(credential: AuthCredential, provider: AuthProvider): Result<User> {
        _authState.value = AuthState.Loading
        return try {
            val result = auth.signInWithCredential(credential).await()
            val user = result.user?.toUser(provider)
                ?: return Result.failure(Exception("소셜 로그인 실패"))
            _authState.value = AuthState.LoggedIn(user)
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "signInWithCredential failed: ${e.message}", e)
            _authState.value = AuthState.Error(e.message ?: "소셜 로그인 실패")
            Result.failure(e)
        }
    }

    /**
     * 로그아웃
     */
    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.LoggedOut
    }

    /**
     * Auth 상태 변화를 실시간 Flow로 관찰
     */
    fun observeAuthState(): Flow<AuthState> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            val state = if (user != null) {
                AuthState.LoggedIn(user.toUser())
            } else {
                AuthState.LoggedOut
            }
            trySend(state)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    private fun FirebaseUser.toUser(provider: AuthProvider = AuthProvider.EMAIL): User {
        return User(
            uid = uid,
            email = email ?: "",
            nickname = displayName ?: email?.substringBefore("@") ?: "",
            profileImageUrl = photoUrl?.toString(),
            provider = provider,
            createdAt = metadata?.creationTimestamp ?: System.currentTimeMillis()
        )
    }

    companion object {
        private const val TAG = "FirebaseAuthManager"
    }
}
