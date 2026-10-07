package com.matvappstudio.brrrum.presentation.features.presale.final_summary.manager

import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleReportData

object PreSaleAiPromptManager {

    fun buildPreSaleAiPrompt(
        data: PreSaleReportData,
        userLanguage: String,
        knownFaults: List<Fault> = emptyList()
    ): String {
        val languageName = when (userLanguage) {
            "uk" -> "Ukrainian"
            "ru" -> "Russian"
            "es" -> "Spanish"
            "fr" -> "French"
            else -> "English"
        }

        val sb = StringBuilder()
        sb.append("Act as an independent, certified automotive diagnostic engineer and professional pre-purchase inspector, whose sole responsibility is to protect the buyer from hidden risks and financial losses.\n")
        sb.append("You are generating an authoritative, deep technical Pre-Sale Inspection Report for a client considering buying this vehicle. Do not use sales language or promotional tone. Maintain strictly objective, technical, and risk-focused language.\n\n")

        sb.append("=== SCORING & SEVERITY METHODOLOGY FOR INSPECTION REPORT ===\n")
        sb.append("The vehicle's overall score (0-100) is calculated based on diagnostic test statuses and DTC faults.\n")
        sb.append("For DTC faults, severity is weighted by:\n")
        sb.append("1. Fault Status: PERMANENT (highest penalty), CONFIRMED/STORED (standard), PENDING (reduced), HISTORY (minimal).\n")
        sb.append("2. Repair Difficulty & DIY: Faults marked as 'easy' with 'diy_possible = true' incur minimal penalties (minor cosmetic or auxiliary issues), whereas 'hard' or 'high' difficulty with 'diy_possible = false' incur severe penalties (major mechanical/powertrain defects).\n")
        sb.append("Please incorporate this severity and risk analysis into your final expert evaluation and financial risk estimation for the buyer.\n\n")

        sb.append("=== VEHICLE DATA & VIN SPECS ===\n")
        data.vinInfo?.let { vin ->
            sb.append("- VIN: ${vin.vin}\n")
            sb.append("- Make/Model: ${vin.brand.orEmpty()} ${vin.model.orEmpty()}\n")
            sb.append("- Year: ${vin.year.orEmpty()}\n")
            val rawSpecs = vin.specs
            val specs = if (rawSpecs.isNullOrEmpty()) {
                "Not available"
            } else {
                rawSpecs.entries.joinToString(", ") { "${it.key}: ${it.value}" }
            }
            sb.append("- Specs: $specs\n")
        } ?: sb.append("- VIN: Not scanned / provided\n")

        sb.append("\n=== VIN VERIFICATION & MATCH ANALYSIS ===\n")
        data.obdVinMatchAnalysis?.let { res ->
            sb.append("- OBD ECU VIN Match Status: ${res.status} | Message: ${res.message.orEmpty()}\n")
            res.rawData.forEach { (k, v) ->
                sb.append("  * OBD VIN Match Detail $k: $v\n")
            }
        } ?: sb.append("- OBD ECU VIN Match: Not performed / available\n")

        data.manualVinAnalysis?.let { res ->
            sb.append("- Manual VIN Document Verification Status: ${res.status} | Message: ${res.message.orEmpty()}\n")
            res.rawData.forEach { (k, v) ->
                sb.append("  * Manual VIN Detail $k: $v\n")
            }
        } ?: sb.append("- Manual VIN Verification: Not performed / available\n")

        sb.append("\n=== VISUAL INSPECTION & PHOTOS (${data.visualPhotos.size} photos) ===\n")
        if (data.visualPhotos.isEmpty()) {
            sb.append("No photos captured during inspection.\n")
        } else {
            data.visualPhotos.forEachIndexed { idx, photo ->
                sb.append("${idx + 1}. Category: ${photo.category} | Path/Ref: ${photo.path} | Time: ${photo.timestamp}\n")
            }
        }

        sb.append("\n=== DIAGNOSTIC TROUBLE CODES (DTC) ===\n")
        data.dtcScan?.let { dtc ->
            if (dtc.faults.isEmpty()) {
                sb.append("DTC Scan: NO FAULT CODES DETECTED.\n")
            } else {
                sb.append("DTC Scan: ${dtc.faults.size} FAULT CODES FOUND:\n")
                dtc.faults.forEach { f ->
                    sb.append("  * Code ${f.code}: ${f.title} (${f.description.orEmpty()})\n")
                }
            }
            if (dtc.freezeFrames.isNotEmpty()) {
                sb.append("Freeze Frame Blocks:\n")
                dtc.freezeFrames.forEach { (code, pids) ->
                    sb.append("  * Freeze Frame for $code: $pids\n")
                }
            }
        } ?: sb.append("DTC Scan: Not performed\n")

        if (knownFaults.isNotEmpty()) {
            sb.append("\n=== LOCAL KNOWN DTC FAULT DATABASE KNOWLEDGE ===\n")
            sb.append("The verified local OEM DTC database provided the following detailed knowledge for detected codes:\n")
            knownFaults.forEach { f ->
                val title = f.getTitle(userLanguage)
                val desc = f.getDescription(userLanguage)
                sb.append("• Code ${f.code}:\n")
                sb.append("  - Title: $title\n")
                if (desc.isNotBlank()) sb.append("  - Detailed Description: $desc\n")
                if (!f.category.isNullOrBlank()) sb.append("  - Category: ${f.category}\n")
                if (f.affectedComponents.isNotEmpty()) {
                    sb.append("  - Affected Components: ${f.affectedComponents.joinToString(", ")}\n")
                }
                if (f.commonCauses.isNotEmpty()) {
                    val causesStr = f.commonCauses.joinToString("; ") { cause ->
                        val causeLabel = cause.label[userLanguage] ?: cause.label["en"] ?: cause.id
                        val likelihood = cause.likelihood?.let { " (Likelihood: $it)" } ?: ""
                        "$causeLabel$likelihood"
                    }
                    sb.append("  - Common Causes: $causesStr\n")
                }
                val symptoms = f.getSymptoms(userLanguage)
                if (symptoms.isNotEmpty()) {
                    sb.append("  - Symptoms: ${symptoms.joinToString("; ")}\n")
                }
                f.repair?.let { r ->
                    val diff = r.difficulty?.let { "Difficulty: $it" } ?: ""
                    val diy = r.diyPossible?.let { "DIY Possible: $it" } ?: ""
                    val cost = formatCostUsd(r.estimatedCostEur)
                    val hours = if (r.estimatedHours.isNotEmpty()) "Labor Hours: ${r.estimatedHours.joinToString("-")} hrs" else ""
                    val repairDetails = listOf(diff, diy, cost, hours).filter { it.isNotBlank() }.joinToString(" | ")
                    if (repairDetails.isNotBlank()) {
                        sb.append("  - Repair Metadata: $repairDetails\n")
                    }
                }
                f.flags?.let { flags ->
                    val milStr = flags.mil?.let { "Check Engine Light (MIL): ${if (it) "ON" else "OFF"}" } ?: ""
                    val emStr = flags.emissionsRelevant?.let { "Emissions Relevant: $it" } ?: ""
                    val dcStr = flags.driveCycleRequired?.let { "Drive Cycle Required: $it" } ?: ""
                    val flagDetails = listOf(milStr, emStr, dcStr).filter { it.isNotBlank() }.joinToString(" | ")
                    if (flagDetails.isNotBlank()) {
                        sb.append("  - System Flags: $flagDetails\n")
                    }
                }
                if (f.relatedCodes.isNotEmpty()) {
                    sb.append("  - Related DTC Codes: ${f.relatedCodes.joinToString(", ")}\n")
                }
            }
            sb.append("INSTRUCTION FOR DTCs: Use this verified OEM fault database information directly in your DTC analysis, repair cost estimation (in $ USD), and buyer financial risk assessment in $languageName.\n")
        }

        sb.append("\n=== TEST RESULTS & TIMESTAMPED PID SENSOR MEASUREMENTS ===\n")

        sb.append("\n[PHASE 2: STATIC OBD & COLD ENGINE TESTS]\n")
        data.multiAnalysis.forEach { (type, res) ->
            sb.append("Test Key: ${type.name} | Title: ${getAnalysisTitleName(type)} | Status: ${res.status} | Message: ${getAnalysisMessage(res)}\n")
            appendRawDataSamples(sb, res.rawData)
        }
        data.dynamicCold.forEach { (type, res) ->
            sb.append("Test Key: ${type.name} | Title: ${getAnalysisTitleName(type)} | Status: ${res.status} | Message: ${getAnalysisMessage(res)}\n")
            appendRawDataSamples(sb, res.rawData)
        }

        sb.append("\n[PHASE 3: HOT STATIONARY ENGINE TESTS]\n")
        data.dynamicHotStationary.forEach { (type, res) ->
            sb.append("Test Key: ${type.name} | Title: ${getAnalysisTitleName(type)} | Status: ${res.status} | Message: ${getAnalysisMessage(res)}\n")
            appendRawDataSamples(sb, res.rawData)
        }

        sb.append("\n[PHASE 4: DYNAMIC DRIVING TESTS]\n")
        data.dynamicHotMotion.forEach { (type, res) ->
            sb.append("Test Key: ${type.name} | Title: ${getAnalysisTitleName(type)} | Status: ${res.status} | Message: ${getAnalysisMessage(res)}\n")
            appendRawDataSamples(sb, res.rawData)
        }

        sb.append("""

OUTPUT REQUIREMENTS:
You MUST generate a complete, valid HTML report (using HTML tags like <h2>, <h3>, <p>, <div>, <span>, <ul>, <li>, <input type="checkbox">) written in $languageName language.
Do NOT wrap your output in ```html ``` code blocks! Return ONLY the raw HTML fragment starting directly with the first HTML tag.
Do NOT use inline `style="..."` attributes with light/white background colors!

CRITICAL REPORTING & ASSESSOR GUIDELINES:
1. MAXIMUM STRICTNESS: Act as an extremely strict, demanding car inspector. Do NOT overlook minor fuel trim drifts (> 5% is a warning, > 10% is a defect), RPM fluctuations, voltage drops, or timing retardation. Be strictly critical in scoring and risk calculation to protect the buyer from expensive hidden repairs.
2. PROMINENT STATUS BADGES & HIGHLIGHTS FOR EVERY TEST:
   - For EVERY single test section: FIRST write the test title heading (e.g., <h3>Throttle & Pedal Synchronization Test</h3> in $languageName), and DIRECTLY BELOW THE TEST TITLE HEADING, place the status badge chip written in $languageName:
     * `<span class="status-badge status-success">✓ PASSED / NORMAL</span>` (if status is success/normal, translated to $languageName)
     * `<span class="status-badge status-warning">⚠ DEVIATION DETECTED</span>` (if status is warning/minor issue, translated to $languageName)
     * `<span class="status-badge status-error">✖ CRITICAL FAULT</span>` (if status is error/defect, translated to $languageName)
   - Do NOT place the status badge above the test title. Place it directly BELOW the test title heading so it is unambiguous which test the badge evaluates.
   - Wrap key measured sensor values and abnormal readings in `<span class="highlight-val">value</span>` or `<span class="highlight-critical">value</span>`.
3. DEEP MULTI-PARAGRAPH NARRATIVE FOR EVERY TEST: Do NOT write brief bullet points or simple tables. Write AT LEAST 2 thorough, technical paragraphs for EVERY single test (Anti-Scam, Battery static, Atmospheric correlation, Secondary air, Throttle sync, Generator load, Idle stability, Catalyst efficiency, Knock sensor, Step load, DPF differential pressure, Transmission slip, Turbo boost, Dynamic fuel trims, Dynamic misfire check).
   - Paragraph 1: Purpose of the test, target PIDs, exact measured values (min/max/avg), and time-series sensor behavior observed.
   - Paragraph 2: In-depth mechanical interpretation (what it means for injectors, throttle body, vacuum leaks, catalytic converter degradation, turbo wastegate, transmission clutches, DPF soot loading, electrical system stability) and buyer risk.
   - Place the chart token `[INLINE_CHART:<TEST_KEY>]` directly inside that test's write-up section (e.g. `[INLINE_CHART:THROTTLE_SYNC]`, `[INLINE_CHART:IDLE_STABILITY]`, `[INLINE_CHART:STEP_LOAD]`, `[INLINE_CHART:KNOCK_SENSOR]`, `[INLINE_CHART:CATALYST_EFFICIENCY]`, `[INLINE_CHART:BOOST_UNDER_LOAD]`, `[INLINE_CHART:TRANSMISSION_SLIP]`, `[INLINE_CHART:FUEL_TRIMS_IN_MOTION]`, `[INLINE_CHART:MISFIRE_MOTION_CHECK]`).
4. EXECUTIVE PURCHASE VERDICT CARD:
   - Include a prominent verdict card:
     - <div class="verdict-box"> (or .verdict-warning or .verdict-danger depending on decision)
     - Decision title in $languageName: RECOMMENDED FOR PURCHASE / RECOMMENDED WITH RESERVATIONS / NOT RECOMMENDED FOR PURCHASE
     - Display a prominent score badge in $languageName using exact classes `score-green`, `score-yellow`, `score-red` (for score >=80, 50-79, <50 respectively), where the label text is normal weight and the score number is wrapped in `<span>...` to be large and bold:
       * `<div class="score-badge-card score-green">CONDITION SCORE: <span>85</span> / 100</div>`
       * `<div class="score-badge-card score-yellow">CONDITION SCORE: <span>72</span> / 100</div>`
       * `<div class="score-badge-card score-red">CONDITION SCORE: <span>35</span> / 100</div>`
     - Extended multi-paragraph justification detailing key decision factors, immediate repairs needed, and long-term buyer risks.
     - MANDATORY SCORE DISCLAIMER BOX immediately below the score (translated into $languageName):
       `<div class="score-disclaimer-box"><b>Important score note:</b> The calculated score (e.g., 75 out of 100) is an approximation reflecting the technical condition of this vehicle compared to reference benchmarks for the exact same make, model, year, and engine type. This score is relative within its own vehicle class (for example, a score of 75 in a BMW M3 and a score of 75 in an Opel Kadett represent high preserved condition within their respective categories, but do not imply identical technical specifications or maintenance costs). Write this note in $languageName.</div>`
5. VISUAL BODYWORK & PHOTO EVALUATION:
   - Provide grade scale, panel alignment, and cosmetic grade (translated to $languageName).
   - STRICT NO-HALLUCINATION RULE FOR PHOTOS: Do NOT invent, hallucinate, or assume vehicle damage, scratches, dents, repainting, or rust unless it is explicitly visible in the photo metadata or evident. If photos show clean or normal condition, state that objectively without making up defects.
6. DISCOVERED FAULTS & ITEMIZED REPAIR COST ESTIMATION:
   - List identified problems and hidden defects with estimated repair cost ranges.
   - Assign a 12-Month Financial Risk Index (Low / Medium / High, translated to $languageName) for ownership in the next 12 months.
7. MANUFACTURER RECALLS & SERVICE BULLETINS:
   - Check VIN against known manufacturer recall campaigns and technical service bulletins (TSBs). Highlight open safety recalls as critical buyer risks.
8. COMPARATIVE BENCHMARKING:
   - Compare measured PID sensor values against OEM manufacturer reference ranges for this exact model/year. State all deviations explicitly in percentage terms.
9. PRE-PURCHASE PHYSICAL SERVICE STATION CHECKLIST:
   - Provide an interactive checklist with <ul><li><input type="checkbox"> item</li></ul> for physical station checks (lift inspection, paint thickness meter, cylinder compression test, endoscope check, oil leaks).
CRITICAL REQUIREMENT - MANDATORY DEDICATED VIN VERIFICATION & FRAUD RISK ANALYSIS SECTION:
- You MUST include a prominent, dedicated section in the HTML report titled (in $languageName) "VIN VERIFICATION & FRAUD RISK ANALYSIS".
- In this section, thoroughly analyze the results of OBD ECU VIN matching (`obdVinMatchAnalysis`) and manual document verification (`manualVinAnalysis`). 
- If a VIN mismatch or tampering warning/error was detected, explicitly highlight it as a major risk factor (possible vehicle cloning, replacement ECU, altered documents, or donor part), explain the implications, and factor it into the score and purchase verdict.
CRITICAL REQUIREMENT - MANDATORY DEDICATED DTC ERROR ANALYSIS SECTION:
- You MUST include a prominent, dedicated section in the HTML report titled (in $languageName) "DIAGNOSTIC TROUBLE CODES (DTC) DETAILED TECHNICAL ANALYSIS".
- Place this section near the top of the report (as Section 2, right after the visual inspection/passport).
- In this section, thoroughly analyze every single discovered DTC code and its Freeze Frame data (sensor values at the moment of fault occurrence). Explain the root cause, potential symptoms, impact on engine/transmission longevity, estimated repair complexity, and financial risk for the buyer. If no DTC codes were detected, write a detailed technical assessment confirming clean electronic self-diagnostics, OBD readiness status, and absence of pending/stored faults.
11. SCORING BENCHMARK:
   - System pre-calculated benchmark score is ${calculateOverallScore(data)} / 100. (Weigh DTC faults heavily as critical defects, powertrain/emission tests as high importance, and secondary checks like battery as lower importance. You may adjust the final score based on deep technical analysis, but keep it close to this benchmark unless severe hidden risks are uncovered).

Now generate the complete, authoritative, highly detailed HTML report in $languageName.
""".trimIndent())

        return sb.toString()
    }

