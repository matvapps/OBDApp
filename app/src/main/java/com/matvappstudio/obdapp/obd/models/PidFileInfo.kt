package com.matvappstudio.obdapp.obd.models

import java.io.File

data class PidFileInfo(
    val fileName: String,
    val isAsset: Boolean,
    val lastModified: Long = 0,
    val file: File? = null
)
