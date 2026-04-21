package com.gohsoom.auth.model

data class User(
    val uid: String = "",
    val email: String = "",
    val nickname: String = "",
    val profileImageUrl: String? = null,
    val provider: AuthProvider = AuthProvider.EMAIL,
    val createdAt: Long = System.currentTimeMillis()
)

enum class AuthProvider {
    EMAIL,
    GOOGLE,
    APPLE,
    KAKAO
}
