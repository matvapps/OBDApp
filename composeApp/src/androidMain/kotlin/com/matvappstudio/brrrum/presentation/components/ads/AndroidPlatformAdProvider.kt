package com.matvappstudio.brrrum.presentation.components.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ad_failed_to_open
import brrrum.composeapp.generated.resources.ad_loading
import brrrum.composeapp.generated.resources.ad_not_available
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import io.github.aakira.napier.Napier
import java.lang.ref.WeakReference

object ActivityLifecycleTracker {
    private var activityRef: WeakReference<Activity>? = null

    fun register(application: Application) {
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                activityRef = WeakReference(activity)
            }
            override fun onActivityPaused(activity: Activity) {
                if (activityRef?.get() == activity) {
                    activityRef = null
                }
            }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    fun getCurrentActivity(): Activity? = activityRef?.get()
}

class AndroidPlatformAdProvider(
    private val context: Context
) : PlatformAdProvider {

    companion object {
        private const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-6577778064973409/2495772529"
        private const val REWARDED_AD_UNIT_ID = "ca-app-pub-6577778064973409/4039954339"
    }

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    init {
        loadInterstitialAd()
        loadRewardedAd()
    }

    override fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(context, INTERSTITIAL_AD_UNIT_ID, adRequest, object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) {
                interstitialAd = ad
                Napier.d("AdMob: Interstitial ad loaded successfully")
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                interstitialAd = null
                Napier.w("AdMob: Interstitial ad failed to load: ${error.message}")
            }
        })
    }

    override fun showInterstitialAd(onClosed: () -> Unit) {
        val activity = ActivityLifecycleTracker.getCurrentActivity()
        val ad = interstitialAd
        if (activity != null && ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    loadInterstitialAd()
                    onClosed()
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    interstitialAd = null
                    loadInterstitialAd()
                    onClosed()
                }
            }
            ad.show(activity)
        } else {
            val currentActivity = activity ?: ActivityLifecycleTracker.getCurrentActivity()
            if (currentActivity == null) {
                onClosed()
                return
            }
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(context, INTERSTITIAL_AD_UNIT_ID, adRequest, object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(loadedAd: InterstitialAd) {
                    interstitialAd = loadedAd
                    loadedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            loadInterstitialAd()
                            onClosed()
                        }
                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            interstitialAd = null
                            loadInterstitialAd()
                            onClosed()
                        }
                    }
                    loadedAd.show(currentActivity)
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    onClosed()
                }
            })
        }
    }

    override fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(context, REWARDED_AD_UNIT_ID, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
                rewardedAd = ad
                Napier.d("AdMob: Rewarded ad loaded successfully")
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                rewardedAd = null
                Napier.w("AdMob: Rewarded ad failed to load: ${error.message}")
            }
        })
    }

    override fun showRewardedAd(userUid: String, onRewardEarned: (tokens: Int) -> Unit, onClosed: () -> Unit) {
        val activity = ActivityLifecycleTracker.getCurrentActivity()
        val ad = rewardedAd
        if (activity != null && ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    loadRewardedAd()
                    onClosed()
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    rewardedAd = null
                    loadRewardedAd()
                    onClosed()
                }
            }
            ad.show(activity) { rewardItem ->
                val rewardAmount = if (rewardItem.amount > 0) rewardItem.amount else Contract.AD_REWARD_TOKENS
                onRewardEarned(rewardAmount)
            }
        } else {
            ToastManager.show(Res.string.ad_loading, ToastType.INFO)
            val currentActivity = activity ?: ActivityLifecycleTracker.getCurrentActivity()
            if (currentActivity == null) {
                ToastManager.show(Res.string.ad_failed_to_open, ToastType.ERROR)
                onClosed()
                return
            }
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(context, REWARDED_AD_UNIT_ID, adRequest, object : RewardedAdLoadCallback() {
                override fun onAdLoaded(loadedAd: RewardedAd) {
                    rewardedAd = loadedAd
                    loadedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            rewardedAd = null
                            loadRewardedAd()
                            onClosed()
                        }
                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            rewardedAd = null
                            loadRewardedAd()
                            onClosed()
                        }
                    }
                    loadedAd.show(currentActivity) { rewardItem ->
                        val rewardAmount = if (rewardItem.amount > 0) rewardItem.amount else Contract.AD_REWARD_TOKENS
                        onRewardEarned(rewardAmount)
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    ToastManager.show(Res.string.ad_not_available, ToastType.ERROR)
                    onClosed()
                }
            })
        }
    }
}
