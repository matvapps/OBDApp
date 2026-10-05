package com.matvappstudio.brrrum.presentation.components.billing

import com.matvappstudio.brrrum.domain.model.MarketProduct
import com.matvappstudio.brrrum.domain.model.SubscriptionPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface BillingProvider {
    fun launchPurchaseFlow(productId: String, isSubscription: Boolean, period: SubscriptionPeriod? = null)
    val marketProductsFlow: StateFlow<Map<String, MarketProduct>>
    val isProcessingPurchase: StateFlow<Boolean>
}

class DefaultBillingProvider : BillingProvider {
    override fun launchPurchaseFlow(productId: String, isSubscription: Boolean, period: SubscriptionPeriod?) {}
    override val marketProductsFlow: StateFlow<Map<String, MarketProduct>> = MutableStateFlow(emptyMap())
    override val isProcessingPurchase: StateFlow<Boolean> = MutableStateFlow(false)
}
