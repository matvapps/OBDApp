package com.matvappstudio.brrrum.data.local.prefs

import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleReportData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleSessionData
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlin.random.Random

class PrefsRepo(private val settings: Settings) {

    companion object {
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
        const val PREFS_PRESALE_HAS_SESSION = "key_presale_has_session"
        const val PREFS_PRESALE_STEP_INDEX = "key_presale_step_index"
        const val PREFS_PRESALE_MAX_STEP_INDEX = "key_presale_max_step_index"
        const val PREFS_PRESALE_REPORT_DATA = "key_presale_report_data"
        const val PREFS_PRESALE_SESSIONS = "key_presale_sessions"
        const val PREFS_TOKEN_BALANCE = "key_token_balance"
        const val PREFS_SUBSCRIPTION_TIER = "key_subscription_tier"
        const val PREFS_SUBSCRIPTION_PERIOD = "key_subscription_period"
        const val PREFS_SUBSCRIPTION_EXPIRES_AT = "key_subscription_expires_at"
        const val PREFS_SUBSCRIPTION_SUBSCRIBED_AT = "key_subscription_subscribed_at"
        const val PREFS_WELCOME_BONUS_RECEIVED = "key_welcome_bonus_received"
        const val PREFS_DAILY_AD_WATCH_COUNT = "key_daily_ad_watch_count"
        const val PREFS_LAST_AD_WATCH_DATE = "key_last_ad_watch_date"
        const val PREFS_TOKEN_TRANSACTIONS = "key_token_transactions"
        const val PREFS_DONT_SHOW_TOKEN_INFO = "key_dont_show_token_info"
        const val PREFS_GOOGLE_WEB_CLIENT_ID = "key_google_web_client_id"
        const val PREFS_DEVICE_ID = "key_device_id"
    }

    private val json = Json { ignoreUnknownKeys = true }

    init {
        // Apply the saved language on startup
        PlatformUtils.setLocale(language)
    }

    var selectedCarId: Long
        get() = settings.getLong(PREFS_SELECTED_CAR_ID, -1L)
        set(value) {
            settings[PREFS_SELECTED_CAR_ID] = value
            _selectedCarIdFlow.tryEmit(value)
        }

