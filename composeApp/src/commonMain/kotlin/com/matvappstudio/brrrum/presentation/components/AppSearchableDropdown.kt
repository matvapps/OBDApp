package com.matvappstudio.brrrum.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.matvappstudio.brrrum.presentation.theme.getAppTypography

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AppSearchableDropdown(
    label: String,
    value: String,
    suggestions: List<String>,
    onValueChange: (String) -> Unit,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val filteredSuggestions = remember(value, suggestions) {
        if (value.isEmpty()) suggestions else suggestions.filter { it.contains(value, ignoreCase = true) }
    }

    Box(modifier = modifier.clickable { expanded = true }) {
        AppTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                expanded = true
            },
            label = label,
            modifier = Modifier.fillMaxWidth()
        )

        if (expanded && filteredSuggestions.isNotEmpty()) {
            Popup(
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = false)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(top = 60.dp)
                        .heightIn(max = 250.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF2C3735),
                    elevation = 8.dp
                ) {
                    LazyColumn {
                        items(filteredSuggestions) { suggestion ->
                            DropdownMenuItem(
                                onClick = {
                                    onItemSelected(suggestion)
                                    expanded = false
                                }
                            ) {
                                Text(
                                    text = suggestion,
                                    color = Color.White,
                                    style = getAppTypography().body1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
