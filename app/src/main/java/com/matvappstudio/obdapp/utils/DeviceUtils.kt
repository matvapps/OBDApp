package com.matvappstudio.obdapp.utils

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.media.MediaActionSound
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager


fun Context.vibratePhone() {
    val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    if (Build.VERSION.SDK_INT >= 26) {
        vibrator.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        vibrator.vibrate(250)
    }
}


fun Context.getScreenResolution(): String {
    val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val display: Display = wm.defaultDisplay
    val metrics = DisplayMetrics()
    display.getMetrics(metrics)
    val width = metrics.widthPixels
    val height = metrics.heightPixels
    return "{$width,$height}"
}

fun playBeep() {
    val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    toneGen.startTone(ToneGenerator.TONE_CDMA_PIP, 200)
}

fun deviceData() = Build.MODEL + " " + Build.MANUFACTURER

fun playShutterSound() {
    val sound = MediaActionSound()

    sound.play(MediaActionSound.SHUTTER_CLICK)
}