    private val _selectedCarIdFlow = MutableSharedFlow<Long>(replay = 1).apply {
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
        get() = settings.getBoolean(PREFS_FIRST_LAUNCH, true)
        set(value) { settings[PREFS_FIRST_LAUNCH] = value }

    var isShowBetaDialog: Boolean
        get() = settings.getBoolean(PREFS_REMIND_BETA, true)
        set(value) { settings[PREFS_REMIND_BETA] = value }

    var language: String
        get() = settings.getString(PREFS_LANGUAGE, PlatformUtils.getSystemLanguage())
        set(value) {
            settings[PREFS_LANGUAGE] = value
            _languageFlow.value = value
            PlatformUtils.setLocale(value)
        }

    private val _languageFlow = MutableStateFlow(language)
    val languageFlow = _languageFlow.asStateFlow()

    var isAutoRun: Boolean
        get() = settings.getBoolean(PREFS_AUTO_RUN, false)
        set(value) { settings[PREFS_AUTO_RUN] = value }

    var isMetric: Boolean
        get() = settings.getBoolean(PREFS_UNITS_METRIC, true)
        set(value) {
            settings[PREFS_UNITS_METRIC] = value
            _isMetricFlow.value = value
        }

    private val _isMetricFlow = MutableStateFlow(isMetric)
    val isMetricFlow = _isMetricFlow.asStateFlow()

    var isNotificationsEnabled: Boolean
        get() = settings.getBoolean(PREFS_NOTIFICATIONS, true)
        set(value) { settings[PREFS_NOTIFICATIONS] = value }

    var isSoundEnabled: Boolean
        get() = settings.getBoolean(PREFS_SOUND, true)
        set(value) { settings[PREFS_SOUND] = value }

    var lastConnectionType: String?
        get() = settings.getStringOrNull(PREFS_LAST_CONN_TYPE)
        set(value) { settings[PREFS_LAST_CONN_TYPE] = value }

    var lastBtAddress: String?
        get() = settings.getStringOrNull(PREFS_BT_ADDR)
        set(value) { settings[PREFS_BT_ADDR] = value }

    var lastBtName: String?
        get() = settings.getStringOrNull(PREFS_BT_NAME)
        set(value) { settings[PREFS_BT_NAME] = value }

    var wifiIp: String
        get() = settings.getString(PREFS_WIFI_IP, "192.168.0.10")
        set(value) { settings[PREFS_WIFI_IP] = value }

    var wifiPort: Int
        get() = settings.getInt(PREFS_WIFI_PORT, 35000)
        set(value) { settings[PREFS_WIFI_PORT] = value }

    var lastProtocol: Int
        get() = settings.getInt(PREFS_LAST_PROTOCOL, 0)
        set(value) { settings[PREFS_LAST_PROTOCOL] = value }

    var showOnboarding: Boolean
        get() = settings.getBoolean(PREFS_SHOW_ONBOARDING, true)
        set(value) { settings[PREFS_SHOW_ONBOARDING] = value }

    var isHistoryEnabled: Boolean
        get() = settings.getBoolean(PREFS_HISTORY_ENABLED, false)
        set(value) {
            settings[PREFS_HISTORY_ENABLED] = value
            _historyEnabledFlow.value = value
        }

    var isOptimizePerformance: Boolean
        get() = settings.getBoolean(PREFS_OPTIMIZE_PERFORMANCE, true)
        set(value) {
            settings[PREFS_OPTIMIZE_PERFORMANCE] = value
            _optimizePerformanceFlow.value = value
        }

    var defaultCar: CarEntity?
        get() {
            val jsonString = settings.getStringOrNull(PREFS_DEFAULT_CAR) ?: return null
            return try {
                json.decodeFromString<CarEntity>(jsonString)
            } catch (e: Exception) {
                null
            }
        }
        set(value) {
            if (value != null) {
                val jsonString = json.encodeToString(CarEntity.serializer(), value)
                settings[PREFS_DEFAULT_CAR] = jsonString
            } else {
                settings.remove(PREFS_DEFAULT_CAR)
            }
            _defaultCarFlow.tryEmit(value)
        }

    var hasPresaleSession: Boolean
        get() = settings.getBoolean(PREFS_PRESALE_HAS_SESSION, false)
        set(value) { settings[PREFS_PRESALE_HAS_SESSION] = value }

    var presaleStepIndex: Int
        get() = settings.getInt(PREFS_PRESALE_STEP_INDEX, 0)
        set(value) { settings[PREFS_PRESALE_STEP_INDEX] = value }

    var presaleMaxStepIndex: Int
        get() = settings.getInt(PREFS_PRESALE_MAX_STEP_INDEX, 0)
        set(value) { settings[PREFS_PRESALE_MAX_STEP_INDEX] = value }

    var presaleReportData: PreSaleReportData?
        get() {
            val jsonString = settings.getStringOrNull(PREFS_PRESALE_REPORT_DATA) ?: return null
            return try {
                json.decodeFromString<PreSaleReportData>(jsonString)
            } catch (e: Exception) {
                null
            }
        }
        set(value) {
            if (value != null) {
                val jsonString = json.encodeToString(PreSaleReportData.serializer(), value)
                settings[PREFS_PRESALE_REPORT_DATA] = jsonString
                hasPresaleSession = true
            } else {
                settings.remove(PREFS_PRESALE_REPORT_DATA)
                settings.remove(PREFS_PRESALE_HAS_SESSION)
                settings.remove(PREFS_PRESALE_STEP_INDEX)
                settings.remove(PREFS_PRESALE_MAX_STEP_INDEX)
            }
        }

    private var _cachedPresaleSessions: List<PreSaleSessionData>? = null

    var presaleSessions: List<PreSaleSessionData>
        get() {
            _cachedPresaleSessions?.let { return it }
            val jsonString = settings.getStringOrNull(PREFS_PRESALE_SESSIONS) ?: return emptyList()
            val list = try {
                json.decodeFromString<List<PreSaleSessionData>>(jsonString)
            } catch (e: Exception) {
                emptyList()
            }
            _cachedPresaleSessions = list
            return list
        }
        set(value) {
            _cachedPresaleSessions = value
            val jsonString = json.encodeToString(ListSerializer(PreSaleSessionData.serializer()), value)
            settings[PREFS_PRESALE_SESSIONS] = jsonString
        }

    fun getPresaleSession(sessionId: Long): PreSaleSessionData? {
        return presaleSessions.find { it.sessionId == sessionId }
    }

    fun savePresaleSession(session: PreSaleSessionData) {
        val current = presaleSessions.toMutableList()
        val index = current.indexOfFirst { it.sessionId == session.sessionId }
        if (index >= 0) {
            current[index] = session
        } else {
            current.add(0, session)
        }
        presaleSessions = current
        hasPresaleSession = true
        presaleReportData = session.reportData
        presaleStepIndex = session.stepIndex
        presaleMaxStepIndex = session.maxStepIndexReached
    }

    fun deletePresaleSession(sessionId: Long) {
        val current = presaleSessions.filter { it.sessionId != sessionId }
        presaleSessions = current
        if (current.isEmpty()) {
            clearPresaleSession()
        }
    }

    fun clearPresaleSession() {
        presaleReportData = null
        hasPresaleSession = false
        presaleStepIndex = 0
        presaleMaxStepIndex = 0
    }

    // --- Monetization Local Properties ---

    var tokenBalance: Int
        get() = settings.getInt(PREFS_TOKEN_BALANCE, 0)
        set(value) { settings[PREFS_TOKEN_BALANCE] = value }

    var subscriptionTier: String
        get() = settings.getString(PREFS_SUBSCRIPTION_TIER, "steel")
        set(value) { settings[PREFS_SUBSCRIPTION_TIER] = value }

    var subscriptionPeriod: String
        get() = settings.getString(PREFS_SUBSCRIPTION_PERIOD, "monthly")
        set(value) { settings[PREFS_SUBSCRIPTION_PERIOD] = value }

    var subscriptionExpiresAt: Long
        get() = settings.getLong(PREFS_SUBSCRIPTION_EXPIRES_AT, 0L)
        set(value) { settings[PREFS_SUBSCRIPTION_EXPIRES_AT] = value }

    var subscriptionSubscribedAt: Long
        get() = settings.getLong(PREFS_SUBSCRIPTION_SUBSCRIBED_AT, 0L)
        set(value) { settings[PREFS_SUBSCRIPTION_SUBSCRIBED_AT] = value }

    var hasReceivedWelcomeBonus: Boolean
        get() = settings.getBoolean(PREFS_WELCOME_BONUS_RECEIVED, false)
        set(value) { settings[PREFS_WELCOME_BONUS_RECEIVED] = value }

    var dailyAdWatchCount: Int
        get() = settings.getInt(PREFS_DAILY_AD_WATCH_COUNT, 0)
        set(value) { settings[PREFS_DAILY_AD_WATCH_COUNT] = value }

    var lastAdWatchDate: String
        get() = settings.getString(PREFS_LAST_AD_WATCH_DATE, "")
        set(value) { settings[PREFS_LAST_AD_WATCH_DATE] = value }

    var dontShowTokenInfo: Boolean
        get() = settings.getBoolean(PREFS_DONT_SHOW_TOKEN_INFO, false)
        set(value) { settings[PREFS_DONT_SHOW_TOKEN_INFO] = value }

    var googleWebClientID: String
        get() = settings.getString(PREFS_GOOGLE_WEB_CLIENT_ID, "")
        set(value) { settings[PREFS_GOOGLE_WEB_CLIENT_ID] = value }

    var deviceId: String
        get() {
            var id = settings.getString(PREFS_DEVICE_ID, "")
            if (id.isBlank()) {
                id = "dev_" + Random.nextLong(1000000000L, 9999999999L) + "_" + settings.getLong("timestamp", 1700000000000L)
                settings[PREFS_DEVICE_ID] = id
            }
            return id
        }
        set(value) { settings[PREFS_DEVICE_ID] = value }

    fun resetDeviceId() {
        settings.remove(PREFS_DEVICE_ID)
    }

    fun logout() {
        settings.clear()
        // Platform specific logout logic should be handled via a listener or separate service
    }
}
