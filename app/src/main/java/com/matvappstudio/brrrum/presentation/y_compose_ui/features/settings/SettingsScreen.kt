package com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseComposeBottomSheet
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppCustomSwitch
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppMainButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import org.koin.androidx.compose.koinViewModel

data class SelectionItem(val id: String, val title: String)

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    onBack: () -> Unit,
    onPidSetsClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showUnitsDialog by remember { mutableStateOf(false) }
    var showAutoRunConfirm by remember { mutableStateOf(false) }
    var showOptimizeConfirm by remember { mutableStateOf(false) }
    var showNotificationsConfirm by remember { mutableStateOf(false) }

    val languages = listOf(
        SelectionItem("en", stringResource(R.string.settings_language_en)),
        SelectionItem("fr", stringResource(R.string.settings_language_fr)),
        SelectionItem("es", stringResource(R.string.settings_language_es)),
        SelectionItem("uk", stringResource(R.string.settings_language_uk)),
        SelectionItem("ru", stringResource(R.string.settings_language_ru))
    )

    val units = listOf(
        SelectionItem("metric", stringResource(R.string.settings_units_metric)),
        SelectionItem("imperial", stringResource(R.string.settings_units_imperial))
    )

    val currentLanguage = languages.find { it.id == uiState.languageCode }?.title ?: "English"
    val currentUnits = if (uiState.isMetric) stringResource(R.string.settings_units_metric) else stringResource(R.string.settings_units_imperial)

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
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf("matvappstudio@gmail.com"))
                putExtra(Intent.EXTRA_SUBJECT, "")
                putExtra(Intent.EXTRA_TEXT, "\n\nDevice Model: ${Build.BRAND} ${Build.MODEL}\nSystem Version: ${Build.VERSION.RELEASE}")
            }
            context.startActivity(intent)
        },
        dialogs = {
            if (showLanguageDialog) {
                SelectionBottomSheet(
                    title = stringResource(id = R.string.settings_select_language),
                    items = languages,
                    selectedId = uiState.languageCode,
                    onItemSelected = {
                        viewModel.setLanguage(it.id)
                        showLanguageDialog = false
                    },
                    onDismissRequest = { showLanguageDialog = false }
                )
            }

            if (showUnitsDialog) {
                SelectionBottomSheet(
                    title = stringResource(id = R.string.settings_select_units),
                    items = units,
                    selectedId = if (uiState.isMetric) "metric" else "imperial",
                    onItemSelected = {
                        viewModel.setUnits(it.id == "metric")
                        showUnitsDialog = false
                    },
                    onDismissRequest = { showUnitsDialog = false }
                )
            }

            if (showAutoRunConfirm) {
                AppAlertDialog(
                    title = stringResource(id = R.string.dialog_auto_run_title),
                    subtitle = stringResource(id = R.string.dialog_auto_run_subtitle),
                    onDismissRequest = { showAutoRunConfirm = false }
                ) {
                    val controller = LocalDialogController.current
                    AppMainButton(
                        text = stringResource(id = R.string.btn_ok),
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
                    title = stringResource(id = R.string.title_optimize_performance),
                    subtitle = stringResource(id = R.string.dialog_subtitle_optimize_performance),
                    onDismissRequest = { showOptimizeConfirm = false }
                ) {
                    val controller = LocalDialogController.current
                    AppOrangeButton(
                        text = stringResource(id = R.string.btn_ok),
                        onClick = {
                            viewModel.toggleOptimizePerformance(false)
                            controller.dismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AppStrokeButton(
                        text = stringResource(id = R.string.cancel),
                        onClick = { controller.dismiss() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (showNotificationsConfirm) {
                AppAlertDialog(
                    title = stringResource(id = R.string.dialog_title_disable_notifications),
                    subtitle = stringResource(id = R.string.dialog_subtitle_disable_notifications),
                    onDismissRequest = { showNotificationsConfirm = false }
                ) {
                    val controller = LocalDialogController.current
                    AppOrangeButton(
                        text = stringResource(id = R.string.btn_ok),
                        onClick = {
                            viewModel.toggleNotifications(false)
                            controller.dismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AppStrokeButton(
                        text = stringResource(id = R.string.cancel),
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
    version: String = "ver 0.0.1-Beta",
    onBack: () -> Unit = {},
    onLanguageClick: () -> Unit = {},
    onUnitsClick: () -> Unit = {},
    onPidSetsClick: () -> Unit = {},
    onAutoRunToggle: (Boolean) -> Unit = {},
    onHistoryToggle: (Boolean) -> Unit = {},
    onOptimizePerformanceToggle: (Boolean) -> Unit = {},
    onNotificationsToggle: (Boolean) -> Unit = {},
    onSoundToggle: (Boolean) -> Unit = {},
    onSupportClick: () -> Unit = {},
    dialogs: @Composable () -> Unit = {}
) {
    BaseScreen(
        title = stringResource(id = R.string.title_settings),
        onBackClick = onBack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                // BASIC GROUP
                SettingsGroupTitle(title = stringResource(id = R.string.settings_basic))
                SettingsRow(
                    iconRes = R.drawable.ic_language,
                    title = stringResource(id = R.string.settings_language),
                    value = language,
                    onClick = onLanguageClick
                )
                SettingsRow(
                    iconRes = R.drawable.ic_units,
                    title = stringResource(id = R.string.settings_units),
                    value = units,
                    onClick = onUnitsClick
                )

                Spacer(modifier = Modifier.height(24.dp))

                // FEATURES GROUP
                SettingsGroupTitle(title = stringResource(id = R.string.settings_features))
                SettingsRow(
                    iconRes = R.drawable.ic_pid_sets,
                    title = stringResource(id = R.string.settings_pid_sets),
                    showNextIcon = true,
                    onClick = onPidSetsClick
                )
                SettingsSwitchRow(
                    iconRes = R.drawable.ic_autorun,
                    title = stringResource(id = R.string.settings_auto_run),
                    checked = isAutoRun,
                    onCheckedChange = onAutoRunToggle
                )
                SettingsSwitchRow(
                    iconRes = R.drawable.ic_history,
                    title = stringResource(id = R.string.title_save_history),
                    checked = isHistoryEnabled,
                    onCheckedChange = onHistoryToggle
                )
                SettingsSwitchRow(
                    iconRes = R.drawable.ic_dd_diagnostics,
                    title = stringResource(id = R.string.title_optimize_performance),
                    checked = isOptimizePerformance,
                    activeBrush = AppOrangeBrush,
                    onCheckedChange = onOptimizePerformanceToggle
                )

                Spacer(modifier = Modifier.height(24.dp))

                // NOTIFICATION GROUP
                SettingsGroupTitle(title = stringResource(id = R.string.settings_notification))
                SettingsSwitchRow(
                    iconRes = R.drawable.ic_push_on,
                    title = stringResource(id = R.string.settings_pop_up_notification),
                    checked = isNotificationsEnabled,
                    onCheckedChange = onNotificationsToggle
                )
                
                if (false) { // Sound setting is GONE in XML
                     SettingsSwitchRow(
                        iconRes = R.drawable.ic_sound_on,
                        title = stringResource(id = R.string.settings_sound),
                        checked = isSoundEnabled,
                        onCheckedChange = onSoundToggle
                     )
                }

                Spacer(modifier = Modifier.height(32.dp))

                SettingsRow(
                    iconRes = R.drawable.ic_message_support,
                    title = stringResource(id = R.string.settings_support),
                    showNextIcon = true,
                    onClick = onSupportClick
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = version,
                style = Typography.body2,
                color = AppGray,
                modifier = Modifier.padding(16.dp)
            )
        }
        dialogs()
    }
}

@Composable
fun SelectionBottomSheet(
    title: String,
    items: List<SelectionItem>,
    selectedId: String,
    onItemSelected: (SelectionItem) -> Unit,
    onDismissRequest: () -> Unit
) {
    BaseComposeBottomSheet(
        onDismissRequest = onDismissRequest,
        peekHeight = 400.dp,
        hasBlur = true
    ) {
        val controller = LocalDialogController.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = title,
                style = Typography.h2,
                color = Color.White,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { 
                            onItemSelected(item)
                            controller.dismiss()
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        style = Typography.body1,
                        color = if (item.id == selectedId) AppTeal else Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.id == selectedId) {
                        Icon(
                            painter = rememberAppPainter(id = R.drawable.ic_done),
                            contentDescription = null,
                            tint = AppTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            AppStrokeButton(
                text = stringResource(id = R.string.cancel),
                onClick = { controller.dismiss() },
                modifier = Modifier.fillMaxWidth()
            )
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
    iconRes: Int,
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
            painter = rememberAppPainter(id = iconRes),
            contentDescription = null,
            tint = AppGray,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = title,
            style = Typography.body1,
            color = Color.White,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )
        if (value != null) {
            Text(
                text = value,
                style = Typography.body2,
                color = AppGray
            )
        }
        if (showNextIcon) {
            Icon(
                painter = rememberAppPainter(id = R.drawable.ic_next),
                contentDescription = null,
                tint = AppGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SettingsSwitchRow(
    iconRes: Int,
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
            painter = rememberAppPainter(id = iconRes),
            contentDescription = null,
            tint = AppGray,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = title,
            style = Typography.body1,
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

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    AppTheme {
        SettingsScreenContent()
    }
}
