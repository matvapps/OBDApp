package com.matvappstudio.brrrum.presentation.y_compose_ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    isHorizontalScroll: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        enabled = enabled,
        singleLine = isHorizontalScroll,
        label = { 
            Text(
                text = label, 
                color = AppGray, 
                style = Typography.caption.copy(fontSize = 14.sp)
            ) 
        },
        textStyle = Typography.body1.copy(color = Color.White),
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(19.dp),
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors = TextFieldDefaults.textFieldColors(
            backgroundColor = Color.White.copy(alpha = 0.1f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            textColor = Color.White,
            disabledTextColor = Color.White,
            disabledLabelColor = AppGray
        )
    )
}
