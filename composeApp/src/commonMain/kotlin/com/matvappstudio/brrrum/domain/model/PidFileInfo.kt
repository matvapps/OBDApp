package com.matvappstudio.brrrum.domain.model

data class PidFileInfo(
    val fileName: String,
    val isAsset: Boolean,
    val lastModified: Long = 0,
    val path: String? = null
)
