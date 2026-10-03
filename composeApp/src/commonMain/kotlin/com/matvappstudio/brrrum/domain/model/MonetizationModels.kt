package com.matvappstudio.brrrum.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class SubscriptionTier(
    val id: String,
    val displayName: String,
    val monthlyTokens: Int,
    val hasAds: Boolean,
    val maxCustomDashboards: Int
) {
    STEEL("steel", "Steel (Free)", monthlyTokens = 10, hasAds = true, maxCustomDashboards = 1),
    SILVER("silver", "Silver", monthlyTokens = 150, hasAds = false, maxCustomDashboards = 3),
    GOLD("gold", "Gold", monthlyTokens = 400, hasAds = false, maxCustomDashboards = Int.MAX_VALUE)
}

@Serializable
enum class SubscriptionPeriod(val months: Int, val discountPercent: Int) {
    MONTHLY(1, 0),
    QUARTERLY(3, 15),
    HALF_YEARLY(6, 20)
}

@Serializable
data class UserProfile(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val isAnonymous: Boolean = true,
    val subscriptionTier: SubscriptionTier = SubscriptionTier.STEEL,
    val subscriptionExpiresAt: Long? = null,
    val tokenBalance: Int = 0,
    val hasReceivedWelcomeBonus: Boolean = false,
    val dailyAdWatchCount: Int = 0,
    val lastAdWatchDate: String = ""
)

@Serializable
data class TokenTransaction(
    val id: String,
    val timestamp: Long,
    val amount: Int,
    val type: TransactionType,
    val description: String
)

@Serializable
enum class TransactionType {
    WELCOME_BONUS,
    MONTHLY_GRANT,
    REWARDED_AD,
    TEST_SPENT,
    ANALYSIS_SPENT,
    PRESALE_SPENT,
    TOPUP_PURCHASE
}

@Serializable
data class TokenPack(
    val id: String,
    val tokens: Int,
    val priceUsd: Double,
    val displayName: String
) {
    companion object {
        val STARTER_50 = TokenPack("pack_50", 50, 1.99, "Starter Pack")
        val PRO_150 = TokenPack("pack_150", 150, 4.99, "Pro Pack")
        val MASTER_400 = TokenPack("pack_400", 400, 9.99, "Master Pack")
        val ULTIMATE_1000 = TokenPack("pack_1000", 1000, 19.99, "Ultimate Pack")

        val DEFAULT_PACKS = listOf(STARTER_50, PRO_150, MASTER_400, ULTIMATE_1000)
    }
}
