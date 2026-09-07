package com.matvappstudio.brrrum.presentation.y_compose_ui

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

        val AppToolbarHeight = 56.dp


    }

}