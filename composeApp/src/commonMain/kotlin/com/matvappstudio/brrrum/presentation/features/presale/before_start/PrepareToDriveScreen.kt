package com.matvappstudio.brrrum.presentation.features.presale.before_start

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.action_no_phone_in_hand
import brrrum.composeapp.generated.resources.car_day_lights
import brrrum.composeapp.generated.resources.car_seat_belt
import brrrum.composeapp.generated.resources.presale_btn_lets_go
import brrrum.composeapp.generated.resources.presale_day_lights_subtitle
import brrrum.composeapp.generated.resources.presale_day_lights_title
import brrrum.composeapp.generated.resources.presale_no_phone_subtitle
import brrrum.composeapp.generated.resources.presale_no_phone_title
import brrrum.composeapp.generated.resources.presale_prepare_title
import brrrum.composeapp.generated.resources.presale_seat_belt_subtitle
import brrrum.composeapp.generated.resources.presale_seat_belt_title
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PrepareToDriveScreen(
    onContinue: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = FullToolbarHeight + 32.dp,
                    bottom = 120.dp
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(Res.string.presale_prepare_title),
                color = AppWhite,
                fontSize = 20.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            PrepareToDriveCard(
                icon = Res.drawable.car_seat_belt,
                title = stringResource(Res.string.presale_seat_belt_title),
                subtitle = stringResource(Res.string.presale_seat_belt_subtitle)
            )

            PrepareToDriveCard(
                icon = Res.drawable.car_day_lights,
                title = stringResource(Res.string.presale_day_lights_title),
                subtitle = stringResource(Res.string.presale_day_lights_subtitle)
            )

            PrepareToDriveCard(
                icon = Res.drawable.action_no_phone_in_hand,
                title = stringResource(Res.string.presale_no_phone_title),
                subtitle = stringResource(Res.string.presale_no_phone_subtitle)
            )
        }

        // Bottom Action with Gradient
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(130.dp)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, AppBackground.copy(alpha = 0.95f), AppBackground)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            AppOrangeButton(
                text = stringResource(Res.string.presale_btn_lets_go),
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PrepareToDriveCard(
    icon: DrawableResource,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = title,
            modifier = Modifier.size(60.dp),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = AppWhite,
                fontSize = 16.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = AppGray,
                fontSize = 13.sp,
                fontFamily = Montserrat,
                lineHeight = 18.sp
            )
        }
    }
}
