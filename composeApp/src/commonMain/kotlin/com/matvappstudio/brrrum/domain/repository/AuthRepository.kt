package com.matvappstudio.brrrum.domain.repository

import kotlinx.coroutines.flow.StateFlow

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val photoUrl: String?,
    val isAnonymous: Boolean
)

interface AuthRepository {
    val currentUser: StateFlow<AuthUser?>

    suspend fun signInAnonymously(): Result<AuthUser>
    suspend fun linkWithGoogle(idToken: String): Result<AuthUser>
    suspend fun signInWithGoogle(): Result<AuthUser>
    suspend fun signInWithEmail(email: String, password: String): Result<AuthUser>
    suspend fun signUpWithEmail(email: String, password: String, displayName: String): Result<AuthUser>
    suspend fun signOut()
    suspend fun deleteAccount(): Result<Unit>
}
