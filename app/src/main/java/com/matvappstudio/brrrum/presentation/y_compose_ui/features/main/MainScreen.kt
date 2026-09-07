package com.matvappstudio.brrrum.presentation.y_compose_ui.features.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FloatingActionButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import com.matvappstudio.brrrum.domain.model.MonitorStatus
import com.matvappstudio.brrrum.presentation.main.MainViewModel
import com.matvappstudio.brrrum.presentation.y_compose_ui.Contract
import com.matvappstudio.brrrum.presentation.y_compose_ui.Contract.Companion.CELL_COUNT
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.CustomBottomBar
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.DeviceSizeDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.SelectionBottomSheet
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.SelectionItem
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceSize
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceType
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardCombinedState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardConsumptionState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardMonitorStatusState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardMultiPidState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardValueState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.MultiPidItem
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.ClockDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.CombinedSpeedometer
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.ConsumptionDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.DeviceImageMini
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.DigitalDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.GaugeDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.LampDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.LinearGaugeDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.MonitorStatusDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.MultiPidDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.toLegacyType
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dnd.DNDItemData
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dnd.DNDPagerIndicator
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dnd.DNDState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dnd.DragAndDropPager
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.test.HomeScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.Screen
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.adapter.SelectionType
import org.koin.androidx.compose.koinViewModel

