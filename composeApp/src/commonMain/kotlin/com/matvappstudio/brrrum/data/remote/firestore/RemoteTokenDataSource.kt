package com.matvappstudio.brrrum.data.remote.firestore

import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.UserProfile

interface RemoteTokenDataSource {
    suspend fun getUserProfile(uid: String): UserProfile?
    suspend fun saveUserProfile(profile: UserProfile)
    suspend fun updateTokenBalance(uid: String, newBalance: Int, transaction: TokenTransaction)
    suspend fun grantWelcomeBonusAtomic(uid: String): Boolean
    suspend fun getTransactions(uid: String): List<TokenTransaction>
}

class DummyRemoteTokenDataSource : RemoteTokenDataSource {
    override suspend fun getUserProfile(uid: String): UserProfile? = null
    override suspend fun saveUserProfile(profile: UserProfile) {}
    override suspend fun updateTokenBalance(uid: String, newBalance: Int, transaction: TokenTransaction) {}
    override suspend fun grantWelcomeBonusAtomic(uid: String): Boolean = false
    override suspend fun getTransactions(uid: String): List<TokenTransaction> = emptyList()
}
