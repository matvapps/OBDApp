package com.matvappstudio.brrrum.presentation.components.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.google.android.gms.tasks.Task
import com.google.firebase.functions.FirebaseFunctions
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import kotlinx.coroutines.tasks.await
import com.matvappstudio.brrrum.domain.model.MarketOffer
import com.matvappstudio.brrrum.domain.model.MarketProduct
import com.matvappstudio.brrrum.domain.model.SubscriptionPeriod
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TransactionType
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.presentation.components.ads.ActivityLifecycleTracker
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BillingManager(
    private val context: Context,
    private val monetizationRepository: MonetizationRepository,
    private val prefsRepo: PrefsRepo
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(Dispatchers.Default)

    private val _marketProductsFlow = MutableStateFlow<Map<String, MarketProduct>>(emptyMap())
    val marketProductsFlow: StateFlow<Map<String, MarketProduct>> = _marketProductsFlow.asStateFlow()

    private val _isProcessingPurchase = MutableStateFlow(false)
    val isProcessingPurchase: StateFlow<Boolean> = _isProcessingPurchase.asStateFlow()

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
                    queryExistingPurchases()
                    queryAllProductDetails()
                }
            }
            override fun onBillingServiceDisconnected() {
                startConnection()
            }
        })
    }

    private fun ProductDetails.toMarketProduct(): MarketProduct {
        val offers = if (productType == BillingClient.ProductType.SUBS) {
            subscriptionOfferDetails?.map { offer ->
                val phase = offer.pricingPhases.pricingPhaseList.firstOrNull()
                MarketOffer(
                    basePlanId = offer.basePlanId,
                    offerToken = offer.offerToken,
                    formattedPrice = phase?.formattedPrice ?: "",
                    billingPeriod = phase?.billingPeriod ?: "P1M",
                    priceAmountMicros = phase?.priceAmountMicros ?: 0L
                )
            } ?: emptyList()
        } else {
            oneTimePurchaseOfferDetailsList?.map { otp ->
                MarketOffer(
                    basePlanId = "one_time",
                    offerToken = otp.offerToken ?: "",
                    formattedPrice = otp.formattedPrice,
                    billingPeriod = "P0D",
                    priceAmountMicros = otp.priceAmountMicros
                )
            } ?: emptyList()
        }

        return MarketProduct(
            productId = productId,
            title = name,
            description = description,
            offers = offers
        )
    }

    fun queryAllProductDetails() {
        if (!billingClient.isReady) {
            Napier.w("BillingManager: queryAllProductDetails called but billingClient is not ready")
            return
        }

        val inAppProductList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId("token_pack_50")
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId("token_pack_150")
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId("token_pack_400")
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId("token_pack_1000")
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(inAppProductList)
            .build()

        billingClient.queryProductDetailsAsync(inAppParams) { result, queryResult ->
            Napier.d("BillingManager: queryAllProductDetails (INAPP) responseCode=${result.responseCode}, debugMessage=${result.debugMessage}")
            val list = queryResult?.productDetailsList
            if (list.isNullOrEmpty()) {
                Napier.w("BillingManager: (INAPP) productDetailsList is EMPTY or NULL. Check Play Console product IDs.")
            } else {
                for (pd in list) {
                    val marketProd = pd.toMarketProduct()
                    _marketProductsFlow.update { it + (pd.productId to marketProd) }
                    Napier.d("BillingManager: Found INAPP product: id=${pd.productId}, title=${pd.name}")
                }
            }
        }

        val subsProductList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId("silver_subscription")
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId("gold_subscription")
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )

        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(subsProductList)
            .build()

        billingClient.queryProductDetailsAsync(subsParams) { result, queryResult ->
            Napier.d("BillingManager: queryAllProductDetails (SUBS) responseCode=${result.responseCode}, debugMessage=${result.debugMessage}")
            val list = queryResult?.productDetailsList
            if (list.isNullOrEmpty()) {
                Napier.w("BillingManager: (SUBS) productDetailsList is EMPTY or NULL. Check Play Console product IDs.")
            } else {
                for (pd in list) {
                    val marketProd = pd.toMarketProduct()
                    _marketProductsFlow.update { it + (pd.productId to marketProd) }
                    Napier.d("BillingManager: Found SUBS product: id=${pd.productId}, title=${pd.name}")
                }
            }
        }
    }

    private fun queryExistingPurchases() {
        if (!billingClient.isReady) return
        scope.launch {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
            ) { result, purchases ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    for (purchase in purchases) {
                        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                            handlePurchase(purchase)
                        }
                    }
                }
            }
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
            ) { result, purchases ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    for (purchase in purchases) {
                        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                            handlePurchase(purchase)
                        }
                    }
                }
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            scope.launch {
                val uid = monetizationRepository.userProfile.value.uid
                if (uid.isNotBlank()) {
                    monetizationRepository.updateLastPurchaseToken(uid, purchase.purchaseToken)
                    val currentPeriod = prefsRepo.subscriptionPeriod
                    Napier.d("BillingManager: handlePurchase purchaseToken=${purchase.purchaseToken}, saving pending purchase with period=$currentPeriod")
                    for (sku in purchase.products) {
                        monetizationRepository.savePendingPurchase(uid, purchase.purchaseToken, sku, currentPeriod)
                    }
                }
            }
            if (!purchase.isAcknowledged) {
                val isSubscription = purchase.products.any { it.contains("subscription") || it.contains("silver") || it.contains("gold") }
                if (isSubscription) {
                    val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            grantPurchaseRewards(purchase.products, purchase.purchaseToken)
                        }
                    }
                } else {
                    val consumeParams = ConsumeParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient.consumeAsync(consumeParams) { billingResult, _ ->
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            grantPurchaseRewards(purchase.products, purchase.purchaseToken)
                        }
                    }
                }
            } else {
                grantPurchaseRewards(purchase.products, purchase.purchaseToken)
            }
        }
    }

    private fun grantPurchaseRewards(products: List<String>, purchaseToken: String) {
        scope.launch {
            _isProcessingPurchase.value = true
            val periodId = prefsRepo.subscriptionPeriod
            Napier.d("BillingManager: grantPurchaseRewards products=$products, purchaseToken=$purchaseToken, periodId=$periodId")
            val firebaseFunctions = FirebaseFunctions.getInstance()
            for (productId in products) {
                try {
                    val data = mapOf(
                        "purchaseToken" to purchaseToken,
                        "productId" to productId,
                        "periodId" to periodId
                    )
                    val task: Task<com.google.firebase.functions.HttpsCallableResult> =
                        firebaseFunctions.getHttpsCallable("processPurchase").call(data)
                    task.await()
                    Napier.d("BillingManager: Successfully processed purchase $productId via processPurchase Callable Function with period=$periodId")
                } catch (e: Exception) {
                    Napier.e("BillingManager: Error calling processPurchase: ${e.message}", e)
                }
            }
            _isProcessingPurchase.value = false
        }
    }

    fun launchPurchaseFlow(productId: String, isSubscription: Boolean, period: SubscriptionPeriod? = null) {
        val activity = ActivityLifecycleTracker.getCurrentActivity()
        if (activity == null) {
            Napier.e("BillingManager: launchPurchaseFlow failed - current activity is null")
            ToastManager.show("Помилка: Активність не знайдена", ToastType.ERROR)
            return
        }

        if (period != null) {
            prefsRepo.subscriptionPeriod = period.id
            Napier.d("BillingManager: Saved subscriptionPeriod=${period.id} in prefsRepo")
        }

        if (!billingClient.isReady) {
            Napier.w("BillingManager: launchPurchaseFlow - billing client not ready, reconnecting...")
            ToastManager.show("Підключення до Google Play Billing...", ToastType.WARNING)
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
                val productDetails = list.first()
                val marketProd = productDetails.toMarketProduct()
                _marketProductsFlow.update { it + (productDetails.productId to marketProd) }

                val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)

                if (isSubscription) {
                    val targetPeriod = period ?: (SubscriptionPeriod.entries.find { it.id == prefsRepo.subscriptionPeriod } ?: SubscriptionPeriod.MONTHLY)
                    val targetMonths = targetPeriod.months
                    val targetIndex = SubscriptionPeriod.entries.indexOf(targetPeriod)

                    val matchingOffer = productDetails.subscriptionOfferDetails?.find { offer ->
                        val phase = offer.pricingPhases.pricingPhaseList.firstOrNull()
                        val isDurationMatch = phase?.billingPeriod?.equals("P${targetMonths}M", ignoreCase = true) == true
                        val isIdMatch = offer.basePlanId.contains(targetPeriod.id, ignoreCase = true) ||
                                        offer.basePlanId.contains("${targetMonths}m", ignoreCase = true)
                        isDurationMatch || isIdMatch
                    } ?: productDetails.subscriptionOfferDetails?.getOrNull(targetIndex)
                      ?: productDetails.subscriptionOfferDetails?.firstOrNull()

                    val offerToken = matchingOffer?.offerToken
                    if (offerToken != null) {
                        productDetailsParamsBuilder.setOfferToken(offerToken)
                        Napier.d("BillingManager: Selected offerToken=$offerToken for period=${targetPeriod.id} (basePlanId=${matchingOffer.basePlanId})")
                    }
                } else {
                    val offerToken = productDetails.oneTimePurchaseOfferDetails?.offerToken
                        ?: productDetails.oneTimePurchaseOfferDetailsList?.firstOrNull()?.offerToken
                    if (offerToken != null) {
                        productDetailsParamsBuilder.setOfferToken(offerToken)
                    }
                }

                val billingFlowBuilder = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))

                val currentUid = monetizationRepository.userProfile.value.uid
                if (currentUid.isNotBlank()) {
                    billingFlowBuilder.setObfuscatedAccountId(currentUid)
                }

                val billingFlowParams = billingFlowBuilder.build()

                val launchResult = billingClient.launchBillingFlow(activity, billingFlowParams)
                if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    Napier.e("BillingManager: Failed to launch billing flow for $productId, code: ${launchResult.responseCode}, debugMessage: ${launchResult.debugMessage}")
                    ToastManager.show("Помилка запуску оплати: ${launchResult.debugMessage} (код ${launchResult.responseCode})", ToastType.ERROR)
                }
            } else {
                Napier.e("BillingManager: Failed to query product details for $productId (code: ${result.responseCode}, debugMessage: ${result.debugMessage})")
                val errorMsg = when (result.responseCode) {
                    BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> "Продукт '$productId' не знайдено в Google Play Console або не активовано."
                    BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE -> "Сервіс Google Play недоступний."
                    BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> "Білінг не підтримується на цьому пристрої."
                    else -> "Помилка Google Play (код ${result.responseCode}): ${result.debugMessage.ifBlank { "Продукт недоступний" }}"
                }
                ToastManager.show(errorMsg, ToastType.ERROR)
            }
        }
    }
}
