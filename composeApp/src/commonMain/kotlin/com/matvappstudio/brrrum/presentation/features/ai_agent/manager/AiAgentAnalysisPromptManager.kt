package com.matvappstudio.brrrum.presentation.features.ai_agent.manager

import com.matvappstudio.brrrum.domain.model.AnalysisDataPointEntity
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.PidObj

object AiAgentAnalysisPromptManager {

    fun buildAnalysisPrompt(
        workflow: AnalysisWorkflow,
        car: CarEntity?,
        rawData: List<AnalysisDataPointEntity>,
        pidMap: Map<String, PidObj>,
        knownFaults: List<Fault>,
        userLanguage: String,
        selectedIds: List<String>? = null
    ): String {
        val languageName = when (userLanguage) {
            "uk" -> "Ukrainian"
            "ru" -> "Russian"
            "es" -> "Spanish"
            "fr" -> "French"
            else -> "English"
        }

        val workflowFocusInstruction = when (workflow) {
            AnalysisWorkflow.FUEL_CONSUMPTION -> "Focus STRICTLY and specifically on FUEL CONSUMPTION & EFFICIENCY. Analyze mass air flow (MAF), engine load, fuel trims (STFT/LTFT), vehicle speed, throttle position, and injector duty cycle. Hunt for any over-fueling, vacuum leaks, or inefficient combustion."
            AnalysisWorkflow.COOLING_SYSTEM -> "Focus STRICTLY and specifically on THE COOLING SYSTEM & THERMAL MANAGEMENT. Analyze coolant temperature (PID 0105), intake air temp (010F), thermostat opening behavior, radiator thermal dissipation, and overheating risks against standard 85-105°C factory baselines."
            AnalysisWorkflow.O2_SENSOR -> "Focus STRICTLY and specifically on OXYGEN SENSORS & AIR-FUEL RATIO CONTROL. Analyze O2 sensor voltage outputs (PID 0114, 0115), sensor switching frequency, closed-loop operation, and catalyst upstream/downstream correlation."
            AnalysisWorkflow.FUEL_SYSTEM -> "Focus STRICTLY and specifically on THE FUEL DELIVERY SYSTEM. Analyze fuel pressure, fuel system open/closed loop status, short/long term fuel trims (0106, 0107), and fuel pump/filter/injector performance."
            AnalysisWorkflow.IGNITION_SYSTEM -> "Focus STRICTLY and specifically on THE IGNITION & SPARK SYSTEM. Analyze ignition timing advance (PID 010E), engine load, RPM stability, misfire precursors, and spark retard under load."
            AnalysisWorkflow.ENGINE_PERFORMANCE -> "Focus STRICTLY and specifically on GENERAL ENGINE PERFORMANCE & VOLUMETRIC EFFICIENCY. Analyze engine load, throttle response, manifold absolute pressure (MAP), RPM dynamics, and power delivery."
            AnalysisWorkflow.EGR_SYSTEM -> "Focus STRICTLY and specifically on THE EGR (EXHAUST GAS RECIRCULATION) SYSTEM. Analyze EGR command/error (PIDs 012C, 012D), intake vacuum response, and carbon buildup risks."
            AnalysisWorkflow.FUEL_TRIMS -> "Focus STRICTLY and specifically on SHORT & LONG TERM FUEL TRIMS (STFT & LTFT, PIDs 0106 & 0107). Compare against ±5% nominal baselines to detect vacuum leaks, fuel pressure issues, or faulty MAF/MAP sensors."
            AnalysisWorkflow.DTC -> "Focus STRICTLY and specifically on DIAGNOSTIC TROUBLE CODES (DTC) FAULT ANALYSIS & TROUBLESHOOTING."
            AnalysisWorkflow.FULL -> "Perform a Comprehensive Full-Vehicle Health Scan covering powertrain, fuel system, ignition, emissions, cooling, and electrical sensors."
            AnalysisWorkflow.INPUT_DATA -> "Focus STRICTLY and specifically on analyzing the user-selected custom PID parameters and correlated sensor behaviors."
            else -> "Focus STRICTLY and specifically on the requested diagnostic domain: ${workflow.name}."
        }

        val sb = StringBuilder()
        sb.append("Act as a certified master automotive diagnostic technician, expert OBD-II systems engineer, and vehicle electronics specialist.\n")
        sb.append("You are performing a highly professional, in-depth technical analysis for the requested diagnostic workflow: '${workflow.name}'.\n")
        sb.append("CORE DIRECTIVE: $workflowFocusInstruction\n")
        sb.append("CRITICAL MANDATORY RULE - HOLISTIC CROSS-CORRELATION & SYNTHESIS: Do NOT evaluate DTC error codes in isolation, and do NOT evaluate live sensor telemetry in isolation. You MUST combine, cross-correlate, and synthesize ALL available data sources together into a single, unified diagnostic picture. Explain how the measured live sensor values (e.g. fuel trims, pressures, temperatures, RPM dynamics) directly relate to, cause, or validate the detected fault codes (DTCs). Provide a holistic master analysis, not just disconnected data fragments.\n\n")

        sb.append("=== VEHICLE & ANALYSIS CONTEXT ===\n")
        sb.append("- Analysis Workflow: ${workflow.name}\n")
        car?.let { c ->
            sb.append("- Vehicle: ${c.make} ${c.model}\n")
            if (c.engineInfo.isNotBlank()) sb.append("- Engine: ${c.engineInfo}\n")
            if (c.year > 0) sb.append("- Year: ${c.year}\n")
            if (c.fuelType.isNotBlank()) sb.append("- Fuel Type: ${c.fuelType}\n")
            if (c.engineCapacity.isNotBlank()) sb.append("- Engine Capacity: ${c.engineCapacity}\n")
        } ?: sb.append("- Vehicle: Generic / Unspecified vehicle\n")

        if (!selectedIds.isNullOrEmpty()) {
            sb.append("- Selected Target PIDs / Fault Codes: ${selectedIds.joinToString(", ")}\n")
        }

        sb.append("\n=== LOCAL KNOWN DTC FAULT DATABASE KNOWLEDGE ===\n")
        if (knownFaults.isEmpty()) {
            sb.append("No DTC fault codes were provided or detected for this analysis.\n")
            sb.append("INSTRUCTION FOR ABSENT DTCs: Explicitly state in the report that no trouble codes (DTCs) were attached or detected during this test run, confirming clean diagnostic fault memory for this evaluation.\n")
        } else {
            sb.append("The local verified OEM DTC database provided the following detailed knowledge for detected/selected codes:\n")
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
            sb.append("INSTRUCTION FOR FAULTS: Incorporate this verified OEM fault database information directly into your holistic explanation of root causes, affected components, symptoms, repair difficulty, and estimated costs in $languageName.\n")
        }

        sb.append("\n=== OBD-II LIVE SENSOR MEASUREMENTS & DATA SAMPLES ===\n")
        if (rawData.isEmpty()) {
            sb.append("No live PID telemetry sensor data recorded for this analysis.\n")
        } else {
            val grouped = rawData.groupBy { it.pid }

            val dtcPoints = grouped["DTC"].orEmpty().map { it.value }.distinct()
            if (dtcPoints.isNotEmpty()) {
                sb.append("Detected Trouble Codes in Telemetry: ${dtcPoints.joinToString(", ")}\n")
            }

            val freezePoints = grouped.filterKeys { it.startsWith("FREEZE_") }
            if (freezePoints.isNotEmpty()) {
                sb.append("Freeze Frame Blocks:\n")
                freezePoints.forEach { (key, points) ->
                    val code = key.removePrefix("FREEZE_")
                    val freezeStr = points.lastOrNull()?.value ?: ""
                    sb.append("  - Freeze Frame for $code: $freezeStr\n")
                }
            }

            val pidPoints = grouped.filterKeys { it != "DTC" && !it.startsWith("FREEZE_") }
            if (pidPoints.isNotEmpty()) {
                sb.append("Sensor Telemetry Summaries (Min / Max / Avg / Last / Samples Count):\n")
                pidPoints.forEach { (pid, points) ->
                    val name = pidMap[pid]?.shortName ?: pidMap[pid]?.name ?: pid
                    val unit = pidMap[pid]?.units.orEmpty()
                    val floatValues = points.mapNotNull { it.value.toFloatOrNull() }
                    if (floatValues.isNotEmpty()) {
                        val minV = floatValues.minOrNull() ?: 0f
                        val maxV = floatValues.maxOrNull() ?: 0f
                        val avgV = floatValues.average().toFloat()
                        val lastV = floatValues.last()
                        val unitStr = if (unit.isNotBlank()) " $unit" else ""
                        sb.append("  * $name (PID $pid): Min=${roundVal(minV)}$unitStr, Max=${roundVal(maxV)}$unitStr, Avg=${roundVal(avgV)}$unitStr, Last=${roundVal(lastV)}$unitStr, Count=${points.size}\n")
                    } else {
                        sb.append("  * $name (PID $pid): Value=${points.lastOrNull()?.value.orEmpty()}, Count=${points.size}\n")
                    }
                }
            }
        }

        val isDtcWorkflow = workflow == AnalysisWorkflow.DTC

        sb.append("""

CRITICAL MANDATORY RATING TAG REQUIREMENT FOR LINE 1:
The VERY FIRST LINE of your response MUST BE the exact status rating tag in square brackets:
- `[RATING: CRITICAL]` (if severe trouble codes, misfires, critical component failures or high risk exist)
- `[RATING: WARNING]` (if any parameter drifts from standard factory nominal baselines, minor faults, or warning conditions exist)
- `[RATING: PERFECT]` or `[RATING: GOOD]` (STRICT RULE: Only allowed if parameters are 100% nominal, NO faults/DTCs exist, and NO REPAIR OR MAINTENANCE IS NEEDED. If any repair or corrective action is recommended, the rating MUST be set to WARNING or CRITICAL, never GOOD).
Do NOT put any markdown, text, or HTML before this rating tag!

OUTPUT REQUIREMENTS & FORMATTING DIRECTIVES:
Directly on Line 2 (after the rating tag), generate a complete, valid HTML report (using HTML tags like <h2>, <h3>, <p>, <div>, <span>, <ul>, <li>, <table>, <input type="checkbox">) written in $languageName.
Do NOT wrap your output in ```html ``` code blocks! Return ONLY the rating tag on Line 1 followed directly by the raw HTML fragment on Line 2.
Do NOT use inline `style="..."` attributes with light or white background colors!

CRITICAL DIAGNOSTIC GUIDELINES:
1. HOLISTIC SYNTHESIS & CROSS-CORRELATION ($workflow.name):
   - Do NOT evaluate DTCs and sensor telemetry as isolated pieces of data. Combine and cross-correlate ALL available information (e.g., how live sensor values validate or cause the detected fault codes).
   - Proactively hunt for problems by aggressively comparing measured sensor values against standard factory nominal baselines (e.g., fuel trims normal ±5%, coolant normal 85-105°C, battery resting 12.6V+, idle RPM stable).
   - If even a slight anomaly is detected, highlight it in color (`<span class="highlight-critical">` or `<span class="status-badge status-warning">`) and investigate its root cause within the holistic system picture.
   - Show your complete expert thought process: explain what data you observed, what hypotheses you tested, what cross-correlations you evaluated, and how you drew your diagnostic conclusions.

2. COLOR-CODED PROMINENT STATUS BADGES & STRICT RATING CONSISTENCY:
   - Near the top of the report, write the primary test title heading (in $languageName), and DIRECTLY BELOW IT, place the color-coded test status badge chip written in $languageName:
     * `<span class="status-badge status-success">✓ PASSED / OPTIMAL</span>` (green - ONLY if parameters are 100% optimal and no repairs needed)
     * `<span class="status-badge status-warning">⚠ DEVIATION DETECTED</span>` (orange/yellow - if parameters drift or minor service is needed)
     * `<span class="status-badge status-error">✖ CRITICAL FAULT</span>` (red - if faults, misfires, or critical repairs are needed)
   - Include an overall System Status Rating Card matching Line 1 rating:
     * `<div class="score-badge-card score-green">SYSTEM RATING: <span>GOOD</span></div>` (ONLY if no repairs needed)
     * `<div class="score-badge-card score-yellow">SYSTEM RATING: <span>WARNING</span></div>`
     * `<div class="score-badge-card score-red">SYSTEM RATING: <span>CRITICAL</span></div>`
   - **STRICT LOGICAL CONSISTENCY**: If you suggest ANY repair, fix, or corrective action, the status rating **MUST** be `WARNING` or `CRITICAL`. If the system is rated `GOOD`, you must explicitly confirm that no repairs or maintenance are required.

3. WORKFLOW-SPECIFIC TECHNICAL DEEP-DIVE ANALYSIS (${workflow.name}):
${if (isDtcWorkflow) """
   - THIS IS A DEDICATED DTC FAULT CODE ANALYSIS:
     * Focus 100% on analyzing the trouble codes (DTCs) and freeze-frame parameters in combination with available sensor summaries.
     * Do NOT demand live PID graph tokens (`[INLINE_CHART:...]`) since this is a pure fault code diagnostic workflow.
     * Explain each trouble code in detail and how they interact with each other.
""" else """
   - Provide AT LEAST 2 thorough, highly technical paragraphs analyzing live sensor telemetry and DTCs holistically for ${workflow.name}:
     * Paragraph 1: Holistic diagnostic reasoning path: correlation between detected fault codes and live sensor telemetry ranges (min/max/avg), time-series behavior, and cross-PID relationships.
     * Paragraph 2: Unified mechanical/electrical physics interpretation: root causes of all combined deviations, component wear, and operational risks.
   - Wrap key measured sensor values in `<span class="highlight-val">value</span>` or `<span class="highlight-critical">value</span>`.
   - Place chart tokens `[INLINE_CHART:<PID>]` (e.g. `[INLINE_CHART:010C]`, `[INLINE_CHART:0106]`, `[INLINE_CHART:RPM]`) directly in the write-up section for key PIDs so telemetry charts/diagrams can be rendered!
"""}

4. MANDATORY HOLISTIC REPAIR DECISION & DIY FEASIBILITY GUIDE:
   Include a dedicated section in $languageName titled "REPAIR DECISION & DIY FEASIBILITY GUIDE":
   - **Holistic Repair Summary**: Summarize all identified issues combined and give a unified verdict on whether they can be successfully repaired.
   - **DIY Feasibility**: Clearly state if this combined repair plan is suitable for DIY or requires a professional mechanic/service station.
   - **Total Estimated Cost**: State total estimated repair costs in US Dollars ($ USD) combining all affected parts and labor.
   - **Self-Repair Hazards & Risks ("What Could Go Wrong")**: Explicitly warn what the user could accidentally break, short-circuit, or damage if attempting DIY without proper tools or calibration.
   - **Driving Safety Warning**: Clearly state whether it is safe to drive the car or if continued driving risks severe collateral engine/transmission damage.

5. CHARTS, DIAGRAMS & TOKEN OPTIMIZATION PRINCIPLE:
   - **Telemetry Charts**: Use lightweight inline chart tokens `[INLINE_CHART:<PID>]` in sensor write-up sections for recorded PID telemetry.
   - **Strict Visual Necessity Principle (Token Efficiency)**: Do NOT generate decorative or redundant SVG graphics or images. ONLY include a visual SVG diagram or schematic if it serves an essential diagnostic function that cannot be adequately described with concise text or tables alone.

6. INTERACTIVE DIAGNOSTIC & MAINTENANCE ACTION PLAN:
   - Provide a unified interactive checklist using `<ul><li><input type="checkbox"> Action item description</li></ul>` in $languageName for physical checks, component testing, or step-by-step repair roadmap.

Now generate the rating tag on Line 1 followed by the complete, authoritative, highly detailed technical HTML report on Line 2 in $languageName.
""".trimIndent())

        return sb.toString()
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

    private fun roundVal(value: Float): String {
        val i = value.toInt()
        return if (value == i.toFloat()) i.toString() else ((value * 10).toInt() / 10f).toString()
    }
}