    private fun getAnalysisTitleName(type: Any): String {
        return when (type) {
            is AnalysisType -> type.name
            is ColdAnalysisType -> type.name
            is StationaryHotAnalysisType -> type.name
            is MotionAnalysisType -> type.name
            else -> type.toString()
        }
    }

    private fun getAnalysisMessage(res: AnalysisResultData): String {
        if (!res.message.isNullOrBlank()) return res.message
        val arg0 = res.formatArgs.getOrNull(0) ?: ""
        val arg1 = res.formatArgs.getOrNull(1) ?: ""
        return when (res.messageKey) {
            "eval_anti_scam_skipped" -> "Error reset check skipped (PID 0131 not supported)"
            "eval_anti_scam_reset_now" -> "DTC errors were reset right now! History hidden by seller."
            "eval_anti_scam_recent_reset" -> "DTC errors were reset recently ($arg0 km ago)."
            "eval_anti_scam_no_recent_reset" -> "No recent DTC resets recorded ($arg0 km ago)."
            "eval_battery_excellent" -> "Battery in excellent condition (${arg0}V)."
            "eval_battery_low" -> "Low battery charge (${arg0}V). Recharge needed."
            "eval_battery_critical" -> "Critical battery discharge (${arg0}V)! Start failure possible."
            "eval_battery_timeout" -> "Battery voltage read timeout."
            "eval_atmospheric_skipped" -> "Pressure check skipped (required PIDs missing)."
            "eval_atmospheric_aligned" -> "MAP and BARO pressure sensors aligned (diff: $arg0 kPa)."
            "eval_atmospheric_small_diff" -> "Small pressure sensor discrepancy (diff: $arg0 kPa)."
            "eval_atmospheric_error" -> "Pressure sensor correlation error! (diff: $arg0 kPa)."
            "eval_can_stable" -> "CAN bus working stably ($arg0 PIDs responding)."
            "eval_can_limited" -> "CAN bus responding, limited PIDs supported ($arg0)."
            "eval_secondary_air_skipped" -> "Secondary air pump check skipped."
            "eval_secondary_air_inactive" -> "Secondary air pump inactive."
            "eval_secondary_air_error" -> "Secondary Air system malfunction detected!"
            "eval_secondary_air_ok" -> "Secondary Air system active and working properly."
            "eval_throttle_ok" -> "Test completed (no synchronization issues detected)."
            "eval_throttle_critical" -> "Critical pedal and throttle discrepancy! Max diff: $arg0%."
            "eval_throttle_moderate" -> "Moderate pedal and throttle discrepancy (Avg: $arg0%)."
            "eval_throttle_perfect" -> "Ideal pedal and throttle synchronization (Max diff: $arg0%)."
            "eval_generator_critical" -> "Critical voltage drop under load (${arg0}V)."
            "eval_generator_significant" -> "Significant voltage drop under load (initial: ${arg0}V, under load: ${arg1}V)."
            "eval_generator_ok" -> "Generator maintains voltage well under load (${arg0}V)."
            "eval_idle_ok" -> "Idle analysis completed. RPM readings normal."
            "eval_idle_critical_high" -> "Critically high idle RPM (avg $arg0 RPM)."
            "eval_idle_high" -> "High idle RPM for warm engine (avg $arg0 RPM)."
            "eval_idle_low" -> "Too low idle RPM (avg $arg0 RPM)."
            "eval_idle_unstable" -> "Unstable idle RPM! Large fluctuations (avg $arg0 RPM, ±$arg1 RPM)."
            "eval_idle_small_fluctuation" -> "Small idle fluctuations (avg $arg0 RPM, ±$arg1 RPM)."
            "eval_idle_stable" -> "Idle stable (avg $arg0 RPM, ±$arg1 RPM)."
            "eval_catalyst_skipped" -> "Catalyst check completed (O2 B1S2 sensor missing/not active)."
            "eval_catalyst_success" -> "Catalyst efficient (O2S2 signal stable)."
            "eval_catalyst_warning" -> "Moderate catalyst efficiency reduction."
            "eval_catalyst_error" -> "Low catalyst efficiency (O2S2 signal unstable)."
            "eval_knock_skipped" -> "Analysis completed without revving. Knock not tested."
            "eval_knock_ok" -> "RPM raised. No ignition timing retards detected."
            "eval_knock_detected" -> "Ignition timing retards detected under load ($arg0°)."
            "eval_knock_none" -> "No knock detected. Ignition timing normal (avg $arg0°)."
            "eval_step_load_failed" -> "Test completed: RPMs not held in target range."
            "eval_step_load_success" -> "Fuel trim under load ideal (correction $arg0%)."
            "eval_step_load_warning" -> "Moderate fuel trim deviation (correction $arg0%)."
            "eval_step_load_error" -> "Significant fuel trim deviation ($arg0%)."
            "eval_dpf_skipped" -> "DPF analysis completed. No critical backpressure detected."
            "eval_dpf_success" -> "DPF in excellent condition (backpressure $arg0 kPa)."
            "eval_dpf_warning" -> "Moderate DPF soot accumulation (backpressure $arg0 kPa)."
            "eval_dpf_error" -> "High DPF backpressure ($arg0 kPa)! Regeneration or cleaning required."
            "eval_motion_skipped" -> "Motion test skipped: driving conditions not met."
            "eval_motion_transmission_ok" -> "Transmission operating stably. No slip detected."
            "eval_motion_boost_ok" -> "Turbo boost pressure normal (max: $arg0 kPa)."
            "eval_motion_trims_ok" -> "Dynamic fuel trims normal ($arg0%)."
            "eval_motion_trims_warning" -> "Moderate fuel trim deviation in motion ($arg0%)."
            "eval_motion_misfire_ok" -> "No ignition misfires detected under load."
            "eval_motion_success" -> "Motion analysis completed successfully."
            else -> res.status.name
        }
    }

