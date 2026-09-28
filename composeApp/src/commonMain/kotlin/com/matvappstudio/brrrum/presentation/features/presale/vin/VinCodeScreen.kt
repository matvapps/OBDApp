package com.matvappstudio.brrrum.presentation.features.presale.vin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_submit
import brrrum.composeapp.generated.resources.manual_vin_error_btn
import brrrum.composeapp.generated.resources.manual_vin_error_subtitle
import brrrum.composeapp.generated.resources.manual_vin_error_title
import brrrum.composeapp.generated.resources.presale_btn_approve_code
import brrrum.composeapp.generated.resources.presale_btn_continue_analysis
import brrrum.composeapp.generated.resources.presale_enter_17_vin
import brrrum.composeapp.generated.resources.presale_scan_again
import brrrum.composeapp.generated.resources.presale_tab_manual
import brrrum.composeapp.generated.resources.presale_tab_scan
import brrrum.composeapp.generated.resources.presale_vin_brand_label
import brrrum.composeapp.generated.resources.presale_vin_code_format
import brrrum.composeapp.generated.resources.presale_vin_decoding
import brrrum.composeapp.generated.resources.presale_vin_engine_cap_label
import brrrum.composeapp.generated.resources.presale_vin_fuel_label
import brrrum.composeapp.generated.resources.presale_vin_headline_check
import brrrum.composeapp.generated.resources.presale_vin_headline_scan
import brrrum.composeapp.generated.resources.presale_vin_identification_result
import brrrum.composeapp.generated.resources.presale_vin_label
import brrrum.composeapp.generated.resources.presale_vin_model_label
import brrrum.composeapp.generated.resources.presale_vin_power_label
import brrrum.composeapp.generated.resources.presale_vin_undefined
import brrrum.composeapp.generated.resources.presale_vin_year_label
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTabSelectorSwitch
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.AppTextField
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.presale.models.VinAnalysisStatus
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.stringResource

@Composable
expect fun PlatformVinCameraView(
    modifier: Modifier,
    isError: Boolean,
    onVinDetected: (String) -> Unit
)