@Composable
fun MainScreen(
    viewModel: MainViewModel = koinViewModel()
) {
    val navController = LocalNavController.current
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { Contract.PAGE_COUNT })

    val dashboardDevices by viewModel.dashboardDevices.collectAsState()
    val defaultPids by viewModel.defaultPids.collectAsState()
    val allPidsMap by viewModel.allPidsMap.collectAsState()
    val isConnected by viewModel.connectionState.collectAsState(initial = null)
    val isOptimizePerformance by viewModel.isOptimizePerformance.collectAsState()
    val isMetric by viewModel.isMetric.collectAsState()
    val selectedCar by viewModel.selectedCar.collectAsState()
    val isHistoryEnabled by viewModel.isHistoryEnabled.collectAsState()

    val liveValues = remember { mutableStateMapOf<String, String>() }
    
    LaunchedEffect(defaultPids) {
        if (defaultPids.isNotEmpty()) {
            val homePids = defaultPids.filter {
                it.pidCode == "010D" || // VEHICLE_SPEED
                it.pidCode == "010C" || // ENGINE_RPM
                it.pidCode == "010F" || // INTAKE_AIR_TEMP
                it.pidCode == "0105" || // ENGINE_COOLANT_TEMP
                it.pidCode == "015C" || // ENGINE_OIL_TEMP
                it.pidCode == "0110"    // MAF_AIR_FLOW
            }.map { it.pidCode }.toMutableList().apply { add("ATRV") }
            viewModel.setStaticPids(homePids)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.obdData.collect { (pid, value) ->
            liveValues[pid] = value
        }
    }

    var showTypeSheet by remember { mutableStateOf(false) }
    var showPidSheet by remember { mutableStateOf(false) }
    var showSizeDialog by remember { mutableStateOf(false) }
    var isMultiPidSelect by remember { mutableStateOf(false) }

    var selectedDeviceType by remember { mutableStateOf<ComposeDeviceType?>(null) }
    var selectedPidId by remember { mutableStateOf("") }

    val state = remember {
        DNDState(
            cellCount = CELL_COUNT,
            onItemMoved = { item ->
                viewModel.updateDevice(item.toDashboardDevice())
            },
            onItemDeleted = { item ->
                viewModel.deleteDevice(item.toDashboardDevice())
            }
        )
    }

    LaunchedEffect(dashboardDevices, pagerState.currentPage, isOptimizePerformance) {
        state.items.clear()
        state.items.addAll(dashboardDevices.map { it.toDndItemData() })
        
        // Sync PIDs to observe based on performance optimization setting
        val pidsToObserve = dashboardDevices
            .filter { !isOptimizePerformance || it.pageNum == pagerState.currentPage }
            .flatMap { 
                when (it.deviceType) {
                    DeviceType.MULTI_PID -> it.deviceId.split("|")
                    DeviceType.COMBINED_SPEEDOMETER -> listOf("010D", "010C")
                    DeviceType.CONSUMPTION_DEVICE -> listOf("0110", "010D")
                    else -> listOf(it.deviceId)
                }
            }
            .filter { it.isNotBlank() }
            .distinct()
        
        viewModel.setVisiblePids(pidsToObserve)
    }

    BaseScreen(
        onBackClick = null,
        actions = {
            ActionIconButton(
                rememberAppPainter(if (isConnected != null) R.drawable.ic_adapter_connected else R.drawable.ic_adapter_disconnected)
            ) {
                navController.navigate(Screen.Connect.route)
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .padding(bottom = 100.dp)
            ) {
                DragAndDropPager(
                    state = state,
                    pagerState = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    headerContent = { 
                        HomeScreen(
                            selectedCar = selectedCar,
                            isConnected = isConnected != null,
                            isHistoryEnabled = isHistoryEnabled,
                            isMetric = isMetric,
                            liveValues = liveValues,
                            onCarProfileClick = { car ->
                                navController.currentBackStackEntry?.savedStateHandle?.set("car", car)
                                navController.navigate(Screen.AddCar.route)
                            }
                        )
                    }
                ) { item ->
                    val pidValue = liveValues[item.deviceId] ?: "0.0"

                    when (item.deviceType) {
                        ComposeDeviceType.DIGITAL_DEVICE -> {
                            val pidObj = allPidsMap[item.deviceId]
                            DigitalDevice(
                                state = DashboardValueState(
                                    deviceId = item.deviceId ?: "",
                                    title = item.title,
                                    deviceUnit = pidObj?.getUnitLabel(isMetric) ?: (item.unit ?: ""),
                                    deviceSize = ComposeDeviceSize.Small,
                                    deviceType = ComposeDeviceType.DIGITAL_DEVICE,
                                    value = pidValue,
                                    isConnected = isConnected != null
                                )
                            )
                        }
                        ComposeDeviceType.DEVICE_IMAGE_MINI -> {
                            val pidObj = allPidsMap[item.deviceId]
                            DeviceImageMini(
                                state = DashboardValueState(
                                    deviceId = item.deviceId ?: "",
                                    title = item.title,
                                    deviceUnit = pidObj?.getUnitLabel(isMetric) ?: (item.unit ?: ""),
                                    deviceSize = ComposeDeviceSize.Mini,
                                    deviceType = ComposeDeviceType.DEVICE_IMAGE_MINI,
                                    value = pidValue,
                                    isConnected = isConnected != null
                                )
                            )
                        }
                        ComposeDeviceType.LAMP_DEVICE -> {
                            LampDevice(
                                state = DashboardValueState(
                                    deviceId = item.deviceId ?: "",
                                    title = item.title,
                                    deviceUnit = item.unit ?: "",
                                    deviceSize = ComposeDeviceSize.Mini,
                                    deviceType = ComposeDeviceType.LAMP_DEVICE,
                                    value = if (pidValue == "---") "0.0" else pidValue,
                                    isConnected = isConnected != null
                                )
                            )
                        }
                        ComposeDeviceType.MONITOR_STATUS -> {
                            MonitorStatusDevice(
                                state = DashboardMonitorStatusState(
                                    status = MonitorStatus(
                                        isMilOn = false,
                                        dtcCount = 0,
                                        monitors = emptyList()
                                    )
                                )
                            )
                        }
                        ComposeDeviceType.MULTI_PID -> {
                            val subPids = item.deviceId?.split("|") ?: emptyList()
                            val multiItems = subPids.map { subPid ->
                                val subPidObj = allPidsMap[subPid]
                                MultiPidItem(
                                    code = subPid,
                                    name = subPidObj?.shortName ?: subPid,
                                    value = liveValues[subPid] ?: "---",
                                    unit = PidUtility.getDeviceDimenBy(subPid)
                                )
                            }
                            MultiPidDevice(
                                state = DashboardMultiPidState(
                                    deviceId = item.deviceId ?: "",
                                    title = item.title,
                                    items = multiItems
                                )
                            )
                        }
                        ComposeDeviceType.GAUGE_DEVICE -> {
                            val pidObj = allPidsMap[item.deviceId]
                            GaugeDevice(
                                state = DashboardValueState(
                                    deviceId = item.deviceId ?: "",
                                    title = item.title,
                                    deviceUnit = pidObj?.getUnitLabel(isMetric) ?: (item.unit ?: ""),
                                    deviceSize = ComposeDeviceSize.Small,
                                    deviceType = ComposeDeviceType.GAUGE_DEVICE,
                                    value = pidValue,
                                    isConnected = isConnected != null
                                )
                            )
                        }
                        ComposeDeviceType.COMBINED_SPEEDOMETER -> {
                            val speed = liveValues["010D"]?.replace(",", ".")?.toFloatOrNull() ?: 0f
                            val rpm = liveValues["010C"]?.replace(",", ".")?.toFloatOrNull() ?: 0f
                            CombinedSpeedometer(
                                state = DashboardCombinedState(
                                    deviceUnit = "km/h",
                                    speedValue = speed,
                                    rpmValue = rpm,
                                    isConnected = isConnected != null
                                )
                            )
                        }
                        ComposeDeviceType.DIGITAL_CLOCK -> {
                            ClockDevice()
                        }
                        ComposeDeviceType.CONSUMPTION_DEVICE -> {
                            val maf = liveValues["0110"]?.replace(",", ".")?.toFloatOrNull() ?: 0f
                            val speed = liveValues["010D"]?.replace(",", ".")?.toFloatOrNull() ?: 0f
                            ConsumptionDevice(
                                state = DashboardConsumptionState(
                                    mafValue = maf,
                                    speedValue = speed,
                                    isMetric = true,
                                    isConnected = isConnected != null
                                )
                            )
                        }
                        ComposeDeviceType.LINEAR_GAUGE_DEVICE -> {
                            val pidObj = allPidsMap[item.deviceId]
                            LinearGaugeDevice(
                                state = DashboardValueState(
                                    deviceId = item.deviceId ?: "",
                                    title = item.title,
                                    deviceUnit = pidObj?.getUnitLabel(isMetric) ?: (item.unit ?: ""),
                                    deviceSize = ComposeDeviceSize.Small,
                                    deviceType = ComposeDeviceType.LINEAR_GAUGE_DEVICE,
                                    value = pidValue,
                                    isConnected = isConnected != null
                                ),
                                min = pidObj?.minValue?.toFloat() ?: 0f,
                                max = pidObj?.maxValue?.toFloat() ?: 100f
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .background(Color.DarkGray, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.title, color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                DNDPagerIndicator(
                    pagerState = pagerState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 115.dp)
                        .zIndex(1f)
                )

                val showFab by remember {
                    derivedStateOf { pagerState.currentPage != 0 }
                }

                AnimatedVisibility(
                    visible = showFab,
                    enter = slideInVertically(initialOffsetY = { it * 2 }),
                    exit = slideOutVertically(targetOffsetY = { it * 2 }),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 110.dp, end = 16.dp)
                        .zIndex(0f)
                ) {
                    FloatingActionButton(
                        onClick = { 
                            selectedDeviceType = null
                            selectedPidId = ""
                            showTypeSheet = true 
                        },
                        backgroundColor = Color.Transparent,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(56.dp)
                            .background(AppTealBrush, CircleShape)
                    ) {
                        Icon(
                            painter = rememberAppPainter(id = R.drawable.ic_plus),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = Color.White
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(108.dp) // Fixed height matching CustomBottomBar total height (76+32)
                        .zIndex(2f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize() // Fill the fixed height container
                            .graphicsLayer {
                                alpha = if (state.draggingItem != null) 0f else 1f
                            }
                    ) {
                        CustomBottomBar(
                            currentRoute = Screen.Main.route,
                            onNavItemClick = { item ->
                                navController.navigate(item.screen.route)
                            }
                        )
                    }

                    // Delete Zone (appears when dragging)
                    AnimatedVisibility(
                        visible = state.draggingItem != null,
                        enter = slideInVertically(initialOffsetY = { it * 3 }),
                        exit = slideOutVertically(targetOffsetY = { it * 3 }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxSize() // Fill the fixed height container
                            .align(Alignment.BottomCenter)
                    ) {
                        val isOver = state.isOverDeleteZone
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFFFF4D00).copy(alpha = if (isOver) 0.9f else 0.4f),
                                            Color(0xFFFF0000).copy(alpha = if (isOver) 0.9f else 0.4f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                                )
                                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                                .onGloballyPositioned {
                                    state.deleteZoneBounds = it.boundsInWindow()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_btn_delete),
                                contentDescription = "Delete",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(72.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Compose Dialogs flow
    if (showTypeSheet) {
        val typeItems = ComposeDeviceType.entries
            .filter { it != ComposeDeviceType.DIGITAL_CLOCK }
            .map { type ->
                SelectionItem(
                    id = type.name,
                    title = stringResource(type.getTextRes()),
                    icon = painterResource(id = type.getImageResource())
                )
            }

        SelectionBottomSheet(
            title = stringResource(R.string.title_choose_widget),
            items = typeItems,
            isFixedSize = true,
            onSelected = { items ->
                val type = ComposeDeviceType.valueOf(items.first().id)
                selectedDeviceType = type
                // showTypeSheet = false // Не видаляємо відразу, чекаємо анімації dismissal
                
                val legacyDevice = DashboardPagerDevice.getDeviceByType(context, type.toLegacyType())
                val initialDeviceId = legacyDevice.deviceId
                
                when {
                    type == ComposeDeviceType.MONITOR_STATUS -> {
                        selectedPidId = "0101"
                        showSizeDialog = true
                    }
                    type == ComposeDeviceType.MULTI_PID -> {
                        isMultiPidSelect = true
                        showPidSheet = true
                    }
                    initialDeviceId.isEmpty() -> {
                        isMultiPidSelect = false
                        showPidSheet = true
                    }
                    else -> {
                        selectedPidId = initialDeviceId
                        showSizeDialog = true
                    }
                }
            },
            onDismissRequest = { showTypeSheet = false }
        )
    }

    if (showPidSheet) {
        val filteredPids = defaultPids.filter { !it.isInternal }
        val pidItems = filteredPids.map { pid ->
            val pidDimension = pid.getUnitLabel(isMetric)
            val title = (if (pid.name.isNullOrBlank()) pid.shortName else pid.name) + 
                        (if (pidDimension.isNotBlank()) " ($pidDimension)" else "")
            
            SelectionItem(
                id = pid.pidCode,
                title = title,
                subtitle = pid.shortName,
                icon = painterResource(id = PidUtility.getDeviceIconIdBy(pid.pidCode)),
                isSupported = viewModel.isConnected() && viewModel.obdReader.getSupportedPidCommands().contains(pid.pidCode)
            )
        }

        SelectionBottomSheet(
            title = stringResource(if (isMultiPidSelect) R.string.title_pid_monitor else R.string.title_choose_sensor),
            items = pidItems,
            selectionType = if (isMultiPidSelect) SelectionType.MULTISELECT else SelectionType.SINGLE,
            showSearch = true,
            isFixedSize = false,
            onSelected = { items ->
                selectedPidId = items.joinToString("|") { it.id }
                // showPidSheet = false
                showSizeDialog = true
            },
            onDismissRequest = { showPidSheet = false }
        )
    }

    if (showSizeDialog && selectedDeviceType != null) {
        val type = selectedDeviceType!!
        val sizes = type.toLegacyType().getDeviceSizes(context)

        DeviceSizeDialog(
            title = stringResource(R.string.title_choose_size),
            sizes = sizes,
            onSizeSelected = { size ->
                val spot = state.findFirstFreeSpot(pagerState.currentPage, size.width, size.height)
                
                val pidObj = allPidsMap[selectedPidId]
                val device = DashboardDevice(
                    id = System.currentTimeMillis(),
                    title = if (type == ComposeDeviceType.MULTI_PID) context.resources.getString(R.string.title_pid_monitor)
                            else pidObj?.shortName ?: PidUtility.getDeviceNameBy(selectedPidId),
                    height = size.height,
                    width = size.width,
                    positionX = spot.first,
                    positionY = spot.second,
                    deviceType = type.toLegacyType(),
                    pageNum = pagerState.currentPage,
                    deviceId = selectedPidId,
                    unit = if (type == ComposeDeviceType.MULTI_PID) "" 
                           else pidObj?.getUnitLabel(isMetric) ?: PidUtility.getDeviceDimenBy(selectedPidId, isMetric)
                )
                viewModel.addDevice(device)
                // showSizeDialog = false
            },
            onDismissRequest = { showSizeDialog = false }
        )
    }
}

fun DashboardDevice.toDndItemData(): DNDItemData {
    return DNDItemData(
        id = id,
        title = title,
        widthRatio = width,
        heightRatio = height,
        x = positionX,
        y = positionY,
        pageIndex = pageNum,
        deviceType = ComposeDeviceType.entries.find { it.value == deviceType.value }
            ?: ComposeDeviceType.DIGITAL_DEVICE,
        deviceId = deviceId,
        unit = unit
    )
}

fun DNDItemData.toDashboardDevice(): DashboardDevice {
    return DashboardDevice(
        id = id,
        title = title,
        height = heightRatio,
        width = widthRatio,
        positionX = x,
        positionY = y,
        deviceType = DeviceType.entries.find { it.value == deviceType?.value }
            ?: DeviceType.DIGITAL_DEVICE,
        pageNum = pageIndex,
        deviceId = deviceId ?: "",
        unit = unit ?: ""
    )
}
