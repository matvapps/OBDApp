package com.matvappstudio.brrrum.presentation.features.presale.final_summary.manager

import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleReportData

object PreSaleAiPromptManager {

    fun buildPreSaleAiPrompt(data: PreSaleReportData, userLanguage: String): String {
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

        sb.append("\n=== TEST RESULTS & TIMESTAMPED PID SENSOR MEASUREMENTS ===\n")

        sb.append("\n[PHASE 2: STATIC OBD & COLD ENGINE TESTS]\n")
        data.multiAnalysis.forEach { (type, res) ->
            sb.append("Test Key: ${type.name} | Title: ${getAnalysisTitleName(type)} | Status: ${res.status} | Message: ${res.message.orEmpty()}\n")
            appendRawDataSamples(sb, res.rawData)
        }
        data.dynamicCold.forEach { (type, res) ->
            sb.append("Test Key: ${type.name} | Title: ${getAnalysisTitleName(type)} | Status: ${res.status} | Message: ${res.message.orEmpty()}\n")
            appendRawDataSamples(sb, res.rawData)
        }

        sb.append("\n[PHASE 3: HOT STATIONARY ENGINE TESTS]\n")
        data.dynamicHotStationary.forEach { (type, res) ->
            sb.append("Test Key: ${type.name} | Title: ${getAnalysisTitleName(type)} | Status: ${res.status} | Message: ${res.message.orEmpty()}\n")
            appendRawDataSamples(sb, res.rawData)
        }

        sb.append("\n[PHASE 4: DYNAMIC DRIVING TESTS]\n")
        data.dynamicHotMotion.forEach { (type, res) ->
            sb.append("Test Key: ${type.name} | Title: ${getAnalysisTitleName(type)} | Status: ${res.status} | Message: ${res.message.orEmpty()}\n")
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
}
