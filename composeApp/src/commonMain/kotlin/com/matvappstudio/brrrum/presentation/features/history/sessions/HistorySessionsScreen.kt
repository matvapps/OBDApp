package com.matvappstudio.brrrum.presentation.features.history.sessions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.history_no_data
import brrrum.composeapp.generated.resources.ic_delete_red
import brrrum.composeapp.generated.resources.label_active
import brrrum.composeapp.generated.resources.label_via
import brrrum.composeapp.generated.resources.title_session_history
import com.matvappstudio.brrrum.domain.model.ObdSessionEntity
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalLanguageCode
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.SwipeRevealItem
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.DateTimeUtils
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistorySessionsScreen(
    viewModel: HistorySessionsViewModel,
    onSessionClick: (Long) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val languageCode = LocalLanguageCode.current

    BaseScreen(
        title = stringResource(Res.string.title_session_history),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        if (uiState.isLoading) {
            Box(
                Modifier.fillMaxSize().padding(top = FullToolbarHeight),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppTeal)
            }
        } else {
            if (uiState.sessions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize()) {
                    EmptyView(
                        modifier = Modifier.align(
                            Alignment.Center
                        )
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = FullToolbarHeight + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.sessions) { index, session ->

                        SwipeRevealItem(
                            revealRatio = 0.33f,
                            enabled = true,
                            autoDemo = index == 0,
                            endContent = {
                                IconButton(
                                    onClick = { viewModel.deleteSession(session) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_delete_red),
                                        contentDescription = "Delete",
                                        tint = Color.Unspecified,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        ) {
                            SessionItem(
                                session = session,
                                languageCode = languageCode,
                                onClick = { onSessionClick(session.id) },
                                onDelete = { viewModel.deleteSession(session) }
                            )
                        }

                    }
                }
            }
        }
    }
}

@Composable
fun EmptyView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(bottom = 50.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.history_no_data),
            style = getAppTypography().subtitle1,
            color = AppGray
        )
    }
}

@Composable
fun SessionItem(
    session: ObdSessionEntity,
    languageCode: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateTimeUtils.formatDate(session.startTime, languageCode),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                val timeRange = if (session.endTime != null) {
                    "${
                        DateTimeUtils.formatTime(
                            session.startTime,
                            false,
                            languageCode
                        )
                    } - ${DateTimeUtils.formatTime(session.endTime!!, false, languageCode)}"
                } else {
                    "${DateTimeUtils.formatTime(session.startTime, false, languageCode)} - ${stringResource(Res.string.label_active)}"
                }
                Text(
                    text = timeRange,
                    color = AppGray,
                    fontSize = 14.sp
                )
                Text(
                    text = "${stringResource(Res.string.label_via)} ${session.connectionType}",
                    color = AppTeal,
                    fontSize = 12.sp
                )
            }

//            Icon(
//                painter = painterResource(Res.drawable.ic_delete_red),
//                contentDescription = "Delete",
//                tint = Color.Unspecified,
//                modifier = Modifier
//                    .size(32.dp)
//                    .clickable { onDelete() }
//                    .padding(4.dp)
//            )
        }
    }
}
