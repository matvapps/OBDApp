package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.remote.firestore.RemoteTokenDataSource
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.TransactionType
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.domain.repository.AuthRepository
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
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
            subscriptionTier = SubscriptionTier.entries.find { it.id == prefsRepo.subscriptionTier } ?: SubscriptionTier.STEEL,
            subscriptionExpiresAt = if (prefsRepo.subscriptionExpiresAt > 0) prefsRepo.subscriptionExpiresAt else null,
            tokenBalance = prefsRepo.tokenBalance,
            hasReceivedWelcomeBonus = prefsRepo.hasReceivedWelcomeBonus,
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
                    val isRealUser = !authUser.isAnonymous && !authUser.uid.startsWith("guest")
                    val remoteProfile = if (isRealUser) remoteDataSource.getUserProfile(authUser.uid) else null
                    val remoteTxs = if (isRealUser) remoteDataSource.getTransactions(authUser.uid) else emptyList()
                    val name = authUser.displayName.takeIf { !it.isNullOrBlank() }
                        ?: remoteProfile?.displayName.takeIf { !it.isNullOrBlank() }
                    val mail = authUser.email.takeIf { !it.isNullOrBlank() }
                        ?: remoteProfile?.email.takeIf { !it.isNullOrBlank() }
                    val photo = authUser.photoUrl.takeIf { !it.isNullOrBlank() }
                        ?: remoteProfile?.photoUrl.takeIf { !it.isNullOrBlank() }

                    val updatedProfile = if (remoteProfile != null) {
                        remoteProfile.copy(
                            uid = authUser.uid,
                            email = mail,
                            displayName = name,
                            photoUrl = photo,
                            isAnonymous = authUser.isAnonymous
                        )
                    } else {
                        UserProfile(
                            uid = authUser.uid,
                            email = mail,
                            displayName = name,
                            photoUrl = photo,
                            isAnonymous = authUser.isAnonymous,
                            tokenBalance = prefsRepo.tokenBalance,
                            subscriptionTier = SubscriptionTier.STEEL,
                            hasReceivedWelcomeBonus = prefsRepo.hasReceivedWelcomeBonus
                        )
                    }
                    if (isRealUser) {
                        remoteDataSource.saveUserProfile(updatedProfile)
                    }
                    _userProfile.value = updatedProfile
                    if (remoteTxs.isNotEmpty()) {
                        _transactions.value = remoteTxs
                    }
                    prefsRepo.tokenBalance = updatedProfile.tokenBalance
                    prefsRepo.subscriptionTier = updatedProfile.subscriptionTier.id
                    prefsRepo.hasReceivedWelcomeBonus = updatedProfile.hasReceivedWelcomeBonus
                }
            }
        }
    }

    override fun getTokenBalance(): Int {
        return _userProfile.value.tokenBalance
    }

    override fun getSubscriptionTier(): SubscriptionTier {
        return _userProfile.value.subscriptionTier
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
            type = TransactionType.ANALYSIS_SPENT,
            description = description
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
            type = type,
            description = description
        )
        _transactions.update { listOf(tx) + it }

        if (isRemoteUser(_userProfile.value)) {
            remoteDataSource.updateTokenBalance(_userProfile.value.uid, newBalance, tx)
        }
    }

    override suspend fun setSubscriptionTier(tier: SubscriptionTier, expiresAt: Long?) {
        prefsRepo.subscriptionTier = tier.id
        if (expiresAt != null) {
            prefsRepo.subscriptionExpiresAt = expiresAt
        }
        _userProfile.update {
            it.copy(
                subscriptionTier = tier,
                subscriptionExpiresAt = expiresAt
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
        if (remoteProfile?.hasReceivedWelcomeBonus == true) return false

        val granted = remoteDataSource.grantWelcomeBonusAtomic(uid)

        if (granted) {
            prefsRepo.hasReceivedWelcomeBonus = true
            addTokens(50, TransactionType.WELCOME_BONUS, "Вітальний бонус за реєстрацію")
            _userProfile.update {
                it.copy(
                    uid = uid,
                    email = authUser.email ?: it.email,
                    displayName = authUser.displayName ?: it.displayName,
                    isAnonymous = false,
                    hasReceivedWelcomeBonus = true
                )
            }
        }
        return granted
    }

    override suspend fun syncWithRemote() {
        val uid = _userProfile.value.uid
        if (!uid.startsWith("guest")) {
            val remote = remoteDataSource.getUserProfile(uid)
            if (remote != null) {
                _userProfile.value = remote
                prefsRepo.tokenBalance = remote.tokenBalance
                prefsRepo.subscriptionTier = remote.subscriptionTier.id
                prefsRepo.hasReceivedWelcomeBonus = remote.hasReceivedWelcomeBonus
            }
        }
    }

    override suspend fun resetToGuest() {
        prefsRepo.tokenBalance = 10
        prefsRepo.subscriptionTier = "steel"
        prefsRepo.subscriptionExpiresAt = 0L
        // NOTE: We do NOT reset hasReceivedWelcomeBonus to prevent token farming!
        val guestProfile = UserProfile(
            uid = "guest_${currentTimeMillis()}",
            isAnonymous = true,
            tokenBalance = 10,
            subscriptionTier = SubscriptionTier.STEEL,
            hasReceivedWelcomeBonus = prefsRepo.hasReceivedWelcomeBonus
        )
        _userProfile.value = guestProfile
        _transactions.value = emptyList()
    }

    private fun currentTimeMillis(): Long {
        return 1700000000000L
    }
}
