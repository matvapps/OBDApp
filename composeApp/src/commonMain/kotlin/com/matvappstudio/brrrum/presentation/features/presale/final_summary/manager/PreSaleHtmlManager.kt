package com.matvappstudio.brrrum.presentation.features.presale.final_summary.manager

import androidx.compose.ui.graphics.Color
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.analysis_dtc
import brrrum.composeapp.generated.resources.chart_boost_title
import brrrum.composeapp.generated.resources.chart_catalyst_title
import brrrum.composeapp.generated.resources.chart_dpf
import brrrum.composeapp.generated.resources.chart_dpf_title
import brrrum.composeapp.generated.resources.chart_idle_title
import brrrum.composeapp.generated.resources.chart_knock_title
import brrrum.composeapp.generated.resources.chart_ltft
import brrrum.composeapp.generated.resources.chart_ltft_motion
import brrrum.composeapp.generated.resources.chart_map
import brrrum.composeapp.generated.resources.chart_misfire_title
import brrrum.composeapp.generated.resources.chart_o2_post
import brrrum.composeapp.generated.resources.chart_o2_pre
import brrrum.composeapp.generated.resources.chart_pedal
import brrrum.composeapp.generated.resources.chart_rpm
import brrrum.composeapp.generated.resources.chart_speed
import brrrum.composeapp.generated.resources.chart_step_load_title
import brrrum.composeapp.generated.resources.chart_stft
import brrrum.composeapp.generated.resources.chart_stft_motion
import brrrum.composeapp.generated.resources.chart_throttle_gas
import brrrum.composeapp.generated.resources.chart_throttle_sync_title
import brrrum.composeapp.generated.resources.chart_timing
import brrrum.composeapp.generated.resources.chart_timing_motion
import brrrum.composeapp.generated.resources.chart_transmission_title
import brrrum.composeapp.generated.resources.chart_trims_motion_title
import brrrum.composeapp.generated.resources.chart_valve
import brrrum.composeapp.generated.resources.html_car_default
import brrrum.composeapp.generated.resources.html_dtc_analysis_desc
import brrrum.composeapp.generated.resources.html_dtc_analysis_title
import brrrum.composeapp.generated.resources.html_dtc_desc
import brrrum.composeapp.generated.resources.html_dtc_fault_code
import brrrum.composeapp.generated.resources.html_dtc_found
import brrrum.composeapp.generated.resources.html_dtc_freeze_frame
import brrrum.composeapp.generated.resources.html_dtc_no_errors
import brrrum.composeapp.generated.resources.html_passport_brand_model
import brrrum.composeapp.generated.resources.html_passport_date
import brrrum.composeapp.generated.resources.html_passport_dtc
import brrrum.composeapp.generated.resources.html_passport_header
import brrrum.composeapp.generated.resources.html_passport_specs
import brrrum.composeapp.generated.resources.html_passport_tests
import brrrum.composeapp.generated.resources.html_passport_vin
import brrrum.composeapp.generated.resources.html_photos_missing
import brrrum.composeapp.generated.resources.html_specs_missing
import brrrum.composeapp.generated.resources.html_tests_count
import brrrum.composeapp.generated.resources.html_vin_not_scanned
import brrrum.composeapp.generated.resources.html_visual_inspection_title
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PhotoReportData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PidSample
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleReportData
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import org.jetbrains.compose.resources.getString

object PreSaleHtmlManager {

