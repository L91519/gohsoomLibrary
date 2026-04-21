package com.gohsoom.auth.model

sealed class AuthState {
    data object Loading : AuthState()
    data class LoggedIn(val user: User) : AuthState()
    data object LoggedOut : AuthState()
    data class Error(val message: String) : AuthState()
}
