package com.matvappstudio.brrrum.presentation.components.billing

import com.matvappstudio.brrrum.domain.model.MarketProduct
import com.matvappstudio.brrrum.domain.model.SubscriptionPeriod
import kotlinx.coroutines.flow.StateFlow

class AndroidBillingProvider(
    private val billingManager: BillingManager
) : BillingProvider {
    override fun launchPurchaseFlow(productId: String, isSubscription: Boolean, period: SubscriptionPeriod?) {
        billingManager.launchPurchaseFlow(productId, isSubscription, period)
    }

    override val marketProductsFlow: StateFlow<Map<String, MarketProduct>> = billingManager.marketProductsFlow
    override val isProcessingPurchase: StateFlow<Boolean> = billingManager.isProcessingPurchase
}
