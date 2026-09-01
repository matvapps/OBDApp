package com.matvappstudio.brrrum.obd.models

import com.matvappstudio.brrrum.R

enum class FaultStatus(val colorRes: Int) {
    PENDING(R.color.colorGray),
    CONFIRMED(R.color.colorAccentSecondary),
    PERMANENT(R.color.colorRed),
    HISTORY(R.color.colorAccent)
}