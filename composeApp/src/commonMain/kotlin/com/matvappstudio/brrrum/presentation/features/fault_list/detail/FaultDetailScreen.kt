package com.matvappstudio.brrrum.presentation.features.fault_list.detail

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_ai_analyze
import brrrum.composeapp.generated.resources.no_description_str
import brrrum.composeapp.generated.resources.title_fault_detail
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.TokenBadgeButton
import com.matvappstudio.brrrum.presentation.features.connect.choose_device.SectionHeader
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppBlue
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun FaultDetailScreen(
    viewModel: FaultDetailViewModel,
    onAnalyzeAi: (String) -> Unit,
    onOpenFaultDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val fault = state.fault

    BaseScreen(
        title = stringResource(Res.string.title_fault_detail),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppTeal)
            }
        } else if (fault != null) {
            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = FullToolbarHeight + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 130.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = fault.code,
                                color = AppTeal,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (!state.category.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AppTeal.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = state.category!!.replaceFirstChar { it.uppercase() },
                                        color = AppTeal,
                                        style = getAppTypography().body2.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        FaultDetailCard(
                            title = state.title,
                            description = state.description.ifBlank {
                                stringResource(Res.string.no_description_str)
                            }
                        )
                    }

                    // Flags / Status
                    state.flags?.let { flags ->
                        item {
                            SectionHeader("Status & Requirements")
                        }
                        item {
                            InfoCard {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    flags.mil?.let { FlagRow("Check Engine (MIL)", it) }
                                    flags.emissionsRelevant?.let { FlagRow("Emissions Relevant", it) }
                                    flags.driveCycleRequired?.let { FlagRow("Drive Cycle Required", it) }
                                }
                            }
                        }
                    }

                    // Repair Info
                    state.repair?.let { repair ->
                        item {
                            SectionHeader("Repair Information")
                        }
                        item {
                            InfoCard {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!repair.difficulty.isNullOrBlank()) {
                                        DetailRow("Difficulty", repair.difficulty.replaceFirstChar { it.uppercase() })
                                    }
                                    repair.diyPossible?.let {
                                        DetailRow("DIY Possible", if (it) "Yes" else "No")
                                    }
                                    if (repair.estimatedCostEur.size >= 2) {
                                        DetailRow("Estimated Cost", "$${repair.estimatedCostEur[0].toInt()} - $${repair.estimatedCostEur[1].toInt()}")
                                    }
                                    if (repair.estimatedHours.size >= 2) {
                                        DetailRow("Estimated Time", "${repair.estimatedHours[0]} - ${repair.estimatedHours[1]} hrs")
                                    }
                                }
                            }
                        }
                    }

                    // Affected Components
                    if (state.affectedComponents.isNotEmpty()) {
                        item {
                            SectionHeader("Affected Components")
                        }
                        item {
                            InfoCard {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.affectedComponents.forEach { comp ->
                                        Text(
                                            text = "• ${comp.replace("_", " ").replaceFirstChar { it.uppercase() }}",
                                            color = Color.White,
                                            style = getAppTypography().body1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Symptoms
                    if (state.symptoms.isNotEmpty()) {
                        item {
                            SectionHeader("Symptoms")
                        }
                        item {
                            InfoCard {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.symptoms.forEach { symptom ->
                                        Text(
                                            text = "• $symptom",
                                            color = Color.White,
                                            style = getAppTypography().body1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Common Causes
                    if (state.commonCauses.isNotEmpty()) {
                        item {
                            SectionHeader("Common Causes")
                        }
                        items(state.commonCauses.size) { index ->
                            val cause = state.commonCauses[index]
                            InfoCard {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cause.label,
                                            color = Color.White,
                                            style = getAppTypography().body1.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!cause.likelihood.isNullOrBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        when (cause.likelihood.lowercase()) {
                                                            "high" -> AppRed.copy(alpha = 0.2f)
                                                            "medium" -> AppOrange.copy(alpha = 0.2f)
                                                            else -> AppTeal.copy(alpha = 0.2f)
                                                        }
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = cause.likelihood.replaceFirstChar { it.uppercase() },
                                                    color = when (cause.likelihood.lowercase()) {
                                                        "high" -> AppRed
                                                        "medium" -> AppOrange
                                                        else -> AppTeal
                                                    },
                                                    style = getAppTypography().body2.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Related Codes
                    if (state.relatedCodes.isNotEmpty()) {
                        item {
                            SectionHeader("Related Codes")
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.relatedCodes.forEach { code ->
                                    RelatedCodeCard(code = code, onOpenFaultDetail = onOpenFaultDetail)
                                }
                            }
                        }
                    }

                    // Sources
                    if (state.sources.isNotEmpty()) {
                        item {
                            SectionHeader("Sources & References")
                        }
                        item {
                            InfoCard {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    state.sources.forEach { source ->
                                        Text(
                                            text = source,
                                            color = AppBlue,
                                            style = getAppTypography().body2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, AppBackground.copy(alpha = 0.95f), AppBackground)
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TokenBadgeButton(
                        text = stringResource(Res.string.btn_ai_analyze),
                        tokenCost = AnalysisWorkflow.DTC.tokenCost,
                        onClick = { onAnalyzeAi(fault.code) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun RelatedCodeCard(code: String, onOpenFaultDetail: (String) -> Unit) {
    val faultsRepository: FaultsRepository = koinInject()
    var faultTitle by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(code) {
        val f = faultsRepository.getFault(code)
        faultTitle = f?.getTitle() ?: code
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppCardBg)
            .clickable { onOpenFaultDetail(code) }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = code,
                    color = AppTeal,
                    style = getAppTypography().body1.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(4.dp))
                if (faultTitle != null) {
                    Text(
                        text = faultTitle!!,
                        color = Color.White,
                        style = getAppTypography().body2
                    )
                } else {
                    val infiniteTransition = rememberInfiniteTransition()
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 0.2f,
                        targetValue = 0.6f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(800, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AppGray.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = AppTeal,
        style = getAppTypography().h6.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun InfoCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun FaultDetailCard(title: String, description: String) {
    InfoCard {
        Text(
            text = title,
            color = Color.White,
            style = getAppTypography().h6.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = description,
            color = AppGray,
            style = getAppTypography().body1
        )
    }
}

@Composable
private fun FlagRow(label: String, value: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AppGray, style = getAppTypography().body1)
        Text(
            text = if (value) "Yes" else "No",
            color = if (value) AppRed else AppTeal,
            style = getAppTypography().body1.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AppGray, style = getAppTypography().body1)
        Text(
            text = value,
            color = Color.White,
            style = getAppTypography().body1.copy(fontWeight = FontWeight.Bold)
        )
    }
}
