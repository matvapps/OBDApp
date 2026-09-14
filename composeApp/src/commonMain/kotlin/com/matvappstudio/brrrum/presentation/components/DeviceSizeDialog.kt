package com.matvappstudio.brrrum.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.select
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceSize
import com.matvappstudio.brrrum.presentation.base.BaseComposeDialog
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.stringResource

@Composable
fun DeviceSizeDialog(
    title: String,
    sizes: List<DeviceSize>,
    onSizeSelected: (DeviceSize) -> Unit,
    onDismissRequest: () -> Unit
) {
    var selectedSize by remember { mutableStateOf<DeviceSize?>(null) }

    BaseComposeDialog(
        onDismissRequest = onDismissRequest,
        hasBlur = true,
        hasDim = true
    ) {
        val controller = LocalDialogController.current
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF2C3735)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            ) {
                Text(
                    text = title,
                    style = getAppTypography().h2,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )

                val biggestItem = sizes.maxBy { it.height + it.width }
                val unitSize = 110.dp / biggestItem.height

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(
                        16.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.Bottom
                ) {
                    items(sizes) { size ->
                        val isSelected = selectedSize == size
                        DeviceSizeItem(
                            size = size,
                            unitSize = unitSize,
                            isSelected = isSelected,
                            onClick = { selectedSize = size }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                    AppTealButton(
                        text = stringResource(Res.string.select),
                        enabled = selectedSize != null,
                        onClick = {
                            selectedSize?.let {
                                onSizeSelected(it)
                                controller.dismiss()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceSizeItem(
    size: DeviceSize,
    unitSize: Dp,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.wrapContentWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = stringResource(size.titleRes),
            style = getAppTypography().body2.copy(fontSize = 14.sp),
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .size(
                    width = unitSize * size.width,
                    height = unitSize * size.height
                )
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF161D1C))
                .then(
                    if (isSelected) {
                        Modifier.border(1.dp, AppTeal, RoundedCornerShape(16.dp))
                    } else {
                        Modifier
                    }
                )
                .clickable { onClick() }
        )
    }
}
