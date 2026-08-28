package com.matvappstudio.obdapp.presentation.connect.choose_device

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogWifiDevicesBinding
import com.matvappstudio.obdapp.presentation.base.BaseBottomSheetDialog
import com.matvappstudio.obdapp.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.obdapp.utils.adapter.SRAdapter

class ChooseWifiDeviceDialog(
    private val selectListener: (ScanResult) -> Unit,
    var onCancelListener: () -> Unit = {}
) : BaseBottomSheetDialog<DialogWifiDevicesBinding>() {

    override fun getViewBinding() = DialogWifiDevicesBinding.inflate(layoutInflater)
    override fun getDialogTag() = "ChooseWifiDeviceDialog"

    private lateinit var wifiManager: WifiManager
    private lateinit var adapter: SRAdapter<ScanResult>

    override fun setUp() {
        binding.apply {
            adapter = recyclerWifiDevices.setUpSimple(
                R.layout.item_wifi_device,
                WifiDeviceViewHolder::class.java,
                onClickListener = { onSelect(it) }
            )
            initWifi()
            startScan()
        }
    }

    @SuppressLint("MissingPermission")
    private fun onSelect(scanResult: ScanResult) {
        val isConfigured = wifiManager.configuredNetworks?.any { it.SSID == "\"${scanResult.SSID}\"" } == true
        val isOpen = scanResult.capabilities.let { 
            !it.contains("WEP", true) && !it.contains("WPA", true) && !it.contains("PSK", true) 
        }

        if (isConfigured || isOpen) {
            selectListener(scanResult)
            onCancelListener = {}
            dismissDialog()
        } else {
            WifiConnectionDialog(scanResult) { result, password ->
                selectListener(result)
                onCancelListener = {}
                dismissDialog()
            }.show(childFragmentManager)
        }
    }

    private fun initWifi() {
        wifiManager = requireActivity().applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        ContextCompat.registerReceiver(
            requireActivity(),
            wifiReceiver,
            IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    @SuppressLint("MissingPermission")
    private fun startScan() {
        wifiManager.startScan()
        updateList()
    }

    @SuppressLint("MissingPermission")
    private fun updateList() {
        val results = wifiManager.scanResults
        adapter.setItems(results.toMutableList())
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            requireActivity().unregisterReceiver(wifiReceiver)
        } catch (e: Exception) {}
    }

    override fun onCancel(dialog: android.content.DialogInterface) {
        super.onCancel(dialog)
        onCancelListener()
    }

    private val wifiReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent?.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                updateList()
            }
        }
    }
}