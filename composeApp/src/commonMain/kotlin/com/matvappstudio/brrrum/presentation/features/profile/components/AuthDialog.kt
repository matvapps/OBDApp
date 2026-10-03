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
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_google
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.painterResource

@Composable
fun AuthDialog(
    onDismiss: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onSignIn: (email: String, pass: String) -> Unit,
    onSignUp: (email: String, pass: String, name: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var isSignUpMode by remember { mutableStateOf(false) }

    val typography = getAppTypography()

    AppAlertDialog(
        onDismissRequest = onDismiss,
        title = if (isSignUpMode) "Реєстрація" else "Вхід в акаунт",
        subtitle = "Увійдіть за допомогою Email або Google для синхронізації та отримання +50 токенів бонусу."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isSignUpMode) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ім'я", fontFamily = Montserrat, color = AppGray) },
                    textStyle = typography.button.copy(color = AppWhite, fontFamily = Montserrat),
                    singleLine = true,
                    shape = RoundedCornerShape(19.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = AppTeal,
                        unfocusedBorderColor = AppGray,
                        cursorColor = AppTeal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email", fontFamily = Montserrat, color = AppGray) },
                textStyle = typography.button.copy(color = AppWhite, fontFamily = Montserrat),
                singleLine = true,
                shape = RoundedCornerShape(19.dp),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = AppTeal,
                    unfocusedBorderColor = AppGray,
                    cursorColor = AppTeal
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Пароль (мін. 6 символів)", fontFamily = Montserrat, color = AppGray) },
                textStyle = typography.button.copy(color = AppWhite, fontFamily = Montserrat),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(19.dp),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = AppTeal,
                    unfocusedBorderColor = AppGray,
                    cursorColor = AppTeal
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isSignUpMode) {
                AppOrangeButton(
                    text = "Зареєструватися",
                    onClick = {
                        if (email.isNotBlank() && password.length >= 6) {
                            onSignUp(email, password, name)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            } else {
                AppOrangeButton(
                    text = "Увійти",
                    onClick = {
                        if (email.isNotBlank() && password.isNotBlank()) {
                            onSignIn(email, password)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Darker Google Sign-In Button with Google Icon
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
                        text = "Увійти через Google",
                        style = getAppTypography().button.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = Montserrat
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AppStrokeButton(
                text = if (isSignUpMode) "Вже маєте акаунт? Увійти" else "Немає акаунта? Зареєструватися",
                onClick = { isSignUpMode = !isSignUpMode },
                modifier = Modifier
                    .fillMaxWidth()
            )
        }
    }
}
