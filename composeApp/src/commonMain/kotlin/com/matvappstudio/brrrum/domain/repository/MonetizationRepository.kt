package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.domain.model.SubscriptionPeriod
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.TransactionType
import com.matvappstudio.brrrum.domain.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

interface MonetizationRepository {
    val userProfile: StateFlow<UserProfile>
    val transactions: StateFlow<List<TokenTransaction>>

    fun getTokenBalance(): Int
    fun getSubscriptionTier(): SubscriptionTier
    fun canAfford(cost: Int): Boolean
    suspend fun deductTokens(cost: Int, description: String): Boolean
    suspend fun addTokens(amount: Int, type: TransactionType, description: String)
    suspend fun setSubscriptionTier(tier: SubscriptionTier, expiresAt: Long?, period: SubscriptionPeriod = SubscriptionPeriod.MONTHLY)
    suspend fun grantWelcomeBonusIfEligible(): Boolean
    suspend fun syncWithRemote()
    suspend fun resetToGuest()
    suspend fun deleteUserData(uid: String)
    suspend fun deleteUserDataByEmail(email: String)
    suspend fun updateLastPurchaseToken(uid: String, purchaseToken: String)
    suspend fun savePendingPurchase(uid: String, purchaseToken: String, sku: String, period: String = "monthly")
    fun canWatchAd(): Boolean
    suspend fun recordAdWatched(amount: Int)
}
