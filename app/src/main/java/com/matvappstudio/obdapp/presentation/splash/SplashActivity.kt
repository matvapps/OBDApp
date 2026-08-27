package com.matvappstudio.obdapp.presentation.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.github.florent37.viewanimator.ViewAnimator
import com.matvappstudio.obdapp.databinding.ActivitySplashBinding
import com.matvappstudio.obdapp.presentation.main.MainActivity
import com.matvappstudio.obdapp.utils.changeStatusBarContrastStyle
import com.matvappstudio.obdapp.utils.makeStatusBarTransparent

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private var binding: ActivitySplashBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        makeStatusBarTransparent()
        changeStatusBarContrastStyle(true)
        
        val splashBinding = ActivitySplashBinding.inflate(layoutInflater)
        binding = splashBinding
        setContentView(splashBinding.root)

        startSplashAnimation()
    }

    private fun startSplashAnimation() {
        binding?.apply {
            // 1. Початкова поява (600мс)
            ViewAnimator
                .animate(imgSplashCar)
                    .scale(0.7f, 1f)
                    .alpha(0f, 1f)
                    .duration(450)
                    .interpolator(AccelerateDecelerateInterpolator())
                .andAnimate(txtSplashStatus)
                    .alpha(0f, 1f)
                    .duration(450)
                
                // 2. АСИНХРОННИЙ ПУЛЬС (3 цикли)
                .thenAnimate(imgSplashCar)
                    .scale(1f, 1.04f, 1f)
                    .duration(1000)
                    .repeatCount(2)
                .andAnimate(txtSplashStatus)
                    .alpha(1f, 0.4f, 1f)
                    .duration(1000)
                    .repeatCount(2)
                
                .andAnimate(viewRipple3)
                    .scale(1f, 1.4f)
                    .alpha(0f, 0.8f, 0f)
                    .duration(500)
                    .repeatCount(2)
                .andAnimate(viewRipple2)
                    .scale(1f, 1.25f)
                    .alpha(0f, 0.6f, 0f)
                    .duration(900)
                    .startDelay(200)
                    .repeatCount(2)
                .andAnimate(viewRipple1)
                    .scale(1f, 1.15f)
                    .alpha(0f, 0.4f, 0f)
                    .duration(1200)
                    .startDelay(400)
                    .repeatCount(2)
                
                // 3. ПЕРЕХІД (Splash Out)
                // Зникає машина і статус
                .thenAnimate(imgSplashCar, txtSplashStatus)
                    .alpha(1f, 0f)
                    .duration(300)
                
                // Хвилі розлітаються на весь екран
                .thenAnimate(viewRipple1, viewRipple2, viewRipple3)
                    .scale(1f, 15f)
                    .alpha(0.8f, 0f)
                    .duration(400)
                    .interpolator(AccelerateInterpolator())
                .onStop {
                    val intent = Intent(this@SplashActivity, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                    overridePendingTransition(0, 0) // Без системних анімацій
                }
                .start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        binding = null
    }
}