package com.matvappstudio.brrrum.presentation.features.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_ok
import brrrum.composeapp.generated.resources.cancel
import brrrum.composeapp.generated.resources.dialog_auto_run_subtitle
import brrrum.composeapp.generated.resources.dialog_auto_run_title
import brrrum.composeapp.generated.resources.dialog_subtitle_disable_notifications
import brrrum.composeapp.generated.resources.dialog_subtitle_optimize_performance
import brrrum.composeapp.generated.resources.dialog_title_disable_notifications
import brrrum.composeapp.generated.resources.ic_autorun
import brrrum.composeapp.generated.resources.ic_dd_diagnostics
import brrrum.composeapp.generated.resources.ic_history
import brrrum.composeapp.generated.resources.ic_language
import brrrum.composeapp.generated.resources.ic_message_support
import brrrum.composeapp.generated.resources.ic_next
import brrrum.composeapp.generated.resources.ic_pid_sets
import brrrum.composeapp.generated.resources.ic_push_on
import brrrum.composeapp.generated.resources.ic_units
import brrrum.composeapp.generated.resources.settings_auto_run
import brrrum.composeapp.generated.resources.settings_basic
import brrrum.composeapp.generated.resources.settings_features
import brrrum.composeapp.generated.resources.settings_language
import brrrum.composeapp.generated.resources.settings_language_en
import brrrum.composeapp.generated.resources.settings_language_es
import brrrum.composeapp.generated.resources.settings_language_fr
import brrrum.composeapp.generated.resources.settings_language_ru
import brrrum.composeapp.generated.resources.settings_language_uk
import brrrum.composeapp.generated.resources.settings_notification
import brrrum.composeapp.generated.resources.settings_pid_sets
import brrrum.composeapp.generated.resources.settings_pop_up_notification
import brrrum.composeapp.generated.resources.settings_select_language
import brrrum.composeapp.generated.resources.settings_select_units
import brrrum.composeapp.generated.resources.settings_support
import brrrum.composeapp.generated.resources.settings_units
import brrrum.composeapp.generated.resources.settings_units_imperial
import brrrum.composeapp.generated.resources.settings_units_metric
import brrrum.composeapp.generated.resources.settings_version
import brrrum.composeapp.generated.resources.title_optimize_performance
import brrrum.composeapp.generated.resources.title_save_history
import brrrum.composeapp.generated.resources.title_settings
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppCustomSwitch
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.SelectionDialog
import com.matvappstudio.brrrum.presentation.components.SelectionItem
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.PlatformUtils
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onPidSetsClick: () -> Unit = {},
    onSelfTestsClick: () -> Unit = {},
    onPreSalePhoto: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showUnitsDialog by remember { mutableStateOf(false) }
    var showAutoRunConfirm by remember { mutableStateOf(false) }
    var showOptimizeConfirm by remember { mutableStateOf(false) }
    var showNotificationsConfirm by remember { mutableStateOf(false) }

    val languages = listOf(
        SelectionItem("en", stringResource(Res.string.settings_language_en)),
        SelectionItem("fr", stringResource(Res.string.settings_language_fr)),
        SelectionItem("es", stringResource(Res.string.settings_language_es)),
        SelectionItem("uk", stringResource(Res.string.settings_language_uk)),
        SelectionItem("ru", stringResource(Res.string.settings_language_ru))
    )

    val units = listOf(
        SelectionItem("metric", stringResource(Res.string.settings_units_metric)),
        SelectionItem("imperial", stringResource(Res.string.settings_units_imperial))
    )

    val currentLanguage = languages.find { it.id == uiState.languageCode }?.title ?: "English"
    val currentUnits = if (uiState.isMetric) stringResource(Res.string.settings_units_metric) else stringResource(Res.string.settings_units_imperial)

    SettingsScreenContent(
        language = currentLanguage,
        units = currentUnits,
        isAutoRun = uiState.isAutoRun,
        isHistoryEnabled = uiState.isHistoryEnabled,
        isOptimizePerformance = uiState.isOptimizePerformance,
        isNotificationsEnabled = uiState.isNotificationsEnabled,
        isSoundEnabled = uiState.isSoundEnabled,
        version = uiState.version,
        onBack = onBack,
        onLanguageClick = { showLanguageDialog = true },
        onUnitsClick = { showUnitsDialog = true },
        onPidSetsClick = onPidSetsClick,
        onSelfTestsClick = onSelfTestsClick,
        onPreSalePhoto = onPreSalePhoto,
        onAutoRunToggle = { checked ->
            if (checked) {
                showAutoRunConfirm = true
            } else {
                viewModel.toggleAutoRun(false)
            }
        },
        onHistoryToggle = viewModel::toggleHistory,
        onOptimizePerformanceToggle = { checked ->
            if (!checked) {
                showOptimizeConfirm = true
            } else {
                viewModel.toggleOptimizePerformance(true)
            }
        },
        onNotificationsToggle = { checked ->
            if (!checked) {
                showNotificationsConfirm = true
            } else {
                viewModel.toggleNotifications(true)
            }
        },
        onSoundToggle = viewModel::toggleSound,
        onSupportClick = {
            PlatformUtils.openEmailClient("matvappstudio@gmail.com", "Brrrum App Support")
        },
        dialogs = {
            if (showLanguageDialog) {
                SelectionDialog(
                    title = stringResource(Res.string.settings_select_language),
                    items = languages,
                    selectedId = uiState.languageCode,
                    onSelected = { item ->
                        viewModel.setLanguage(item.id)
                    },
                    onDismissRequest = { showLanguageDialog = false }
                )
            }

            if (showUnitsDialog) {
                SelectionDialog(
                    title = stringResource(Res.string.settings_select_units),
                    items = units,
                    selectedId = if (uiState.isMetric) "metric" else "imperial",
                    onSelected = { item ->
                        viewModel.setUnits(item.id == "metric")
                    },
                    onDismissRequest = { showUnitsDialog = false }
                )
            }

            if (showAutoRunConfirm) {
                AppAlertDialog(
                    title = stringResource(Res.string.dialog_auto_run_title),
                    subtitle = stringResource(Res.string.dialog_auto_run_subtitle),
                    onDismissRequest = { showAutoRunConfirm = false }
                ) {
                    val controller = LocalDialogController.current
                    AppTealButton(
                        text = stringResource(Res.string.btn_ok),
                        onClick = {
                            viewModel.toggleAutoRun(true)
                            controller.dismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (showOptimizeConfirm) {
                AppAlertDialog(
                    title = stringResource(Res.string.title_optimize_performance),
                    subtitle = stringResource(Res.string.dialog_subtitle_optimize_performance),
                    onDismissRequest = { showOptimizeConfirm = false }
                ) {
                    val controller = LocalDialogController.current
                    AppOrangeButton(
                        text = stringResource(Res.string.btn_ok),
                        onClick = {
                            viewModel.toggleOptimizePerformance(false)
                            controller.dismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AppStrokeButton(
                        text = stringResource(Res.string.cancel),
                        onClick = { controller.dismiss() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (showNotificationsConfirm) {
                AppAlertDialog(
                    title = stringResource(Res.string.dialog_title_disable_notifications),
                    subtitle = stringResource(Res.string.dialog_subtitle_disable_notifications),
                    onDismissRequest = { showNotificationsConfirm = false }
                ) {
                    val controller = LocalDialogController.current
                    AppOrangeButton(
                        text = stringResource(Res.string.btn_ok),
                        onClick = {
                            viewModel.toggleNotifications(false)
                            controller.dismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AppStrokeButton(
                        text = stringResource(Res.string.cancel),
                        onClick = { controller.dismiss() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    )
}

@Composable
fun SettingsScreenContent(
    language: String = "English",
    units: String = "Metric",
    isAutoRun: Boolean = false,
    isHistoryEnabled: Boolean = false,
    isOptimizePerformance: Boolean = true,
    isNotificationsEnabled: Boolean = true,
    isSoundEnabled: Boolean = false,
    version: String = "1.0.1",
    onBack: () -> Unit = {},
    onLanguageClick: () -> Unit = {},
    onUnitsClick: () -> Unit = {},
    onPidSetsClick: () -> Unit = {},
    onSelfTestsClick: () -> Unit = {},
    onPreSalePhoto: () -> Unit = {},
    onAutoRunToggle: (Boolean) -> Unit = {},
    onHistoryToggle: (Boolean) -> Unit = {},
    onOptimizePerformanceToggle: (Boolean) -> Unit = {},
    onNotificationsToggle: (Boolean) -> Unit = {},
    onSoundToggle: (Boolean) -> Unit = {},
    onSupportClick: () -> Unit = {},
    dialogs: @Composable () -> Unit = {}
) {
    val prefs: PrefsRepo = koinInject()
    var showPresaleChoiceDialog by remember { mutableStateOf(false) }

    BaseScreen(
        title = stringResource(Res.string.title_settings),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp, top = FullToolbarHeight),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                SettingsGroupTitle(title = stringResource(Res.string.settings_basic))
                SettingsRow(
                    iconRes = Res.drawable.ic_language,
                    title = stringResource(Res.string.settings_language),
                    value = language,
                    onClick = onLanguageClick
                )
                SettingsRow(
                    iconRes = Res.drawable.ic_units,
                    title = stringResource(Res.string.settings_units),
                    value = units,
                    onClick = onUnitsClick
                )

                Spacer(modifier = Modifier.height(24.dp))

                SettingsGroupTitle(title = stringResource(Res.string.settings_features))
                SettingsRow(
                    iconRes = Res.drawable.ic_pid_sets,
                    title = stringResource(Res.string.settings_pid_sets),
                    showNextIcon = true,
                    onClick = onPidSetsClick
                )
//                SettingsRow(
//                    iconRes = Res.drawable.ic_units,
//                    title = "Pre-Sale Діагностика",
//                    showNextIcon = true,
//                    onClick = {
//                        if (prefs.hasPresaleSession) {
//                            showPresaleChoiceDialog = true
//                        } else {
//                            onPreSalePhoto()
//                        }
//                    }
//                )
//                SettingsRow(
//                    iconRes = Res.drawable.ic_dd_diagnostics,
//                    title = stringResource(Res.string.settings_self_tests),
//                    showNextIcon = true,
//                    onClick = onSelfTestsClick
//                )
                SettingsSwitchRow(
                    iconRes = Res.drawable.ic_autorun,
                    title = stringResource(Res.string.settings_auto_run),
                    checked = isAutoRun,
                    onCheckedChange = onAutoRunToggle
                )
                SettingsSwitchRow(
                    iconRes = Res.drawable.ic_history,
                    title = stringResource(Res.string.title_save_history),
                    checked = isHistoryEnabled,
                    onCheckedChange = onHistoryToggle
                )
                SettingsSwitchRow(
                    iconRes = Res.drawable.ic_dd_diagnostics,
                    title = stringResource(Res.string.title_optimize_performance),
                    checked = isOptimizePerformance,
                    activeBrush = AppOrangeBrush,
                    onCheckedChange = onOptimizePerformanceToggle
                )

                Spacer(modifier = Modifier.height(24.dp))

                SettingsGroupTitle(title = stringResource(Res.string.settings_notification))
                SettingsSwitchRow(
                    iconRes = Res.drawable.ic_push_on,
                    title = stringResource(Res.string.settings_pop_up_notification),
                    checked = isNotificationsEnabled,
                    onCheckedChange = onNotificationsToggle
                )

                Spacer(modifier = Modifier.height(32.dp))

                SettingsRow(
                    iconRes = Res.drawable.ic_message_support,
                    title = stringResource(Res.string.settings_support),
                    showNextIcon = true,
                    onClick = onSupportClick
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(Res.string.settings_version, version),
                style = getAppTypography().body2,
                color = AppGray,
                modifier = Modifier.padding(16.dp)
            )
        }
        dialogs()

        if (showPresaleChoiceDialog) {
            AppAlertDialog(
                title = "Збережена діагностика",
                subtitle = "Знайдено незавершений аналіз Pre-Sale. Бажаєте продовжити його чи розпочати новий?",
                onDismissRequest = { showPresaleChoiceDialog = false }
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    AppTealButton(
                        text = "Продовжити",
                        onClick = {
                            showPresaleChoiceDialog = false
                            onPreSalePhoto()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    AppOrangeButton(
                        text = "Новий аналіз",
                        onClick = {
                            showPresaleChoiceDialog = false
                            prefs.clearPresaleSession()
                            onPreSalePhoto()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsGroupTitle(title: String) {
    Text(
        text = title,
        style = TextStyle(
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.White
        ),
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun SettingsRow(
    iconRes: DrawableResource,
    title: String,
    value: String? = null,
    showNextIcon: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = AppGray,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = title,
            style = getAppTypography().body1,
            color = Color.White,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )
        if (value != null) {
            Text(
                text = value,
                style = getAppTypography().body2,
                color = AppGray
            )
        }
        if (showNextIcon) {
            Icon(
                painter = painterResource(Res.drawable.ic_next),
                contentDescription = null,
                tint = AppGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SettingsSwitchRow(
    iconRes: DrawableResource,
    title: String,
    checked: Boolean,
    activeBrush: Brush = AppTealBrush,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = AppGray,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = title,
            style = getAppTypography().body1,
            color = Color.White,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )
        AppCustomSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            activeBrush = activeBrush
        )
    }
}
