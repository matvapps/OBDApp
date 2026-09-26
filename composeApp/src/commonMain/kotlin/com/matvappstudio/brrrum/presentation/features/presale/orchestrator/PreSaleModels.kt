package com.matvappstudio.brrrum.presentation.features.presale.orchestrator

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_phase_1
import brrrum.composeapp.generated.resources.presale_phase_2
import brrrum.composeapp.generated.resources.presale_phase_3
import brrrum.composeapp.generated.resources.presale_phase_4
import brrrum.composeapp.generated.resources.presale_phase_report
import org.jetbrains.compose.resources.StringResource

enum class PreSalePhase(val titleRes: StringResource) {
    PHASE_1(Res.string.presale_phase_1),
    PHASE_2(Res.string.presale_phase_2),
    PHASE_3(Res.string.presale_phase_3),
    PHASE_4(Res.string.presale_phase_4),
    PHASE_5(Res.string.presale_phase_report)
}

sealed class PreSaleStep(
    val phase: PreSalePhase,
    val stepIndex: Int,
    val globalIndex: Int,
    val isIntermediate: Boolean = false
) {
    // Phase 1
    data object VinCore : PreSaleStep(PreSalePhase.PHASE_1, 1, 0)
    data object VisualPhoto : PreSaleStep(PreSalePhase.PHASE_1, 2, 1)
    data object CheckConnection : PreSaleStep(PreSalePhase.PHASE_1, 3, 2, isIntermediate = true)
    data object StartEngine : PreSaleStep(PreSalePhase.PHASE_1, 4, 3, isIntermediate = true)
    
    // Phase 2
    data object DtcStatic : PreSaleStep(PreSalePhase.PHASE_2, 1, 4)
    data object MultiAnalysis : PreSaleStep(PreSalePhase.PHASE_2, 2, 5)
    data object DynamicCold : PreSaleStep(PreSalePhase.PHASE_2, 3, 6)
    data object CheckTemp : PreSaleStep(PreSalePhase.PHASE_2, 4, 7, isIntermediate = true)
    
    // Phase 3
    data object DynamicHotStationary : PreSaleStep(PreSalePhase.PHASE_3, 1, 8)
    data object BeforeStart : PreSaleStep(PreSalePhase.PHASE_3, 2, 9, isIntermediate = true)
    
    // Phase 4
    data object DynamicHotMotion : PreSaleStep(PreSalePhase.PHASE_4, 1, 10)
    
    // Phase 5
    data object FinalSummary : PreSaleStep(PreSalePhase.PHASE_5, 1, 11)
    data object FinalAiReport : PreSaleStep(PreSalePhase.PHASE_5, 2, 12)

    companion object {
        val entries = listOf(
            VinCore, VisualPhoto, CheckConnection, StartEngine,
            DtcStatic, MultiAnalysis, DynamicCold, CheckTemp,
            DynamicHotStationary, BeforeStart,
            DynamicHotMotion,
            FinalSummary, FinalAiReport
        )
        
        fun fromGlobalIndex(index: Int): PreSaleStep = entries.getOrElse(index) { VinCore }
    }
}
