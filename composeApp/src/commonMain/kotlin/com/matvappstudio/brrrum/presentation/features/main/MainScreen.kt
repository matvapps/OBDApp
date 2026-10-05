package com.matvappstudio.brrrum.presentation.features.main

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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavGraph.Companion.findStartDestination
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.are_you_sure
import brrrum.composeapp.generated.resources.btn_cancel
import brrrum.composeapp.generated.resources.btn_change
import brrrum.composeapp.generated.resources.btn_disconnect
import brrrum.composeapp.generated.resources.btn_no_thanks
import brrrum.composeapp.generated.resources.btn_save
import brrrum.composeapp.generated.resources.btn_subscribe
import brrrum.composeapp.generated.resources.dashboard_limit_subtitle
import brrrum.composeapp.generated.resources.dashboard_limit_title
import brrrum.composeapp.generated.resources.dialog_title_vin_detected
import brrrum.composeapp.generated.resources.ic_adapter_connected
import brrrum.composeapp.generated.resources.ic_adapter_disconnected
import brrrum.composeapp.generated.resources.ic_btn_delete
import brrrum.composeapp.generated.resources.ic_plus
import brrrum.composeapp.generated.resources.ic_profile
import brrrum.composeapp.generated.resources.self_tests_device_title
import brrrum.composeapp.generated.resources.subtitle_close_connection
import brrrum.composeapp.generated.resources.title_choose_sensor
import brrrum.composeapp.generated.resources.title_choose_size
import brrrum.composeapp.generated.resources.title_choose_widget
import brrrum.composeapp.generated.resources.title_pid_monitor
import brrrum.composeapp.generated.resources.vin_detected_change_profile
import brrrum.composeapp.generated.resources.vin_detected_save_to_profile
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import com.matvappstudio.brrrum.domain.model.MonitorStatus
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.GreetingState
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.CustomBottomBar
import com.matvappstudio.brrrum.presentation.components.DeviceSizeDialog
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.SelectionBottomSheet
import com.matvappstudio.brrrum.presentation.components.SelectionItem
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.ComposeDeviceType
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.ClockDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.CombinedSpeedometer
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.ConsumptionDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.DeviceImageMini
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.DigitalDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.GaugeDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.LampDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.LinearGaugeDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.MonitorStatusDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.MultiPidDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.MultiPidItemInfo
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.SelfTestsDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.toLegacyType
import com.matvappstudio.brrrum.presentation.components.dnd.DNDItemData
import com.matvappstudio.brrrum.presentation.components.dnd.DNDPagerIndicator
import com.matvappstudio.brrrum.presentation.components.dnd.DNDState
import com.matvappstudio.brrrum.presentation.components.dnd.DragAndDropPager
import com.matvappstudio.brrrum.presentation.features.home.HomeScreen
import com.matvappstudio.brrrum.presentation.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.navigation.Screen
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.GoldGradient
import com.matvappstudio.brrrum.presentation.theme.SilverGradient
import com.matvappstudio.brrrum.presentation.theme.SteelGradient
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.SelectionType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val navController = LocalNavController.current
    val coroutineScope = rememberCoroutineScope()
    val userProfile by viewModel.userProfile.collectAsState()
    val customPagesCount by viewModel.customPagesCount.collectAsState()
    val maxCustomDashboards = userProfile.subscription.tier.maxCustomDashboards
    val isGold = userProfile.subscription.tier == SubscriptionTier.GOLD

    val pagerState = rememberPagerState(pageCount = { 1 + customPagesCount })

    var showDashboardLimitDialog by remember { mutableStateOf(false) }
    var previousValidPage by remember { mutableStateOf(0) }

    LaunchedEffect(pagerState.currentPage, maxCustomDashboards) {
        if (pagerState.currentPage > 0 && pagerState.currentPage > maxCustomDashboards) {
            showDashboardLimitDialog = true
        } else if (pagerState.currentPage <= maxCustomDashboards) {
            previousValidPage = pagerState.currentPage
        }
    }

    val dashboardDevices by viewModel.dashboardDevices.collectAsState()
    val defaultPids by viewModel.defaultPids.collectAsState()
    val allPidsMap by viewModel.allPidsMap.collectAsState()
    val isConnected by viewModel.connectionState.collectAsState(initial = null)
    val isOptimizePerformance by viewModel.isOptimizePerformance.collectAsState()
    val isMetric by viewModel.isMetric.collectAsState()
    val selectedCar by viewModel.selectedCar.collectAsState()
    val isHistoryEnabled by viewModel.isHistoryEnabled.collectAsState()
    val monitorStatus by viewModel.monitorStatus.collectAsState()
    val currentFaults by viewModel.currentFaults.collectAsState()
    val selfTestResults by viewModel.selfTestResults.collectAsState()
    val isSelfTestRunning by viewModel.isScanningFaults.collectAsState()
    val selfTestsHasRun by viewModel.selfTestsHasRun.collectAsState()
    val analysisProgresses by viewModel.analysisProgresses.collectAsState()

    val liveValues = remember { mutableStateMapOf<String, String>() }
    val getLiveValue = remember { { pid: String -> liveValues[pid] ?: "0.0" } }
    
    // Прибрали автоматичне виставлення staticPids, щоб вони не витікали на інші екрани

    LaunchedEffect(Unit) {
        if (!GreetingState.hasPlayedGreeting) {
            GreetingState.startTime = PlatformUtils.currentTimeMillis() + Contract.GREETING_DELAY
        }
        viewModel.obdData.collect { data: KmpObdReader.ObdData ->
            when (data) {
                is KmpObdReader.ObdData.PidValue -> {
                    Napier.d("KmpObdReader() -> obdData.collect -> collected ${data.pid} with ${data.value}")
                    liveValues[data.pid] = data.value
                }
                is KmpObdReader.ObdData.Voltage -> {
                    liveValues["ATRV"] = data.voltage.toString()
                }
                is KmpObdReader.ObdData.Vin -> {
                    liveValues["0902"] = data.vin
                }
                is KmpObdReader.ObdData.Monitor -> {
                    liveValues["0101"] = data.status.toString()
                }
                else -> {}
            }
        }
    }

    // Слідкуємо за VIN та статусом моніторів окремо, щоб вони були в liveValues 
    // навіть якщо прийшли до того, як UI почав слухати потік obdData
    val vin by viewModel.vin.collectAsState()
    
    LaunchedEffect(vin) {
        vin?.let { liveValues["0902"] = it }
    }
    LaunchedEffect(monitorStatus) {
        monitorStatus?.let { liveValues["0101"] = it.toString() }
    }

    var showTypeSheet by remember { mutableStateOf(false) }
    var showPidSheet by remember { mutableStateOf(false) }
    var showSizeDialog by remember { mutableStateOf(false) }
    var showDisconnectDialog by remember { mutableStateOf(false) }
    var isMultiPidSelect by remember { mutableStateOf(false) }
    var vinSuggestEvent by remember { mutableStateOf<VinEvent?>(null) }

    var selectedDeviceType by remember { mutableStateOf<ComposeDeviceType?>(null) }
    var selectedPidId by remember { mutableStateOf("") }

    val state = remember {
        DNDState(
            cellCount = Contract.CELL_COUNT,
            onItemMoved = { item ->
                viewModel.updateDevice(item.toDashboardDevice())
            },
            onItemDeleted = { item ->
                viewModel.deleteDevice(item.toDashboardDevice())
            }
        )
    }

    LaunchedEffect(dashboardDevices) {
        val mapped = dashboardDevices.map { it.toDndItemData() }
        if (state.draggingItem == null) {
            val currentSet = state.items.toSet()
            val mappedSet = mapped.toSet()
            if (currentSet != mappedSet) {
                state.items.clear()
                state.items.addAll(mapped)
            }
        }
    }

    // Розраховуємо PIDs для поточної сторінки
    // Розраховуємо PIDs для спостереження
    val pidsToObserve = remember(dashboardDevices, pagerState.currentPage, isOptimizePerformance) {
        val currentPage = pagerState.currentPage

        // PIDs що мають опитуватись постійно на main
        val necessaryPids = listOf("0101")

        // PIDs для головного екрану (Home)
        val homePids = listOf("010C", "010D", "ATRV", "0110", "015C", "0105", "010F", "015E")
        
        // Фільтруємо девайси: якщо оптимізація OFF (!isOptimizePerformance) -> беремо всі, 
        // інакше тільки з поточної сторінки.
        val targetDevices = if (!isOptimizePerformance) {
            dashboardDevices
        } else {
            dashboardDevices.filter { it.pageNum == currentPage }
        }

        val devicePids = targetDevices.flatMap { 
            when (it.deviceType) {
                DeviceType.MULTI_PID -> it.deviceId.split("|")
                DeviceType.COMBINED_SPEEDOMETER -> listOf("010D", "010C")
                DeviceType.CONSUMPTION_DEVICE -> listOf("0110", "010D", "015E")
                else -> listOf(it.deviceId)
            }
        }

        // Якщо ми на Home (page 0) або оптимізація вимкнена, додаємо базові ПІДи
        val finalPids = if (currentPage == 0 || !isOptimizePerformance) {
            (homePids + devicePids)
        } else {
            devicePids
        } + necessaryPids

        finalPids.filter { it.isNotBlank() }.distinct()
    }

    // Оновлюємо PIDs при зміні списку АБО при виході/поверненні на екран
    DisposableEffect(pidsToObserve) {
        viewModel.setVisiblePids(pidsToObserve)
        onDispose {
            viewModel.setVisiblePids(emptyList())
        }
    }

    LaunchedEffect(isConnected) {
        if (isConnected == null) {
            liveValues.clear()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.vinEvent.collect { event ->
            vinSuggestEvent = event
        }
    }

    val tierBrush = when (userProfile.subscription.tier) {
        SubscriptionTier.STEEL -> SteelGradient
        SubscriptionTier.SILVER -> SilverGradient
        SubscriptionTier.GOLD -> GoldGradient
    }

    BaseScreen(
        title = isConnected ?: "",
        onBackClick = { navController.navigate(Screen.Profile.route) },
        navigationIcon = painterResource(Res.drawable.ic_profile),
        tierBrush = tierBrush,
        useTopPadding = false,
        actions = {
            ActionIconButton(
                painterResource(if (isConnected != null) Res.drawable.ic_adapter_connected else Res.drawable.ic_adapter_disconnected)
            ) {
                if (isConnected != null) {
                    showDisconnectDialog = true
                } else {
                    navController.navigate(Screen.Connect.route)
                }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = FullToolbarHeight)
                    .padding(/*horizontal = 16.dp,*/ vertical = 10.dp)
                    .padding(bottom = 100.dp)
            ) {
                val itemContent: @Composable (DNDItemData) -> Unit = remember(
                    allPidsMap,
                    isMetric,
                    isConnected != null,
                    monitorStatus,
                    currentFaults.size,
                    selfTestResults,
                    isSelfTestRunning,
                    selfTestsHasRun
                ) {
                    { item: DNDItemData ->
                        DashboardDeviceItem(
                            item = item,
                            liveValues = liveValues,
                            allPidsMap = allPidsMap,
                            isMetric = isMetric,
                            isConnected = isConnected != null,
                            monitorStatus = monitorStatus,
                            currentFaultsSize = currentFaults.size,
                            selfTestResults = selfTestResults,
                            isSelfTestRunning = isSelfTestRunning,
                            selfTestsHasRun = selfTestsHasRun,
                            onStartSelfTests = viewModel::startSelfTests
                        )
                    }
                }

                DragAndDropPager(
                    state = state,
                    pagerState = pagerState,
                    isGoldTier = isGold,
                    maxCustomDashboards = maxCustomDashboards,
                    onAddPage = {
                        viewModel.addCustomPage()
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.pageCount)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    headerContent = {
                        val speedPid = allPidsMap["010D"]
                        val rpmPid = allPidsMap["010C"]
                        HomeScreen(
                            selectedCar = selectedCar,
                            isConnected = isConnected != null,
                            isHistoryEnabled = isHistoryEnabled,
                            isMetric = isMetric,
                            speed = liveValues["010D"] ?: "0.0",
                            rpm = liveValues["010C"] ?: "0.0",
                            voltage = liveValues["ATRV"] ?: "0.0",
                            getLiveValue = getLiveValue,
                            allPidsMap = allPidsMap,
                            onCarProfileClick = { car ->
                                val carJson = Json.encodeToString(CarEntity.serializer(), car)
                                navController.currentBackStackEntry?.savedStateHandle?.set(
                                    "car",
                                    carJson
                                )
                                navController.navigate(Screen.AddCar.route)
                            },
                            maxSpeed = speedPid?.getMaxValue(isMetric)?.toFloat() ?: 240f,
                            maxRpm = rpmPid?.getMaxValue(isMetric)?.toFloat() ?: 8000f
                        )
                    },
                    itemContent = itemContent
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                DNDPagerIndicator(
                    pagerState = pagerState,
                    maxCustomDashboards = maxCustomDashboards,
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
                            painter = painterResource(Res.drawable.ic_plus),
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
                        .height(108.dp)
                        .zIndex(2f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = if (state.draggingItem != null) 0f else 1f
                            }
                    ) {
                        CustomBottomBar(
                            currentRoute = Screen.Main.route,
                            hasFaults = (isConnected != null) && (currentFaults.isNotEmpty() || (monitorStatus?.dtcCount
                                ?: 0) > 0),
                            isMilOn = (isConnected != null) && (monitorStatus?.isMilOn == true),
                            analysisProgresses = analysisProgresses,
                            onNavItemClick = { item ->
                                if (navController.currentDestination?.route != item.screen.route) {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = state.draggingItem != null,
                        enter = slideInVertically(initialOffsetY = { it * 3 }),
                        exit = slideOutVertically(targetOffsetY = { it * 3 }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxSize()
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
                                painter = painterResource(Res.drawable.ic_btn_delete),
                                contentDescription = "Delete",
                                tint = Color.White,
                                modifier = Modifier.size(72.dp)
                            )
                        }
                    }
                }
            }
        }

        // Dialogs
        if (showTypeSheet) {
            val typeItems = ComposeDeviceType.entries
                .filter { it != ComposeDeviceType.DIGITAL_CLOCK }
                .map { type ->
                    SelectionItem(
                        id = type.name,
                        title = stringResource(type.getTextRes()),
                        icon = painterResource(type.getImageResource())
                    )
                }

            SelectionBottomSheet(
                title = stringResource(Res.string.title_choose_widget),
                items = typeItems,
                isFixedSize = false,
                onSelected = { items ->
                    val type = ComposeDeviceType.valueOf(items.first().id)
                    selectedDeviceType = type

                    val initialDeviceId = type.toLegacyType().getInitialDeviceId()

                    when {
                        type == ComposeDeviceType.MULTI_PID -> {
                            isMultiPidSelect = true
                            showPidSheet = true
                        }

                        type == ComposeDeviceType.SELF_TESTS -> {
                            selectedPidId = ""
                            showSizeDialog = true
                        }

                        initialDeviceId.isNotEmpty() -> {
                            selectedPidId = initialDeviceId
                            showSizeDialog = true
                        }

                        type == ComposeDeviceType.DIGITAL_CLOCK -> {
                            selectedPidId = ""
                            showSizeDialog = true
                        }

                        else -> {
                            isMultiPidSelect = false
                            showPidSheet = true
                        }
                    }
                },
                onDismissRequest = { showTypeSheet = false }
            )
        }

        if (showPidSheet) {
            val filteredPids = defaultPids.filter { pid ->
                !pid.isInternal &&
                        pid.pidCode != "0101" &&
                        pid.pidCode != "0102" &&
                        pid.pidCode != "0141" &&
                        pid.mode != "03" && pid.mode != "07" && pid.mode != "0A" &&
                        (isMultiPidSelect || pid.isNumeric)
            }
            val pidItems = filteredPids.map { pid ->
                val pidDimension = pid.getUnitLabel(isMetric)
                val title = (if (pid.name.isNullOrBlank()) pid.shortName else pid.name) +
                        (if (pidDimension.isNotBlank()) " ($pidDimension)" else "")

                SelectionItem(
                    id = pid.pidCode,
                    title = title,
                    subtitle = pid.shortName,
                    icon = PidUtility.getDeviceIconBy(pid.pidCode)?.let { painterResource(it) },
                    isSupported = viewModel.isConnected() && viewModel.obdReader.getSupportedPidCommands()
                        .contains(pid.pidCode)
                )
            }

            SelectionBottomSheet(
                title = stringResource(if (isMultiPidSelect) Res.string.title_pid_monitor else Res.string.title_choose_sensor),
                items = pidItems,
                selectionType = if (isMultiPidSelect) SelectionType.MULTISELECT else SelectionType.SINGLE,
                showSearch = true,
                isFixedSize = false,
                onSelected = { items ->
                    selectedPidId = items.joinToString("|") { it.id }
                    showSizeDialog = true
                },
                onDismissRequest = { showPidSheet = false }
            )
        }

        if (showSizeDialog && selectedDeviceType != null) {
            val type = selectedDeviceType!!
            val sizes = type.toLegacyType().getDeviceSizes()

            val multiPidTitle = stringResource(Res.string.title_pid_monitor)
            val selfTestsDeviceTitle = stringResource(Res.string.self_tests_device_title)
            DeviceSizeDialog(
                title = stringResource(Res.string.title_choose_size),
                sizes = sizes,
                onSizeSelected = { size ->
                    val spot =
                        state.findFirstFreeSpot(pagerState.currentPage, size.width, size.height)

                    val pidObj = allPidsMap[selectedPidId]
                    val device = DashboardDevice(
                        id = PlatformUtils.currentTimeMillis(),
                        title = when (type) {
                            ComposeDeviceType.MULTI_PID -> multiPidTitle
                            ComposeDeviceType.SELF_TESTS -> selfTestsDeviceTitle
                            else -> pidObj?.shortName ?: PidUtility.getDeviceNameBy(selectedPidId)
                        },
                        height = size.height,
                        width = size.width,
                        positionX = spot.first,
                        positionY = spot.second,
                        deviceType = type.toLegacyType(),
                        pageNum = pagerState.currentPage,
                        deviceId = selectedPidId,
                        unit = if (type == ComposeDeviceType.MULTI_PID || type == ComposeDeviceType.SELF_TESTS) ""
                        else pidObj?.getUnitLabel(isMetric) ?: PidUtility.getDeviceDimenBy(
                            selectedPidId,
                            isMetric
                        )
                    )
                    viewModel.addDevice(device)
                },
                onDismissRequest = { showSizeDialog = false }
            )
        }

        if (showDisconnectDialog) {
            AppAlertDialog(
                title = stringResource(Res.string.are_you_sure),
                subtitle = stringResource(Res.string.subtitle_close_connection),
                onDismissRequest = { showDisconnectDialog = false }
            ) {
                val controller = LocalDialogController.current
                AppTealButton(
                    text = stringResource(Res.string.btn_disconnect),
                    onClick = {
                        viewModel.disconnect()
                        showDisconnectDialog = false
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                AppStrokeButton(
                    text = stringResource(Res.string.btn_cancel),
                    onClick = {
                        showDisconnectDialog = false
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showDashboardLimitDialog) {
            AppAlertDialog(
                title = stringResource(Res.string.dashboard_limit_title),
                subtitle = stringResource(Res.string.dashboard_limit_subtitle),
                onDismissRequest = {
                    showDashboardLimitDialog = false
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(previousValidPage.coerceAtMost(maxCustomDashboards))
                    }
                }
            ) {
                val controller = LocalDialogController.current
                AppTealButton(
                    text = stringResource(Res.string.btn_subscribe),
                    onClick = {
                        showDashboardLimitDialog = false
                        controller.dismiss()
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(previousValidPage.coerceAtMost(maxCustomDashboards))
                        }
                        navController.navigate(Screen.Profile.route)
                    },
                    modifier = Modifier.weight(1f)
                )
                AppOrangeButton(
                    text = stringResource(Res.string.btn_cancel),
                    onClick = {
                        showDashboardLimitDialog = false
                        controller.dismiss()
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(previousValidPage.coerceAtMost(maxCustomDashboards))
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        vinSuggestEvent?.let { event ->
            val title = stringResource(Res.string.dialog_title_vin_detected)
            val subtitle = when (event) {
                is VinEvent.SuggestChangeProfile -> stringResource(
                    Res.string.vin_detected_change_profile,
                    event.car.name
                )

                is VinEvent.SuggestSaveVin -> stringResource(
                    Res.string.vin_detected_save_to_profile,
                    event.car.name
                )
            }

            AppAlertDialog(
                title = title,
                subtitle = subtitle,
                onDismissRequest = { vinSuggestEvent = null }
            ) {
                val controller = LocalDialogController.current
                AppTealButton(
                    text = stringResource(if (event is VinEvent.SuggestChangeProfile) Res.string.btn_change else Res.string.btn_save),
                    onClick = {
                        when (event) {
                            is VinEvent.SuggestChangeProfile -> viewModel.selectCar(event.car)
                            is VinEvent.SuggestSaveVin -> viewModel.updateCarVin(
                                event.car,
                                event.vin
                            )
                        }
                        vinSuggestEvent = null
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                AppStrokeButton(
                    text = stringResource(Res.string.btn_no_thanks),
                    onClick = {
                        vinSuggestEvent = null
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }


}

@Composable
fun DashboardDeviceItem(
    item: DNDItemData,
    liveValues: Map<String, String>,
    allPidsMap: Map<String, PidObj>,
    isMetric: Boolean,
    isConnected: Boolean,
    monitorStatus: MonitorStatus?,
    currentFaultsSize: Int,
    selfTestResults: List<com.matvappstudio.brrrum.obd.SelfTestResult>,
    isSelfTestRunning: Boolean,
    selfTestsHasRun: Boolean,
    onStartSelfTests: () -> Unit
) {
    when (item.deviceType) {
        ComposeDeviceType.DIGITAL_DEVICE -> {
            val pidObj = allPidsMap[item.deviceId ?: ""]
            DigitalDevice(
                title = item.title,
                getValue = { liveValues[item.deviceId ?: ""] ?: "0.0" },
                deviceUnit = pidObj?.getUnitLabel(isMetric) ?: (item.unit ?: ""),
                isConnected = isConnected,
                pidObj = pidObj
            )
        }
        ComposeDeviceType.DEVICE_IMAGE_MINI -> {
            val pidObj = allPidsMap[item.deviceId ?: ""]
            DeviceImageMini(
                deviceId = item.deviceId ?: "",
                getValue = { liveValues[item.deviceId ?: ""] ?: "0.0" },
                deviceUnit = pidObj?.getUnitLabel(isMetric) ?: (item.unit ?: ""),
                isConnected = isConnected,
                pidObj = pidObj
            )
        }
        ComposeDeviceType.LAMP_DEVICE -> {
            LampDevice(
                title = item.title,
                getValue = { liveValues[item.deviceId ?: ""] ?: "0.0" }
            )
        }
        ComposeDeviceType.MONITOR_STATUS -> {
            MonitorStatusDevice(
                getMonitorStatus = {
                    monitorStatus ?: MonitorStatus(
                        isMilOn = false,
                        dtcCount = currentFaultsSize,
                        monitors = emptyList()
                    )
                }
            )
        }
        ComposeDeviceType.MULTI_PID -> {
            val subPids = item.deviceId?.split("|") ?: emptyList()
            val multiItems = subPids.map { subPid ->
                val subPidObj = allPidsMap[subPid]
                MultiPidItemInfo(
                    code = subPid,
                    name = subPidObj?.shortName ?: subPid,
                    unit = PidUtility.getDeviceDimenBy(subPid),
                    pidObj = subPidObj
                )
            }
            MultiPidDevice(
                title = item.title,
                items = multiItems,
                getLiveValue = { liveValues[it] ?: "---" }
            )
        }
        ComposeDeviceType.SELF_TESTS -> {
            SelfTestsDevice(
                title = item.title,
                results = selfTestResults,
                isRunning = isSelfTestRunning,
                hasRun = selfTestsHasRun,
                onStart = onStartSelfTests
            )
        }
        ComposeDeviceType.GAUGE_DEVICE -> {
            val pidObj = allPidsMap[item.deviceId ?: ""]
            GaugeDevice(
                title = item.title,
                getValue = { liveValues[item.deviceId ?: ""] ?: "0.0" },
                deviceUnit = pidObj?.getUnitLabel(isMetric) ?: (item.unit ?: ""),
                isConnected = isConnected,
                min = pidObj?.getMinValue(isMetric)?.toFloat() ?: 0f,
                max = pidObj?.getMaxValue(isMetric)?.toFloat() ?: 100f
            )
        }
        ComposeDeviceType.COMBINED_SPEEDOMETER -> {
            val speedPid = allPidsMap["010D"]
            val rpmPid = allPidsMap["010C"]
            CombinedSpeedometer(
                getSpeedValue = { liveValues["010D"]?.replace(",", ".")?.toFloatOrNull() ?: 0f },
                getRpmValue = { liveValues["010C"]?.replace(",", ".")?.toFloatOrNull() ?: 0f },
                deviceUnit = speedPid?.getUnitLabel(isMetric) ?: "km/h",
                isConnected = isConnected,
                maxSpeed = speedPid?.getMaxValue(isMetric)?.toFloat() ?: 240f,
                maxRpm = rpmPid?.getMaxValue(isMetric)?.toFloat() ?: 8000f
            )
        }
        ComposeDeviceType.DIGITAL_CLOCK -> {
            ClockDevice()
        }
        ComposeDeviceType.CONSUMPTION_DEVICE -> {
            ConsumptionDevice(
                getMafValue = { liveValues["0110"]?.replace(",", ".")?.toFloatOrNull() ?: 0f },
                getSpeedValue = { liveValues["010D"]?.replace(",", ".")?.toFloatOrNull() ?: 0f },
                getFuelRateValue = { liveValues["015E"]?.replace(",", ".")?.toFloatOrNull() ?: 0f },
                isMetric = isMetric,
                deviceUnit = "l/100km"
            )
        }
        ComposeDeviceType.LINEAR_GAUGE_DEVICE -> {
            val pidObj = allPidsMap[item.deviceId ?: ""]
            LinearGaugeDevice(
                title = item.title,
                getValue = { liveValues[item.deviceId ?: ""] ?: "0.0" },
                deviceUnit = pidObj?.getUnitLabel(isMetric) ?: (item.unit ?: ""),
                isConnected = isConnected,
                min = pidObj?.getMinValue(isMetric)?.toFloat() ?: 0f,
                max = pidObj?.getMaxValue(isMetric)?.toFloat() ?: 100f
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
