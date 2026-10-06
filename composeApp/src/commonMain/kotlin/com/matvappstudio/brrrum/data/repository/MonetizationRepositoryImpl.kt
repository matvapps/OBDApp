package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.remote.firestore.RemoteTokenDataSource
import com.matvappstudio.brrrum.domain.model.SubscriptionPeriod
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.TransactionType
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.domain.model.UserSubscription
import com.matvappstudio.brrrum.domain.repository.AuthRepository
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.TokenAnimationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MonetizationRepositoryImpl(
    private val prefsRepo: PrefsRepo,
    private val authRepository: AuthRepository,
    private val remoteDataSource: RemoteTokenDataSource
) : MonetizationRepository {

    private val scope = CoroutineScope(Dispatchers.Default)

    private val _userProfile = MutableStateFlow(
        UserProfile(
            uid = authRepository.currentUser.value?.uid ?: "guest_user",
            email = authRepository.currentUser.value?.email,
            displayName = authRepository.currentUser.value?.displayName,
            photoUrl = authRepository.currentUser.value?.photoUrl,
            isAnonymous = authRepository.currentUser.value?.isAnonymous ?: true,
            subscription = UserSubscription(
                tier = SubscriptionTier.entries.find { it.id == prefsRepo.subscriptionTier } ?: SubscriptionTier.STEEL,
                period = SubscriptionPeriod.entries.find { it.id == prefsRepo.subscriptionPeriod } ?: SubscriptionPeriod.MONTHLY,
                expiresAt = if (prefsRepo.subscriptionExpiresAt > 0) prefsRepo.subscriptionExpiresAt else null
            ),
            tokenBalance = prefsRepo.tokenBalance,
            hasReceivedWelcomeBonus = if (authRepository.currentUser.value?.isAnonymous == true) false else prefsRepo.hasReceivedWelcomeBonus,
            dailyAdWatchCount = prefsRepo.dailyAdWatchCount,
            lastAdWatchDate = prefsRepo.lastAdWatchDate
        )
    )
    override val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _transactions = MutableStateFlow<List<TokenTransaction>>(emptyList())
    override val transactions: StateFlow<List<TokenTransaction>> = _transactions.asStateFlow()

    private fun isRemoteUser(profile: UserProfile): Boolean = !profile.isAnonymous && !profile.uid.startsWith("guest")

    init {
        scope.launch {
            authRepository.currentUser.collect { authUser ->
                if (authUser != null) {
                    val deviceId = prefsRepo.deviceId
                    val authUid = authUser.uid
                    val isRealUser = !authUser.isAnonymous && !authUid.startsWith("guest")
                    if (isRealUser) {
                        grantWelcomeBonusIfEligible()
                    }
                    val activeUid = if (isRealUser) {
                        authUid
                    } else {
                        val remoteGuest = remoteDataSource.getGuestProfileByDeviceId(deviceId)
                        remoteGuest?.uid ?: authUid
                    }

                    scope.launch {
                        val existing = remoteDataSource.getUserProfile(activeUid)
                        if (existing == null) {
                            val initialProfile = UserProfile(
                                uid = activeUid,
                                email = authUser.email,
                                displayName = authUser.displayName,
                                photoUrl = authUser.photoUrl,
                                isAnonymous = authUser.isAnonymous,
                                deviceId = deviceId,
                                tokenBalance = prefsRepo.tokenBalance,
                                subscription = UserSubscription(tier = SubscriptionTier.STEEL),
                                hasReceivedWelcomeBonus = if (authUser.isAnonymous) false else prefsRepo.hasReceivedWelcomeBonus
                            )
                            remoteDataSource.saveUserProfile(initialProfile)
                        } else if (isRealUser && existing.isAnonymous) {
                            val updated = existing.copy(
                                uid = authUid,
                                email = authUser.email ?: existing.email,
                                displayName = authUser.displayName ?: existing.displayName,
                                photoUrl = authUser.photoUrl ?: existing.photoUrl,
                                isAnonymous = false
                            )
                            remoteDataSource.saveUserProfile(updated)
                        }

                        remoteDataSource.observeUserProfile(activeUid).collect { remoteProfile ->
                            if (remoteProfile != null) {
                                val name = authUser.displayName.takeIf { !it.isNullOrBlank() } ?: remoteProfile.displayName
                                val mail = authUser.email.takeIf { !it.isNullOrBlank() } ?: remoteProfile.email
                                val photo = authUser.photoUrl.takeIf { !it.isNullOrBlank() } ?: remoteProfile.photoUrl

                                val merged = remoteProfile.copy(
                                    uid = activeUid,
                                    email = mail,
                                    displayName = name,
                                    photoUrl = photo,
                                    isAnonymous = authUser.isAnonymous,
                                    deviceId = deviceId
                                )
                                _userProfile.value = merged
                                prefsRepo.tokenBalance = merged.tokenBalance
                                prefsRepo.subscriptionTier = merged.subscription.tier.id
                                prefsRepo.hasReceivedWelcomeBonus = merged.hasReceivedWelcomeBonus
                            }
                        }
                    }

                    scope.launch {
                        remoteDataSource.observeTransactions(activeUid).collect { txs ->
                            _transactions.value = txs
                        }
                    }
                }
            }
        }
    }

    override fun getTokenBalance(): Int {
        return _userProfile.value.tokenBalance
    }

    override fun getSubscriptionTier(): SubscriptionTier {
        return _userProfile.value.subscription.tier
    }

    override fun canAfford(cost: Int): Boolean {
        return getTokenBalance() >= cost
    }

    override suspend fun deductTokens(cost: Int, description: String): Boolean {
        if (!canAfford(cost)) return false
        val newBalance = getTokenBalance() - cost
        prefsRepo.tokenBalance = newBalance

        _userProfile.update { it.copy(tokenBalance = newBalance) }
        TokenAnimationManager.show(-cost)

        val tx = TokenTransaction(
            id = "tx_${currentTimeMillis()}",
            timestamp = currentTimeMillis(),
            amount = -cost,
            type = TransactionType.ANALYSIS_SPENT
        )
        _transactions.update { listOf(tx) + it }

        if (isRemoteUser(_userProfile.value)) {
            remoteDataSource.updateTokenBalance(_userProfile.value.uid, newBalance, tx)
        }
        return true
    }

    override suspend fun addTokens(amount: Int, type: TransactionType, description: String) {
        val newBalance = getTokenBalance() + amount
        prefsRepo.tokenBalance = newBalance
        _userProfile.update { it.copy(tokenBalance = newBalance) }
        TokenAnimationManager.show(amount)

        val tx = TokenTransaction(
            id = "tx_${currentTimeMillis()}",
            timestamp = currentTimeMillis(),
            amount = amount,
            type = type
        )
        _transactions.update { listOf(tx) + it }

        if (isRemoteUser(_userProfile.value)) {
            remoteDataSource.updateTokenBalance(_userProfile.value.uid, newBalance, tx)
        }
    }

    override suspend fun setSubscriptionTier(tier: SubscriptionTier, expiresAt: Long?, period: SubscriptionPeriod) {
        prefsRepo.subscriptionTier = tier.id
        prefsRepo.subscriptionPeriod = period.id
        if (expiresAt != null) {
            prefsRepo.subscriptionExpiresAt = expiresAt
        }
        _userProfile.update {
            it.copy(
                subscription = it.subscription.copy(
                    tier = tier,
                    period = period,
                    expiresAt = expiresAt
                )
            )
        }
        if (isRemoteUser(_userProfile.value)) {
            remoteDataSource.saveUserProfile(_userProfile.value)
        }
    }

    override suspend fun grantWelcomeBonusIfEligible(): Boolean {
        val authUser = authRepository.currentUser.value ?: return false
        if (authUser.isAnonymous || authUser.uid.startsWith("guest")) return false

        val uid = authUser.uid
        val remoteProfile = remoteDataSource.getUserProfile(uid)
        val isAlreadyReceived = remoteProfile?.hasReceivedWelcomeBonus == true
        if (!isAlreadyReceived) {
            syncWithRemote()
        }
        return !isAlreadyReceived
    }

    override suspend fun syncWithRemote() {
        val authUser = authRepository.currentUser.value
        val uid = authUser?.uid ?: _userProfile.value.uid
        val isRealUser = authUser != null && !authUser.isAnonymous && !uid.startsWith("guest")

        if (authUser != null && isRealUser) {
            val remote = remoteDataSource.getUserProfile(uid)
            val mail = authUser.email.takeIf { !it.isNullOrBlank() } ?: remote?.email
            val name = authUser.displayName.takeIf { !it.isNullOrBlank() } ?: remote?.displayName
            val photo = authUser.photoUrl.takeIf { !it.isNullOrBlank() } ?: remote?.photoUrl

            val mergedProfile = if (remote != null) {
                remote.copy(
                    uid = uid,
                    email = mail,
                    displayName = name,
                    photoUrl = photo,
                    isAnonymous = false
                )
            } else {
                UserProfile(
                    uid = uid,
                    email = mail,
                    displayName = name,
                    photoUrl = photo,
                    isAnonymous = false,
                    tokenBalance = prefsRepo.tokenBalance,
                    subscription = UserSubscription(tier = SubscriptionTier.STEEL),
                    hasReceivedWelcomeBonus = prefsRepo.hasReceivedWelcomeBonus
                )
            }

            remoteDataSource.saveUserProfile(mergedProfile)
            _userProfile.value = mergedProfile

            prefsRepo.tokenBalance = mergedProfile.tokenBalance
            prefsRepo.subscriptionTier = mergedProfile.subscription.tier.id
            prefsRepo.hasReceivedWelcomeBonus = mergedProfile.hasReceivedWelcomeBonus

            val remoteTxs = remoteDataSource.getTransactions(uid)
            if (remoteTxs.isNotEmpty()) {
                _transactions.value = remoteTxs
            }
        }
    }

    override suspend fun resetToGuest() {
        prefsRepo.resetDeviceId()
        prefsRepo.tokenBalance = 10
        prefsRepo.subscriptionTier = "steel"
        prefsRepo.subscriptionExpiresAt = 0L
        prefsRepo.hasReceivedWelcomeBonus = false
        val guestProfile = UserProfile(
            uid = "guest_${currentTimeMillis()}",
            isAnonymous = true,
            deviceId = prefsRepo.deviceId,
            tokenBalance = 10,
            subscription = UserSubscription(tier = SubscriptionTier.STEEL),
            hasReceivedWelcomeBonus = false
        )
        _userProfile.value = guestProfile
        _transactions.value = emptyList()
    }

    override suspend fun deleteUserData(uid: String) {
        if (!uid.startsWith("guest")) {
            remoteDataSource.deleteUserData(uid)
        }
    }

    override suspend fun deleteUserDataByEmail(email: String) {
        if (email.isNotBlank()) {
            remoteDataSource.deleteUserDataByEmail(email)
        }
    }

    override suspend fun updateLastPurchaseToken(uid: String, purchaseToken: String) {
        if (uid.isNotBlank()) {
            remoteDataSource.updateLastPurchaseToken(uid, purchaseToken)
        }
    }

    override suspend fun savePendingPurchase(uid: String, purchaseToken: String, sku: String, period: String) {
        if (uid.isNotBlank()) {
            remoteDataSource.savePendingPurchase(uid, purchaseToken, sku, period)
        }
    }

    override fun canWatchAd(): Boolean {
        val today = DateTimeUtils.getTodayDateString()
        val profile = _userProfile.value
        val count = if (profile.lastAdWatchDate == today) profile.dailyAdWatchCount else 0
        return count < 5
    }

    override suspend fun recordAdWatched(amount: Int) {
        val today = DateTimeUtils.getTodayDateString()
        val profile = _userProfile.value
        val currentCount = if (profile.lastAdWatchDate == today) profile.dailyAdWatchCount else 0
        val newCount = currentCount + 1

        prefsRepo.dailyAdWatchCount = newCount
        prefsRepo.lastAdWatchDate = today

        _userProfile.update {
            it.copy(
                dailyAdWatchCount = newCount,
                lastAdWatchDate = today
            )
        }

        addTokens(
            amount = amount,
            type = TransactionType.REWARDED_AD,
            description = "Перегляд відеореклами (+$amount токенів)"
        )

        if (isRemoteUser(_userProfile.value)) {
            remoteDataSource.saveUserProfile(_userProfile.value)
        }
    }

    private fun currentTimeMillis(): Long {
        return PlatformUtils.currentTimeMillis()
    }
}
