package com.matvappstudio.brrrum.presentation.features.garage

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.add_car
import brrrum.composeapp.generated.resources.btn_cancel
import brrrum.composeapp.generated.resources.btn_subscribe
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.car_mustang_blue
import brrrum.composeapp.generated.resources.car_mustang_orange
import brrrum.composeapp.generated.resources.car_mustang_red
import brrrum.composeapp.generated.resources.car_mustang_teal
import brrrum.composeapp.generated.resources.car_mustang_violet
import brrrum.composeapp.generated.resources.car_mustang_yellow
import brrrum.composeapp.generated.resources.car_profile_limit_subtitle
import brrrum.composeapp.generated.resources.car_profile_limit_title
import brrrum.composeapp.generated.resources.fab_edit
import brrrum.composeapp.generated.resources.fab_history
import brrrum.composeapp.generated.resources.ic_delete_red
import brrrum.composeapp.generated.resources.ic_edit
import brrrum.composeapp.generated.resources.ic_history
import brrrum.composeapp.generated.resources.ic_plus
import brrrum.composeapp.generated.resources.label_none
import brrrum.composeapp.generated.resources.label_pro
import brrrum.composeapp.generated.resources.label_vin_prefix
import brrrum.composeapp.generated.resources.title_my_garage
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.SwipeRevealItem
import com.matvappstudio.brrrum.presentation.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.navigation.Screen
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealDark
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun GarageScreen(
    viewModel: GarageViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val maxCustomCarProfiles = userProfile.subscription.tier.maxCustomCarProfiles
    val customCarsCount = uiState.cars.filter { !it.isBaseCar() }.size
    var showProfileLimitDialog by remember { mutableStateOf(false) }

    val navController = LocalNavController.current

    BaseScreen(
        title = stringResource(Res.string.title_my_garage),
        onBackClick = onBack,
        useTopPadding = false,
        actions = {
            if (Contract.TEST_MODE)
                ActionIconButton(
                    painter = painterResource(Res.drawable.ic_plus),
                    contentDescription = "Add Mock Data"
                ) {
                    viewModel.addMockCars()
                }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = FullToolbarHeight + 16.dp, bottom = 130.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val firstNonBaseCarIndex = uiState.cars.indexOfFirst { !it.isBaseCar() }

                itemsIndexed(uiState.cars, key = { _, car -> car.id }) { index, car ->
                    val isBaseCar = car.isBaseCar()
                    SwipeRevealItem(
                        enabled = !isBaseCar,
                        revealRatio = 0.65f,
                        autoDemo = index == firstNonBaseCarIndex,
                        endContent = if (isBaseCar) null else {
                            {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    IconButton(
                                        onClick = {
                                            navController.navigate("history_sessions/${car.id}")
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.fab_history),
                                            contentDescription = "History",
                                            tint = Color.Unspecified,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val carJson =
                                                Json.encodeToString(CarEntity.serializer(), car)
                                            navController.currentBackStackEntry?.savedStateHandle?.set(
                                                "car",
                                                carJson
                                            )
                                            navController.navigate(Screen.AddCar.route)
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.fab_edit),
                                            contentDescription = "Edit",
                                            tint = Color.Unspecified,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteCar(car) },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_delete_red),
                                            contentDescription = "Delete",
                                            tint = Color.Unspecified,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    ) {
                        CarItem(
                            car = car,
                            isSelected = car.id == uiState.selectedCarId,
                            onClick = { viewModel.selectCar(car.id) },
                            onEdit = {
                                val carJson = Json.encodeToString(CarEntity.serializer(), car)
                                navController.currentBackStackEntry?.savedStateHandle?.set(
                                    "car",
                                    carJson
                                )
                                navController.navigate(Screen.AddCar.route)
                            },
                            onHistory = {
                                navController.navigate("history_sessions/${car.id}")
                            }
                        )
                    }
                }
            }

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
                AppTealButton(
                    text = stringResource(Res.string.add_car),
                    onClick = {
                        if (customCarsCount >= maxCustomCarProfiles) {
                            showProfileLimitDialog = true
                        } else {
                            navController.currentBackStackEntry?.savedStateHandle?.set("car", null)
                            navController.navigate(Screen.AddCar.route)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (showProfileLimitDialog) {
            AppAlertDialog(
                title = stringResource(Res.string.car_profile_limit_title),
                subtitle = stringResource(Res.string.car_profile_limit_subtitle),
                onDismissRequest = { showProfileLimitDialog = false }
            ) {
                val controller = LocalDialogController.current
                AppTealButton(
                    text = stringResource(Res.string.btn_subscribe),
                    onClick = {
                        showProfileLimitDialog = false
                        controller.dismiss()
                        navController.navigate(Screen.Profile.route)
                    },
                    modifier = Modifier.weight(1f)
                )
                AppOrangeButton(
                    text = stringResource(Res.string.btn_cancel),
                    onClick = {
                        showProfileLimitDialog = false
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun CarItem(
    car: CarEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit = {},
    onHistory: () -> Unit = {}
) {
    val colorToDrawable: Map<Int, DrawableResource> = mapOf(
        0 to Res.drawable.car_mustang_red,
        1 to Res.drawable.car_mustang_teal,
        2 to Res.drawable.car_mustang_orange,
        3 to Res.drawable.car_mustang_blue,
        4 to Res.drawable.car_mustang_yellow,
        5 to Res.drawable.car_mustang_violet
    )

    val shape = RoundedCornerShape(16.dp)
    val borderBrush = if (isSelected) {
        Brush.linearGradient(listOf(AppTeal, AppTealDark))
    } else {
        Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF091210))
            .border(2.dp, borderBrush, shape)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(
                    colorToDrawable[car.carColor] ?: Res.drawable.car_mustang_red
                ),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Inside
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val typography = getAppTypography()
                    Text(
                        text = if (car.isBaseCar()) stringResource(Res.string.car_label_default) else car.name,
                        style = typography.h2.copy(fontSize = 18.sp),
                        color = Color.White,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (car.isProfessionalMode) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.label_pro),
                            style = typography.caption.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = Color.White,
                            modifier = Modifier
                                .background(AppOrangeBrush, RoundedCornerShape(8.dp))
                                .padding(horizontal = 5.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = car.engineInfo.ifBlank { stringResource(Res.string.label_none) },
                    style = getAppTypography().body2,
                    color = AppGray
                )
                Text(
                    text = stringResource(Res.string.label_vin_prefix, car.vin.ifBlank { stringResource(Res.string.label_none) }),
                    style = getAppTypography().caption,
                    color = AppGray
                )
            }

            if (car.isBaseCar()) {
                Row(modifier = Modifier.align(Alignment.Bottom)) {
                    IconButton(onClick = onHistory, modifier = Modifier.size(44.dp)) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_history),
                            contentDescription = "History",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_edit),
                            contentDescription = "Edit",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
