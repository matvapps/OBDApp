package com.matvappstudio.brrrum.presentation.components.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.matvappstudio.brrrum.presentation.components.ads.ActivityLifecycleTracker
import io.github.aakira.napier.Napier

class BillingManager(
    private val context: Context,
    private val onPurchaseSuccess: (productId: String) -> Unit
) : PurchasesUpdatedListener {

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .build()

    init {
        startConnection()
    }

    private fun startConnection() {
        if (billingClient.isReady) return
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Napier.d("BillingManager: Setup finished successfully")
                }
            }
            override fun onBillingServiceDisconnected() {
                startConnection()
            }
        })
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    for (productId in purchase.products) {
                        onPurchaseSuccess(productId)
                    }
                }
            }
        }
    }

    fun launchPurchaseFlow(productId: String, isSubscription: Boolean) {
        val activity = ActivityLifecycleTracker.getCurrentActivity() ?: return
        if (!billingClient.isReady) {
            startConnection()
            return
        }

        val productType = if (isSubscription) BillingClient.ProductType.SUBS else BillingClient.ProductType.INAPP
        val productQuery = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(productId)
            .setProductType(productType)
            .build()

        val queryParams = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(productQuery))
            .build()

        billingClient.queryProductDetailsAsync(queryParams) { result, queryResult ->
            val list = queryResult?.productDetailsList

            if (result.responseCode == BillingClient.BillingResponseCode.OK && !list.isNullOrEmpty()) {
                val productDetails = list[0]

                val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)

                if (isSubscription) {
                    val offerTokens = productDetails.subscriptionOfferDetails
                    val firstOffer = offerTokens?.firstOrNull()
                    if (firstOffer != null) {
                        productDetailsParamsBuilder.setOfferToken(firstOffer.offerToken)
                    }
                }

                val billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
                    .build()

                billingClient.launchBillingFlow(activity, billingFlowParams)
            } else {
                Napier.w("BillingManager: Failed to query product details for $productId (code: ${result.responseCode})")
            }
        }
    }
}
