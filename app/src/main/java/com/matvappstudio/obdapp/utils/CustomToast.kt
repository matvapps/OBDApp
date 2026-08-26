package com.matvappstudio.obdapp.utils

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.GravityInt
import com.matvappstudio.obdapp.databinding.LayoutCustomToastBinding

object CustomToast {

    fun showToast(context: Context, message: String, @DrawableRes imageResId: Int? = null, duration: Int = Toast.LENGTH_SHORT, @GravityInt gravity: Int = Gravity.TOP or Gravity.CENTER_HORIZONTAL, yOffset: Int = 64.dpToPx) {
        val binding = LayoutCustomToastBinding.inflate(LayoutInflater.from(context))

        binding.apply {
            if (imageResId != null)
                toastImage.setImageResource(imageResId)
            toastText.text = message

            val toast = Toast(context)
            toast.duration = duration
            toast.view = root

            toast.setGravity(gravity, 0, yOffset)
            toast.show()
        }

    }

}