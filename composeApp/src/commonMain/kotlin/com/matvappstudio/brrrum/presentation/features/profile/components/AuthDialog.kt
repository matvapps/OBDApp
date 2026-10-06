package com.matvappstudio.brrrum.presentation.features.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_google_sign_in
import brrrum.composeapp.generated.resources.dialog_subtitle_sign_in
import brrrum.composeapp.generated.resources.dialog_title_sign_in
import brrrum.composeapp.generated.resources.ic_google
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AuthDialog(
    onDismiss: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onSignIn: (email: String, pass: String) -> Unit,
    onSignUp: (email: String, pass: String, name: String) -> Unit,
    subtitle: String? = null
) {
    val typography = getAppTypography()

    AppAlertDialog(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.dialog_title_sign_in),
        subtitle = subtitle ?: stringResource(Res.string.dialog_subtitle_sign_in)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onGoogleSignInClick,
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = Color(0xFF1F1F1F),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(19.dp),
                border = BorderStroke(1.dp, AppGray.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_google),
                        contentDescription = "Google Icon",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(Res.string.btn_google_sign_in),
                        style = getAppTypography().button.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = Montserrat
                        )
                    )
                }
            }
        }
    }
}
