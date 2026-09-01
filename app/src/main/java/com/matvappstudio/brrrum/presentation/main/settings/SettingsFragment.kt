package com.matvappstudio.brrrum.presentation.main.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.matvappstudio.brrrum.BuildConfig
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.databinding.FragmentSettingsBinding
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.presentation.base.startActivityWithFragment
import com.matvappstudio.brrrum.presentation.dialog.AppAlertDialog
import com.matvappstudio.brrrum.presentation.dialog.ButtonStyle
import com.matvappstudio.brrrum.presentation.dialog.DialogButton
import com.matvappstudio.brrrum.presentation.dialog.SelectionListDialog
import com.matvappstudio.brrrum.utils.CustomToast
import com.matvappstudio.brrrum.utils.preventMultiTap
import org.koin.android.ext.android.inject

class SettingsFragment : BaseFragment<FragmentSettingsBinding>() {
    
    private val prefs: PrefsRepo by inject()

    override fun getViewBinding() = FragmentSettingsBinding.inflate(layoutInflater)
    override fun isScrollable() = true

    override fun setUp() {
        binding.apply {
            updateUi()

            val languages = listOf(
                SelectionListDialog.SelectionItem("en", getString(R.string.settings_language_en)),
                SelectionListDialog.SelectionItem("fr", getString(R.string.settings_language_fr)),
                SelectionListDialog.SelectionItem("es", getString(R.string.settings_language_es)),
                SelectionListDialog.SelectionItem("uk", getString(R.string.settings_language_uk)),
                SelectionListDialog.SelectionItem("ru", getString(R.string.settings_language_ru)))

            val units = listOf(
                SelectionListDialog.SelectionItem("metric", getString(R.string.settings_units_metric)),
                SelectionListDialog.SelectionItem("imperial", getString(R.string.settings_units_imperial))
            )

            txtvVersion.text = getString(R.string.settings_version, BuildConfig.VERSION_NAME)
            btnLanguage.setOnClickListener {
                it.preventMultiTap {
                    SelectionListDialog(
                        getString(R.string.settings_select_language),
                        languages,
                        initialSelectedIds = listOf(prefs.language)
                    ) { items ->
                        val it = items.first()
                        prefs.language = it.id
                        updateUi()
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(it.id))
                        CustomToast.showToast(requireContext(), getString(R.string.settings_language_changed_to, it.title))
                    }.show(childFragmentManager)
                }
            }

            btnPidSets.setOnClickListener {
                startActivityWithFragment(
                    com.matvappstudio.brrrum.presentation.main.settings.pid_sets.PidSetsFragment::class.java,
                    getString(R.string.settings_pid_sets)
                )
            }

            btnUnits.setOnClickListener {
                it.preventMultiTap {
                    SelectionListDialog(
                        getString(R.string.settings_select_units),
                        units,
                        initialSelectedIds = listOf(if (prefs.isMetric) "metric" else "imperial")
                    ) { items ->
                        val it = items.first()
                        prefs.isMetric = it.id == "metric"
                        updateUi()
                        requireContext().startService(Intent(requireContext(), com.matvappstudio.brrrum.obd.ObdService::class.java).apply {
                            action = com.matvappstudio.brrrum.obd.ObdService.ACTION_UPDATE_UNITS
                        })
                    }.show(childFragmentManager)
                }
            }

            switchAutoRun.isChecked = prefs.isAutoRun
            switchAutoRun.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    AppAlertDialog.Builder()
                        .setTitle(getString(R.string.dialog_auto_run_title))
                        .setSubtitle(getString(R.string.dialog_auto_run_subtitle))
                        .addButton(DialogButton(getString(R.string.btn_ok), ButtonStyle.ButtonMain))
                        .build().show(childFragmentManager)
                }
                prefs.isAutoRun = isChecked
            }
            containerSwitchAutorun.setOnClickListener {
                switchAutoRun.toggle()
            }

            switchHistory.isChecked = prefs.isHistoryEnabled
            switchHistory.setOnCheckedChangeListener { _, isChecked ->
                prefs.isHistoryEnabled = isChecked
            }
            containerSwitchHistory.setOnClickListener {
                switchHistory.toggle()
            }

            switchNotifications.isChecked = prefs.isNotificationsEnabled
            switchNotifications.setOnCheckedChangeListener { _, isChecked ->
                prefs.isNotificationsEnabled = isChecked
                if (!isChecked) {
                    AppAlertDialog.Builder()
                        .setTitle(getString(R.string.dialog_title_disable_notifications))
                        .setSubtitle(getString(R.string.dialog_subtitle_disable_notifications))
                        .addButton(DialogButton(getString(R.string.btn_ok), ButtonStyle.ButtonOrange))
                        .addButton(DialogButton(getString(R.string.cancel), ButtonStyle.ButtonMain) {
                            prefs.isNotificationsEnabled = true
                            switchNotifications.isChecked = true
                        })
                        .build().show(childFragmentManager)
                }
            }
            containerSwitchNotifications.setOnClickListener {
                switchNotifications.toggle()
            }

            switchSound.isChecked = prefs.isSoundEnabled
            switchSound.setOnCheckedChangeListener { _, isChecked ->
                prefs.isSoundEnabled = isChecked
            }


            switchAppPerfomance.isChecked = prefs.isOptimizePerformance
            switchAppPerfomance.setOnCheckedChangeListener { _, isChecked ->
                prefs.isOptimizePerformance = isChecked
                if (!isChecked) {
                    AppAlertDialog.Builder()
                        .setTitle(getString(R.string.title_optimize_performance))
                        .setSubtitle(getString(R.string.dialog_subtitle_optimize_performance))
                        .addButton(DialogButton(getString(R.string.btn_ok), ButtonStyle.ButtonOrange))
                        .addButton(DialogButton(getString(R.string.cancel), ButtonStyle.ButtonMain) {
                            prefs.isOptimizePerformance = true
                            switchAppPerfomance.isChecked = true
                        })
                        .build().show(childFragmentManager)
                }
            }
            containerSwitchOptimizePerformance.setOnClickListener {
                switchAppPerfomance.toggle()
            }

            btnSupport.setOnClickListener {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_EMAIL, arrayOf("matvappstudio@gmail.com"))
                    putExtra(Intent.EXTRA_SUBJECT, "")
                    putExtra(Intent.EXTRA_TEXT, "\n\nDevice Model: ${Build.BRAND} ${Build.MODEL}\nSystem Version: ${Build.VERSION.RELEASE}")
                }
                startActivity(intent)
            }
        }
    }

    private fun updateUi() {
        binding.txtvCurrentLanguage.text = when(prefs.language) {
            "en" -> getString(R.string.settings_language_en)
            "fr" -> getString(R.string.settings_language_fr)
            "es" -> getString(R.string.settings_language_es)
            "uk" -> getString(R.string.settings_language_uk)
            "ru" -> getString(R.string.settings_language_ru)
            else -> getString(R.string.settings_language_en)
        }
        binding.txtvCurrentUnits.text = if (prefs.isMetric) 
            getString(R.string.settings_units_metric) 
        else 
            getString(R.string.settings_units_imperial)
    }
}