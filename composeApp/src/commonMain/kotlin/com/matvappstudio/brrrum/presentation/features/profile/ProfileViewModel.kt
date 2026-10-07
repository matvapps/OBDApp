package com.matvappstudio.brrrum.presentation.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.model.MarketProduct
import com.matvappstudio.brrrum.domain.model.SubscriptionPeriod
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenPack
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.domain.repository.AuthRepository
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.presentation.components.ads.AdManager
import com.matvappstudio.brrrum.presentation.components.billing.BillingProvider
import com.matvappstudio.brrrum.utils.analytics.AnalyticsManager
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val userProfile: UserProfile = UserProfile(uid = "guest"),
    val transactions: List<TokenTransaction> = emptyList(),
    val isHistoryExpanded: Boolean = false,
    val showTokenPacksSheet: Boolean = false,
    val showAuthDialog: Boolean = false,
    val showDeleteConfirmDialog: Boolean = false,
    val isPendingAccountDeletion: Boolean = false,
    val isLoading: Boolean = false,
    val message: String? = null,
    val selectedPeriod: SubscriptionPeriod = SubscriptionPeriod.MONTHLY,
    val marketProducts: Map<String, MarketProduct> = emptyMap()
)

class ProfileViewModel(
    private val monetizationRepository: MonetizationRepository,
    private val authRepository: AuthRepository,
    private val billingProvider: BillingProvider,
    private val adManager: AdManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            monetizationRepository.userProfile.collect { profile ->
                _uiState.update { it.copy(userProfile = profile) }
                AnalyticsManager.userId = profile.uid
            }
        }
        viewModelScope.launch {
            monetizationRepository.transactions.collect { txs ->
                _uiState.update { it.copy(transactions = txs) }
            }
        }
        viewModelScope.launch {
            billingProvider.marketProductsFlow.collect { products ->
                _uiState.update { it.copy(marketProducts = products) }
            }
        }
        viewModelScope.launch {
            billingProvider.isProcessingPurchase.collect { processing ->
                _uiState.update {
                    it.copy(
                        isLoading = processing,
                    )
                }
            }
        }
    }

    fun toggleHistoryExpanded() {
        _uiState.update { it.copy(isHistoryExpanded = !it.isHistoryExpanded) }
    }

    fun openTokenPacksSheet() {
        _uiState.update { it.copy(showTokenPacksSheet = true) }
        AnalyticsManager.logPaywallShown("token_packs")
    }

    fun closeTokenPacksSheet() {
        _uiState.update { it.copy(showTokenPacksSheet = false) }
    }

    fun openAuthDialog() {
        _uiState.update { it.copy(showAuthDialog = true) }
    }

    fun closeAuthDialog() {
        _uiState.update { it.copy(showAuthDialog = false) }
    }

    fun openDeleteConfirmDialog() {
        _uiState.update { it.copy(showDeleteConfirmDialog = true) }
    }

    fun closeDeleteConfirmDialog() {
        _uiState.update { it.copy(showDeleteConfirmDialog = false) }
    }

    fun signIn(email: String, pass: String) {
        viewModelScope.launch {
            val result = authRepository.signInWithEmail(email, pass)
            if (result.isSuccess) {
                closeAuthDialog()
                monetizationRepository.grantWelcomeBonusIfEligible()
                if (uiState.value.isPendingAccountDeletion) {
                    _uiState.update { it.copy(isPendingAccountDeletion = false) }
                    deleteAccount()
                } else {
                    _uiState.update { it.copy(message = "Успішний вхід!") }
                }
            } else {
                _uiState.update { it.copy(message = "Помилка входу: ${result.exceptionOrNull()?.message}") }
            }
        }
    }

    fun signUp(email: String, pass: String, name: String) {
        viewModelScope.launch {
            val result = authRepository.signUpWithEmail(email, pass, name)
            if (result.isSuccess) {
                closeAuthDialog()
                monetizationRepository.grantWelcomeBonusIfEligible()
                if (uiState.value.isPendingAccountDeletion) {
                    _uiState.update { it.copy(isPendingAccountDeletion = false) }
                    deleteAccount()
                } else {
                    _uiState.update { it.copy(message = "Реєстрація успішна!") }
                }
            } else {
                _uiState.update { it.copy(message = "Помилка реєстрації: ${result.exceptionOrNull()?.message}") }
            }
        }
    }

    fun signInWithGoogle() {
        viewModelScope.launch {
            val result = authRepository.signInWithGoogle()
            if (result.isSuccess) {
                closeAuthDialog()
                monetizationRepository.grantWelcomeBonusIfEligible()
                if (uiState.value.isPendingAccountDeletion) {
                    _uiState.update { it.copy(isPendingAccountDeletion = false) }
                    deleteAccount()
                } else {
                    _uiState.update { it.copy(message = "Вхід через Google успішний!") }
                }
            } else {
                _uiState.update { it.copy(message = "Помилка входу через Google: ${result.exceptionOrNull()?.message}") }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            monetizationRepository.resetToGuest()
            _uiState.update { it.copy(isPendingAccountDeletion = false, message = "Ви вийшли з акаунта.") }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            closeDeleteConfirmDialog()

            // 1. Delete Firebase Auth user FIRST (if re-login is required, this fails without touching Firestore)
            val result = authRepository.deleteAccount()
            if (result.isSuccess) {
                // 2. Auth deletion succeeded and Firestore data was cleaned up
                monetizationRepository.resetToGuest()
                _uiState.update { it.copy(isPendingAccountDeletion = false, message = "Акаунт успішно видалено.") }
            } else {
                val err = result.exceptionOrNull()?.message ?: "Помилка"
                val isRecentLoginRequired = err.contains("recent-login", ignoreCase = true) ||
                        err.contains("recent", ignoreCase = true) ||
                        err.contains("sensitive", ignoreCase = true) ||
                        err.contains("credential", ignoreCase = true)

                if (isRecentLoginRequired) {
                    _uiState.update {
                        it.copy(
                            isPendingAccountDeletion = true,
                            message = "Для підтвердження видалення акаунта потрібно повторно увійти."
                        )
                    }
                    openAuthDialog()
                } else {
                    _uiState.update { it.copy(message = "Помилка видалення акаунта: $err") }
                }
            }
        }
    }

    fun watchRewardedAd() {
        if (!monetizationRepository.canWatchAd()) {
            _uiState.update { it.copy(message = "Ви досягли лімиту переглядів реклами на сьогодні (макс. 5)") }
            return
        }

        adManager.showRewardedAd(
            onRewardEarned = { rewardTokens ->
                viewModelScope.launch {
                    monetizationRepository.recordAdWatched(rewardTokens)
                }
            },
            onClosed = {}
        )
    }

    fun buyTokenPack(pack: TokenPack) {
        billingProvider.launchPurchaseFlow(pack.id, false)
        AnalyticsManager.logTokenPurchased(pack.id)
        closeTokenPacksSheet()
    }

    fun selectPeriod(period: SubscriptionPeriod) {
        Napier.d("ProfileViewModel: selectPeriod ${period.id}")
        _uiState.update { it.copy(selectedPeriod = period) }
    }

    fun upgradeSubscription(tier: SubscriptionTier) {
        val productId = if (tier == SubscriptionTier.SILVER) "silver_subscription" else "gold_subscription"
        val period = uiState.value.selectedPeriod
        Napier.d("ProfileViewModel: upgradeSubscription tier=${tier.id}, period=${period.id}")
        billingProvider.launchPurchaseFlow(productId, true, period)
        AnalyticsManager.logSubscriptionUpgraded(tier.id)
    }

    fun authenticateUser() {
        val user = authRepository.currentUser.value
        if (user == null || user.isAnonymous) {
            openAuthDialog()
        } else {
            _uiState.update { it.copy(message = "Ви вже авторизовані.") }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
