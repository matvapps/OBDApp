package com.matvappstudio.brrrum.presentation.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenPack
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.TransactionType
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.domain.repository.AuthRepository
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.presentation.components.ads.AdManager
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
    val isLoading: Boolean = false,
    val message: String? = null
)

class ProfileViewModel(
    private val monetizationRepository: MonetizationRepository,
    private val authRepository: AuthRepository,
    private val adManager: AdManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            monetizationRepository.userProfile.collect { profile ->
                _uiState.update { it.copy(userProfile = profile) }
            }
        }
        viewModelScope.launch {
            monetizationRepository.transactions.collect { txs ->
                _uiState.update { it.copy(transactions = txs) }
            }
        }
    }

    fun toggleHistoryExpanded() {
        _uiState.update { it.copy(isHistoryExpanded = !it.isHistoryExpanded) }
    }

    fun openTokenPacksSheet() {
        _uiState.update { it.copy(showTokenPacksSheet = true) }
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
                val isEligible = monetizationRepository.grantWelcomeBonusIfEligible()
                if (isEligible) {
                    _uiState.update { it.copy(message = "Успішний вхід! Отримано +50 токенів вітального бонусу.") }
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
                val isEligible = monetizationRepository.grantWelcomeBonusIfEligible()
                if (isEligible) {
                    _uiState.update { it.copy(message = "Реєстрація успішна! Отримано +50 токенів вітального бонусу.") }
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
                val isEligible = monetizationRepository.grantWelcomeBonusIfEligible()
                if (isEligible) {
                    _uiState.update { it.copy(message = "Вхід через Google успішний! Отримано +50 токенів бонусу.") }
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
            _uiState.update { it.copy(message = "Ви вийшли з акаунта.") }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            closeDeleteConfirmDialog()
            val result = authRepository.deleteAccount()
            if (result.isSuccess) {
                monetizationRepository.resetToGuest()
                _uiState.update { it.copy(message = "Акаунт успішно видалено.") }
            } else {
                val err = result.exceptionOrNull()?.message ?: "Помилка"
                val friendlyMsg = if (err.contains("recent-login", ignoreCase = true) || err.contains("credential", ignoreCase = true)) {
                    "Для видалення акаунта потрібен повторний вхід. Будь ласка, вийдіть і увійдіть знову."
                } else {
                    "Помилка видалення акаунта: $err"
                }
                _uiState.update { it.copy(message = friendlyMsg) }
            }
        }
    }

    fun watchRewardedAd() {
        adManager.showRewardedAd(
            onRewardEarned = { rewardTokens ->
                viewModelScope.launch {
                    monetizationRepository.addTokens(
                        amount = rewardTokens,
                        type = TransactionType.REWARDED_AD,
                        description = "Перегляд відеореклами (+$rewardTokens токенів)"
                    )
                    _uiState.update { it.copy(message = "Отримано +$rewardTokens токенів!") }
                }
            },
            onClosed = {}
        )
    }

    fun buyTokenPack(pack: TokenPack) {
        viewModelScope.launch {
            monetizationRepository.addTokens(
                amount = pack.tokens,
                type = TransactionType.TOPUP_PURCHASE,
                description = "Поповнення: ${pack.displayName}"
            )
            closeTokenPacksSheet()
            _uiState.update { it.copy(message = "Придбано ${pack.tokens} токенів!") }
        }
    }

    fun upgradeSubscription(tier: SubscriptionTier) {
        viewModelScope.launch {
            val durationMillis = 30L * 24 * 60 * 60 * 1000
            val expiresAt = 1700000000000L + durationMillis
            monetizationRepository.setSubscriptionTier(tier, expiresAt)
            monetizationRepository.addTokens(
                amount = tier.monthlyTokens,
                type = TransactionType.MONTHLY_GRANT,
                description = "Щомісячне нарахування для ${tier.displayName}"
            )
            _uiState.update { it.copy(message = "Підписку оновлено до ${tier.displayName}!") }
        }
    }

    fun authenticateUser() {
        val user = authRepository.currentUser.value
        if (user == null || user.isAnonymous) {
            openAuthDialog()
        } else {
            viewModelScope.launch {
                val isEligible = monetizationRepository.grantWelcomeBonusIfEligible()
                if (isEligible) {
                    _uiState.update { it.copy(message = "Авторизовано! Отримано +50 токенів вітального бонусу.") }
                } else {
                    _uiState.update { it.copy(message = "Ви вже авторизовані.") }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
