package com.matvappstudio.brrrum.presentation.features.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.subtitle_buy_tokens
import brrrum.composeapp.generated.resources.title_buy_tokens
import brrrum.composeapp.generated.resources.token
import brrrum.composeapp.generated.resources.token_pack_tokens
import com.matvappstudio.brrrum.domain.model.MarketProduct
import com.matvappstudio.brrrum.domain.model.TokenPack
import com.matvappstudio.brrrum.domain.model.toTokenPack
import com.matvappstudio.brrrum.presentation.base.BaseComposeBottomSheet
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TokenPacksBottomSheet(
    isVisible: Boolean,
    marketProducts: Map<String, MarketProduct> = emptyMap(),
    onDismiss: () -> Unit,
    onBuyPack: (TokenPack) -> Unit
) {
    if (!isVisible) return

    val marketPacks = remember(marketProducts) {
        marketProducts.values.mapNotNull { it.toTokenPack() }.sortedBy { it.tokens }
    }
    val packsToDisplay = if (marketPacks.isNotEmpty()) marketPacks else TokenPack.DEFAULT_PACKS

    BaseComposeBottomSheet(
        onDismissRequest = onDismiss,
        isWrapContent = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = stringResource(Res.string.title_buy_tokens),
                style = MaterialTheme.typography.titleLarge,
                color = AppWhite,
                fontWeight = FontWeight.Bold,
                fontFamily = Montserrat
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(Res.string.subtitle_buy_tokens),
                style = MaterialTheme.typography.bodyMedium,
                color = AppGray,
                fontFamily = Montserrat
            )

            Spacer(modifier = Modifier.height(20.dp))

            packsToDisplay.forEach { pack ->
                TokenPackItemCard(
                    pack = pack,
                    onClick = { onBuyPack(pack) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TokenPackItemCard(
    pack: TokenPack,
    onClick: () -> Unit
) {
    val priceDisplay = pack.formattedPrice ?: "$${pack.priceUsd}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(1.dp, AppTeal.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.token),
                contentDescription = "Token Pack",
                tint = Color.Unspecified,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = pack.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = AppWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = Montserrat
                )
                Text(
                    text = stringResource(Res.string.token_pack_tokens, pack.tokens),
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTeal,
                    fontFamily = Montserrat
                )
            }
        }

        AppTealButton(
            text = priceDisplay,
            onClick = onClick,
            modifier = Modifier
                .height(38.dp)
                .width(115.dp)
        )
    }
}
