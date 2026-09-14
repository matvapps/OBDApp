package com.matvappstudio.brrrum.presentation.components.dashboarddevices

import com.matvappstudio.brrrum.domain.model.MonitorStatus
import com.matvappstudio.brrrum.obd.SelfTestResult

/**
 * Interface representing the UI state of a dashboard device.
 */
interface DashboardDeviceState {
    val deviceId: String
    val title: String
    val deviceUnit: String
    val deviceSize: ComposeDeviceSize
    val deviceType: ComposeDeviceType
}

/**
 * A standard state for devices that display a single value (e.g., Digital Device, Image Mini).
 */
data class DashboardValueState(
    override val deviceId: String,
    override val title: String,
    override val deviceUnit: String,
    override val deviceSize: ComposeDeviceSize,
    override val deviceType: ComposeDeviceType,
    val value: String = "0.0",
    val isConnected: Boolean = false
) : DashboardDeviceState

/**
 * State for Monitor Status device.
 */
data class DashboardMonitorStatusState(
    override val deviceId: String = "0101",
    override val title: String = "",
    override val deviceUnit: String = "",
    override val deviceSize: ComposeDeviceSize = ComposeDeviceSize.Medium,
    override val deviceType: ComposeDeviceType = ComposeDeviceType.MONITOR_STATUS,
    val status: MonitorStatus? = null
) : DashboardDeviceState

/**
 * State for Multi-PID device.
 */
data class DashboardMultiPidState(
    override val deviceId: String,
    override val title: String,
    override val deviceUnit: String = "",
    override val deviceSize: ComposeDeviceSize = ComposeDeviceSize.Full,
    override val deviceType: ComposeDeviceType = ComposeDeviceType.MULTI_PID,
    val items: List<MultiPidItem> = emptyList()
) : DashboardDeviceState

/**
 * State for Combined Speedometer/Tachometer device.
 */
data class DashboardCombinedState(
    override val deviceId: String = "combined",
    override val title: String = "",
    override val deviceUnit: String,
    override val deviceSize: ComposeDeviceSize = ComposeDeviceSize.Medium,
    override val deviceType: ComposeDeviceType = ComposeDeviceType.COMBINED_SPEEDOMETER,
    val speedValue: Float = 0f,
    val rpmValue: Float = 0f,
    val isConnected: Boolean = false
) : DashboardDeviceState

/**
 * State for Consumption device.
 */
data class DashboardConsumptionState(
    override val deviceId: String = "consumption",
    override val title: String = "",
    override val deviceUnit: String = "l/100km",
    override val deviceSize: ComposeDeviceSize = ComposeDeviceSize.WideSmall,
    override val deviceType: ComposeDeviceType = ComposeDeviceType.CONSUMPTION_DEVICE,
    val mafValue: Float = 0f,
    val speedValue: Float = 0f,
    val isMetric: Boolean = true,
    val isConnected: Boolean = false
) : DashboardDeviceState

data class MultiPidItem(
    val code: String,
    val name: String,
    val value: String,
    val unit: String
)

data class DashboardSelfTestsState(
    override val deviceId: String = "",
    override val title: String = "",
    override val deviceUnit: String = "",
    override val deviceSize: ComposeDeviceSize = ComposeDeviceSize.Full,
    override val deviceType: ComposeDeviceType = ComposeDeviceType.SELF_TESTS,
    val results: List<SelfTestResult> = emptyList(),
    val isRunning: Boolean = false
) : DashboardDeviceState
