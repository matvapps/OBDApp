package com.matvappstudio.brrrum.presentation.features.presale.models

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.car_stroke_back
import brrrum.composeapp.generated.resources.car_stroke_front
import brrrum.composeapp.generated.resources.car_stroke_side_left
import brrrum.composeapp.generated.resources.car_stroke_side_right
import brrrum.composeapp.generated.resources.presale_photo_back_sub
import brrrum.composeapp.generated.resources.presale_photo_back_title
import brrrum.composeapp.generated.resources.presale_photo_engine_sub
import brrrum.composeapp.generated.resources.presale_photo_engine_title
import brrrum.composeapp.generated.resources.presale_photo_front_sub
import brrrum.composeapp.generated.resources.presale_photo_front_title
import brrrum.composeapp.generated.resources.presale_photo_interior_sub
import brrrum.composeapp.generated.resources.presale_photo_interior_title
import brrrum.composeapp.generated.resources.presale_photo_left_sub
import brrrum.composeapp.generated.resources.presale_photo_left_title
import brrrum.composeapp.generated.resources.presale_photo_right_sub
import brrrum.composeapp.generated.resources.presale_photo_right_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class RequiredOrientation {
    PORTRAIT,
    LANDSCAPE
}

enum class PhotoSlot(
    val id: String,
    val titleRes: StringResource,
    val subtitleRes: StringResource,
    val carOutline: DrawableResource? = null,
    val requiredOrientation: RequiredOrientation
) {
    FRONT("front", Res.string.presale_photo_front_title, Res.string.presale_photo_front_sub, Res.drawable.car_stroke_front, RequiredOrientation.PORTRAIT),
    LEFT_SIDE("left_side", Res.string.presale_photo_left_title, Res.string.presale_photo_left_sub, Res.drawable.car_stroke_side_left, RequiredOrientation.LANDSCAPE),
    BACK("back", Res.string.presale_photo_back_title, Res.string.presale_photo_back_sub, Res.drawable.car_stroke_back, RequiredOrientation.PORTRAIT),
    RIGHT_SIDE("right_side", Res.string.presale_photo_right_title, Res.string.presale_photo_right_sub, Res.drawable.car_stroke_side_right, RequiredOrientation.LANDSCAPE),
    INTERIOR("interior", Res.string.presale_photo_interior_title, Res.string.presale_photo_interior_sub, null, RequiredOrientation.LANDSCAPE),
    ENGINE("engine", Res.string.presale_photo_engine_title, Res.string.presale_photo_engine_sub, null, RequiredOrientation.PORTRAIT)
}

data class CapturedPhoto(
    val slot: PhotoSlot,
    val localPath: String,
    val isConfirmed: Boolean = false,
    val blurScore: Float = 0f
)

data class VisualPhotoResult(
    val photos: Map<PhotoSlot, CapturedPhoto> = emptyMap(),
    val currentSlotIndex: Int = 0,
    val isAnalysisComplete: Boolean = false
)
