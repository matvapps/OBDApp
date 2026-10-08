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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ad_free
import brrrum.composeapp.generated.resources.authorized
import brrrum.composeapp.generated.resources.badge_active
import brrrum.composeapp.generated.resources.btn_buy_tokens
import brrrum.composeapp.generated.resources.btn_cancel
import brrrum.composeapp.generated.resources.btn_delete
import brrrum.composeapp.generated.resources.btn_earn
import brrrum.composeapp.generated.resources.btn_sign_in_bonus
import brrrum.composeapp.generated.resources.btn_sign_out
import brrrum.composeapp.generated.resources.btn_upgrade_subscription
import brrrum.composeapp.generated.resources.canceled_after_format
import brrrum.composeapp.generated.resources.car_profiles_label
import brrrum.composeapp.generated.resources.charts_label
import brrrum.composeapp.generated.resources.dashboards_label
import brrrum.composeapp.generated.resources.dialog_subtitle_delete_account
import brrrum.composeapp.generated.resources.dialog_subtitle_sign_in
import brrrum.composeapp.generated.resources.dialog_title_delete_account
import brrrum.composeapp.generated.resources.free
import brrrum.composeapp.generated.resources.guest_account
import brrrum.composeapp.generated.resources.ic_arrow_dropdown
import brrrum.composeapp.generated.resources.ic_cancel_2
import brrrum.composeapp.generated.resources.ic_delete_red
import brrrum.composeapp.generated.resources.ic_done
import brrrum.composeapp.generated.resources.limit_today
import brrrum.composeapp.generated.resources.monthly_tokens_format
import brrrum.composeapp.generated.resources.next_renewal
import brrrum.composeapp.generated.resources.period_half_yearly
import brrrum.composeapp.generated.resources.period_monthly
import brrrum.composeapp.generated.resources.period_quarterly
import brrrum.composeapp.generated.resources.selected_period_label
import brrrum.composeapp.generated.resources.subscription_active_format
import brrrum.composeapp.generated.resources.subscription_period_label
import brrrum.composeapp.generated.resources.tier_gold
import brrrum.composeapp.generated.resources.tier_silver
import brrrum.composeapp.generated.resources.tier_steel
import brrrum.composeapp.generated.resources.title_profile
import brrrum.composeapp.generated.resources.title_subscription_tiers
import brrrum.composeapp.generated.resources.toast_recent_login_required
import brrrum.composeapp.generated.resources.token
import brrrum.composeapp.generated.resources.token_balance_title
import brrrum.composeapp.generated.resources.token_history_empty
import brrrum.composeapp.generated.resources.token_history_title
import brrrum.composeapp.generated.resources.tx_analysis_spent
import brrrum.composeapp.generated.resources.tx_monthly_grant
import brrrum.composeapp.generated.resources.tx_presale_spent
import brrrum.composeapp.generated.resources.tx_rewarded_ad
import brrrum.composeapp.generated.resources.tx_test_spent
import brrrum.composeapp.generated.resources.tx_topup_purchase
import brrrum.composeapp.generated.resources.tx_welcome_bonus
import brrrum.composeapp.generated.resources.user
import brrrum.composeapp.generated.resources.welcome_bonus_subtitle
import brrrum.composeapp.generated.resources.with_ads
import coil3.compose.AsyncImage
import com.matvappstudio.brrrum.domain.model.MarketProduct
import com.matvappstudio.brrrum.domain.model.SubscriptionPeriod
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.TransactionType
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.profile.components.AuthDialog
import com.matvappstudio.brrrum.presentation.features.profile.components.TokenPacksBottomSheet
import com.matvappstudio.brrrum.presentation.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppRedBrush
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.GoldGradient
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.presentation.theme.SilverGradient
import com.matvappstudio.brrrum.presentation.theme.SteelGradient
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.PriceUtils
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round

