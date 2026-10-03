package com.matvappstudio.brrrum.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_adapter_disconnected
import brrrum.composeapp.generated.resources.ic_done
import brrrum.composeapp.generated.resources.ic_launcher_monochrome
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.utils.ToastEvent
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun AppToastHost() {
    val prefs: PrefsRepo = koinInject()
    var currentToast by remember { mutableStateOf<ToastEvent?>(null) }

    LaunchedEffect(Unit) {
        ToastManager.events.collect { event ->
            if (prefs.isNotificationsEnabled || event.type == ToastType.ERROR) {
                currentToast = event
                delay(event.duration)
                currentToast = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(9999f),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = currentToast != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            currentToast?.let { toast ->
                ToastContent(toast)
            }
        }
    }
}

@Composable
private fun ToastContent(toast: ToastEvent) {
    val bgColor = when (toast.type) {
        ToastType.INFO -> Color(0xFF2C2C2C)
        ToastType.SUCCESS -> AppTeal
        ToastType.ERROR -> AppRed
        ToastType.WARNING -> AppOrange
    }

    val icon = when (toast.type) {
        ToastType.SUCCESS -> Res.drawable.ic_done
        ToastType.ERROR -> Res.drawable.ic_adapter_disconnected
        else -> Res.drawable.ic_launcher_monochrome // Placeholder
    }

    Row(
        modifier = Modifier
            .padding(top = 60.dp)
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(AppGrayDark.copy(alpha = 0.95f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = when (toast.type) {
                ToastType.INFO -> AppWhite
                ToastType.SUCCESS -> AppGreen
                ToastType.ERROR -> AppRed
                ToastType.WARNING -> AppOrange
            },
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
    }
    Text(
        text = if (toast.messageRes != null) stringResource(toast.messageRes) else toast.message,
        color = when (toast.type) {
            ToastType.INFO -> AppWhite
            ToastType.SUCCESS -> AppGreen
            ToastType.ERROR -> AppRed
            ToastType.WARNING -> AppOrange
        },
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal
    )
}