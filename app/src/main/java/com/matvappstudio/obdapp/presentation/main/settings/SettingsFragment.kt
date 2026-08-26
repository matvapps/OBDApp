package com.matvappstudio.obdapp.presentation.main.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.matvappstudio.obdapp.BuildConfig
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.data.local.prefs.PrefsRepo
import com.matvappstudio.obdapp.databinding.FragmentSettingsBinding
import com.matvappstudio.obdapp.presentation.base.BaseFragment
import com.matvappstudio.obdapp.presentation.base.startActivityWithFragment
import com.matvappstudio.obdapp.presentation.dialog.AppAlertDialog
import com.matvappstudio.obdapp.presentation.dialog.ButtonStyle
import com.matvappstudio.obdapp.presentation.dialog.DialogButton
import com.matvappstudio.obdapp.presentation.dialog.SelectionListDialog
import com.matvappstudio.obdapp.utils.CustomToast
import com.matvappstudio.obdapp.utils.preventMultiTap

class SettingsFragment : BaseFragment<FragmentSettingsBinding>() {
    
    private lateinit var prefs: PrefsRepo

    override fun getViewBinding() = FragmentSettingsBinding.inflate(layoutInflater)

    override fun setUp() {
        prefs = PrefsRepo(requireContext())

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
                    com.matvappstudio.obdapp.presentation.main.settings.pid_sets.PidSetsFragment::class.java,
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
                        requireContext().startService(Intent(requireContext(), com.matvappstudio.obdapp.obd.ObdService::class.java).apply {
                            action = com.matvappstudio.obdapp.obd.ObdService.ACTION_UPDATE_UNITS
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

            switchNotifications.isChecked = prefs.isNotificationsEnabled
            switchNotifications.setOnCheckedChangeListener { _, isChecked ->
                prefs.isNotificationsEnabled = isChecked
                if (!isChecked) {
                    AppAlertDialog.Builder()
                        .setTitle(getString(R.string.dialog_title_disable_notifications))
                        .setSubtitle(getString(R.string.dialog_subtitle_disable_notifications))
                        .addButton(DialogButton(getString(R.string.btn_ok), ButtonStyle.ButtonOrange))
                        .addButton(DialogButton(getString(R.string.cancel), ButtonStyle.ButtonMain) {
                            switchNotifications.isChecked = true
                        })
                        .build().show(childFragmentManager)
                }
            }

            switchSound.isChecked = prefs.isSoundEnabled
            switchSound.setOnCheckedChangeListener { _, isChecked ->
                prefs.isSoundEnabled = isChecked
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