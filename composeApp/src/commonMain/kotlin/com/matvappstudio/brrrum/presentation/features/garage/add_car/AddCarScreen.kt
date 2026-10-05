package com.matvappstudio.brrrum.presentation.features.garage.add_car

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.add_car
import brrrum.composeapp.generated.resources.btn_add
import brrrum.composeapp.generated.resources.btn_ok
import brrrum.composeapp.generated.resources.btn_subscribe
import brrrum.composeapp.generated.resources.cancel
import brrrum.composeapp.generated.resources.car_brand_hint
import brrrum.composeapp.generated.resources.car_model_hint
import brrrum.composeapp.generated.resources.car_mustang_blue
import brrrum.composeapp.generated.resources.car_mustang_orange
import brrrum.composeapp.generated.resources.car_mustang_red
import brrrum.composeapp.generated.resources.car_mustang_teal
import brrrum.composeapp.generated.resources.car_mustang_violet
import brrrum.composeapp.generated.resources.car_mustang_yellow
import brrrum.composeapp.generated.resources.car_year_hint
import brrrum.composeapp.generated.resources.cng
import brrrum.composeapp.generated.resources.description_title
import brrrum.composeapp.generated.resources.dialog_subtitle_close_edit
import brrrum.composeapp.generated.resources.dialog_title_close_edit
import brrrum.composeapp.generated.resources.diesel
import brrrum.composeapp.generated.resources.electric
import brrrum.composeapp.generated.resources.fuel_type
import brrrum.composeapp.generated.resources.gasoline
import brrrum.composeapp.generated.resources.hint_engine_capacity
import brrrum.composeapp.generated.resources.hint_vin
import brrrum.composeapp.generated.resources.ic_arrow_dropdown
import brrrum.composeapp.generated.resources.ic_cancel
import brrrum.composeapp.generated.resources.ic_done
import brrrum.composeapp.generated.resources.ic_plus
import brrrum.composeapp.generated.resources.init_string_label
import brrrum.composeapp.generated.resources.label_pro_mode
import brrrum.composeapp.generated.resources.lpg
import brrrum.composeapp.generated.resources.pro_mode_locked_hint
import brrrum.composeapp.generated.resources.pro_mode_upgrade_subtitle
import brrrum.composeapp.generated.resources.pro_mode_upgrade_title
import brrrum.composeapp.generated.resources.reset_to_default
import brrrum.composeapp.generated.resources.save
import brrrum.composeapp.generated.resources.select_init_string
import brrrum.composeapp.generated.resources.title_additional_pid_sets
import brrrum.composeapp.generated.resources.title_select_csv_files
import brrrum.composeapp.generated.resources.update_car_profile
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppCustomSwitch
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppSearchableDropdown
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.AppTextField
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.SelectionBottomSheet
import com.matvappstudio.brrrum.presentation.components.SelectionDialog
import com.matvappstudio.brrrum.presentation.components.SelectionItem
import com.matvappstudio.brrrum.presentation.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.navigation.Screen
import com.matvappstudio.brrrum.presentation.theme.AppBlue
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.KmpBackHandler
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.SelectionType
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun AddCarScreen(
    car: CarEntity?,
    viewModel: AddCarViewModel,
    onBack: () -> Unit
) {
    val navController = LocalNavController.current
    val uiState by viewModel.uiState.collectAsState()
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.initCar(car)
    }

    val handleBack = {
        if (viewModel.hasChanges()) {
            showExitDialog = true
        } else {
            onBack()
        }
    }

    KmpBackHandler { handleBack() }

    BaseScreen(
        title = stringResource(if (uiState.carId == 0L) Res.string.add_car else Res.string.update_car_profile),
        onBackClick = handleBack,
        useTopPadding = false,
        actions = {
            ActionIconButton(painter = painterResource(Res.drawable.ic_done)) {
                viewModel.saveCar { onBack() }
            }
        }
    ) {
        AddCarContent(
            uiState = uiState,
            viewModel = viewModel,
            onBack = onBack
        )

        if (showExitDialog) {
            AppAlertDialog(
                title = stringResource(Res.string.dialog_title_close_edit),
                subtitle = stringResource(Res.string.dialog_subtitle_close_edit),
                onDismissRequest = { showExitDialog = false }
            ) {
                val controller = LocalDialogController.current
                AppOrangeButton(
                    text = stringResource(Res.string.btn_ok),
                    onClick = {
                        showExitDialog = false
                        onBack()
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                AppStrokeButton(
                    text = stringResource(Res.string.cancel),
                    onClick = {
                        showExitDialog = false
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (uiState.showProUpgradeDialog) {
            AppAlertDialog(
                title = stringResource(Res.string.pro_mode_upgrade_title),
                subtitle = stringResource(Res.string.pro_mode_upgrade_subtitle),
                onDismissRequest = { viewModel.dismissProUpgradeDialog() }
            ) {
                val controller = LocalDialogController.current
                AppTealButton(
                    text = stringResource(Res.string.btn_subscribe),
                    onClick = {
                        viewModel.dismissProUpgradeDialog()
                        controller.dismiss()
                        navController.navigate(Screen.Profile.route)
                    },
                    modifier = Modifier.weight(1f)
                )
                AppOrangeButton(
                    text = stringResource(Res.string.cancel),
                    onClick = {
                        viewModel.dismissProUpgradeDialog()
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCarContent(
    uiState: AddCarUiState,
    viewModel: AddCarViewModel,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    var showYearDialog by remember { mutableStateOf(false) }
    var showFuelDialog by remember { mutableStateOf(false) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var showInitStringDialog by remember { mutableStateOf(false) }

    val fuelTypes = listOf(
        stringResource(Res.string.gasoline),
        stringResource(Res.string.diesel),
        stringResource(Res.string.electric),
        stringResource(Res.string.lpg),
        stringResource(Res.string.cng)
    )

    val years = (2025 downTo 1980).map { it.toString() }

    val colorToDrawable = mapOf(
        0 to Res.drawable.car_mustang_red,
        1 to Res.drawable.car_mustang_teal,
        2 to Res.drawable.car_mustang_orange,
        3 to Res.drawable.car_mustang_blue,
        4 to Res.drawable.car_mustang_yellow,
        5 to Res.drawable.car_mustang_violet
    )

    val carColors = listOf(
        AppRed, AppTeal, AppOrange, AppBlue, AppYellow, AppPurple
    )

    val predefinedInitStrings = mapOf(
        "Default" to Contract.DEFAULT_PRO_INIT_STRING,
        "Lada Yanvar 5.1" to "ATZ;ATSP5;ATIB10;ATSH8110F1;ATST10;ATSW00",
        "Lada Yanvar 7.2" to "ATZ;ATAL;ATSP5;ATIB10;ATSH8110F1;ATST32;ATSW00;ATFI",
        "Toyota Hybrid" to "ATZ;ATSP6;ATSH7E2",
        "Toyota JDM (CAN)" to "ATZ;ATSP6;ATAL;ATSH7E0;ATCRA7E8;ATST32;ATSW00",
        "Toyota JDM (ISO)" to "ATZ;ATSP3;ATAL;ATIIA33;ATIB10;ATSH686AF1;ATST32;ATSW00",
        "VAG UDS" to "ATZ;ATSP6;ATSH7E0",
        "Ford MSCAN" to "ATZ;ATSPB",
        "Nissan JDM" to "ATZ;ATSP5;ATAL;ATIB10;ATSH8110F1;ATAL",
        "ZAZ Mikas 10.3" to "ATZ;ATSP5;ATSH8110F1;ATFI",
        "UAZ / VAZ Bosch 17.9.7" to "ATZ;ATSP5;ATAL;ATSH8110F1;ATFI",
        "Mercedes CDI" to "ATZ;ATSP5;ATSH8112F1",
        "Fiat / Alfa Romeo" to "ATZ;ATSP5;ATSH8110F1",
        "Peugeot / Citroen" to "ATZ;ATSP5;ATSH8110F1;ATFI;3E",
        "Chery Tiggo" to "ATZ;ATAL;ATSP5;ATIB10;ATSH8011F1;ATST10;ATSW00",
        "BYD / Geely" to "ATZ;ATSP5;ATSH8111F1;ATSW00",
        "Great Wall Delphi MT20U" to "ATZ;ATAL;ATIB10;ATSP5;ATSH8111F1;ATST10;ATSW00",
        "Land Rover Discovery III" to "ATZ;ATSP7;ATSHDA10F1",
        "SsangYong MSE" to "ATZ;ATSP5;ATIB10;ATSH8101F3;ATST32;ATSW00",
        "Sirius D42 (Chevrolet)" to "ATZ;ATSP5;ATAL;ATIB10;ATSH8211F1;ATST32;ATSW00;ATFI"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(top = FullToolbarHeight + 16.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(colorToDrawable[uiState.selectedColorIndex] ?: Res.drawable.car_mustang_red),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(24.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),

        ) {
            itemsIndexed(carColors) { index, color ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .border(
                            width = 2.dp,
                            color = if (uiState.selectedColorIndex == index) AppTeal else Color.Transparent,
                            shape = CircleShape
                        )
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(color)
                        .clickable { viewModel.updateColor(index) }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (!uiState.isDefaultCar) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                AppSearchableDropdown(
                    label = stringResource(Res.string.car_brand_hint),
                    value = uiState.make,
                    suggestions = uiState.makes,
                    onValueChange = viewModel::updateMake,
                    onItemSelected = viewModel::updateMake,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                AppSearchableDropdown(
                    label = stringResource(Res.string.car_model_hint),
                    value = uiState.model,
                    suggestions = uiState.models,
                    onValueChange = viewModel::updateModel,
                    onItemSelected = viewModel::updateModel,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                ClickableTextField(
                    label = stringResource(Res.string.car_year_hint),
                    value = uiState.year,
                    onClick = { showYearDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ClickableTextField(
                        label = stringResource(Res.string.fuel_type),
                        value = uiState.fuelType,
                        onClick = { showFuelDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    AppTextField(
                        value = uiState.engineCapacity,
                        onValueChange = viewModel::updateEngineCapacity,
                        label = stringResource(Res.string.hint_engine_capacity),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                AppTextField(
                    value = uiState.vin,
                    onValueChange = viewModel::updateVin,
                    label = stringResource(Res.string.hint_vin)
                )

                Spacer(modifier = Modifier.height(16.dp))

                AppTextField(
                    value = uiState.note,
                    onValueChange = viewModel::updateNote,
                    label = stringResource(Res.string.description_title),
                    height = 120.dp,
                    isHorizontalScroll = false
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.label_pro_mode),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            AppCustomSwitch(
                checked = uiState.isProfessionalMode,
                onCheckedChange = viewModel::updateProfMode,
                activeBrush = AppOrangeBrush
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val isBlurSupported = remember { PlatformUtils.isBlurSupported() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!uiState.isProfessionalMode) {
                            if (isBlurSupported) {
                                Modifier.blur(10.dp).graphicsLayer { alpha = 0.5f }
                            } else {
                                Modifier.graphicsLayer { alpha = 0.2f }
                            }
                        } else {
                            Modifier
                        }
                    )
            ) {
                AppTextField(
                    value = uiState.initString,
                    onValueChange = viewModel::updateInitString,
                    label = stringResource(Res.string.init_string_label),
                    isHorizontalScroll = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            if (uiState.isProfessionalMode) showInitStringDialog = true
                        }) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_arrow_dropdown),
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                )

                Text(
                    text = stringResource(Res.string.reset_to_default),
                    color = AppOrange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clickable(enabled = uiState.isProfessionalMode) { viewModel.updateInitString(Contract.DEFAULT_PRO_INIT_STRING) }
                        .padding(vertical = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(Res.string.title_additional_pid_sets),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.selectedCsvFiles.forEach { file ->
                        Chip(
                            text = file,
                            onClose = {
                                viewModel.updateCsvFiles(uiState.selectedCsvFiles - file)
                            }
                        )
                    }
                    AddChip(onClick = { if (uiState.isProfessionalMode) showCsvDialog = true })
                }
            }

            if (!uiState.isProfessionalMode) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = if (isBlurSupported) 0.35f else 0.7f))
                        .clickable { viewModel.updateProfMode(true) }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(AppOrangeBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_arrow_dropdown),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer { rotationZ = -90f }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.label_pro_mode),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(Res.string.pro_mode_locked_hint),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        AppTealButton(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = stringResource(Res.string.save),
            onClick = { viewModel.saveCar { onBack() } }
        )

        Spacer(modifier = Modifier.height(100.dp))
    }

    if (showYearDialog) {
        SelectionDialog(
            title = stringResource(Res.string.car_year_hint),
            items = years.map { SelectionItem(it, it) },
            selectedId = uiState.year,
            onSelected = { item ->
                viewModel.updateYear(item.id)
            },
            onDismissRequest = { showYearDialog = false }
        )
    }

    if (showFuelDialog) {
        SelectionDialog(
            title = stringResource(Res.string.fuel_type),
            items = fuelTypes.map { SelectionItem(it, it) },
            selectedId = uiState.fuelType,
            onSelected = { item ->
                viewModel.updateFuelType(item.id)
            },
            onDismissRequest = { showFuelDialog = false }
        )
    }

    if (showCsvDialog) {
        SelectionBottomSheet(
            title = stringResource(Res.string.title_select_csv_files),
            items = uiState.allCsvFiles.map { SelectionItem(it, it) },
            initialSelectedIds = uiState.selectedCsvFiles,
            selectionType = SelectionType.MULTISELECT,
            onSelected = { items ->
                viewModel.updateCsvFiles(items.map { it.id })
            },
            onDismissRequest = { showCsvDialog = false }
        )
    }

    if (showInitStringDialog) {
        SelectionBottomSheet(
            title = stringResource(Res.string.select_init_string),
            items = predefinedInitStrings.map { SelectionItem(it.key, it.key, it.value) },
            initialSelectedIds = listOfNotNull(predefinedInitStrings.entries.find { it.value == uiState.initString }?.key),
            selectionType = SelectionType.SINGLE,
            onSelected = { items ->
                items.firstOrNull()?.subtitle?.let { viewModel.updateInitString(it) }
            },
            onDismissRequest = { showInitStringDialog = false }
        )
    }
}

@Composable
fun ClickableTextField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.clickable { onClick() }) {
        AppTextField(
            value = value,
            onValueChange = {},
            label = label,
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = false
        )
    }
}

@Composable
fun Chip(
    text: String,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AppOrangeBrush)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text,
                color = Color.White,
                style = getAppTypography().body2
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(Res.drawable.ic_cancel),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onClose() }
            )
        }
    }
}

@Composable
fun AddChip(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(Res.drawable.ic_plus),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.btn_add),
                color = Color.White,
                style = getAppTypography().body2
            )
        }
    }
}
