package com.matvappstudio.brrrum.presentation.connect.choose_type

import android.content.DialogInterface
import android.view.View
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.databinding.DialogChooseConnectionTypeBinding
import com.matvappstudio.brrrum.presentation.base.BaseDialog


enum class ConnectionType {
    WIFI, BLUETOOTH
}

class ChooseConnectionTypeDialog(
    private val onSelected: (ConnectionType) -> Unit,
    private var onCancel: () -> Unit
) : BaseDialog<DialogChooseConnectionTypeBinding>() {

    override fun getDialogTag() = ChooseConnectionTypeDialog::class.simpleName

    override fun getLayoutResId() = R.layout.dialog_choose_connection_type

    override fun hasBlur() = true

    override fun getViewBinding(view: View) = DialogChooseConnectionTypeBinding.bind(view)

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onCancel()
    }

    override fun setUp(view: View) {
        super.setUp(view)
        binding.apply {
            btnBt.setOnClickListener {
                onSelected(ConnectionType.BLUETOOTH)
                onCancel = {}
                dismissDialog()
            }
            btnWifi.setOnClickListener {
                onSelected(ConnectionType.WIFI)
                onCancel = {}
                dismissDialog()
            }
        }
    }
}
