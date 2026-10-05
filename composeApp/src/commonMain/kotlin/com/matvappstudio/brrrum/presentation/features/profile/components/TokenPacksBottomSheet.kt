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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.token
import com.matvappstudio.brrrum.domain.model.TokenPack
import com.matvappstudio.brrrum.presentation.base.BaseComposeBottomSheet
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.painterResource

@Composable
fun TokenPacksBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onBuyPack: (TokenPack) -> Unit
) {
    if (!isVisible) return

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
                text = "Придбати токени",
                style = MaterialTheme.typography.titleLarge,
                color = AppWhite,
                fontWeight = FontWeight.Bold,
                fontFamily = Montserrat
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Оберіть пакунок токенів для виконання AI-аналізів та тестів",
                style = MaterialTheme.typography.bodyMedium,
                color = AppGray,
                fontFamily = Montserrat
            )

            Spacer(modifier = Modifier.height(20.dp))

            TokenPack.DEFAULT_PACKS.forEach { pack ->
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
                    text = "+${pack.tokens} токенів",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTeal,
                    fontFamily = Montserrat
                )
            }
        }

        AppTealButton(
            text = "$${pack.priceUsd}",
            onClick = onClick,
            modifier = Modifier
                .height(38.dp)
                .width(90.dp)
        )
    }
}
