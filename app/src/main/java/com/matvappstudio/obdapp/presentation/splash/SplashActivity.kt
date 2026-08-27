package com.matvappstudio.obdapp.presentation.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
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
            // 1. Початкова поява (1000мс)
            ViewAnimator
                .animate(imgSplashCar)
                    .scale(0.7f, 1f)
                    .alpha(0f, 1f)
                    .duration(600)
                    .interpolator(AccelerateDecelerateInterpolator())
                .andAnimate(txtSplashStatus)
                    .alpha(0f, 1f)
                    .duration(600)
                
                // 2. АСИНХРОННИЙ ПУЛЬС (3 цикли)
                .thenAnimate(imgSplashCar)
                    .scale(1f, 1.04f, 1f)
                    .duration(1500)
                    .repeatCount(2)
                .andAnimate(txtSplashStatus)
                    .alpha(1f, 0.4f, 1f)
                    .duration(1500)
                    .repeatCount(2)
                
                // Хвиля 1 (Зовнішня)
                .andAnimate(viewRipple1)
                    .scale(1f, 1.15f)
                    .alpha(0f, 0.4f, 0f)
                    .duration(1800)
                    .interpolator(DecelerateInterpolator())
                    .repeatCount(2)
                
                // Хвиля 2 (Середня)
                .andAnimate(viewRipple2)
                    .scale(1f, 1.25f)
                    .alpha(0f, 0.6f, 0f)
                    .duration(1400)
                    .interpolator(DecelerateInterpolator())
                    .repeatCount(2)
                
                // Хвиля 3 (Внутрішня)
                .andAnimate(viewRipple3)
                    .scale(1f, 1.4f)
                    .alpha(0f, 0.8f, 0f)
                    .duration(1000)
                    .interpolator(DecelerateInterpolator())
                    .repeatCount(2)
                
                // 3. Вихід (500мс)
                .thenAnimate(txtSplashStatus, viewRipple1, viewRipple2, viewRipple3)
                    .alpha(1f, 0f)
                    .scale(1f, 1.2f)
                    .duration(800)
                    .interpolator(AccelerateDecelerateInterpolator())
                .onStop {
                    val intent = Intent(this@SplashActivity, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                .andAnimate(imgSplashCar)
                .alpha(1f, 0f)
                .scale(1f, 0.8f)
                .duration(500)
                .interpolator(AccelerateDecelerateInterpolator())
                .start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        binding = null
    }
}