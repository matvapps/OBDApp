package com.matvappstudio.brrrum.presentation.y_compose_ui.features.garage.add_car

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppCustomSwitch
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppTealButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppTextField
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.SelectionBottomSheet
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.SelectionDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.SelectionItem
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppBlue
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppPurple
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppRed
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppYellow
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import com.matvappstudio.brrrum.utils.adapter.SelectionType
import com.matvappstudio.brrrum.utils.fromJson
import org.koin.androidx.compose.koinViewModel
import java.util.Calendar

@Composable
fun AddCarScreen(
    car: CarEntity?,
    viewModel: AddCarViewModel = koinViewModel(),
    onBack: () -> Unit
) {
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

    BackHandler { handleBack() }

    BaseScreen(
        title = stringResource(id = if (uiState.carId == 0L) R.string.add_car else R.string.update_car_profile),
        onBackClick = handleBack,
        useTopPadding = false,
        actions = {
            ActionIconButton(painter = rememberAppPainter(id = R.drawable.ic_done)) {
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
                title = stringResource(id = R.string.dialog_title_close_edit),
                subtitle = stringResource(id = R.string.dialog_subtitle_close_edit),
                onDismissRequest = { showExitDialog = false }
            ) {
                val controller = LocalDialogController.current
                AppTealButton(
                    text = stringResource(id = R.string.btn_ok),
                    onClick = {
                        showExitDialog = false
                        onBack()
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                AppStrokeButton(
                    text = stringResource(id = R.string.cancel),
                    onClick = {
                        showExitDialog = false
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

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
        stringResource(R.string.gasoline),
        stringResource(R.string.diesel),
        stringResource(R.string.electric),
        stringResource(R.string.lpg),
        stringResource(R.string.cng)
    )

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val years = (currentYear downTo 1980).map { it.toString() }

    val colorToDrawable = mapOf(
        0 to R.drawable.car_mustang_red,
        1 to R.drawable.car_mustang_teal,
        2 to R.drawable.car_mustang_orange,
        3 to R.drawable.car_mustang_blue,
        4 to R.drawable.car_mustang_yellow,
        5 to R.drawable.car_mustang_violet
    )

    val carColors = listOf(
        AppRed, AppTeal, AppOrange, AppBlue, AppYellow, AppPurple
    )

    val predefinedInitStrings = mapOf(
        // Universal
        "Default" to "ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0",
        "Lada Yanvar 5.1" to "ATZ;ATSP5;ATIB10;ATSH8110F1;ATST10;ATSW00",
        "Lada Yanvar 7.2" to "ATZ;ATAL;ATSP5;ATIB10;ATSH8110F1;ATST32;ATSW00;ATFI",
        "Toyota Hybrid" to "ATZ;ATSP6;ATSH7E2",
        "Toyota JDM (CAN)" to "ATZ;ATSP6;ATAL;ATSH7E0;ATCRA7E8;ATST32;ATSW00",
        "Toyota JDM (ISO)" to "ATZ;ATSP3;ATAL;ATIIA33;ATIB10;ATSH686AF1;ATST32;ATSW00",
        "VAG UDS" to "ATZ;ATSP6;ATSH7E0",
        "Ford MSCAN" to "ATZ;ATSPB",
        "Nissan JDM" to "ATZ;ATSP5;ATAL;ATIB10;ATSH8110FC;ATST32;ATSW00",
        "Renault (K-Line)" to "ATZ;ATSP5;ATSH817AF1;ATSW00",
        "Mitsubishi MUT" to "ATZ;ATSP0;ATAL;ATIB10",
        "BMW / VAG K-Line" to "ATZ;ATSP2",
        "Honda Accord" to "ATZ;ATSP7;ATSHDA1DF1",
        "Opel KWP2000" to "ATZ;ATSP5;ATAL",
        "ZAZ Mikas 10.3" to "ATZ;ATSP5;ATSH8110F1;ATFI",
        "UAZ / VAZ Bosch 17.9.7" to "ATZ;ATSP5;ATAL;ATSH8110F1;ATFI",
        "Mercedes CDI" to "ATZ;ATSP5;ATSH8112F1",
        "Fiat / Alfa Romeo" to "ATZ;ATSP5;ATSH8110F1",
        "Peugeot / Citroen" to "ATZ;ATSP5;ATSH8110F1;ATFI;3E",
        "Chery Tiggo" to "ATZ;ATAL;ATSP5;ATIB10;ATSH8011F1;ATST10;ATSW00",
        "BYD / Geely" to "ATZ;ATSP5;ATSH8111F1;ATSW00",
        "Great Wall Delphi MT20U" to "ATZ;ATAL;ATIB10;ATSP5;ATSH8111F1;ATST10;ATSW00",
        "Land Rover Discovery III" to "ATZ;ATSP7;ATSHDA10F1",
        //"Subaru ABS" to "ATZ;ATSP5;ATSH8028F1;10",
        "SsangYong MSE" to "ATZ;ATSP5;ATIB10;ATSH8101F3;ATST32;ATSW00",
        "Suzuki Swift" to "ATZ;ATSP5;ATSH8111F1",
        "Daihatsu Terios" to "ATZ;ATIB10;ATIIA10;ATSH8110F0;ATSPA5;ATSW00",
        "Hyundai Elantra" to "ATZ;ATSP5;ATSH8111F1",
        "Peugeot 308 (Complex)" to "ATZ;ATSP6;ATSH6A9;ATFCSH6A9;ATFCSD300000;ATFCSM1;ATCRA689;ATSTC4;81;ATST64;1003;10C0",
        //"VW Haldex (Kodiaq)" to "ATZ;ATSP6;ATSH70F;ATCRA779;ATFCSH70F;ATFCSD300000;ATFCSM1;1003",
        //"VAZ Largus ABS" to "ATZ;ATSP5;ATIB10;ATSH8101F1;ATST32;ATSW00",
        //"VAZ Largus Airbag" to "ATZ;ATSP5;ATIB10;ATSH812CF1;ATST32;ATSW00",
        //"Lifan Solano ABS" to "ATZ;ATSP5;ATSH8028F1;ATWM8028F1021081;ATFI",
        "Sirius D42 (Chevrolet)" to "ATZ;ATSP5;ATAL;ATIB10;ATSH8211F1;ATST32;ATSW00;ATFI"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(top = FullToolbarHeight + 16.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Car Image
        Image(
            painter = painterResource(
                id = colorToDrawable[uiState.selectedColorIndex] ?: R.drawable.car_mustang_red
            ),
            contentDescription = null,
            modifier = Modifier
                .size(200.dp),
            contentScale = ContentScale.Inside
        )

        // Color Picker
        LazyRow(
            modifier = Modifier.padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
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

        if (!uiState.isDefaultCar) {

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // Make
                AppTextField(
                    value = uiState.make,
                    onValueChange = viewModel::updateMake,
                    label = stringResource(R.string.car_brand_hint)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Model
                AppTextField(
                    value = uiState.model,
                    onValueChange = viewModel::updateModel,
                    label = stringResource(R.string.car_model_hint)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Year
                ClickableTextField(
                    label = stringResource(R.string.car_year_hint),
                    value = uiState.year,
                    onClick = { showYearDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    // Fuel Type
                    ClickableTextField(
                        label = stringResource(R.string.fuel_type),
                        value = uiState.fuelType,
                        onClick = { showFuelDialog = true },
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Engine Capacity / Power
                    AppTextField(
                        value = uiState.engineCapacity,
                        onValueChange = viewModel::updateEngineCapacity,
                        label = if (uiState.fuelType == stringResource(R.string.electric))
                            stringResource(R.string.hint_power)
                        else stringResource(R.string.hint_engine_capacity),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // VIN
                AppTextField(
                    value = uiState.vin,
                    onValueChange = viewModel::updateVin,
                    label = stringResource(R.string.hint_vin)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Note
                AppTextField(
                    value = uiState.note,
                    onValueChange = viewModel::updateNote,
                    label = stringResource(R.string.description_title),
                    height = 120.dp,
                    isHorizontalScroll = false
                )
            }


        }


        Spacer(modifier = Modifier.height(24.dp))

        // Professional Mode
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Professional MODE",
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

        // Professional Mode Content
        Box(
            modifier =
                if (uiState.isProfessionalMode) Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 1.dp)
                else Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 1.dp)
                    .blur(6.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Init String
                AppTextField(
                    value = uiState.initString,
                    onValueChange = viewModel::updateInitString,
                    label = stringResource(R.string.init_string_label),
                    trailingIcon = {
                        IconButton(onClick = { showInitStringDialog = true }) {
                            Icon(
                                painter = rememberAppPainter(id = R.drawable.ic_arrow_dropdown),
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                )

                Text(
                    text = stringResource(R.string.reset_to_default),
                    color = AppOrange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clickable { viewModel.updateInitString("ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0") }
                        .padding(vertical = 8.dp)
                )


                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.title_additional_pid_sets),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.padding(top = 8.dp),
                    mainAxisSpacing = 8.dp,
                    crossAxisSpacing = 8.dp
                ) {
                    uiState.selectedCsvFiles.forEach { file ->
                        Chip(
                            text = file,
                            onClose = {
                                viewModel.updateCsvFiles(uiState.selectedCsvFiles - file)
                            }
                        )
                    }
                    AddChip(onClick = { showCsvDialog = true })
                }
            }

            if (!uiState.isProfessionalMode) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Transparent)
                        .clickable(enabled = true, onClick = {}) // Block clicks
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        AppTealButton(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = stringResource(id = R.string.save),
            onClick = { viewModel.saveCar { onBack() } }
        )

        Spacer(modifier = Modifier.height(100.dp))
    }

    // Dialogs
    if (showYearDialog) {
        SelectionDialog(
            title = stringResource(R.string.car_year_hint),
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
            title = stringResource(R.string.fuel_type),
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
            title = "Select CSV Files",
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
            title = stringResource(R.string.select_init_string),
            items = predefinedInitStrings.map { SelectionItem(it.key, it.key, it.value) },
            initialSelectedIds = listOf(
                predefinedInitStrings.entries.find { it.value == uiState.initString }?.key ?: ""
            ),
            onSelected = { items ->
                items.firstOrNull()?.let { item ->
                    predefinedInitStrings[item.id]?.let { viewModel.updateInitString(it) }
                }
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
            .padding(4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(AppOrangeBrush)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                color = Color.White,
                style = Typography.body2
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_cancel),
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
fun AddChip(
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = rememberAppPainter(id = R.drawable.ic_plus),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Add",
                color = Color.White,
                style = Typography.body2
            )
            Spacer(modifier = Modifier.width(4.dp))

        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    mainAxisSpacing: Dp = 0.dp,
    crossAxisSpacing: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(mainAxisSpacing),
        verticalArrangement = Arrangement.spacedBy(crossAxisSpacing),
        content = { content() }
    )
}
