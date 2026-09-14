package com.matvappstudio.brrrum.domain.model

enum class AnalysisInterval(val minutes: Int) {
    IMMEDIATELY(0),
    MINUTES_1(1),
    MINUTES_2(2),
    MINUTES_3(3),
    MINUTES_5(5),
    MINUTES_7(7),
    MINUTES_10(10),
    MINUTES_15(15);

    fun toMillis(): Long = minutes * 60 * 1000L

    companion object {
        fun fromId(id: String): AnalysisInterval? {
            return when (id) {
                "duration_0_min" -> IMMEDIATELY
                "immediately" -> IMMEDIATELY
                "duration_1_min" -> MINUTES_1
                "duration_2_min" -> MINUTES_2
                "duration_3_min" -> MINUTES_3
                "duration_5_min" -> MINUTES_5
                "duration_7_min" -> MINUTES_7
                "duration_10_min" -> MINUTES_10
                "duration_15_min" -> MINUTES_15
                else -> null
            }
        }
    }
}
