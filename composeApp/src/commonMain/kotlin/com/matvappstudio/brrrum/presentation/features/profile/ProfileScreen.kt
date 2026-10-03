package com.matvappstudio.brrrum.presentation.features.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_arrow_dropdown
import brrrum.composeapp.generated.resources.token
import coil3.compose.AsyncImage
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.features.profile.components.AuthDialog
import com.matvappstudio.brrrum.presentation.features.profile.components.TokenPacksBottomSheet
import com.matvappstudio.brrrum.presentation.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.GoldGradient
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.presentation.theme.SilverGradient
import com.matvappstudio.brrrum.presentation.theme.SteelGradient
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import org.jetbrains.compose.resources.painterResource

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel
) {
    val navController = LocalNavController.current
    val uiState by viewModel.uiState.collectAsState()

    var selectedTierForUpgrade by remember { mutableStateOf<SubscriptionTier?>(null) }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { msg ->
            ToastManager.show(msg, ToastType.INFO)
            viewModel.clearMessage()
        }
    }

    BaseScreen(
        title = "Профіль",
        onBackClick = { navController.popBackStack() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 0.dp, vertical = 12.dp)
            ) {
                // --- 1. User Header Card ---
                UserHeaderCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    profile = uiState.userProfile,
                    onAuthClick = { viewModel.authenticateUser() },
                    onSignOutClick = { viewModel.signOut() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // --- 2. Token Balance & Actions Card ---
                TokenBalanceCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    tokenBalance = uiState.userProfile.tokenBalance,
                    transactions = uiState.transactions,
                    isHistoryExpanded = uiState.isHistoryExpanded,
                    onToggleHistory = { viewModel.toggleHistoryExpanded() },
                    onBuyTokensClick = { viewModel.openTokenPacksSheet() },
                    onEarnTokensClick = { viewModel.watchRewardedAd() }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // --- 3. Subscriptions Section ---
                Text(
                    text = "Тарифні підписки",
                    style = MaterialTheme.typography.titleMedium,
                    color = AppWhite,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Montserrat,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                )

                SubscriptionCardsRow(
                    activeTier = uiState.userProfile.subscriptionTier,
                    selectedTier = selectedTierForUpgrade ?: uiState.userProfile.subscriptionTier,
                    onSelectTier = { selectedTierForUpgrade = it }
                )

                selectedTierForUpgrade?.let { targetTier ->
                    if (targetTier != uiState.userProfile.subscriptionTier) {
                        Spacer(modifier = Modifier.height(16.dp))
                        AppTealButton(
                            text = "Оновити підписку до ${targetTier.displayName}",
                            onClick = { viewModel.upgradeSubscription(targetTier) },
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                                .height(48.dp)
                        )
                    }
                }

                // --- 4. Delete Account Button (Only for registered users) ---
                if (!uiState.userProfile.isAnonymous) {
                    Spacer(modifier = Modifier.height(20.dp))

                    AppStrokeButton(
                        text = "Видалити акаунт",
                        onClick = { viewModel.openDeleteConfirmDialog() },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .height(44.dp)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }

            // --- Token Packs Bottom Sheet ---
            TokenPacksBottomSheet(
                isVisible = uiState.showTokenPacksSheet,
                onDismiss = { viewModel.closeTokenPacksSheet() },
                onBuyPack = { pack -> viewModel.buyTokenPack(pack) }
            )

            // --- Auth Dialog ---
            if (uiState.showAuthDialog) {
                AuthDialog(
                    onDismiss = { viewModel.closeAuthDialog() },
                    onGoogleSignInClick = { viewModel.signInWithGoogle() },
                    onSignIn = { email, pass -> viewModel.signIn(email, pass) },
                    onSignUp = { email, pass, name -> viewModel.signUp(email, pass, name) }
                )
            }

            // --- Delete Account Confirmation Dialog ---
            if (uiState.showDeleteConfirmDialog) {
                AppAlertDialog(
                    onDismissRequest = { viewModel.closeDeleteConfirmDialog() },
                    title = "Видалити акаунт?",
                    subtitle = "Ви впевнені, що хочете видалити акаунт? Усі дані, підписка та баланс токенів будуть втрачені назавжди."
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AppOrangeButton(
                            text = "Видалити",
                            onClick = { viewModel.deleteAccount() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AppStrokeButton(
                            text = "Скасувати",
                            onClick = { viewModel.closeDeleteConfirmDialog() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserHeaderCard(
    modifier: Modifier = Modifier,
    profile: UserProfile,
    onAuthClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppCardBg)
            .border(1.dp, AppTeal.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AppTeal.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!profile.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile.photoUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = AppTeal,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = if (profile.isAnonymous) "Гостьовий Акаунт" else (profile.displayName.takeIf { !it.isNullOrBlank() }
                            ?: profile.email.takeIf { !it.isNullOrBlank() }
                            ?: "Користувач"),
                        style = MaterialTheme.typography.titleLarge,
                        color = AppWhite,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Montserrat
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (profile.isAnonymous) "Увійдіть для отримання 50 токенів" else (profile.email.takeIf { !it.isNullOrBlank() }
                            ?: "Авторизовано"),
                        style = MaterialTheme.typography.bodySmall,
                        color = AppGray,
                        fontFamily = Montserrat
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (profile.isAnonymous) {
                AppOrangeButton(
                    text = "Увійти (+50 токенів)",
                    onClick = onAuthClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                )
            } else {
                AppStrokeButton(
                    text = "Вийти з акаунта",
                    onClick = onSignOutClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                )
            }
        }
    }
}

@Composable
private fun TokenBalanceCard(
    modifier: Modifier = Modifier,
    tokenBalance: Int,
    transactions: List<TokenTransaction>,
    isHistoryExpanded: Boolean,
    onToggleHistory: () -> Unit,
    onBuyTokensClick: () -> Unit,
    onEarnTokensClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppCardBg)
            .border(1.dp, AppTeal.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Баланс Токенів",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppGray,
                        fontFamily = Montserrat
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$tokenBalance",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AppWhite,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Montserrat
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            painter = painterResource(Res.drawable.token),
                            contentDescription = "Token",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppOrangeButton(
                    text = "Купити токени",
                    onClick = onBuyTokensClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                )

                AppStrokeButton(
                    text = "Отримати (+5)",
                    onClick = onEarnTokensClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Expandable History Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleHistory() }
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Історія отримання та витрат",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppTeal,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = Montserrat
                )

                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_dropdown),
                    contentDescription = "Expand History",
                    tint = AppTeal,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer(rotationZ = if (isHistoryExpanded) 180f else 0f)
                )
            }

            AnimatedVisibility(
                visible = isHistoryExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    if (transactions.isEmpty()) {
                        Text(
                            text = "Історія операцій порожня",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppGray,
                            fontFamily = Montserrat,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        transactions.forEach { tx ->
                            TransactionItemRow(tx)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionItemRow(tx: TokenTransaction) {
    val isPositive = tx.amount > 0
    val amountColor = if (isPositive) AppGreen else AppRed

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AppBackground)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tx.description,
                style = MaterialTheme.typography.bodySmall,
                color = AppWhite,
                fontWeight = FontWeight.Medium,
                fontFamily = Montserrat
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = if (isPositive) "+${tx.amount}" else "${tx.amount}",
            style = MaterialTheme.typography.titleMedium,
            color = amountColor,
            fontWeight = FontWeight.Bold,
            fontFamily = Montserrat
        )
    }
}

@Composable
private fun SubscriptionCardsRow(
    activeTier: SubscriptionTier,
    selectedTier: SubscriptionTier,
    onSelectTier: (SubscriptionTier) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(start = 16.dp)
    ) {
        items(SubscriptionTier.entries) { tier ->
            val isActive = tier == activeTier
            val isSelected = tier == selectedTier

            val isDarkCard = tier == SubscriptionTier.STEEL
            val cardTextColor: Color = if (isDarkCard) AppWhite else AppGrayDark
            val accentTextColor: Color = if (isDarkCard) AppTeal else AppGrayDark
            val subTextColor: Color = if (isDarkCard) AppGray else AppGrayDark

            val borderColor = when {
                isActive -> AppOrange
                isSelected -> cardTextColor.copy(alpha = 0.6f)
                else -> cardTextColor.copy(alpha = 0.2f)
            }

            val bgBrush = when (tier) {
                SubscriptionTier.STEEL -> SteelGradient
                SubscriptionTier.SILVER -> SilverGradient
                SubscriptionTier.GOLD -> GoldGradient
            }

            Box(
                modifier = Modifier
                    .width(200.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bgBrush)
                    .border(
                        if (isActive || isSelected) 2.dp else 1.dp,
                        borderColor,
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectTier(tier) }
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tier.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = cardTextColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Montserrat
                        )

                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isDarkCard) AppTeal else AppGrayDark)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "АКТИВНА",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDarkCard) AppBackground else AppWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = Montserrat,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${tier.monthlyTokens} токенів / міс",
                        style = MaterialTheme.typography.bodyMedium,
                        color = accentTextColor,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = Montserrat
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (tier.hasAds) "З рекламою" else "Без реклами (Ad-Free)",
                        style = MaterialTheme.typography.bodySmall,
                        color = subTextColor,
                        fontFamily = Montserrat
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Дашборди: ${if (tier.maxCustomDashboards == Int.MAX_VALUE) "∞" else tier.maxCustomDashboards}",
                        style = MaterialTheme.typography.bodySmall,
                        color = subTextColor,
                        fontFamily = Montserrat
                    )
                }
            }
        }
    }
}
