package com.yukiteka.shared.auth

import kotlinx.coroutines.flow.Flow

data class Account(
    val accountId: String,
    val displayName: String?,
)

sealed interface AuthState {
    data object SignedOut : AuthState
    data class SignedIn(val account: Account) : AuthState
}

sealed interface AuthResult {
    data class Success(val account: Account) : AuthResult
    data class Failure(val reason: String) : AuthResult
}

interface AuthService {
    val state: Flow<AuthState>
    suspend fun signIn(): AuthResult
    suspend fun signOut()
}
