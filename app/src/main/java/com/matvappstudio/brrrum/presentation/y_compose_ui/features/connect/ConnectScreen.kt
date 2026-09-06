package com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.connect.choose_type.ConnectionType
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AnimatedCar
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect.ConnectionStatus.ERROR
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect.ConnectionStatus.IDLE
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect.ConnectionStatus.INIT
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect.ConnectionStatus.LOADING
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect.ConnectionStatus.SUCCESS
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

enum class ConnectionStatus {
    IDLE, ERROR, LOADING, INIT, SUCCESS
}

@Composable
fun ConnectScreen(
    initialConnectionType: ConnectionType = ConnectionType.BLUETOOTH,
    onBack: () -> Unit = {}
) {
    var currentStatus by remember { mutableStateOf(IDLE) }
    var connectionType by remember { mutableStateOf(initialConnectionType) }
    var showTypeDialog by remember { mutableStateOf(true) }
    
    var isSuccessNext by remember { mutableStateOf(true) }
    var mockDeviceName by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val startMockConnection = {
        scope.launch {
            mockDeviceName = null
            currentStatus = LOADING
            
            delay(2000.milliseconds)
            
            if (isSuccessNext) {
                currentStatus = INIT
                delay(1000.milliseconds)
                mockDeviceName = "OBDII"
                currentStatus = SUCCESS
            } else {
                currentStatus = ERROR
            }
            isSuccessNext = !isSuccessNext
        }
        Unit
    }
    // ---------------------------------------

    BaseScreen(
        title = stringResource(R.string.title_connection),
        onBackClick = onBack
    ) {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Контейнер з фіксованою висотою, щоб машина не скакала
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Title
                    val titleText = when (currentStatus) {
                        IDLE -> stringResource(R.string.btn_connect)
                        ERROR -> stringResource(R.string.text_oops)
                        LOADING -> stringResource(R.string.title_connecting)
                        INIT -> stringResource(R.string.please_wait)
                        SUCCESS -> stringResource(R.string.connected)
                    }

                    Text(
                        text = titleText,
                        style = Typography.h1.copy(
                            color = Color.White
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Subtitle
                    val subtitleText = when (currentStatus) {
                        IDLE -> stringResource(R.string.subtitle_u_need_to_connect)
                        ERROR -> stringResource(R.string.failed_to_connect)
                        LOADING -> stringResource(R.string.subtitle_please_wait_until_the_nconnection_is_completed)
                        INIT -> stringResource(R.string.subtitle_initializing_ecu_protocols)
                        SUCCESS -> mockDeviceName?.let { stringResource(R.string.connected_to, it) } ?: ""
                    }

                    if (subtitleText.isNotEmpty()) {
                        Text(
                            text = subtitleText,
                            style = Typography.subtitle1.copy(
                                color = when(currentStatus) {
                                    IDLE, LOADING, INIT, SUCCESS -> AppTeal
                                    ERROR -> AppOrange
                                }
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(50.dp))

            // Car Area
            AnimatedCar(
                status = currentStatus,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(358f / 190f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Connection Icon
            val isBt = connectionType == ConnectionType.BLUETOOTH
            val statusIconRes = if (currentStatus == ERROR) {
                if (isBt) R.drawable.ic_bt_connection_big_failed else R.drawable.ic_wifi_connection_disabled
            } else {
                if (isBt) R.drawable.ic_bt_connection_big else R.drawable.ic_wifi_connection
            }

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = currentStatus == IDLE || currentStatus == ERROR || currentStatus == SUCCESS
                    ) {
                        showTypeDialog = true
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = rememberAppPainter(id = statusIconRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (currentStatus == ERROR || currentStatus == IDLE) {
                AppOrangeButton(
                    text = stringResource(if (currentStatus == IDLE) R.string.btn_connect else R.string.btn_try_again),
                    onClick = { startMockConnection() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                )
            } else if (currentStatus == SUCCESS) {
                AppOrangeButton(
                    text = stringResource(R.string.btn_disconnect),
                    onClick = { currentStatus = IDLE },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                )
            }
        }

        if (showTypeDialog) {
            ChooseConnectionTypeDialog(
                onBluetoothClick = {
                    connectionType = ConnectionType.BLUETOOTH
                },
                onWifiClick = {
                    connectionType = ConnectionType.WIFI
                },
                onDismiss = { showTypeDialog = false }
            )
        }
    }
}
