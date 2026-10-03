package com.matvappstudio.brrrum.presentation.components.ads

import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository

interface PlatformAdProvider {
    fun loadInterstitialAd()
    fun showInterstitialAd(onClosed: () -> Unit)
    fun loadRewardedAd()
    fun showRewardedAd(userUid: String, onRewardEarned: (tokens: Int) -> Unit, onClosed: () -> Unit)
}

class DefaultPlatformAdProvider : PlatformAdProvider {
    override fun loadInterstitialAd() {}
    override fun showInterstitialAd(onClosed: () -> Unit) { onClosed() }
    override fun loadRewardedAd() {}
    override fun showRewardedAd(userUid: String, onRewardEarned: (tokens: Int) -> Unit, onClosed: () -> Unit) {
        onRewardEarned(5)
        onClosed()
    }
}

class AdManager(
    private val monetizationRepository: MonetizationRepository,
    private val platformAdProvider: PlatformAdProvider = DefaultPlatformAdProvider()
) {
    fun showInterstitialIfAllowed(onAdClosed: () -> Unit) {
        val tier = monetizationRepository.getSubscriptionTier()
        if (tier == SubscriptionTier.SILVER || tier == SubscriptionTier.GOLD) {
            onAdClosed()
            return
        }
        platformAdProvider.showInterstitialAd(onAdClosed)
    }

    fun showRewardedAd(onRewardEarned: (tokens: Int) -> Unit, onClosed: () -> Unit) {
        val uid = monetizationRepository.userProfile.value.uid
        platformAdProvider.showRewardedAd(uid, onRewardEarned, onClosed)
    }
}