    internal suspend fun wrapPreSaleHtmlReport(
        title: String,
        timestamp: String,
        bodyContent: String,
        data: PreSaleReportData,
        isPrintLight: Boolean = false
    ): String {
        val textColor = if (isPrintLight) "#000000" else "#FFFFFF"
        val accentColor = if (isPrintLight) "#00806B" else "#00FFD1"
        val orangeColor = if (isPrintLight) "#D95300" else "#FF6B00"
        val redColor = if (isPrintLight) "#D91A00" else "#FF3B30"
        val grayColor = if (isPrintLight) "#666666" else "#9EABA9"
        val dividerColor = if (isPrintLight) "rgba(0, 0, 0, 0.15)" else "rgba(158, 171, 169, 0.2)"
        val cardBg = if (isPrintLight) "#F8F8F8" else "#1E2624"

        val passportHtml = generateVehiclePassportHtml(data, timestamp, isPrintLight)
        val photoGalleryHtml = generatePhotoGalleryHtml(data.visualPhotos)
        val testChartsMap = generateAllTestCharts(data)

        var processedBody = bodyContent

        // 1. Substitute or inject inline charts FIRST on lightweight text report
        testChartsMap.forEach { (testKey, chartHtml) ->
            val keywords = getTestKeywords(testKey)

            for (kw in keywords) {
                if (kw.startsWith("[INLINE_CHART") && processedBody.contains(kw)) {
                    processedBody = processedBody.replace(kw, chartHtml)
                    break
                }
                val matchIndex = processedBody.lowercase().indexOf(kw.lowercase())
                if (matchIndex != -1) {
                    var endIdx = processedBody.indexOf("</h3>", matchIndex)
                    if (endIdx == -1 || endIdx > matchIndex + 300) {
                        endIdx = processedBody.indexOf("</p>", matchIndex)
                    }
                    if (endIdx != -1) {
                        val insertPos = endIdx + 5
                        processedBody = processedBody.substring(0, insertPos) + "\n" + chartHtml + "\n" + processedBody.substring(insertPos)
                    } else {
                        processedBody = processedBody.substring(0, matchIndex) + "\n" + chartHtml + "\n" + processedBody.substring(matchIndex)
                    }
                    break
                }
            }
        }

        // Clean up any remaining unhandled chart tokens
        processedBody = processedBody.replace(Regex("\\[INLINE_CHART:[A-Z_]+\\]"), "")

        // 2. Inject Vehicle Passport Card & photo gallery AFTER text processing
        if (!processedBody.contains("passport-card")) {
            processedBody = "$passportHtml\n\n$processedBody"
        }

        if (!processedBody.contains("photo-gallery")) {
            val visualInspectionTitle = getString(Res.string.html_visual_inspection_title)
            processedBody = "<h2>$visualInspectionTitle</h2>\n$photoGalleryHtml\n\n$processedBody"
        }

        // Ensure DTC analysis section is present if faults exist
        val faults = data.dtcScan?.faults.orEmpty()
        if (faults.isNotEmpty() && !processedBody.contains("DTC", ignoreCase = true) && !processedBody.contains("помилок", ignoreCase = true) && !processedBody.contains("коди", ignoreCase = true)) {
            val dtcAnalysisTitle = getString(Res.string.html_dtc_analysis_title)
            val dtcFaultCode = getString(Res.string.html_dtc_fault_code)
            val dtcDesc = getString(Res.string.html_dtc_desc)
            val dtcFreezeFrame = getString(Res.string.html_dtc_freeze_frame)
            val dtcAnalysisDesc = getString(Res.string.html_dtc_analysis_desc)
            val dtcAnalysis = getString(Res.string.analysis_dtc)

            val dtcHtml = buildString {
                append("<h2>$dtcAnalysisTitle</h2>\n")
                faults.forEach { f ->
                    append("<div class=\"verdict-box verdict-danger\">\n")
                    append("<h3>$dtcFaultCode: ${f.code} - ${f.title}</h3>\n")
                    append("<p><b>$dtcDesc:</b> ${f.description.orEmpty()}</p>\n")
                    val ff = data.dtcScan?.freezeFrames?.get(f.code)
                    if (!ff.isNullOrEmpty()) {
                        append("<p><b>$dtcFreezeFrame:</b> ${ff.entries.joinToString(", ") { "${it.key}: ${it.value}" }}</p>\n")
                    }
                    append("<p><b>$dtcAnalysis:</b> $dtcAnalysisDesc</p>\n")
                    append("</div>\n")
                }
            }
            processedBody = "$passportHtml\n\n$dtcHtml\n\n$processedBody"
        }

        // 3. Inject Powered By Brrrum AI footer
        val footerHtml = """
            <div style="text-align: center; margin: 0px 0 20px 0; padding: 20px 0; color: ${if (isPrintLight) "#666666" else "#9EABA9"}; font-size: 13px; font-weight: 600;">
                <div style="height: 1px; background: linear-gradient(90deg, transparent, rgba(0, 255, 209, 0.4), transparent); margin-bottom: 16px;"></div>
                Powered by <span style="color: ${if (isPrintLight) "#00806B" else "#00FFD1"}; font-weight: 800;">Brrrum AI</span>
            </div>
        """.trimIndent()

        processedBody += "\n<br><br>\n$footerHtml"

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
                <link rel="preconnect" href="https://fonts.googleapis.com">
                <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
                <link href="https://fonts.googleapis.com/css2?family=Montserrat:ital,wght@0,400;0,500;0,600;0,700;0,800;1,400&display=swap" rel="stylesheet">
                <style>
                    html, body {
                        background: ${if (isPrintLight) "#FFFFFF !important" else "transparent !important"};
                        background-color: ${if (isPrintLight) "#FFFFFF !important" else "transparent !important"};
                        color: $textColor !important;
                        font-family: 'Montserrat', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif !important;
                        line-height: 1.7;
                        padding: 60px 12px 140px 12px !important;
                        margin: 0 !important;
                        font-size: 14px;
                        width: 100% !important;
                        box-sizing: border-box !important;
                    }
                    div, section, article, .card, table, tr, td, th, pre, code, blockquote {
                        background-color: transparent !important;
                        color: $textColor !important;
                        font-family: 'Montserrat', sans-serif !important;
                    }
                    .passport-card {
                        border: 1px solid rgba(0, 255, 209, 0.3);
                        border-radius: 12px;
                        padding: 14px;
                        margin-bottom: 20px;
                        background-color: transparent !important;
                    }
                    .passport-header {
                        font-size: 11px;
                        font-weight: 800;
                        color: $accentColor !important;
                        letter-spacing: 1px;
                        margin-bottom: 10px;
                        text-transform: uppercase;
                    }
                    .passport-list {
                        display: flex;
                        flex-direction: column;
                        gap: 10px;
                    }
                    .passport-item {
                        display: flex;
                        flex-direction: column;
                        padding-bottom: 6px;
                        border-bottom: 1px solid rgba(158, 171, 169, 0.1);
                    }
                    .passport-item:last-child {
                        border-bottom: none;
                    }
                    .passport-label {
                        font-size: 10.5px;
                        color: $grayColor !important;
                    }
                    .passport-value {
                        font-size: 12.5px;
                        font-weight: 700;
                        color: $textColor !important;
                        margin-top: 2px;
                        display: inline-block !important;
                        width: auto !important;
                        max-width: fit-content !important;
                        align-self: flex-start !important;
                    }
                    .header-container {
                        margin-bottom: 14px;
                    }
                    .title {
                        color: $accentColor !important;
                        font-size: 22px;
                        font-weight: 800;
                        margin: 0;
                        font-family: 'Montserrat', sans-serif !important;
                    }
                    .timestamp {
                        color: $grayColor !important;
                        font-size: 12px;
                        margin-top: 4px;
                    }
                    .divider {
                        height: 1px;
                        background-color: $dividerColor !important;
                        margin: 16px 0;
                    }
                    h2 {
                        color: $accentColor !important;
                        font-family: 'Montserrat', sans-serif !important;
                        font-size: 18px;
                        margin-top: 28px !important;
                        margin-bottom: 14px !important;
                        border-left: 4px solid $accentColor;
                        padding-left: 12px;
                        font-weight: 700;
                    }
                    h3 {
                        color: $textColor !important;
                        font-family: 'Montserrat', sans-serif !important;
                        font-size: 15px;
                        margin-top: 20px !important;
                        margin-bottom: 10px !important;
                        font-weight: 600;
                    }
                    p {
                        margin-top: 0 !important;
                        margin-bottom: 16px !important;
                        color: ${if (isPrintLight) "#222222 !important" else "#E0E0E0 !important"};
                        text-align: left !important;
                        line-height: 1.7;
                        font-family: 'Montserrat', sans-serif !important;
                    }
                    .verdict-box, [class*="verdict"] {
                        background-color: transparent !important;
                        border: 2px solid $accentColor !important;
                        border-radius: 14px;
                        padding: 18px;
                        text-align: center;
                        margin: 20px 0;
                        color: $textColor !important;
                    }
                    .verdict-warning {
                        border-color: $orangeColor !important;
                        background-color: transparent !important;
                        color: $textColor !important;
                    }
                    .verdict-danger {
                        border-color: $redColor !important;
                        background-color: transparent !important;
                        color: $textColor !important;
                    }
                    .verdict-box *, [class*="verdict"] * {
                        background-color: transparent !important;
                        color: $textColor !important;
                    }
                    .status-badge {
                        display: inline-block;
                        padding: 4px 10px;
                        border-radius: 6px;
                        font-size: 11px;
                        font-weight: 800;
                        text-transform: uppercase;
                        letter-spacing: 0.5px;
                        margin-top: 4px;
                        margin-bottom: 10px;
                    }
                    .status-success {
                        background-color: rgba(0, 255, 209, 0.15) !important;
                        color: $accentColor !important;
                        border: 1px solid $accentColor;
                    }
                    .status-warning {
                        background-color: rgba(255, 107, 0, 0.15) !important;
                        color: $orangeColor !important;
                        border: 1px solid $orangeColor;
                    }
                    .status-error {
                        background-color: rgba(255, 59, 48, 0.15) !important;
                        color: $redColor !important;
                        border: 1px solid $redColor;
                    }
                    .score-badge-card {
                        display: inline-block;
                        padding: 14px 26px;
                        border-radius: 14px;
                        font-size: 16px;
                        font-weight: 400 !important;
                        margin: 14px 0;
                        font-family: 'Montserrat', sans-serif !important;
                        background-color: $cardBg !important;
                        color: #FFFFFF !important;
                        text-align: center;
                    }
                    .score-green {
                        border: 2px solid #00C853 !important;
                        color: #FFFFFF !important;
                        font-weight: 400 !important;
                    }
                    .score-green span, .score-green strong, .score-green b {
                        color: #00C853 !important;
                        font-size: 26px !important;
                        font-weight: 800 !important;
                    }
                    .score-yellow {
                        border: 2px solid #FFD600 !important;
                        color: #FFFFFF !important;
                        font-weight: 400 !important;
                    }
                    .score-yellow span, .score-yellow strong, .score-yellow b {
                        color: #FFD600 !important;
                        font-size: 26px !important;
                        font-weight: 800 !important;
                    }
                    .score-orange, .score-warning {
                        border: 2px solid #FFD600 !important;
                        color: #FFFFFF !important;
                        font-weight: 400 !important;
                    }
                    .score-orange span, .score-orange strong, .score-orange b,
                    .score-warning span, .score-warning strong, .score-warning b {
                        color: #FFD600 !important;
                        font-size: 26px !important;
                        font-weight: 800 !important;
                    }
                    .score-red {
                        border: 2px solid #FF3B30 !important;
                        color: #FFFFFF !important;
                        font-weight: 400 !important;
                    }
                    .score-red span, .score-red strong, .score-red b {
                        color: #FF3B30 !important;
                        font-size: 26px !important;
                        font-weight: 800 !important;
                    }
                    .score-disclaimer-box {
                        background-color: ${if (isPrintLight) "rgba(0, 0, 0, 0.03) !important" else "rgba(255, 255, 255, 0.03) !important"};
                        border-left: 3px solid $grayColor;
                        padding: 10px 14px;
                        margin-top: 12px;
                        font-size: 11.5px;
                        color: $grayColor !important;
                        line-height: 1.5;
                        text-align: justify;
                        border-radius: 0 8px 8px 0;
                    }
                    .highlight-val {
                        display: inline-block !important;
                        width: auto !important;
                        background-color: rgba(0, 255, 209, 0.15) !important;
                        color: $accentColor !important;
                        padding: 2px 6px;
                        border-radius: 4px;
                        font-weight: bold;
                    }
                    .highlight-critical {
                        background-color: rgba(255, 59, 48, 0.2) !important;
                        color: $redColor !important;
                        padding: 2px 6px;
                        border-radius: 4px;
                        font-weight: bold;
                    }
                    .report-footer {
                        text-align: center;
                        margin-top: 36px;
                        padding-bottom: 20px;
                        background-color: transparent !important;
                    }
                    .footer-divider {
                        height: 1px;
                        background: linear-gradient(90deg, transparent, rgba(0, 255, 209, 0.4), transparent) !important;
                        margin-bottom: 16px;
                    }
                    .footer-brand {
                        font-size: 13px;
                        color: $grayColor !important;
                        font-family: 'Montserrat', sans-serif !important;
                        font-weight: 600;
                        letter-spacing: 0.5px;
                        background-color: transparent !important;
                    }
                    .brand-highlight {
                        color: $accentColor !important;
                        font-weight: 800;
                        background-color: transparent !important;
                    }
                    .photo-gallery {
                        display: grid;
                        grid-template-columns: repeat(3, 1fr);
                        gap: 8px;
                        margin: 16px 0;
                        background-color: transparent !important;
                    }
                    .photo-item {
                        background-color: transparent !important;
                        border-radius: 8px;
                        overflow: hidden;
                        border: 1px solid rgba(0, 255, 209, 0.2);
                        text-align: center;
                    }
                    .report-img {
                        width: 100%;
                        height: 85px;
                        object-fit: cover;
                        display: block;
                    }
                    .photo-caption {
                        font-size: 10px;
                        color: $accentColor !important;
                        padding: 4px;
                        font-weight: 600;
                    }
                    .test-chart-box {
                        background-color: transparent !important;
                        border-radius: 12px;
                        padding: 14px;
                        margin: 16px 0;
                        border: 1px solid rgba(0, 255, 209, 0.25);
                    }
                    .chart-title-text {
                        font-size: 13px;
                        color: $textColor !important;
                        font-weight: bold;
                        margin-bottom: 6px;
                    }
                    .chart-legend-row {
                        font-size: 11px;
                        margin-bottom: 8px;
                    }
                    svg.inline-svg-chart {
                        width: 100%;
                        height: 125px;
                        overflow: visible;
                        background-color: transparent !important;
                    }
                    ul, ol {
                        padding-left: 22px !important;
                        margin-top: 6px !important;
                        margin-bottom: 18px !important;
                    }
                    li {
                        margin-bottom: 10px !important;
                        line-height: 1.6;
                    }
                    input[type="checkbox"] {
                        margin-right: 10px;
                        transform: scale(1.3);
                        accent-color: $accentColor;
                    }
                    .badge-success {
                        color: $accentColor !important;
                        font-weight: bold;
                    }
                    .badge-warning {
                        color: $orangeColor !important;
                        font-weight: bold;
                    }
                    .badge-error {
                        color: $redColor !important;
                        font-weight: bold;
                    }

                    @media print {
                        html, body {
                            background-color: #FFFFFF !important;
                            color: #000000 !important;
                            padding: 0 !important;
                        }
                        div, section, article, .card, table, tr, td, th, .test-chart-box, .photo-item, .passport-card {
                            background-color: #FFFFFF !important;
                            color: #000000 !important;
                            border-color: #DDDDDD !important;
                        }
                        .title, h2, h3, .brand-highlight, .chart-title-text, .passport-header {
                            color: #00806B !important;
                        }
                        p, li, .photo-caption, text, .passport-label, .passport-value {
                            color: #000000 !important;
                        }
                        polyline {
                            stroke-width: 3px !important;
                        }
                        .verdict-box {
                            border-color: #00806B !important;
                            background-color: #F8F8F8 !important;
                        }
                        .status-success {
                            background-color: #E6FBF7 !important;
                            color: #00806B !important;
                            border-color: #00806B !important;
                        }
                        .status-warning {
                            background-color: #FFF4E6 !important;
                            color: #D95300 !important;
                            border-color: #D95300 !important;
                        }
                        .status-error {
                            background-color: #FFE6E6 !important;
                            color: #D91A00 !important;
                            border-color: #D91A00 !important;
                        }
                    }
                </style>
            </head>
            <body>
                <div class="header-container">
                    <div class="title">$title</div>
                    <div class="timestamp">$timestamp</div>
                </div>
                <div class="divider"></div>

                <div class="content">
                    $processedBody
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private suspend fun formatAndCleanSpecs(rawSpecsMap: Map<String, String>?): String {
        val htmlSpecsMissing = getString(Res.string.html_specs_missing)
        if (rawSpecsMap.isNullOrEmpty()) return "<span style=\"color: rgba(255,255,255,0.5);\">$htmlSpecsMissing</span>"

        val ignoredKeys = listOf(
            "plant", "country", "check digit", "sequential number", "engine code",
            "model year", "series", "vehicle type", "manufacturer", "make", "model", "year",
            "vin", "zone", "market", "checksum", "factory", "error code", "error text", "error"
        )

        val cleanedMap = rawSpecsMap.filter { (k, v) ->
            val lowK = k.lowercase()
            val lowV = v.lowercase()
            val isIgnored = ignoredKeys.any { lowK.contains(it) || lowV.contains("error") }
            val isRedundantOrEmpty = lowV.isBlank() || lowV == "null" || lowV == "n/a" || lowV == "unknown"
            !isIgnored && !isRedundantOrEmpty
        }

        val entriesToDisplay = if (cleanedMap.isEmpty()) {
            rawSpecsMap.filter { (k, v) ->
                val lowK = k.lowercase()
                val lowV = v.lowercase()
                val isError = lowK.contains("error") || lowV.contains("error")
                !isError && v.isNotBlank() && lowV != "null"
            }
        } else {
            cleanedMap
        }

        if (entriesToDisplay.isEmpty()) return """<span style="color: rgba(255, 255, 255, 0.5);">$htmlSpecsMissing</span>"""

        return entriesToDisplay.entries.joinToString("") { (k, v) ->
            val formattedKey = k.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            """
            <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 4px; padding: 2px 0;">
                <span style="color: rgba(255, 255, 255, 0.5); font-size: 11px;">$formattedKey</span>
                <span style="color: inherit; font-size: 12px; font-weight: 600; text-align: right;">$v</span>
            </div>
            """.trimIndent()
        }
    }

    private suspend fun generateVehiclePassportHtml(data: PreSaleReportData, timestamp: String, isPrintLight: Boolean): String {
        val htmlVinNotScanned = getString(Res.string.html_vin_not_scanned)
        val htmlCarDefault = getString(Res.string.html_car_default)
        val htmlDtcNoErrors = getString(Res.string.html_dtc_no_errors)

        val vin = data.vinInfo?.vin ?: htmlVinNotScanned
        val brandModel = listOfNotNull(data.vinInfo?.brand, data.vinInfo?.model).joinToString(" ").ifEmpty { htmlCarDefault }
        val year = data.vinInfo?.year ?: "—"
        val specs = formatAndCleanSpecs(data.vinInfo?.specs)
        val dtcCount = data.dtcScan?.faults?.size ?: 0
        val dtcStatusText = if (dtcCount == 0) htmlDtcNoErrors else getString(Res.string.html_dtc_found, dtcCount.toString())
        val dtcStatusClass = if (dtcCount == 0) "badge-success" else "badge-error"

        val totalTests = data.multiAnalysis.size + data.dynamicCold.size + data.dynamicHotStationary.size + data.dynamicHotMotion.size
        val htmlPassportHeader = getString(Res.string.html_passport_header)
        val htmlPassportBrandModel = getString(Res.string.html_passport_brand_model)
        val htmlPassportVin = getString(Res.string.html_passport_vin)
        val htmlPassportSpecs = getString(Res.string.html_passport_specs)
        val htmlPassportDtc = getString(Res.string.html_passport_dtc)
        val htmlPassportTests = getString(Res.string.html_passport_tests)
        val htmlTestsCount = getString(Res.string.html_tests_count)
        val htmlPassportDate = getString(Res.string.html_passport_date)

        return """
            <div class="passport-card">
                <div class="passport-header">$htmlPassportHeader</div>
                <div class="passport-list">
                    <div class="passport-item">
                        <span class="passport-label">$htmlPassportBrandModel</span>
                        <span class="passport-value">$brandModel ($year р.)</span>
                    </div>
                    <div class="passport-item">
                        <span class="passport-label">$htmlPassportVin</span>
                        <span class="passport-value highlight-val">$vin</span>
                    </div>
                    <div class="passport-item">
                        <span class="passport-label">$htmlPassportSpecs</span>
                        <span class="passport-value">$specs</span>
                    </div>
                    <div class="passport-item">
                        <span class="passport-label">$htmlPassportDtc</span>
                        <span class="passport-value $dtcStatusClass">$dtcStatusText</span>
                    </div>
                    <div class="passport-item">
                        <span class="passport-label">$htmlPassportTests</span>
                        <span class="passport-value">$totalTests $htmlTestsCount</span>
                    </div>
                    <div class="passport-item">
                        <span class="passport-label">$htmlPassportDate</span>
                        <span class="passport-value">$timestamp</span>
                    </div>
                </div>
            </div>
        """.trimIndent()
    }

    private fun getTestKeywords(testKey: String): List<String> {
        return when (testKey) {
            "THROTTLE_SYNC" -> listOf("[INLINE_CHART:THROTTLE_SYNC]", "throttle_sync", "дросель", "педал", "синхронізаці")
            "IDLE_STABILITY" -> listOf("[INLINE_CHART:IDLE_STABILITY]", "idle_stability", "холост", "оберт")
            "STEP_LOAD" -> listOf("[INLINE_CHART:STEP_LOAD]", "step_load", "ступінчаст", "паливні корекці", "навантаженн")
            "KNOCK_SENSOR" -> listOf("[INLINE_CHART:KNOCK_SENSOR]", "knock_sensor", "детонаці", "уоз", "кути випередження")
            "CATALYST_EFFICIENCY" -> listOf("[INLINE_CHART:CATALYST_EFFICIENCY]", "catalyst_efficiency", "каталізатор", "лямбда", "o2")
            "DPF_DIFFERENTIAL" -> listOf("[INLINE_CHART:DPF_DIFFERENTIAL]", "dpf_differential", "сажов", "dpf", "протитиск")
            "BOOST_UNDER_LOAD" -> listOf("[INLINE_CHART:BOOST_UNDER_LOAD]", "boost_under_load", "турбін", "наддув", "map")
            "TRANSMISSION_SLIP" -> listOf("[INLINE_CHART:TRANSMISSION_SLIP]", "transmission_slip", "трансмісі", "акпп", "коробк", "буксуван")
            "FUEL_TRIMS_IN_MOTION" -> listOf("[INLINE_CHART:FUEL_TRIMS_IN_MOTION]", "fuel_trims_in_motion", "паливні корекції в русі", "корекці в русі", "паливн")
            "MISFIRE_MOTION_CHECK" -> listOf("[INLINE_CHART:MISFIRE_MOTION_CHECK]", "misfire_motion_check", "пропуск", "запалюван")
            else -> listOf("[INLINE_CHART:$testKey]", testKey.lowercase())
        }
    }

    private fun cleanFilePath(path: String): String {
        var p = path.trim()
        if (p.startsWith("file:", ignoreCase = true)) {
            p = p.substring(5)
        }
        while (p.startsWith("/")) {
            p = p.substring(1)
        }
        return "/$p"
    }

    private fun formatFileUri(path: String): String {
        if (path.isBlank()) return ""
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val clean = cleanFilePath(path)
        return "file://$clean"
    }

    private suspend fun generatePhotoGalleryHtml(photos: List<PhotoReportData>): String {
        val htmlPhotosMissing = getString(Res.string.html_photos_missing)
        if (photos.isEmpty()) return "<p><i>$htmlPhotosMissing</i></p>"

        val sb = StringBuilder()
        sb.append("""<div class="photo-gallery">""")
        photos.forEach { photo ->
            val src = formatFileUri(photo.path)
            sb.append("""
                <div class="photo-item">
                    <img src="$src" alt="${photo.category}" class="report-img"/>
                    <div class="photo-caption">${photo.category}</div>
                </div>
            """.trimIndent())
        }
        sb.append("</div>")
        return sb.toString()
    }

    private data class ChartSeries(
        val label: String,
        val color: String,
        val samples: List<PidSample>
    )

    private suspend fun generateAllTestCharts(data: PreSaleReportData): Map<String, String> {
        val result = mutableMapOf<String, String>()

        data.dynamicCold[ColdAnalysisType.THROTTLE_SYNC]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val pedal = allSamples.filter { it.pid == "0149" || it.pid == "49" }
            val throttle = allSamples.filter { it.pid == "0111" || it.pid == "11" }
            if (pedal.isNotEmpty() || throttle.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_throttle_sync_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_pedal), "#00B2FF", pedal),
                        ChartSeries(getString(Res.string.chart_valve), "#00FFD1", throttle)
                    ),
                    "%"
                )
                result["THROTTLE_SYNC"] = chart
            }
        }

        data.dynamicHotStationary[StationaryHotAnalysisType.IDLE_STABILITY]?.let { res ->
            val json = res.rawData["samples"]
            val samples = AnalysisResultData.decodeSamples(json).filter { it.pid == "010C" || it.pid == "0C" }
            if (samples.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_idle_title),
                    listOf(ChartSeries(getString(Res.string.chart_rpm), "#00FFD1", samples)),
                    " RPM"
                )
                result["IDLE_STABILITY"] = chart
            }
        }

        data.dynamicHotStationary[StationaryHotAnalysisType.STEP_LOAD]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val stft = allSamples.filter { it.pid == "0106" || it.pid == "06" }
            val ltft = allSamples.filter { it.pid == "0107" || it.pid == "07" }
            if (stft.isNotEmpty() || ltft.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_step_load_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_stft), "#00FFD1", stft),
                        ChartSeries(getString(Res.string.chart_ltft), "#FF6B00", ltft)
                    ),
                    "%"
                )
                result["STEP_LOAD"] = chart
            }
        }

        data.dynamicHotStationary[StationaryHotAnalysisType.KNOCK_SENSOR]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val rpm = allSamples.filter { it.pid == "010C" || it.pid == "0C" }
            val timing = allSamples.filter { it.pid == "010E" || it.pid == "0E" }
            if (rpm.isNotEmpty() || timing.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_knock_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_timing), "#00FFD1", timing),
                        ChartSeries(getString(Res.string.chart_rpm), "#FFFFFF", rpm)
                    ),
                    "°"
                )
                result["KNOCK_SENSOR"] = chart
            }
        }

        data.dynamicHotStationary[StationaryHotAnalysisType.CATALYST_EFFICIENCY]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val o2s1 = allSamples.filter { it.pid == "0114" || it.pid == "14" }
            val o2s2 = allSamples.filter { it.pid == "0115" || it.pid == "15" }
            if (o2s1.isNotEmpty() || o2s2.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_catalyst_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_o2_pre), "#FF6B00", o2s1),
                        ChartSeries(getString(Res.string.chart_o2_post), "#00FFD1", o2s2)
                    ),
                    " V"
                )
                result["CATALYST_EFFICIENCY"] = chart
            }
        }

        data.dynamicHotStationary[StationaryHotAnalysisType.DPF_DIFFERENTIAL]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val dpf = allSamples.filter { it.pid == "017A" || it.pid == "7A" }
            val rpm = allSamples.filter { it.pid == "010C" || it.pid == "0C" }
            if (dpf.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_dpf_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_dpf), "#FF6B00", dpf),
                        ChartSeries(getString(Res.string.chart_rpm), "#FFFFFF", rpm)
                    ),
                    " kPa"
                )
                result["DPF_DIFFERENTIAL"] = chart
            }
        }

        data.dynamicHotMotion[MotionAnalysisType.BOOST_UNDER_LOAD]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val boost = allSamples.filter { it.pid == "010B" || it.pid == "0B" }
            val throttle = allSamples.filter { it.pid == "0111" || it.pid == "11" }
            if (boost.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_boost_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_map), "#00FFD1", boost),
                        ChartSeries(getString(Res.string.chart_throttle_gas), "#FF6B00", throttle)
                    ),
                    " kPa"
                )
                result["BOOST_UNDER_LOAD"] = chart
            }
        }

        data.dynamicHotMotion[MotionAnalysisType.TRANSMISSION_SLIP]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val speed = allSamples.filter { it.pid == "010D" || it.pid == "0D" }
            val rpm = allSamples.filter { it.pid == "010C" || it.pid == "0C" }
            if (speed.isNotEmpty() || rpm.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_transmission_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_speed), "#00FFD1", speed),
                        ChartSeries(getString(Res.string.chart_rpm), "#FFFFFF", rpm)
                    ),
                    " km/h"
                )
                result["TRANSMISSION_SLIP"] = chart
            }
        }

        data.dynamicHotMotion[MotionAnalysisType.FUEL_TRIMS_IN_MOTION]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val stft = allSamples.filter { it.pid == "0106" || it.pid == "06" }
            val ltft = allSamples.filter { it.pid == "0107" || it.pid == "07" }
            if (stft.isNotEmpty() || ltft.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_trims_motion_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_stft_motion), "#00FFD1", stft),
                        ChartSeries(getString(Res.string.chart_ltft_motion), "#FF6B00", ltft)
                    ),
                    "%"
                )
                result["FUEL_TRIMS_IN_MOTION"] = chart
            }
        }

        data.dynamicHotMotion[MotionAnalysisType.MISFIRE_MOTION_CHECK]?.let { res ->
            val json = res.rawData["samples"]
            val allSamples = AnalysisResultData.decodeSamples(json)
            val rpm = allSamples.filter { it.pid == "010C" || it.pid == "0C" }
            val timing = allSamples.filter { it.pid == "010E" || it.pid == "0E" }
            if (rpm.isNotEmpty() || timing.isNotEmpty()) {
                val chart = buildMultiSeriesChart(
                    getString(Res.string.chart_misfire_title),
                    listOf(
                        ChartSeries(getString(Res.string.chart_timing_motion), "#00FFD1", timing),
                        ChartSeries(getString(Res.string.chart_rpm), "#FFFFFF", rpm)
                    ),
                    "°"
                )
                result["MISFIRE_MOTION_CHECK"] = chart
            }
        }

        return result
    }

    internal fun roundVal(v: Float): String {
        val i = v.toInt()
        return if (v == i.toFloat()) i.toString() else ((v * 10).toInt() / 10f).toString()
    }

    private fun buildMultiSeriesChart(title: String, seriesList: List<ChartSeries>, unit: String): String {
        val activeSeries = seriesList.filter { it.samples.isNotEmpty() }
        if (activeSeries.isEmpty()) return ""

        val allSamples = activeSeries.flatMap { it.samples }
        val minVal = allSamples.minOf { it.v }
        val maxVal = allSamples.maxOf { it.v }
        val range = if (maxVal - minVal < 0.001f) 1.0f else maxVal - minVal

        val width = 340
        val height = 125
        val padLeft = 45
        val padRight = 15
        val padTop = 15
        val padBottom = 25

        val chartW = width - padLeft - padRight
        val chartH = height - padTop - padBottom

        val midVal = (minVal + maxVal) / 2f
        val maxTimeMs = allSamples.maxOfOrNull { it.t } ?: 1L

        val legendHtml = activeSeries.joinToString(" &nbsp;|&nbsp; ") { s ->
            val lastVal = s.samples.lastOrNull()?.v ?: 0f
            val formattedLast = roundVal(lastVal)
            """<span style="color:${s.color}; font-weight:bold;">■ ${s.label}: $formattedLast$unit</span>"""
        }

        val yMaxStr = roundVal(maxVal)
        val yMidStr = roundVal(midVal)
        val yMinStr = roundVal(minVal)

        val gridSvg = """
            <line x1="$padLeft" y1="$padTop" x2="${width - padRight}" y2="$padTop" stroke="rgba(255,255,255,0.12)" stroke-dasharray="3,3"/>
            <text x="${padLeft - 5}" y="${padTop + 4}" font-size="9" text-anchor="end" fill="#9EABA9">$yMaxStr$unit</text>

            <line x1="$padLeft" y1="${padTop + chartH / 2}" x2="${width - padRight}" y2="${padTop + chartH / 2}" stroke="rgba(255,255,255,0.12)" stroke-dasharray="3,3"/>
            <text x="${padLeft - 5}" y="${padTop + chartH / 2 + 3}" font-size="9" text-anchor="end" fill="#9EABA9">$yMidStr$unit</text>

            <line x1="$padLeft" y1="${padTop + chartH}" x2="${width - padRight}" y2="${padTop + chartH}" stroke="rgba(255,255,255,0.12)" stroke-dasharray="3,3"/>
            <text x="${padLeft - 5}" y="${padTop + chartH + 3}" font-size="9" text-anchor="end" fill="#9EABA9">$yMinStr$unit</text>

            <text x="$padLeft" y="${height - 5}" font-size="9" text-anchor="start" fill="#9EABA9">0s</text>
            <text x="${padLeft + chartW / 2}" y="${height - 5}" font-size="9" text-anchor="middle" fill="#9EABA9">${(maxTimeMs / 2000)}s</text>
            <text x="${width - padRight}" y="${height - 5}" font-size="9" text-anchor="end" fill="#9EABA9">${(maxTimeMs / 1000)}s</text>
        """.trimIndent()

        val polylinesSvg = StringBuilder()
        activeSeries.forEach { s ->
            val points = s.samples.mapIndexed { index, sample ->
                val x = padLeft + (index.toFloat() / (s.samples.size - 1).coerceAtLeast(1)) * chartW
                val y = padTop + chartH - ((sample.v - minVal) / range) * chartH
                "$x,$y"
            }.joinToString(" ")

            polylinesSvg.append("""<polyline fill="none" stroke="${s.color}" stroke-width="2.5" points="$points" stroke-linecap="round" stroke-linejoin="round"/>""")

            val minSample = s.samples.minByOrNull { it.v }
            val maxSample = s.samples.maxByOrNull { it.v }
            val lastSample = s.samples.lastOrNull()

            listOfNotNull(minSample, maxSample, lastSample).distinctBy { it.t }.forEach { pt ->
                val idx = s.samples.indexOf(pt)
                if (idx != -1) {
                    val x = padLeft + (idx.toFloat() / (s.samples.size - 1).coerceAtLeast(1)) * chartW
                    val y = padTop + chartH - ((pt.v - minVal) / range) * chartH
                    val valStr = roundVal(pt.v)

                    polylinesSvg.append("""
                        <circle cx="$x" cy="$y" r="3" fill="${s.color}" stroke="#121817" stroke-width="1"/>
                        <text x="$x" y="${(y - 5).coerceAtLeast(padTop + 8f)}" fill="${s.color}" font-size="8.5" font-weight="bold" text-anchor="middle">$valStr</text>
                    """.trimIndent())
                }
            }
        }

        return """
            <div class="test-chart-box">
                <div class="chart-title-text">$title</div>
                <div class="chart-legend-row">$legendHtml</div>
                <svg viewBox="0 0 $width $height" class="inline-svg-chart">
                    $gridSvg
                    $polylinesSvg
                </svg>
            </div>
        """.trimIndent()
    }

    internal fun getPidName(pid: String): String {
        return when (pid) {
            "010C", "0C" -> "Engine RPM"
            "0105", "05" -> "Coolant Temp"
            "010E", "0E" -> "Ignition Timing Advance"
            "0106", "06" -> "Short Term Fuel Trim (STFT)"
            "0107", "07" -> "Long Term Fuel Trim (LTFT)"
            "0111", "11" -> "Throttle Position"
            "0149", "49" -> "Accelerator Pedal Position D"
            "0142", "42" -> "Control Module Voltage"
            "010B", "0B" -> "Intake Manifold MAP Pressure"
            "0133", "33" -> "Barometric Pressure"
            "0114", "14" -> "O2 Sensor Bank 1 Sensor 1"
            "0115", "15" -> "O2 Sensor Bank 1 Sensor 2"
            "017A", "7A" -> "DPF Differential Pressure"
            "010D", "0D" -> "Vehicle Speed"
            "0112", "12" -> "Secondary Air Status"
            "0131", "31" -> "Distance Since Codes Cleared"
            else -> "PID $pid"
        }
    }

    internal fun enhanceScoreBadgeInHtml(html: String): String {
        val cardRegex = Regex("(?s)(<div[^>]*class=\"[^\"]*score-badge-card[^\"]*\"[^>]*>)(.*?)(</div>)", RegexOption.IGNORE_CASE)
        return cardRegex.replace(html) { match ->
            val openTag = match.groupValues[1]
            val content = match.groupValues[2]
            val closeTag = match.groupValues[3]

            val numMatch = Regex("(\\d+)\\s*(/\\s*100|out of 100)", RegexOption.IGNORE_CASE).find(content)
            val scoreVal = numMatch?.groupValues?.get(1)?.toIntOrNull()
                ?: Regex("\\b(\\d{1,3})\\b").find(content)?.groupValues?.get(1)?.toIntOrNull() ?: 70

            val colorHex = when {
                scoreVal >= 80 -> "#00C853"
                scoreVal >= 50 -> "#FFD600"
                else -> "#FF3B30"
            }

            val rgbaBg = when (colorHex) {
                "#00C853" -> "rgba(0, 200, 83, 0.1)"
                "#FFD600" -> "rgba(255, 214, 0, 0.1)"
                else -> "rgba(255, 59, 48, 0.1)"
            }

            val styleInjection = "border: 2px solid $colorHex !important; background-color: $rgbaBg !important;"
            val styledOpenTag = if (!openTag.contains("style=")) {
                openTag.replace("class=\"", "style=\"$styleInjection\" class=\"")
            } else {
                openTag.replace("style=\"", "style=\"$styleInjection ")
            }

            val updatedContent = if (numMatch != null && !content.contains("<span")) {
                content.replace(numMatch.value, "<span style=\"color: $colorHex !important; font-size: 26px !important; font-weight: 800 !important;\">${numMatch.groupValues[1]}</span>${numMatch.groupValues[2]}")
            } else if (!content.contains("<span")) {
                content.replace(Regex("\\b($scoreVal)\\b"), "<span style=\"color: $colorHex !important; font-size: 26px !important; font-weight: 800 !important;\">$scoreVal</span>")
            } else {
                content.replace(Regex("(<span[^>]*>)(.*?)(</span>)"), "<span style=\"color: $colorHex !important; font-size: 26px !important; font-weight: 800 !important;\">$2</span>")
            }

            "$styledOpenTag$updatedContent$closeTag"
        }
    }

    internal fun extractAiScore(text: String?): Int? {
        if (text.isNullOrBlank()) return null
        val regex1 = Regex("<span>(\\d+)</span>\\s*/\\s*100", RegexOption.IGNORE_CASE)
        regex1.find(text)?.groupValues?.get(1)?.toIntOrNull()?.let { return it }

        val regex2 = Regex("CONDITION SCORE:?\\s*(?:<span>)?(\\d+)(?:</span>)?\\s*/\\s*100", RegexOption.IGNORE_CASE)
        regex2.find(text)?.groupValues?.get(1)?.toIntOrNull()?.let { return it }

        val regex3 = Regex("(\\d+)\\s*/\\s*100", RegexOption.IGNORE_CASE)
        regex3.find(text)?.groupValues?.get(1)?.toIntOrNull()?.let { return it }

        val regex4 = Regex("SCORE:?\\s*(\\d+)", RegexOption.IGNORE_CASE)
        regex4.find(text)?.groupValues?.get(1)?.toIntOrNull()?.let { return it }

        return null
    }

    internal fun getScoreColor(score: Int): Color {
        return when {
            score >= 80 -> AppGreen
            score >= 50 -> AppYellow
            else -> AppRed
        }
    }
}