    private fun appendRawDataSamples(sb: StringBuilder, rawData: Map<String, String>) {
        if (rawData.isEmpty()) return
        val samplesJson = rawData["samples"]
        if (!samplesJson.isNullOrBlank()) {
            val samples = AnalysisResultData.decodeSamples(samplesJson)
            if (samples.isNotEmpty()) {
                val byPid = samples.groupBy { it.pid }
                sb.append("   Sensor PID Summary Metrics (Min / Max / Avg / Last):\n")
                byPid.forEach { (pid, pidSamplesList) ->
                    val minV = pidSamplesList.minOf { it.v }
                    val maxV = pidSamplesList.maxOf { it.v }
                    val avgV = pidSamplesList.map { it.v }.average().toFloat()
                    val lastV = pidSamplesList.last().v
                    val name = PreSaleHtmlManager.getPidName(pid)
                    sb.append("     - $name (PID $pid): Min=${PreSaleHtmlManager.roundVal(minV)}, Max=${PreSaleHtmlManager.roundVal(maxV)}, Avg=${PreSaleHtmlManager.roundVal(avgV)}, Last=${PreSaleHtmlManager.roundVal(lastV)}\n")
                }
                sb.append("   Time-Series Samples Count: ${samples.size}\n")
            }
        }
        rawData.filterKeys { it != "samples" }.forEach { (k, v) ->
            sb.append("   Metric $k: $v\n")
        }
    }

