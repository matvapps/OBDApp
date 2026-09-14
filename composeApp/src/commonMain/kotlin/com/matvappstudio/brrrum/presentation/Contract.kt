package com.matvappstudio.brrrum.presentation

import androidx.compose.ui.unit.dp

class Contract {
    companion object {
        /**
         * Flag for global test mode.
         * When true:
         * - OBD connection is simulated as always active.
         * - Mock data is used for fault lists and potentially other features.
         */
        const val TEST_MODE = false
        const val CELL_COUNT = 18
        const val PAGE_COUNT = 5

        const val GREETING_DELAY = 200
        const val GREETING_DURATION = 1000

        const val MAX_SPEEDOMETER_HEIGHT_FRACTION = 0.47f

        const val BLINK_ANIM_DURATION = 350
        const val BLINK_PAUSE_DURATION = 1000

        val AppToolbarHeight = 56.dp

        val DEFAULT_OBD_INIT_COMMANDS = listOf("ATZ", "ATI", "ATRV", "ATL0", "ATE0", "ATH0", "ATAT1", "ATST19", "ATDP")
        val DEFAULT_PRO_INIT_STRING = DEFAULT_OBD_INIT_COMMANDS.joinToString(";")

        val BUILT_IN_PID_FILES = listOf(
            "BMW.csv",
            "VAG.csv",
            "Ford.csv",
            "Lada.csv",
            "Mazda.csv",
            "Toyota.csv",
            "Mercedes.csv",
            "Hyundai_Kia.csv",
            "Ford Focus II.csv",
            "Renault_Dacia.csv",
            "Nissan_Leaf_EV.csv",
            "Mitsubishi_PHEV.csv"
        )
    }
}