@Composable
fun VinCodeScreen(
    viewModel: VinCodeViewModel,
    isAgentMode: Boolean = false,
    onContinue: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isManualMode by viewModel.isManualInputMode.collectAsState()

    val isSuccessfullyDecoded = uiState.status == VinAnalysisStatus.SUCCESS && uiState.brand != null

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = FullToolbarHeight + 16.dp)
        ) {
            val headlineText = if (isSuccessfullyDecoded) stringResource(Res.string.presale_vin_headline_check) else stringResource(Res.string.presale_vin_headline_scan)
            Text(
                text = headlineText,
                color = AppWhite,
                fontFamily = Montserrat,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )

            // Dynamic layout body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.status == VinAnalysisStatus.DECODING) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = AppTeal, modifier = Modifier.size(50.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(Res.string.presale_vin_decoding),
                            color = AppWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            fontFamily = Montserrat,
                            text = stringResource(Res.string.presale_vin_code_format, uiState.vin),
                            color = AppTeal,
                            fontSize = 14.sp
                        )
                    }
                } else if (isSuccessfullyDecoded) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppCardBg, RoundedCornerShape(16.dp))
                                .border(1.dp, AppTeal, RoundedCornerShape(16.dp))
                                .padding(20.dp)
                        ) {
                            val undefinedStr = stringResource(Res.string.presale_vin_undefined)
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = stringResource(Res.string.presale_vin_identification_result),
                                    color = AppGreen,
                                    fontSize = 18.sp,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                ResultRow(stringResource(Res.string.presale_vin_label), uiState.vin)
                                ResultRow(stringResource(Res.string.presale_vin_brand_label), uiState.brand ?: undefinedStr)
                                ResultRow(stringResource(Res.string.presale_vin_model_label), uiState.model ?: undefinedStr)
                                ResultRow(stringResource(Res.string.presale_vin_year_label), uiState.year ?: undefinedStr)
                                ResultRow(stringResource(Res.string.presale_vin_fuel_label), uiState.fuelType ?: undefinedStr)
                                if (!uiState.engineCapacity.isNullOrBlank()) {
                                    ResultRow(stringResource(Res.string.presale_vin_engine_cap_label), "${uiState.engineCapacity} L")
                                }
                                if (!uiState.power.isNullOrBlank()) {
                                    ResultRow(stringResource(Res.string.presale_vin_power_label), uiState.power ?: "")
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        var showManualErrorDialog by remember { mutableStateOf(false) }

                        AppTealButton(
                            text = if (isAgentMode) stringResource(Res.string.btn_submit) else stringResource(Res.string.presale_btn_continue_analysis),
                            onClick = {
                                viewModel.confirmVin(isError = false)
                                onContinue()
                            },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        )
                        if (!isAgentMode) {
                            Spacer(modifier = Modifier.height(12.dp))
                            AppOrangeButton(
                                text = stringResource(Res.string.manual_vin_error_btn),
                                onClick = {
                                    showManualErrorDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(Res.string.presale_scan_again),
                            color = AppGray,
                            fontSize = 15.sp,
                            fontFamily = Montserrat,
                            modifier = Modifier
                                .clickable { viewModel.retryAnalysis() }
                                .padding(8.dp)
                        )

                        if (showManualErrorDialog) {
                            AppAlertDialog(
                                title = stringResource(Res.string.manual_vin_error_title),
                                subtitle = stringResource(Res.string.manual_vin_error_subtitle),
                                onDismissRequest = { showManualErrorDialog = false },
                                buttons = {
                                    AppTealButton(
                                        text = stringResource(Res.string.presale_scan_again),
                                        onClick = {
                                            showManualErrorDialog = false
                                            viewModel.retryAnalysis()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    AppOrangeButton(
                                        text = stringResource(Res.string.presale_btn_continue_analysis),
                                        onClick = {
                                            showManualErrorDialog = false
                                            viewModel.confirmVin(isError = true)
                                            onContinue()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            )
                        }
                    }
                } else {
                    if (isManualMode) {
                        var manualText by remember { mutableStateOf(uiState.vin) }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AppTextField(
                                value = manualText,
                                onValueChange = { manualText = it.uppercase() },
                                label = stringResource(Res.string.presale_enter_17_vin),
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            if (uiState.errorMessage != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = uiState.errorMessage ?: "",
                                    color = AppRed,
                                    fontSize = 14.sp,
                                    fontFamily = Montserrat,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            AppTealButton(
                                text = stringResource(Res.string.presale_btn_approve_code),
                                onClick = { viewModel.onManualVinSubmit(manualText) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        PlatformVinCameraView(
                            modifier = Modifier.fillMaxSize(),
                            isError = uiState.status == VinAnalysisStatus.FLASH_ERROR,
                            onVinDetected = { viewModel.onVinCodeDetected(it) }
                        )
                        
                        if (uiState.errorMessage != null && uiState.status != VinAnalysisStatus.FLASH_ERROR) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .background(AppRed.copy(alpha = 0.8f))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    fontFamily = Montserrat,
                                    text = uiState.errorMessage ?: "",
                                    color = AppWhite,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            if (!isSuccessfullyDecoded) {
                AppTabSelectorSwitch(
                    leftOptionText = stringResource(Res.string.presale_tab_manual),
                    rightOptionText = stringResource(Res.string.presale_tab_scan),
                    isRightSelected = !isManualMode,
                    onSelectionChanged = { rightSelected ->
                        viewModel.toggleInputMode(!rightSelected)
                    },
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AppGray,fontFamily = Montserrat, fontSize = 15.sp)
        Text(
            text = value, 
            color = AppWhite,
            fontFamily = Montserrat,
            fontSize = 15.sp, 
            fontWeight = FontWeight.Bold, 
            textAlign = TextAlign.End, 
            modifier = Modifier.weight(1f).padding(start = 8.dp)
        )
    }
}
