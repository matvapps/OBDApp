package com.matvappstudio.obdapp.presentation.main.garage.add_car

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.WebSettings
import com.matvappstudio.obdapp.databinding.FragmentInitStringInfoBinding
import com.matvappstudio.obdapp.presentation.base.BaseFragment

class InitStringInfoFragment : BaseFragment<FragmentInitStringInfoBinding>() {

    override fun getViewBinding(): FragmentInitStringInfoBinding =
        FragmentInitStringInfoBinding.inflate(layoutInflater)

    @SuppressLint("SetJavaScriptEnabled")
    override fun setUp() {
        val atCommands = loadAssetText("html/AT_commands_list.html")
        val obdProtocols = loadAssetText("html/OBD_protocol_list.html")

        val css = """
            <style>
                @font-face {
                    font-family: 'Montserrat';
                    src: url('file:///android_res/font/montserrat_medium.ttf');
                    font-weight: normal;
                }
                @font-face {
                    font-family: 'Montserrat';
                    src: url('file:///android_res/font/montserrat_bold.ttf');
                    font-weight: bold;
                }
                body {
                    background-color: #091210;
                    color: #FFFFFF;
                    font-family: 'Montserrat', sans-serif;
                    padding: 16px;
                    margin: 0;
                    font-size: 14px;
                    line-height: 1.4;
                    word-wrap: break-word;
                }
                h3 {
                    color: #00FFD1;
                    font-family: 'Montserrat', sans-serif;
                    font-weight: bold;
                    margin-top: 24px;
                    margin-bottom: 12px;
                    text-transform: uppercase;
                    border-left: 4px solid #00FFD1;
                    padding-left: 8px;
                }
                table {
                    width: 100%;
                    table-layout: auto;
                    border-collapse: separate;
                    border-spacing: 0;
                    margin-bottom: 16px;
                    border: 1px solid #1A2624;
                    border-radius: 8px;
                    overflow: hidden;
                }
                th {
                    background-color: #1A2624;
                    color: #00FFD1;
                    text-align: left;
                    padding: 10px 8px;
                    font-size: 11px;
                    text-transform: uppercase;
                }
                td {
                    border-top: 1px solid #1A2624;
                    padding: 10px 8px;
                    vertical-align: top;
                    font-size: 13px;
                }
                tr:nth-child(even) {
                    background-color: #0D1A18;
                }
                b {
                    color: #00FFD1;
                }
            </style>
        """.trimIndent()

        val fullHtml = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                $css
            </head>
            <body>
                <h3>ELM327 AT Commands</h3>
                $atCommands
                <h3>OBD Protocols</h3>
                $obdProtocols
            </body>
            </html>
        """.trimIndent()

        binding.webView.apply {
            setBackgroundColor(Color.TRANSPARENT)
            settings.apply {
                javaScriptEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = false
                displayZoomControls = false
                builtInZoomControls = false
                cacheMode = WebSettings.LOAD_NO_CACHE
            }
            loadDataWithBaseURL("file:///android_asset/", fullHtml, "text/html", "UTF-8", null)
        }
    }

    private fun loadAssetText(fileName: String): String {
        return try {
            requireContext().assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            ""
        }
    }
}
