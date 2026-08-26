package com.matvappstudio.obdapp.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object VibrationUtils {

    enum class VibrationPattern(val pattern: Array<Long>) {
        CONNECTION_SUCCESS(arrayOf(0L, 100L, 50L, 100L)),
        CONNECTION_FAILURE(arrayOf(0L, 400L)),
        CONNECTION_FAILURE_ALT(arrayOf(0L, 150L, 100L, 150L, 100L, 150L));
    }


    fun Context.vibrate(vPattern: VibrationPattern) {
        val pattern = vPattern.pattern
        if (pattern.isEmpty()) return

        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createWaveform(pattern.toLongArray(), -1)
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern.toLongArray(), -1)
        }
    }
}