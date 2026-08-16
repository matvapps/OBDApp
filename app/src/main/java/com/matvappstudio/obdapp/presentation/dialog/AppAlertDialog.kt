package com.matvappstudio.obdapp.presentation.dialog

import android.view.ContextThemeWrapper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import androidx.annotation.StyleRes
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogAppAlertBinding
import com.matvappstudio.obdapp.presentation.base.BaseDialog
import com.matvappstudio.obdapp.utils.dpToPx


enum class ButtonStyle(@StyleRes val styleId: Int) {
    ButtonMain(R.style.BtnMain),
    ButtonOrange(R.style.BtnMain_Orange),
    ButtonStrokeAccent(R.style.BtnMain_Stroke_Accent)
}

class DialogButton(
    val text: String,
    val style: ButtonStyle = ButtonStyle.ButtonMain,
    val onClick: () -> Unit = {}
)


class AppAlertDialog(
    val title: String?,
    val subtitle: CharSequence?,
    val btnList: MutableList<DialogButton> = mutableListOf()
) : BaseDialog<DialogAppAlertBinding>() {
    override fun getViewBinding(view: View) = DialogAppAlertBinding.bind(view)
    override fun getDialogTag() = AppAlertDialog::class.simpleName
    override fun getLayoutResId() = R.layout.dialog_app_alert
    override fun hasBlur() = true

    class Builder {
        private var title: String? = null
        private var subtitle: CharSequence? = null
        private val btnList: MutableList<DialogButton> = mutableListOf()

        fun setTitle(title: String) = apply { this.title = title }
        fun setSubtitle(subtitle: CharSequence) = apply { this.subtitle = subtitle }
        fun addButton(button: DialogButton) = apply { this.btnList.add(button) }

        fun build(): AppAlertDialog = AppAlertDialog(title, subtitle, btnList)
    }

    override fun setUp(view: View) {
        super.setUp(view)

        binding.apply {
            txtvTitle.text = title
            txtvSubtitle.text = subtitle

            btnList.forEachIndexed { index, dialogButton ->
                val button =
                    Button(
                        ContextThemeWrapper(context, dialogButton.style.styleId),
                        null,
                        dialogButton.style.styleId
                    )
                val params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    weight = 1f
                }

                if (index != btnList.size - 1) params.rightMargin = 10.dpToPx
                button.layoutParams = params
                button.text = dialogButton.text
                button.setOnClickListener { dismissDialog(); dialogButton.onClick() }
                btnContainer.addView(button)
            }


        }

    }


}