package com.matvappstudio.brrrum.presentation.features.connect.choose_device

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_bt_device
import brrrum.composeapp.generated.resources.ic_wifi
import brrrum.composeapp.generated.resources.title_already_used_bt_device
import brrrum.composeapp.generated.resources.title_found_devices
import brrrum.composeapp.generated.resources.label_no_devices_found
import brrrum.composeapp.generated.resources.label_paired
import brrrum.composeapp.generated.resources.label_searching
import brrrum.composeapp.generated.resources.title_choose_device
import com.matvappstudio.brrrum.obd.models.ConnectableDevice
import com.matvappstudio.brrrum.presentation.base.BaseComposeBottomSheet
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChooseDeviceDialog(
    devices: List<ConnectableDevice>,
    isScanning: Boolean,
    onDeviceSelect: (ConnectableDevice) -> Unit,
    onDismiss: () -> Unit
) {
    BaseComposeBottomSheet(
        onDismissRequest = onDismiss,
        peekHeight = 350.dp,
        hasBlur = true
    ) {
        val pairedDevices = remember(devices) { devices.filter { it.isPaired } }
        val foundDevices = remember(devices) { devices.filter { !it.isPaired } }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.title_choose_device),
                    style = getAppTypography().h2.copy(color = Color.White)
                )
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = AppOrange,
                        strokeWidth = 2.dp
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                if (pairedDevices.isNotEmpty()) {
                    item {
                        SectionHeader(stringResource(Res.string.title_already_used_bt_device))
                    }
                    items(pairedDevices) { device ->
                        DeviceItem(device = device, onClick = { onDeviceSelect(device) })
                    }
                }

                if (foundDevices.isNotEmpty() || isScanning) {
                    item {
                        SectionHeader(stringResource(Res.string.title_found_devices))
                    }
                    if (foundDevices.isEmpty() && isScanning) {
                        item {
                            Text(
                                text = stringResource(Res.string.label_searching),
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                                style = getAppTypography().body2
                            )
                        }
                    } else {
                        items(foundDevices) { device ->
                            DeviceItem(device = device, onClick = { onDeviceSelect(device) })
                        }
                    }
                }

                if (devices.isEmpty() && !isScanning) {
                    item {
                        Text(
                            text = stringResource(Res.string.label_no_devices_found),
                            color = Color.Gray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            textAlign = TextAlign.Center,
                            style = getAppTypography().body1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text = text,
        color = Color(0xFF9EABA9),
        fontSize = 16.sp,
        modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun DeviceItem(device: ConnectableDevice, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val iconRes = if (device.type == ConnectableDevice.DeviceType.BLUETOOTH) {
                Res.drawable.ic_bt_device
            } else {
                Res.drawable.ic_wifi
            }

            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = AppTeal,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    style = getAppTypography().body1
                )
                Text(
                    text = device.address,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    style = getAppTypography().caption
                )
            }

            if (device.isPaired) {
                Text(
                    text = stringResource(Res.string.label_paired),
                    color = AppTeal,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .background(AppTeal.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Divider(
            color = Color.White.copy(alpha = 0.12f),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
