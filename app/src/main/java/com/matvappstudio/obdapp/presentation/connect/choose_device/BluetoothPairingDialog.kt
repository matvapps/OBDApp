package com.matvappstudio.obdapp.presentation.connect.choose_device

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.view.View
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogBluetoothPairingBinding
import com.matvappstudio.obdapp.presentation.base.BaseDialog
import com.matvappstudio.obdapp.utils.CustomToast

class BluetoothPairingDialog(
    private val device: BluetoothDevice,
    private val pairListener: (BluetoothDevice, String) -> Unit
) : BaseDialog<DialogBluetoothPairingBinding>() {

    override fun getDialogTag() = "BluetoothPairingDialog"
    override fun getLayoutResId() = R.layout.dialog_bluetooth_pairing
    override fun hasBlur() = true
    override fun hasDim() = true
    override fun getViewBinding(view: View) = DialogBluetoothPairingBinding.bind(view)

    @SuppressLint("MissingPermission")
    override fun setUp(view: View) {
        super.setUp(view)
        binding.apply {
            txtvDeviceName.text = device.name ?: device.address
            
            btnCancel.setOnClickListener { dismissDialog() }
            
            btnPair.setOnClickListener {
                val pin = etPin.text.toString()
                if (pin.isNotEmpty()) {
                    pairListener(device, pin)
                    dismissDialog()
                } else {
                    CustomToast.showToast(requireContext(), "Please enter PIN")
                }
            }
        }
    }
}