package com.matvappstudio.brrrum.presentation.features.ai_agent

import com.matvappstudio.brrrum.domain.model.AnalysisDataPointEntity
import com.matvappstudio.brrrum.obd.models.PidObj
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertTrue

class AnalysisDataFormatterTest {

    @Test
    fun keepsFreezeFrameAttachedToItsDtc() {
        val data = listOf(
            AnalysisDataPointEntity(analysisId = 1, pid = "DTC", value = "P0301"),
            AnalysisDataPointEntity(analysisId = 1, pid = "DTC", value = "P0420"),
            AnalysisDataPointEntity(analysisId = 1, pid = "FREEZE_P0301", value = "RPM=1800, Coolant=92"),
            AnalysisDataPointEntity(analysisId = 1, pid = "FREEZE_P0420", value = "RPM=2200, Coolant=88"),
            AnalysisDataPointEntity(analysisId = 1, pid = "010C", value = "1800")
        )

        val result = AnalysisDataFormatter.format(
            data = data,
            pidMap = mapOf("010C" to PidObj(pid = "0C", shortName = "RPM"))
        )

        assertContains(result, "DTC P0301 | FreezeFrame for P0301: RPM=1800, Coolant=92")
        assertContains(result, "DTC P0420 | FreezeFrame for P0420: RPM=2200, Coolant=88")
        assertTrue(result.indexOf("P0301") < result.indexOf("P0420"))
    }

    @Test
    fun doesNotAttachUnknownFreezeFrameToAnotherDtc() {
        val data = listOf(
            AnalysisDataPointEntity(analysisId = 1, pid = "DTC", value = "P0301"),
            AnalysisDataPointEntity(analysisId = 1, pid = "FREEZE_P0420", value = "RPM=2200")
        )

        val result = AnalysisDataFormatter.format(data, emptyMap())

        assertContains(result, "DTC P0301;")
        assertContains(result, "FreezeFrame for P0420: RPM=2200")
        assertTrue(!result.contains("DTC P0301 | FreezeFrame for P0420"))
    }
}