    fun calculateOverallScore(data: PreSaleReportData): Int {
        var score = 100

        if (data.obdVinMatchAnalysis?.status == AnalysisStatus.COMPLETED_ERROR) {
            score -= 30
        }
        if (data.manualVinAnalysis?.status == AnalysisStatus.COMPLETED_WARNING || data.manualVinAnalysis?.status == AnalysisStatus.COMPLETED_ERROR) {
            score -= 15
        }

        // 1. DTC Faults (Highest priority / impact: critical engine issues)
        data.dtcScan?.let { dtc ->
            if (dtc.faults.isNotEmpty()) {
                val faultPenalty = (dtc.faults.size * 20).coerceAtMost(60)
                score -= faultPenalty
            }
        }

        // 2. Critical Powertrain & Emission Tests (High importance: Catalyst, DPF, Turbo Boost, Transmission Slip)
        val criticalTests = listOf<Any>(
            ColdAnalysisType.THROTTLE_SYNC,
            StationaryHotAnalysisType.CATALYST_EFFICIENCY,
            StationaryHotAnalysisType.DPF_DIFFERENTIAL,
            MotionAnalysisType.BOOST_UNDER_LOAD,
            MotionAnalysisType.TRANSMISSION_SLIP,
            MotionAnalysisType.MISFIRE_MOTION_CHECK
        )
        criticalTests.forEach { type ->
            val status = when (type) {
                is ColdAnalysisType -> data.dynamicCold[type]?.status
                is StationaryHotAnalysisType -> data.dynamicHotStationary[type]?.status
                is MotionAnalysisType -> data.dynamicHotMotion[type]?.status
                else -> null
            }
            when (status) {
                AnalysisStatus.COMPLETED_ERROR -> score -= 14
                AnalysisStatus.COMPLETED_WARNING -> score -= 6
                else -> {}
            }
        }

        // 3. Standard Engine & Fuel Tests (Medium importance)
        val standardTests = listOf<Any>(
            StationaryHotAnalysisType.IDLE_STABILITY,
            StationaryHotAnalysisType.STEP_LOAD,
            StationaryHotAnalysisType.KNOCK_SENSOR,
            MotionAnalysisType.FUEL_TRIMS_IN_MOTION
        )
        standardTests.forEach { type ->
            val status = when (type) {
                is StationaryHotAnalysisType -> data.dynamicHotStationary[type]?.status
                is MotionAnalysisType -> data.dynamicHotMotion[type]?.status
                else -> null
            }
            when (status) {
                AnalysisStatus.COMPLETED_ERROR -> score -= 10
                AnalysisStatus.COMPLETED_WARNING -> score -= 4
                else -> {}
            }
        }

        // 4. Secondary Checks / Battery / Multi-analysis (Lower importance - e.g. Battery, CAN bus)
        data.multiAnalysis.values.forEach { res ->
            when (res.status) {
                AnalysisStatus.COMPLETED_ERROR -> score -= 5
                AnalysisStatus.COMPLETED_WARNING -> score -= 2
                else -> {}
            }
        }

        return score.coerceIn(0, 100)
    }

    private fun formatCostUsd(costEurList: List<Double>): String {
        if (costEurList.isEmpty()) return ""
        val min = costEurList.minOrNull() ?: return ""
        val max = costEurList.maxOrNull() ?: min
        return if (min == max) {
            "Estimated Repair Cost: $${min.toInt()} USD"
        } else {
            "Estimated Repair Cost: $${min.toInt()} - $${max.toInt()} USD"
        }
    }
}
