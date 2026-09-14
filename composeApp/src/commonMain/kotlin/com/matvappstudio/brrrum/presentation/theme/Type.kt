package com.matvappstudio.brrrum.presentation.theme

import androidx.compose.material.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.*
import org.jetbrains.compose.resources.Font

@Composable
fun getMontserratFontFamily(): FontFamily {
    val r1 = Font(Res.font.montserrat_regular, FontWeight.Normal)
    val r2 = Font(Res.font.montserrat_medium, FontWeight.Medium)
    val r3 = Font(Res.font.montserrat_semibold, FontWeight.SemiBold)
    val r4 = Font(Res.font.montserrat_bold, FontWeight.Bold)
    val r5 = Font(Res.font.montserrat_extrabold, FontWeight.ExtraBold)
    return remember(r1, r2, r3, r4, r5) {
        FontFamily(r1, r2, r3, r4, r5)
    }
}

val Montserrat: FontFamily
    @Composable
    get() = getMontserratFontFamily()

@Composable
fun getAppTypography(): Typography {
    val montserrat = Montserrat
    return remember(montserrat) {
        Typography(
            h1 = TextStyle(
                fontFamily = montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
            h2 = TextStyle(
                fontFamily = montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            subtitle1 = TextStyle(
                fontFamily = montserrat,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp
            ),
            body1 = TextStyle(
                fontFamily = montserrat,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp
            ),
            body2 = TextStyle(
                fontFamily = montserrat,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp
            ),
            button = TextStyle(
                fontFamily = montserrat,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
            caption = TextStyle(
                fontFamily = montserrat,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp
            )
        )
    }
}

