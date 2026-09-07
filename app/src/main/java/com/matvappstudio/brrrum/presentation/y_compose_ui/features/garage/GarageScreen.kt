package com.matvappstudio.brrrum.presentation.y_compose_ui.features.garage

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppTealButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.SwipeRevealItem
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.Screen
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTealDark
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import com.matvappstudio.brrrum.utils.toGson
import org.koin.androidx.compose.koinViewModel

@Composable
fun GarageScreen(
    viewModel: GarageViewModel = koinViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = LocalNavController.current

    BaseScreen(
        title = stringResource(id = R.string.title_my_garage),
        onBackClick = onBack,
        useTopPadding = false,
        actions = {
            ActionIconButton(
                painter = rememberAppPainter(id = R.drawable.ic_plus),
                contentDescription = "Add Mock Data"
            ) {
                viewModel.addMockCars()
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(top = FullToolbarHeight + 16.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val firstNonBaseCarIndex = uiState.cars.indexOfFirst { !it.isBaseCar() }

                itemsIndexed(uiState.cars, key = { _, car -> car.id }) { index, car ->
                    val isBaseCar = car.isBaseCar()
                    SwipeRevealItem(
                        modifier = Modifier.animateItem(),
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
                                            navController.currentBackStackEntry?.savedStateHandle?.set("car", car)
                                            navController.navigate(Screen.History.route)
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            painter = rememberAppPainter(id = R.drawable.fab_history),
                                            contentDescription = "History",
                                            tint = Color.Unspecified,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            navController.currentBackStackEntry?.savedStateHandle?.set("car", car)
                                            navController.navigate(Screen.AddCar.route)
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            painter = rememberAppPainter(id = R.drawable.fab_edit),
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
                                            painter = rememberAppPainter(id = R.drawable.ic_delete_red),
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
                                navController.currentBackStackEntry?.savedStateHandle?.set("car", car)
                                navController.navigate(Screen.AddCar.route)
                            },
                            onHistory = {
                                navController.currentBackStackEntry?.savedStateHandle?.set("car", car)
                                navController.navigate(Screen.History.route)
                            }
                        )
                    }
                }
            }

            AppTealButton(
                text = stringResource(id = R.string.add_car),
                onClick = {
                    navController.currentBackStackEntry?.savedStateHandle?.set("car", null)
                    navController.navigate(Screen.AddCar.route)
                },
                modifier = Modifier
                    .padding(bottom = 24.dp)
            )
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
    val colorToDrawable = mapOf(
        0 to R.drawable.car_mustang_red,
        1 to R.drawable.car_mustang_teal,
        2 to R.drawable.car_mustang_orange,
        3 to R.drawable.car_mustang_blue,
        4 to R.drawable.car_mustang_yellow,
        5 to R.drawable.car_mustang_violet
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
                    id = colorToDrawable[car.carColor] ?: R.drawable.car_mustang_red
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
                    Text(
                        text = car.name,
                        style = Typography.h2.copy(fontSize = 18.sp),
                        color = Color.White,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (car.isProfessionalMode) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.label_pro),
                            style = Typography.caption.copy(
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
                    text = car.engineInfo,
                    style = Typography.body2,
                    color = AppGray
                )
                Text(
                    text = "VIN: ${car.vin}",
                    style = Typography.caption,
                    color = AppGray
                )
            }

            if (car.isBaseCar()) {
                Row(modifier = Modifier.align(Alignment.Bottom)) {
                    IconButton(onClick = onHistory, modifier = Modifier.size(44.dp)) {
                        Icon(
                            painter = rememberAppPainter(id = R.drawable.ic_history),
                            contentDescription = "History",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                        Icon(
                            painter = rememberAppPainter(id = R.drawable.ic_edit),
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
