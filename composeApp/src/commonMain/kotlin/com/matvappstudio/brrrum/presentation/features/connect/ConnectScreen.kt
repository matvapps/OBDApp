package com.matvappstudio.brrrum.presentation.features.connect

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_connect
import brrrum.composeapp.generated.resources.btn_try_again
import brrrum.composeapp.generated.resources.connected
import brrrum.composeapp.generated.resources.connected_to
import brrrum.composeapp.generated.resources.connecting
import brrrum.composeapp.generated.resources.failed_to_connect
import brrrum.composeapp.generated.resources.ic_bt_connection_big
import brrrum.composeapp.generated.resources.ic_bt_connection_big_failed
import brrrum.composeapp.generated.resources.ic_wifi_connection
import brrrum.composeapp.generated.resources.ic_wifi_connection_disabled
import brrrum.composeapp.generated.resources.please_wait_until_the_connection_is_completed
import brrrum.composeapp.generated.resources.subtitle_initializing_ecu_protocols
import brrrum.composeapp.generated.resources.text_oops
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.AnimatedCar
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.features.connect.choose_connection.ChooseConnectionTypeDialog
import com.matvappstudio.brrrum.presentation.features.connect.choose_device.ChooseDeviceDialog
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun ConnectScreen(
    viewModel: ConnectViewModel,
    initialConnectionType: ConnectionType = ConnectionType.BLUETOOTH,
    onBack: () -> Unit = {}
) {
    val currentStatus by viewModel.connectionStatus.collectAsState()
    val foundDevices by viewModel.foundDevices.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()

    var connectionType by remember { mutableStateOf(initialConnectionType) }
    var showTypeDialog by remember { mutableStateOf(true) }
    var showDeviceDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentStatus) {
        if (currentStatus == ConnectionStatus.SUCCESS) {
            viewModel.showConnectionInterstitial {
                onBack()
            }
        }
    }

    BaseScreen(
        showBackBtn = false
    ) {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val titleText = when (currentStatus) {
                        ConnectionStatus.IDLE -> stringResource(Res.string.btn_connect)
                        ConnectionStatus.ERROR -> stringResource(Res.string.text_oops)
                        ConnectionStatus.LOADING -> stringResource(Res.string.connecting)
                        ConnectionStatus.INIT, ConnectionStatus.SUCCESS -> connectionState?.let {
                            stringResource(
                                Res.string.connected_to,
                                it
                            )
                        } ?: stringResource(Res.string.connected)
                    }

                    Text(
                        text = titleText,
                        style = getAppTypography().h1.copy(color = Color.White),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    val subtitleText = when (currentStatus) {
                        ConnectionStatus.IDLE -> stringResource(Res.string.please_wait_until_the_connection_is_completed)
                        ConnectionStatus.ERROR -> stringResource(Res.string.failed_to_connect)
                        ConnectionStatus.LOADING -> stringResource(Res.string.please_wait_until_the_connection_is_completed)
                        ConnectionStatus.INIT -> stringResource(Res.string.subtitle_initializing_ecu_protocols)
                        ConnectionStatus.SUCCESS -> ""
                    }

                    if (subtitleText.isNotEmpty()) {
                        val alpha = if (currentStatus == ConnectionStatus.INIT) {
                            val infiniteTransition = rememberInfiniteTransition()
                            val animatedAlpha by infiniteTransition.animateFloat(
                                initialValue = 0.3f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(800, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                )
                            )
                            animatedAlpha
                        } else 1f

                        Text(
                            text = subtitleText,
                            style = getAppTypography().subtitle1.copy(
                                color = when (currentStatus) {
                                    ConnectionStatus.ERROR -> AppRed
                                    else -> AppTeal
                                }.copy(alpha = alpha)
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))

            AnimatedCar(
                status = currentStatus,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(358f / 190f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            val isBt = connectionType == ConnectionType.BLUETOOTH
            val statusIconRes = if (currentStatus == ConnectionStatus.ERROR) {
                if (isBt) Res.drawable.ic_bt_connection_big_failed else Res.drawable.ic_wifi_connection_disabled
            } else {
                if (isBt) Res.drawable.ic_bt_connection_big else Res.drawable.ic_wifi_connection
            }

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = currentStatus == ConnectionStatus.IDLE || currentStatus == ConnectionStatus.ERROR
                    ) {
                        showTypeDialog = true
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(statusIconRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (currentStatus == ConnectionStatus.ERROR) {
                AppOrangeButton(
                    text = stringResource(Res.string.btn_try_again),
                    onClick = {
                        viewModel.startDiscovery(connectionType)
                        showDeviceDialog = true
                    },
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
                    showTypeDialog = false
                    viewModel.startDiscovery(ConnectionType.BLUETOOTH)
                    showDeviceDialog = true
                },
                onWifiClick = {
                    connectionType = ConnectionType.WIFI
                    showTypeDialog = false
                    viewModel.startDiscovery(ConnectionType.WIFI)
                    showDeviceDialog = true
                },
                onDismiss = {
                    showTypeDialog = false
                    onBack()
                }
            )
        }

        if (showDeviceDialog) {
            ChooseDeviceDialog(
                devices = foundDevices,
                isScanning = isScanning,
                onDeviceSelect = { device ->
                    viewModel.connectToDevice(device)
                    showDeviceDialog = false
                    viewModel.stopDiscovery()
                },
                onDismiss = {
                    showDeviceDialog = false
                    viewModel.stopDiscovery()
                    if (currentStatus == ConnectionStatus.IDLE) onBack()
                }
            )
        }
    }
}
