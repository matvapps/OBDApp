package com.matvappstudio.brrrum.data.repository

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.matvappstudio.brrrum.domain.repository.AuthRepository
import com.matvappstudio.brrrum.domain.repository.AuthUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository : AuthRepository {
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val googleAuthHandler = AndroidGoogleAuthHandler()

    private val _currentUser = MutableStateFlow<AuthUser?>(firebaseAuth.currentUser?.toAuthUser())
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    init {
        firebaseAuth.addAuthStateListener { auth ->
            _currentUser.value = auth.currentUser?.toAuthUser()
        }
        if (firebaseAuth.currentUser == null) {
            // Auto sign-in anonymously on startup if no user
            firebaseAuth.signInAnonymously()
        }
    }

    override suspend fun signInAnonymously(): Result<AuthUser> {
        return try {
            val result = firebaseAuth.signInAnonymously().await()
            val user = result.user ?: throw Exception("Anonymous sign in failed")
            Result.success(user.toAuthUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun linkWithGoogle(idToken: String): Result<AuthUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val current = firebaseAuth.currentUser
            if (current != null && current.isAnonymous) {
                try {
                    current.linkWithCredential(credential).await()
                } catch (e: FirebaseAuthUserCollisionException) {
                    firebaseAuth.signOut()
                    firebaseAuth.signInWithCredential(credential).await()
                } catch (e: Exception) {
                    if (e.message?.contains("already used", ignoreCase = true) == true ||
                        e.message?.contains("in use", ignoreCase = true) == true ||
                        e.message?.contains("collision", ignoreCase = true) == true) {
                        firebaseAuth.signOut()
                        firebaseAuth.signInWithCredential(credential).await()
                    } else {
                        throw e
                    }
                }
            } else {
                firebaseAuth.signInWithCredential(credential).await()
            }
            val user = firebaseAuth.currentUser ?: throw Exception("Google sign in failed")
            val authUser = user.toAuthUser()
            _currentUser.value = authUser
            Result.success(authUser)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(): Result<AuthUser> {
        return try {
            val tokenResult = googleAuthHandler.getGoogleIdToken()
            if (tokenResult.isFailure) {
                val ex = tokenResult.exceptionOrNull() ?: Exception("Google ID token failed")
                ex.printStackTrace()
                return Result.failure(ex)
            }
            linkWithGoogle(tokenResult.getOrThrow())
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): Result<AuthUser> {
        return try {
            val current = firebaseAuth.currentUser
            val user = if (current != null && current.isAnonymous) {
                try {
                    val credential = EmailAuthProvider.getCredential(email, password)
                    current.linkWithCredential(credential).await()
                    current
                } catch (e: FirebaseAuthUserCollisionException) {
                    firebaseAuth.signOut()
                    val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
                    result.user ?: throw Exception("Sign in failed")
                } catch (e: Exception) {
                    if (e.message?.contains("already used", ignoreCase = true) == true ||
                        e.message?.contains("in use", ignoreCase = true) == true ||
                        e.message?.contains("collision", ignoreCase = true) == true) {
                        firebaseAuth.signOut()
                        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
                        result.user ?: throw Exception("Sign in failed")
                    } else {
                        throw e
                    }
                }
            } else {
                val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
                result.user ?: throw Exception("Sign in failed")
            }
            Result.success(user.toAuthUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String, displayName: String): Result<AuthUser> {
        return try {
            val current = firebaseAuth.currentUser
            val user = if (current != null && current.isAnonymous) {
                val credential = EmailAuthProvider.getCredential(email, password)
                try {
                    current.linkWithCredential(credential).await()
                } catch (e: FirebaseAuthUserCollisionException) {
                    firebaseauthSignOutAndSignIn(email, password)
                } catch (e: Exception) {
                    if (e.message?.contains("already used", ignoreCase = true) == true ||
                        e.message?.contains("in use", ignoreCase = true) == true ||
                        e.message?.contains("collision", ignoreCase = true) == true) {
                        firebaseauthSignOutAndSignIn(email, password)
                    } else {
                        throw e
                    }
                }
                val nameToUse = displayName.ifBlank { email.substringBefore("@") }
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(nameToUse)
                    .build()
                firebaseAuth.currentUser?.updateProfile(profileUpdates)?.await()
                firebaseAuth.currentUser ?: current
            } else {
                val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                val newUser = result.user ?: throw Exception("Sign up failed")
                val nameToUse = displayName.ifBlank { email.substringBefore("@") }
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(nameToUse)
                    .build()
                newUser.updateProfile(profileUpdates).await()
                newUser
            }
            Result.success(user.toAuthUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun firebaseauthSignOutAndSignIn(email: String, pass: String): FirebaseUser {
        firebaseAuth.signOut()
        val result = firebaseAuth.signInWithEmailAndPassword(email, pass).await()
        return result.user ?: throw Exception("Sign in failed")
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
        firebaseAuth.signInAnonymously().await()
    }

    override suspend fun deleteAccount(): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser ?: throw Exception("No authenticated user")
            val uid = user.uid
            val email = user.email ?: ""

            val firestore = FirebaseFirestore.getInstance()

            // 1. Clean up Firestore data FIRST while user is still authenticated
            try {
                val userDocRef = firestore.collection("users").document(uid)
                val txs = userDocRef.collection("transactions").get().await()
                for (tx in txs.documents) {
                    tx.reference.delete().await()
                }
                userDocRef.delete().await()

                if (email.isNotBlank()) {
                    val duplicates = firestore.collection("users")
                        .whereEqualTo("email", email)
                        .get()
                        .await()
                    for (doc in duplicates.documents) {
                        val subTxs = doc.reference.collection("transactions").get().await()
                        for (tx in subTxs.documents) {
                            tx.reference.delete().await()
                        }
                        doc.reference.delete().await()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 2. Delete Firebase Auth user
            user.delete().await()

            // 3. Transition to anonymous guest session
            firebaseAuth.signInAnonymously().await()

            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private fun FirebaseUser.toAuthUser(): AuthUser {
        val name = displayName?.takeIf { it.isNotBlank() }
        val mail = email?.takeIf { it.isNotBlank() }
        return AuthUser(
            uid = uid,
            email = mail,
            displayName = name ?: mail?.substringBefore("@"),
            photoUrl = photoUrl?.toString()?.takeIf { it.isNotBlank() },
            isAnonymous = isAnonymous
        )
    }
}
