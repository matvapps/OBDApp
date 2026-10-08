package com.matvappstudio.brrrum.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class SubscriptionTier(
    val id: String,
    val displayName: String,
    val monthlyTokens: Int,
    val hasAds: Boolean,
    val maxCustomDashboards: Int,
    val maxCustomCarProfiles: Int,
    val maxCharts: Int
) {
    STEEL("steel", "Steel (Free)", monthlyTokens = 10, hasAds = true, maxCustomDashboards = 2, maxCustomCarProfiles = 2, maxCharts = 2),
    SILVER("silver", "Silver", monthlyTokens = 150, hasAds = false, maxCustomDashboards = 5, maxCustomCarProfiles = 10, maxCharts = 5),
    GOLD("gold", "Gold", monthlyTokens = 400, hasAds = false, maxCustomDashboards = Int.MAX_VALUE,  maxCustomCarProfiles = Int.MAX_VALUE, maxCharts = Int.MAX_VALUE)
}

@Serializable
enum class SubscriptionPeriod(val id: String, val months: Int, val discountPercent: Int) {
    MONTHLY("monthly", 1, 0),
    QUARTERLY("quarterly", 3, 15),
    HALF_YEARLY("half_yearly", 6, 20)
}

@Serializable
data class MarketOffer(
    val basePlanId: String,
    val offerToken: String,
    val formattedPrice: String,
    val billingPeriod: String, // e.g. "P1M", "P3M"
    val priceAmountMicros: Long,
    val priceCurrencyCode: String
)

@Serializable
data class MarketProduct(
    val productId: String,
    val title: String,
    val description: String,
    val offers: List<MarketOffer> = emptyList()
)

@Serializable
data class UserSubscription(
    val tier: SubscriptionTier = SubscriptionTier.STEEL,
    val period: SubscriptionPeriod = SubscriptionPeriod.MONTHLY,
    val expiresAt: Long? = null,
    val subscribedAt: Long? = null,
    val willNotRenew: Boolean? = null
)

@Serializable
data class UserProfile(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val isAnonymous: Boolean = true,
    val subscription: UserSubscription = UserSubscription(),
    val tokenBalance: Int = 0,
    val hasReceivedWelcomeBonus: Boolean = false,
    val dailyAdWatchCount: Int = 0,
    val lastAdWatchDate: String = "",
    val deviceId: String = ""
)

@Serializable
data class TokenTransaction(
    val id: String,
    val timestamp: Long,
    val amount: Int,
    val type: TransactionType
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
    val displayName: String,
    val formattedPrice: String? = null
) {
    companion object {
        val STARTER_50 = TokenPack("token_pack_50", 50, 1.99, "Starter Pack")
        val PRO_150 = TokenPack("token_pack_150", 150, 4.99, "Pro Pack")
        val MASTER_400 = TokenPack("token_pack_400", 400, 9.99, "Master Pack")
        val ULTIMATE_1000 = TokenPack("token_pack_1000", 1000, 19.99, "Ultimate Pack")

        val DEFAULT_PACKS = listOf(STARTER_50, PRO_150, MASTER_400, ULTIMATE_1000)
    }
}

fun MarketProduct.toTokenPack(): TokenPack? {
    if (!productId.startsWith("token_pack")) return null
    val tokensCount = productId.substringAfterLast("_").toIntOrNull()
        ?: title.filter { it.isDigit() }.toIntOrNull()
        ?: 50

    val offer = offers.firstOrNull()
    val priceText = offer?.formattedPrice ?: ""
    val priceUsd = if (offer != null && offer.priceAmountMicros > 0) offer.priceAmountMicros / 1_000_000.0 else 0.0

    val cleanTitle = title.substringBefore("(").trim().ifBlank { title }

    return TokenPack(
        id = productId,
        tokens = tokensCount,
        priceUsd = priceUsd,
        displayName = cleanTitle,
        formattedPrice = priceText.ifBlank { null }
    )
}
