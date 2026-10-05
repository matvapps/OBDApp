package com.matvappstudio.brrrum.data.remote.firestore

import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.UserProfile

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface RemoteTokenDataSource {
    suspend fun getUserProfile(uid: String): UserProfile?
    suspend fun getGuestProfileByDeviceId(deviceId: String): UserProfile?
    fun observeUserProfile(uid: String): Flow<UserProfile?>
    fun observeTransactions(uid: String): Flow<List<TokenTransaction>>
    suspend fun saveUserProfile(profile: UserProfile)
    suspend fun updateTokenBalance(uid: String, newBalance: Int, transaction: TokenTransaction)
    suspend fun getTransactions(uid: String): List<TokenTransaction>
    suspend fun deleteUserData(uid: String)
    suspend fun deleteUserDataByEmail(email: String)
    suspend fun updateLastPurchaseToken(uid: String, purchaseToken: String)
    suspend fun savePendingPurchase(uid: String, purchaseToken: String, sku: String, period: String = "monthly")
}

class DummyRemoteTokenDataSource : RemoteTokenDataSource {
    override suspend fun getUserProfile(uid: String): UserProfile? = null
    override suspend fun getGuestProfileByDeviceId(deviceId: String): UserProfile? = null
    override fun observeUserProfile(uid: String): Flow<UserProfile?> = flowOf(null)
    override fun observeTransactions(uid: String): Flow<List<TokenTransaction>> = flowOf(emptyList())
    override suspend fun saveUserProfile(profile: UserProfile) {}
    override suspend fun updateTokenBalance(uid: String, newBalance: Int, transaction: TokenTransaction) {}
    override suspend fun getTransactions(uid: String): List<TokenTransaction> = emptyList()
    override suspend fun deleteUserData(uid: String) {}
    override suspend fun deleteUserDataByEmail(email: String) {}
    override suspend fun updateLastPurchaseToken(uid: String, purchaseToken: String) {}
    override suspend fun savePendingPurchase(uid: String, purchaseToken: String, sku: String, period: String) {}
}
