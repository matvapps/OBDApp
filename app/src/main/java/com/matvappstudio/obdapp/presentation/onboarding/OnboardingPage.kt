package com.matvappstudio.obdapp.presentation.onboarding

import android.os.Parcelable
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import kotlinx.parcelize.Parcelize

@Parcelize
data class OnboardingPage(
    @StringRes val titleRes: Int,
    @DrawableRes val imageRes: Int,
    val titleGravity: TitleGravity = TitleGravity.TOP
) : Parcelable

enum class TitleGravity { TOP, BOTTOM }
