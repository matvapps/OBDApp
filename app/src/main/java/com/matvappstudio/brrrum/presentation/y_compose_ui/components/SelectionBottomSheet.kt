package com.matvappstudio.brrrum.presentation.y_compose_ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseComposeBottomSheet
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import com.matvappstudio.brrrum.utils.adapter.SelectionType

data class SelectionItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val icon: Painter? = null,
    val isSupported: Boolean? = null
)

@Composable
fun SelectionBottomSheet(
    title: String,
    items: List<SelectionItem>,
    selectionType: SelectionType = SelectionType.SINGLE,
    initialSelectedIds: List<String> = emptyList(),
    showSearch: Boolean = false,
    isFixedSize: Boolean = false,
    onSelected: (List<SelectionItem>) -> Unit,
    onDismissRequest: () -> Unit
) {
    var selectedIds by remember { mutableStateOf(initialSelectedIds.toSet()) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredItems = remember(searchQuery, items) {
        if (searchQuery.isEmpty()) items
        else items.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.subtitle?.contains(searchQuery, ignoreCase = true) == true ||
                    it.id.contains(searchQuery, ignoreCase = true)
        }
    }

    BaseComposeBottomSheet(
        onDismissRequest = onDismissRequest,
        peekHeight = 500.dp,
        hasBlur = true,
        isWrapContent = isFixedSize && !showSearch
    ) {
        val controller = LocalDialogController.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                style = Typography.h2,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )

            if (showSearch) {
                AppTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = stringResource(id = R.string.search_hint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                    trailingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_dd_search),
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f)
                        )
                    }
                )
            }
            
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                items(filteredItems) { item ->
                    val isSelected = selectedIds.contains(item.id)
                    SelectionItemRow(
                        item = item,
                        isSelected = isSelected,
                        selectionType = selectionType,
                        onClick = {
                            when (selectionType) {
                                SelectionType.SINGLE -> {
                                    onSelected(listOf(item))
                                    controller.dismiss()
                                }
                                SelectionType.MULTISELECT -> {
                                    selectedIds = if (isSelected) {
                                        selectedIds - item.id
                                    } else {
                                        selectedIds + item.id
                                    }
                                }
                                SelectionType.NONE -> {
                                    onSelected(listOf(item))
                                }
                            }
                        }
                    )
                }
            }
            
            if (selectionType == SelectionType.MULTISELECT) {
                Box(modifier = Modifier.padding(24.dp)) {
                    AppTealButton(
                        text = stringResource(id = R.string.btn_done),
                        onClick = {
                            val selectedItems = items.filter { selectedIds.contains(it.id) }
                            onSelected(selectedItems)
                            controller.dismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SelectionItemRow(
    item: SelectionItem,
    isSelected: Boolean,
    selectionType: SelectionType,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.icon != null) {
                Icon(
                    painter = item.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.size(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                val textColor = if (item.isSupported == true) AppTeal 
                                else if (isSelected && selectionType == SelectionType.SINGLE) AppTeal 
                                else Color.White
                
                Text(
                    text = item.title,
                    style = Typography.body1.copy(fontSize = 18.sp),
                    color = textColor
                )
                if (item.subtitle != null) {
                    Text(
                        text = item.subtitle,
                        style = Typography.caption,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
            
            if (selectionType == SelectionType.MULTISELECT) {
                Icon(
                    painter = rememberAppPainter(
                        id = if (isSelected) R.drawable.chbx_on else R.drawable.chbx_off
                    ),
                    contentDescription = null,
                    tint = if (isSelected) AppTeal else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            } else if (isSelected) {
                Icon(
                    painter = rememberAppPainter(id = R.drawable.ic_done),
                    contentDescription = null,
                    tint = AppTeal,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Divider(
            color = Color.White.copy(alpha = 0.12f),
            thickness = 1.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
