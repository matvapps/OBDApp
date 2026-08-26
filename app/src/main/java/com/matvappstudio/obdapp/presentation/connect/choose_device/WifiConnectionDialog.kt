package com.matvappstudio.obdapp.presentation.connect.choose_device

import android.net.wifi.ScanResult
import android.view.View
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogWifiConnectionBinding
import com.matvappstudio.obdapp.presentation.base.BaseDialog
import com.matvappstudio.obdapp.utils.CustomToast

class WifiConnectionDialog(
    private val scanResult: ScanResult,
    private val connectListener: (ScanResult, String) -> Unit
) : BaseDialog<DialogWifiConnectionBinding>() {

    override fun getDialogTag() = "WifiConnectionDialog"
    override fun getLayoutResId() = R.layout.dialog_wifi_connection
    override fun hasBlur() = true
    override fun hasDim() = true
    override fun getViewBinding(view: View) = DialogWifiConnectionBinding.bind(view)

    override fun setUp(view: View) {
        super.setUp(view)
        binding.apply {
            txtvSsid.text = scanResult.SSID
            btnCancel.setOnClickListener { dismissDialog() }
            btnConnect.setOnClickListener {
                val password = etPassword.text.toString()
                if (password.isNotEmpty()) {
                    connectListener(scanResult, password)
                    dismissDialog()
                } else {
                    CustomToast.showToast(requireContext(), "Please enter password")
                }
            }
        }
    }
}