@Composable
private fun SubscriptionPeriod.getDisplayName(): String {
    return when (this) {
        SubscriptionPeriod.MONTHLY -> stringResource(Res.string.period_monthly)
        SubscriptionPeriod.QUARTERLY -> stringResource(Res.string.period_quarterly)
        SubscriptionPeriod.HALF_YEARLY -> stringResource(Res.string.period_half_yearly)
    }
}

@Composable
private fun SubscriptionTier.getDisplayName(): String {
    return when (this) {
        SubscriptionTier.STEEL -> stringResource(Res.string.tier_steel)
        SubscriptionTier.SILVER -> stringResource(Res.string.tier_silver)
        SubscriptionTier.GOLD -> stringResource(Res.string.tier_gold)
    }
}

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel
) {
    val navController = LocalNavController.current
    val uiState by viewModel.uiState.collectAsState()

    var selectedTierForUpgrade by remember { mutableStateOf<SubscriptionTier?>(null) }

    LaunchedEffect(uiState.userProfile.subscription.tier, uiState.userProfile.subscription.period) {
        if (uiState.userProfile.subscription.tier != SubscriptionTier.STEEL && selectedTierForUpgrade == null) {
            selectedTierForUpgrade = uiState.userProfile.subscription.tier
            viewModel.selectPeriod(uiState.userProfile.subscription.period)
        }
    }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { msg ->
            ToastManager.show(msg, ToastType.INFO)
            viewModel.clearMessage()
        }
    }

    val mainScrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    BaseScreen(
        title = stringResource(Res.string.title_profile),
        onBackClick = { navController.popBackStack() },
        useTopPadding = false
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(mainScrollState)
                    .padding(top = FullToolbarHeight, bottom = 12.dp)
            ) {
                // --- 1. User Header Card ---
                UserHeaderCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    profile = uiState.userProfile,
                    onAuthClick = { viewModel.authenticateUser() },
                    onSignOutClick = { viewModel.signOut() },
                    onDeleteClick = { viewModel.openDeleteConfirmDialog() })

                Spacer(modifier = Modifier.height(16.dp))

                // --- 2. Token Balance & Actions Card ---
                TokenBalanceCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    profile = uiState.userProfile,
                    transactions = uiState.transactions,
                    isHistoryExpanded = uiState.isHistoryExpanded,
                    onToggleHistory = { viewModel.toggleHistoryExpanded() },
                    onBuyTokensClick = { viewModel.openTokenPacksSheet() },
                    onEarnTokensClick = { viewModel.watchRewardedAd() })

                Spacer(modifier = Modifier.height(20.dp))

                // --- 3. Subscriptions Section ---
                Text(
                    text = stringResource(Res.string.title_subscription_tiers),
                    style = MaterialTheme.typography.titleMedium,
                    color = AppWhite,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Montserrat,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                )

                val currentSelectedTier =
                    selectedTierForUpgrade ?: uiState.userProfile.subscription.tier
                val isPeriodSelectorEnabled = currentSelectedTier != SubscriptionTier.STEEL

                SubscriptionPeriodSelector(
                    activeTier = uiState.userProfile.subscription.tier,
                    activePeriod = uiState.userProfile.subscription.period,
                    selectedPeriod = uiState.selectedPeriod,
                    selectedTier = currentSelectedTier,
                    marketProducts = uiState.marketProducts,
                    isEnabled = isPeriodSelectorEnabled,
                    onSelectPeriod = { period ->
                        viewModel.selectPeriod(period)
                        scope.launch {
                            mainScrollState.animateScrollTo(mainScrollState.maxValue)
                        }
                    })

                Spacer(modifier = Modifier.height(14.dp))

                SubscriptionCardsRow(
                    activeTier = uiState.userProfile.subscription.tier,
                    activePeriod = uiState.userProfile.subscription.period,
                    selectedTier = selectedTierForUpgrade ?: uiState.userProfile.subscription.tier,
                    selectedPeriod = uiState.selectedPeriod,
                    marketProducts = uiState.marketProducts,
                    onSelectTier = { tier ->
                        selectedTierForUpgrade = tier
                        if (tier != SubscriptionTier.STEEL && tier == uiState.userProfile.subscription.tier) {
                            viewModel.selectPeriod(uiState.userProfile.subscription.period)
                        }
                        scope.launch {
                            mainScrollState.animateScrollTo(mainScrollState.maxValue)
                        }
                    })

                selectedTierForUpgrade?.let { targetTier ->
                    val isExactActive = (targetTier == uiState.userProfile.subscription.tier) &&
                            (targetTier == SubscriptionTier.STEEL || uiState.selectedPeriod == uiState.userProfile.subscription.period)

                    if (targetTier != SubscriptionTier.STEEL && !isExactActive) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val periodName = uiState.selectedPeriod.getDisplayName()
                        AppTealButton(
                            text = stringResource(
                                Res.string.btn_upgrade_subscription,
                                targetTier.getDisplayName(),
                                periodName
                            ),
                            onClick = { viewModel.upgradeSubscription(targetTier) },
                            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                                .height(48.dp)
                        )
                    }
                }


                Spacer(modifier = Modifier.height(60.dp))
            }

            // --- Token Packs Bottom Sheet ---
            TokenPacksBottomSheet(
                isVisible = uiState.showTokenPacksSheet,
                marketProducts = uiState.marketProducts,
                onDismiss = { viewModel.closeTokenPacksSheet() },
                onBuyPack = { pack -> viewModel.buyTokenPack(pack) })

            // --- Auth Dialog ---
            if (uiState.showAuthDialog) {
                val dialogSubtitle = if (uiState.isPendingAccountDeletion) {
                    stringResource(Res.string.toast_recent_login_required)
                } else {
                    stringResource(Res.string.dialog_subtitle_sign_in)
                }

                AuthDialog(
                    subtitle = dialogSubtitle,
                    onDismiss = { viewModel.closeAuthDialog() },
                    onGoogleSignInClick = { viewModel.signInWithGoogle() },
                    onSignIn = { email, pass -> viewModel.signIn(email, pass) },
                    onSignUp = { email, pass, name -> viewModel.signUp(email, pass, name) })
            }

            // --- Delete Account Confirmation Dialog ---
            if (uiState.showDeleteConfirmDialog) {
                AppAlertDialog(
                    onDismissRequest = { viewModel.closeDeleteConfirmDialog() },
                    title = stringResource(Res.string.dialog_title_delete_account),
                    subtitle = stringResource(Res.string.dialog_subtitle_delete_account)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AppOrangeButton(
                            text = stringResource(Res.string.btn_delete),
                            onClick = { viewModel.deleteAccount() },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AppStrokeButton(
                            text = stringResource(Res.string.btn_cancel),
                            onClick = { viewModel.closeDeleteConfirmDialog() },
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .zIndex(10f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = AppTeal)
                        if (!uiState.message.isNullOrBlank()) {
                            Text(
                                text = uiState.message ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppWhite,
                                fontFamily = Montserrat
                            )
                        }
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
    onSignOutClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val tier = profile.subscription.tier
    val bgBrush = when (tier) {
        SubscriptionTier.STEEL -> SteelGradient
        SubscriptionTier.SILVER -> SilverGradient
        SubscriptionTier.GOLD -> GoldGradient
    }
    val borderColor = AppTeal

    Box(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .background(Color.Black.copy(alpha = 0.2f))
            .border(1.5.dp, borderColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(56.dp).clip(CircleShape)
                        .background(AppWhite.copy(alpha = 0.15f)),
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
                            tint = AppWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = if (profile.isAnonymous) stringResource(Res.string.guest_account)
                        else (profile.displayName.takeIf { !it.isNullOrBlank() }
                            ?: profile.email.takeIf { !it.isNullOrBlank() }
                            ?: stringResource(Res.string.user)),
                        style = MaterialTheme.typography.titleLarge,
                        color = AppWhite,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Montserrat
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (!profile.isAnonymous)
                        Text(
                            text = (profile.email.takeIf { !it.isNullOrBlank() } ?: stringResource(
                                Res.string.authorized
                            )),
                            style = MaterialTheme.typography.bodySmall,
                            color = AppTeal.copy(alpha = 0.7f),
                            fontFamily = Montserrat
                        )

                    if (tier != SubscriptionTier.STEEL && !profile.isAnonymous) {
                        val renewalMillis = profile.subscription.expiresAt
                            ?: ((profile.subscription.subscribedAt
                                ?: PlatformUtils.currentTimeMillis()) + 30L * 24 * 60 * 60 * 1000)
                        val formattedDate = DateTimeUtils.formatDate(renewalMillis)
                        val willNotRenew = profile.subscription.willNotRenew == true
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (willNotRenew) {
                                stringResource(Res.string.canceled_after_format, formattedDate)
                            } else {
                                stringResource(
                                    Res.string.subscription_active_format,
                                    tier.getDisplayName(),
                                    profile.subscription.period.getDisplayName(),
                                    formattedDate
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (willNotRenew) AppRed else AppWhite.copy(alpha = 0.7f),
                            fontFamily = Montserrat
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (profile.isAnonymous) {
                AppOrangeButton(
                    text = stringResource(Res.string.btn_sign_in_bonus),
                    onClick = onAuthClick,
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(Res.string.welcome_bonus_subtitle),
                    style = getAppTypography().caption.copy(
                        color = AppWhite.copy(alpha = 0.5f),
                        fontFamily = Montserrat,
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Row {
                    AppOrangeButton(
                        text = stringResource(Res.string.btn_sign_out),
                        onClick = onSignOutClick,
                        modifier = Modifier.weight(3f).height(42.dp)
                    )

                    if (!profile.isAnonymous) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.padding(start = 6.dp, bottom = 3.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_delete_red),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }
            }

        }
    }
}

@Composable
private fun TokenBalanceCard(
    modifier: Modifier = Modifier,
    profile: UserProfile,
    transactions: List<TokenTransaction>,
    isHistoryExpanded: Boolean,
    onToggleHistory: () -> Unit,
    onBuyTokensClick: () -> Unit,
    onEarnTokensClick: () -> Unit
) {
    val tokenBalance = profile.tokenBalance
    val renewalMillis = ((profile.subscription.subscribedAt
        ?: PlatformUtils.currentTimeMillis()) + 30L * 24 * 60 * 60 * 1000)
    val renewalDateStr = DateTimeUtils.formatDate(renewalMillis)
    val willNotRenew = profile.subscription.willNotRenew == true

    Box(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(AppCardBg)
            .border(1.dp, AppTeal.copy(alpha = 0.3f), RoundedCornerShape(20.dp)).padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = stringResource(Res.string.token_balance_title),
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
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${stringResource(Res.string.next_renewal)}: $renewalDateStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppWhite.copy(alpha = 0.6f),
                        fontFamily = Montserrat
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val today = remember { DateTimeUtils.getTodayDateString() }
            val watchedToday =
                if (profile.lastAdWatchDate == today) profile.dailyAdWatchCount else 0
            val remainingToday = maxOf(0, 5 - watchedToday)
            val earnButtonText = if (remainingToday > 0)
                "${stringResource(Res.string.btn_earn)} (+${Contract.AD_REWARD_TOKENS})"
            else
                stringResource(Res.string.limit_today)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppOrangeButton(
                    text = stringResource(Res.string.btn_buy_tokens),
                    onClick = onBuyTokensClick,
                    modifier = Modifier.weight(1f).height(42.dp)
                )

                AppStrokeButton(
                    text = earnButtonText,
                    enabled = remainingToday > 0,
                    onClick = onEarnTokensClick,
                    modifier = Modifier.weight(1f).height(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Expandable History Header
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleHistory() }.padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.token_history_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppTeal,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = Montserrat
                )

                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_dropdown),
                    contentDescription = "Expand History",
                    tint = AppTeal,
                    modifier = Modifier.size(24.dp)
                        .graphicsLayer(rotationZ = if (isHistoryExpanded) 180f else 0f)
                )
            }

            AnimatedVisibility(
                visible = isHistoryExpanded, enter = expandVertically(), exit = shrinkVertically()
            ) {
                val sortedTransactions =
                    remember(transactions) { transactions.sortedByDescending { it.timestamp } }

                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    if (transactions.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.token_history_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = AppGray,
                            fontFamily = Montserrat,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        val scrollState = rememberScrollState()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 270.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(scrollState)
                                    .padding(vertical = 4.dp)
                            ) {
                                sortedTransactions.forEachIndexed { index, tx ->
                                    TransactionItemRow(tx)
                                    if (index < sortedTransactions.size - 1) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }

                            // Top fade gradient
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                AppCardBg,
                                                AppCardBg.copy(alpha = 0f)
                                            )
                                        )
                                    )
                                    .zIndex(1f)
                            )

                            // Bottom fade gradient
                            if (sortedTransactions.size > 3) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp)
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    AppCardBg.copy(alpha = 0f),
                                                    AppCardBg
                                                )
                                            )
                                        )
                                        .zIndex(1f)
                                )
                            }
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

    val title = when (tx.type) {
        TransactionType.WELCOME_BONUS -> stringResource(Res.string.tx_welcome_bonus)
        TransactionType.MONTHLY_GRANT -> stringResource(Res.string.tx_monthly_grant)
        TransactionType.REWARDED_AD -> stringResource(Res.string.tx_rewarded_ad)
        TransactionType.TOPUP_PURCHASE -> stringResource(Res.string.tx_topup_purchase)
        TransactionType.ANALYSIS_SPENT -> stringResource(Res.string.tx_analysis_spent)
        TransactionType.PRESALE_SPENT -> stringResource(Res.string.tx_presale_spent)
        TransactionType.TEST_SPENT -> stringResource(Res.string.tx_test_spent)
    }

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(AppBackground)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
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
private fun SubscriptionPeriodSelector(
    activeTier: SubscriptionTier,
    activePeriod: SubscriptionPeriod,
    selectedPeriod: SubscriptionPeriod,
    selectedTier: SubscriptionTier,
    marketProducts: Map<String, MarketProduct>,
    isEnabled: Boolean,
    onSelectPeriod: (SubscriptionPeriod) -> Unit
) {
    val targetTier =
        if (selectedTier != SubscriptionTier.STEEL) selectedTier else SubscriptionTier.GOLD
    val productId =
        if (targetTier == SubscriptionTier.SILVER) "silver_subscription" else "gold_subscription"
    val marketProd = marketProducts[productId]
    val monthlyOffer = marketProd?.offers?.find {
        it.billingPeriod.equals("P1M", ignoreCase = true) || it.basePlanId.contains(
            "monthly", ignoreCase = true
        )
    } ?: marketProd?.offers?.getOrNull(0)
    val monthlyMicros = monthlyOffer?.priceAmountMicros ?: 0L

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .graphicsLayer(alpha = if (isEnabled) 1f else 0.4f),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SubscriptionPeriod.entries.forEach { period ->
            val isSelected = period == selectedPeriod

            val isShorterPeriod =
                (selectedTier == activeTier && activeTier != SubscriptionTier.STEEL) && (period.months < activePeriod.months)
            val periodEnabled = isEnabled && !isShorterPeriod

            val discountPercent: Int? = if (period.months > 1) {
                val periodIndex = SubscriptionPeriod.entries.indexOf(period)
                val periodOffer = marketProd?.offers?.find {
                    it.billingPeriod.equals(
                        "P${period.months}M",
                        ignoreCase = true
                    ) || it.basePlanId.contains(period.id, ignoreCase = true)
                } ?: marketProd?.offers?.getOrNull(periodIndex)

                if (monthlyMicros > 0 && periodOffer != null && periodOffer.priceAmountMicros > 0) {
                    val pricePerMonth = periodOffer.priceAmountMicros.toDouble() / period.months
                    val discount = ((monthlyMicros - pricePerMonth) / monthlyMicros) * 100
                    val calc = round(discount).toInt()
                    if (calc > 0) calc else (if (period == SubscriptionPeriod.QUARTERLY) 15 else 20)
                } else {
                    if (period == SubscriptionPeriod.QUARTERLY) 15 else if (period == SubscriptionPeriod.HALF_YEARLY) 20 else null
                }
            } else null

            Box(
                modifier = Modifier.weight(1f)
                    .graphicsLayer(alpha = if (periodEnabled) 1f else 0.35f)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected && periodEnabled) AppTeal.copy(alpha = 0.2f) else AppCardBg)
                        .border(
                            1.dp,
                            if (isSelected && periodEnabled) AppTeal else AppGray.copy(alpha = 0.3f),
                            RoundedCornerShape(12.dp)
                        ).then(
                            if (periodEnabled) {
                                Modifier.clickable { onSelectPeriod(period) }
                            } else {
                                Modifier
                            }).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = period.getDisplayName(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected && periodEnabled) AppTeal else AppWhite.copy(alpha = if (periodEnabled) 1f else 0.5f),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = Montserrat
                    )
                }

                if (periodEnabled && discountPercent != null && discountPercent > 0) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-8).dp)
                            .clip(RoundedCornerShape(6.dp)).background(AppRed)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "-$discountPercent%",
                            color = AppWhite,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Montserrat
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionCardsRow(
    activeTier: SubscriptionTier,
    activePeriod: SubscriptionPeriod,
    selectedTier: SubscriptionTier,
    selectedPeriod: SubscriptionPeriod,
    marketProducts: Map<String, MarketProduct>,
    onSelectTier: (SubscriptionTier) -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedTier) {
        val index = SubscriptionTier.entries.indexOf(selectedTier)
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp)
    ) {
        items(SubscriptionTier.entries) { tier ->
            val index = SubscriptionTier.entries.indexOf(tier)
            val isExactActive =
                (tier == activeTier) && (tier == SubscriptionTier.STEEL || selectedPeriod == activePeriod)
            val isCardDisabled =
                (activeTier != SubscriptionTier.STEEL && tier == SubscriptionTier.STEEL)
            val isSelected = tier == selectedTier
            val periodText =
                if (tier == SubscriptionTier.STEEL) stringResource(Res.string.period_monthly) else selectedPeriod.getDisplayName()

            val productId =
                if (tier == SubscriptionTier.SILVER) "silver_subscription" else if (tier == SubscriptionTier.GOLD) "gold_subscription" else ""
            val marketProd = marketProducts[productId]
            val periodIndex = SubscriptionPeriod.entries.indexOf(selectedPeriod)

            val marketOfferFor1Month = marketProd?.offers?.find {
                it.billingPeriod.equals("P1M", ignoreCase = true)
            } ?: marketProd?.offers?.firstOrNull()

            val marketOffer = marketProd?.offers?.find { offer ->
                offer.billingPeriod.equals(
                    "P${selectedPeriod.months}M",
                    ignoreCase = true
                ) || offer.basePlanId.contains(selectedPeriod.id, ignoreCase = true)
            } ?: marketProd?.offers?.getOrNull(periodIndex) ?: marketProd?.offers?.firstOrNull()

            val defaultPrice = when (tier) {
                SubscriptionTier.STEEL -> stringResource(Res.string.free)
                SubscriptionTier.SILVER -> when (selectedPeriod) {
                    SubscriptionPeriod.MONTHLY -> "$4.99"
                    SubscriptionPeriod.QUARTERLY -> "$12.99"
                    SubscriptionPeriod.HALF_YEARLY -> "$21.99"
                }

                SubscriptionTier.GOLD -> when (selectedPeriod) {
                    SubscriptionPeriod.MONTHLY -> "$9.99"
                    SubscriptionPeriod.QUARTERLY -> "$25.99"
                    SubscriptionPeriod.HALF_YEARLY -> "$41.99"
                }
            }
            val currencyCode = marketOffer?.priceCurrencyCode ?: "USD"
            val priceText = marketOffer?.formattedPrice ?: defaultPrice
            val price = marketOffer?.priceAmountMicros ?: 0

            val pricePerMonthText =
                PriceUtils.formatPrice(price / selectedPeriod.months, currencyCode)
            val basePricePerMonthText =
                PriceUtils.formatPrice(
                    marketOfferFor1Month?.priceAmountMicros ?: 0,
                    currencyCode,
                    true
                )


            val tierAccent = when (tier) {
                SubscriptionTier.STEEL -> AppTeal
                SubscriptionTier.SILVER -> AppTeal
                SubscriptionTier.GOLD -> AppGreen
            }

            val borderColor = when {
                isExactActive -> AppTeal
                isSelected -> AppYellow
                else -> AppWhite.copy(alpha = 0.25f)
            }

            val bgBrush = when (tier) {
                SubscriptionTier.STEEL -> SteelGradient
                SubscriptionTier.SILVER -> SilverGradient
                SubscriptionTier.GOLD -> GoldGradient
            }

            Box(
                modifier = Modifier.width(235.dp)
                    .graphicsLayer(alpha = if (isCardDisabled) 0.45f else 1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgBrush)
                    .background(Color.Black.copy(alpha = 0.2f))
                    .border(
                        if (isExactActive || isSelected) 2.5.dp else 1.dp,
                        borderColor,
                        RoundedCornerShape(20.dp)
                    ).then(
                        if (!isCardDisabled) {
                            Modifier.clickable {
                                onSelectTier(tier)
                                scope.launch {
                                    listState.animateScrollToItem(index)
                                }
                            }
                        } else {
                            Modifier
                        }
                    ).padding(16.dp)
            ) {
                Column {
                    // Row 1: Title (+ Active Badge) on Left, Price on Right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tier.getDisplayName(),
                                style = MaterialTheme.typography.titleLarge,
                                color = AppWhite,
                                fontWeight = FontWeight.Bold,
                                fontFamily = Montserrat
                            )

                            if (isExactActive) {
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                        .background(tierAccent)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.badge_active),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AppBackground,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = Montserrat,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }

                        if (priceText.isNotBlank() && tier != SubscriptionTier.STEEL && !isExactActive) {
                            Text(
                                text = priceText,
                                style = MaterialTheme.typography.titleMedium,
                                color = AppWhite,
                                fontWeight = FontWeight.Bold,
                                fontFamily = Montserrat,
                                maxLines = 1
                            )
                        }
                    }

                    if (selectedPeriod != SubscriptionPeriod.MONTHLY && tier != SubscriptionTier.STEEL) {
                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        textDecoration = TextDecoration.LineThrough,
                                        color = AppWhite.copy(alpha = 0.5f)
                                    )
                                ) {
                                    append(basePricePerMonthText)
                                }
                                append(" ")
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        color = tierAccent
                                    )
                                ) {
                                    append(pricePerMonthText)
                                }
                                append(" per month")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AppWhite.copy(alpha = 0.7f),
                            fontFamily = Montserrat,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${stringResource(Res.string.subscription_period_label)}: $periodText",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppWhite.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium,
                        fontFamily = Montserrat,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth().height(1.dp)
                            .background(AppWhite.copy(alpha = 0.15f))
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_done),
                            contentDescription = null,
                            tint = tierAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(
                                Res.string.monthly_tokens_format,
                                tier.monthlyTokens
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = Montserrat
                        )
                    }

                    if (!tier.hasAds) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_done),
                                contentDescription = null,
                                tint = tierAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                    .background(brush = AppRedBrush)
                                    .border(
                                        1.dp,
                                        brush = AppRedBrush,
                                        RoundedCornerShape(8.dp)
                                    ).padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Pro mode",
                                    color = AppWhite,
                                    fontSize = 11.sp,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                if (tier == SubscriptionTier.STEEL)
                                    Res.drawable.ic_cancel_2
                                else Res.drawable.ic_done
                            ),
                            contentDescription = null,
                            tint = if (tier == SubscriptionTier.STEEL) AppRed else tierAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (tier.hasAds) stringResource(Res.string.with_ads) else stringResource(
                                Res.string.ad_free
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tier.hasAds) AppRed.copy(alpha = 0.5f) else AppWhite.copy(
                                alpha = 0.9f
                            ),
                            fontFamily = Montserrat
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val countColor = if (tier == SubscriptionTier.STEEL) AppRed else tierAccent
                    val dashboardsLimit =
                        if (tier.maxCustomDashboards == Int.MAX_VALUE) "∞" else "${tier.maxCustomDashboards}"
                    val carProfilesLimit =
                        if (tier.maxCustomCarProfiles == Int.MAX_VALUE) "∞" else "${tier.maxCustomCarProfiles}"
                    val chartsLimit =
                        if (tier.maxCharts == Int.MAX_VALUE) "∞" else "${tier.maxCharts}"


                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                if (tier == SubscriptionTier.STEEL) Res.drawable.ic_cancel_2
                                else Res.drawable.ic_done
                            ),
                            contentDescription = null,
                            tint = if (tier == SubscriptionTier.STEEL) AppRed else tierAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("${stringResource(Res.string.dashboards_label)}: ")
                                withStyle(
                                    SpanStyle(
                                        color = countColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(dashboardsLimit)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tier == SubscriptionTier.STEEL) AppRed.copy(alpha = 0.5f) else AppWhite.copy(
                                alpha = 0.9f
                            ),
                            fontFamily = Montserrat
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                if (tier == SubscriptionTier.STEEL) Res.drawable.ic_cancel_2
                                else Res.drawable.ic_done
                            ),
                            contentDescription = null,
                            tint = if (tier == SubscriptionTier.STEEL) AppRed else tierAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("${stringResource(Res.string.car_profiles_label)}: ")
                                withStyle(
                                    SpanStyle(
                                        color = countColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(carProfilesLimit)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tier == SubscriptionTier.STEEL) AppRed.copy(alpha = 0.5f) else AppWhite.copy(
                                alpha = 0.9f
                            ),
                            fontFamily = Montserrat
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                if (tier == SubscriptionTier.STEEL) Res.drawable.ic_cancel_2
                                else Res.drawable.ic_done
                            ),
                            contentDescription = null,
                            tint = if (tier == SubscriptionTier.STEEL) AppRed else tierAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("${stringResource(Res.string.charts_label)}: ")
                                withStyle(
                                    SpanStyle(
                                        color = countColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(chartsLimit)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tier == SubscriptionTier.STEEL) AppRed.copy(alpha = 0.5f) else AppWhite.copy(
                                alpha = 0.9f
                            ),
                            fontFamily = Montserrat
                        )
                    }

                    if (tier != SubscriptionTier.STEEL && (isSelected || isExactActive)) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                .background(tierAccent.copy(alpha = 0.5f)).border(
                                    1.dp, tierAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp)
                                ).padding(vertical = 6.dp), contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✓ ${stringResource(Res.string.selected_period_label)}: $periodText",
                                style = MaterialTheme.typography.labelMedium,
                                color = AppWhite,
                                fontWeight = FontWeight.Bold,
                                fontFamily = Montserrat
                            )
                        }
                    }
                }
            }
        }
    }
}
