package com.matvappstudio.brrrum.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class MonitorStatus(
    val isMilOn: Boolean = false,
    val dtcCount: Int = 0,
    val ignitionType: IgnitionType = IgnitionType.SPARK, // Spark (Gasoline) or Compression (Diesel)
    val monitors: List<Monitor> = emptyList()
) {
    @Serializable
    enum class IgnitionType { SPARK, COMPRESSION }

    @Serializable
    data class Monitor(
        val name: String,
        val isAvailable: Boolean,
        val isComplete: Boolean
    )
}
