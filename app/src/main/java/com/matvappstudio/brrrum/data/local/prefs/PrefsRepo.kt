package com.matvappstudio.brrrum.data.local.prefs

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import com.google.gson.Gson
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class PrefsRepo constructor(val context: Context) {

    companion object {
        const val PREFERENCES_NAME = "itms_prefs"

        const val PREFS_FIRST_LAUNCH = "key_first_launch"
        const val PREFS_REMIND_BETA ="key_dont_remind_beta"
        const val PREFS_LANGUAGE = "key_language"
        const val PREFS_AUTO_RUN = "key_auto_run"
        const val PREFS_UNITS_METRIC = "key_units_metric"
        const val PREFS_NOTIFICATIONS = "key_notifications"
        const val PREFS_SOUND = "key_sound"
        const val PREFS_LAST_CONN_TYPE = "key_last_conn_type"
        const val PREFS_BT_ADDR = "key_bt_addr"
        const val PREFS_BT_NAME = "key_bt_name"
        const val PREFS_WIFI_IP = "key_wifi_ip"
        const val PREFS_WIFI_PORT = "key_wifi_port"
        const val PREFS_LAST_PROTOCOL = "key_last_protocol"
        const val PREFS_SELECTED_CAR_ID = "key_selected_car_id"
        const val PREFS_SHOW_ONBOARDING = "key_show_onboarding"
        const val PREFS_HISTORY_ENABLED = "key_history_enabled"
        const val PREFS_ACTIVE_CHARTS = "key_active_charts"
        const val PREFS_DEFAULT_CAR = "key_default_car"
        const val PREFS_OPTIMIZE_PERFORMANCE = "key_optimize_performance"
    }

    val prefs: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    var selectedCarId: Long
        get() = prefs.getLong(PREFS_SELECTED_CAR_ID, -1L)
        set(value) {
            prefs.edit().putLong(PREFS_SELECTED_CAR_ID, value).apply()
            _selectedCarIdFlow.tryEmit(value)
        }

    private val _selectedCarIdFlow = kotlinx.coroutines.flow.MutableSharedFlow<Long>(replay = 1).apply {
        tryEmit(selectedCarId)
    }

    val selectedCarIdFlow = _selectedCarIdFlow.asSharedFlow()

    private val _historyEnabledFlow = MutableStateFlow(isHistoryEnabled)
    val historyEnableFlow = _historyEnabledFlow.asStateFlow()

    private val _optimizePerformanceFlow = MutableStateFlow(isOptimizePerformance)
    val optimizePerformanceFlow = _optimizePerformanceFlow.asStateFlow()

    private val _defaultCarFlow = MutableSharedFlow<CarEntity?>(replay = 1).apply {
        tryEmit(defaultCar)
    }

    val defaultCarFlow = _defaultCarFlow.asSharedFlow()

    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(PREFS_FIRST_LAUNCH, true)
        set(value) = prefs.edit().putBoolean(PREFS_FIRST_LAUNCH, value).apply()

    var isShowBetaDialog: Boolean
        get() = prefs.getBoolean(PREFS_REMIND_BETA, true)
        set(value) = prefs.edit().putBoolean(PREFS_REMIND_BETA, value).apply()

    var language: String
        get() = prefs.getString(PREFS_LANGUAGE, "en") ?: "en"
        set(value) = prefs.edit().putString(PREFS_LANGUAGE, value).apply()

    var isAutoRun: Boolean
        get() = prefs.getBoolean(PREFS_AUTO_RUN, false)
        set(value) = prefs.edit().putBoolean(PREFS_AUTO_RUN, value).apply()

    var isMetric: Boolean
        get() = prefs.getBoolean(PREFS_UNITS_METRIC, true)
        set(value) {
            prefs.edit().putBoolean(PREFS_UNITS_METRIC, value).apply()
            _isMetricFlow.value = value
        }

    private val _isMetricFlow = MutableStateFlow(isMetric)
    val isMetricFlow = _isMetricFlow.asStateFlow()

    var isNotificationsEnabled: Boolean
        get() = prefs.getBoolean(PREFS_NOTIFICATIONS, true)
        set(value) = prefs.edit().putBoolean(PREFS_NOTIFICATIONS, value).apply()

    var isSoundEnabled: Boolean
        get() = prefs.getBoolean(PREFS_SOUND, true)
        set(value) = prefs.edit().putBoolean(PREFS_SOUND, value).apply()

    var lastConnectionType: String?
        get() = prefs.getString(PREFS_LAST_CONN_TYPE, null)
        set(value) = prefs.edit().putString(PREFS_LAST_CONN_TYPE, value).apply()

    var lastBtAddress: String?
        get() = prefs.getString(PREFS_BT_ADDR, null)
        set(value) = prefs.edit().putString(PREFS_BT_ADDR, value).apply()

    var lastBtName: String?
        get() = prefs.getString(PREFS_BT_NAME, null)
        set(value) = prefs.edit().putString(PREFS_BT_NAME, value).apply()

    var wifiIp: String
        get() = prefs.getString(PREFS_WIFI_IP, "192.168.0.10") ?: "192.168.0.10"
        set(value) = prefs.edit().putString(PREFS_WIFI_IP, value).apply()

    var wifiPort: Int
        get() = prefs.getInt(PREFS_WIFI_PORT, 35000)
        set(value) = prefs.edit().putInt(PREFS_WIFI_PORT, value).apply()

    var lastProtocol: Int
        get() = prefs.getInt(PREFS_LAST_PROTOCOL, 0)
        set(value) = prefs.edit().putInt(PREFS_LAST_PROTOCOL, value).apply()

    var showOnboarding: Boolean
        get() = prefs.getBoolean(PREFS_SHOW_ONBOARDING, true)
        set(value) = prefs.edit().putBoolean(PREFS_SHOW_ONBOARDING, value).apply()

    var isHistoryEnabled: Boolean
        get() = prefs.getBoolean(PREFS_HISTORY_ENABLED, false)
        set(value) {
            prefs.edit().putBoolean(PREFS_HISTORY_ENABLED, value).apply()
            _historyEnabledFlow.value = value
        }

    var isOptimizePerformance: Boolean
        get() = prefs.getBoolean(PREFS_OPTIMIZE_PERFORMANCE, true)
        set(value) {
            prefs.edit().putBoolean(PREFS_OPTIMIZE_PERFORMANCE, value).apply()
            _optimizePerformanceFlow.value = value
        }

    var activeChartIds: Set<String>
        get() = prefs.getStringSet(PREFS_ACTIVE_CHARTS, emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet(PREFS_ACTIVE_CHARTS, value).apply()

    var defaultCar: CarEntity?
        get() {
            val json = prefs.getString(PREFS_DEFAULT_CAR, null) ?: return null
            return try {
                Gson().fromJson(json, CarEntity::class.java)
            } catch (e: Exception) {
                null
            }
        }
        set(value) {
            val json = Gson().toJson(value)
            prefs.edit().putString(PREFS_DEFAULT_CAR, json).apply()
            _defaultCarFlow.tryEmit(value)
        }

    fun logout() {
        prefs.edit().clear().apply()
        val intent = Intent("logout")
        intent.setPackage(context.packageName)
        intent.putExtra("LOGOUT", true)
        context.sendBroadcast(intent)
    }
}