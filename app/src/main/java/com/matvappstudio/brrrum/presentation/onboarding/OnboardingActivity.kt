package com.matvappstudio.brrrum.presentation.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.viewpager2.widget.ViewPager2
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.databinding.ActivityOnboardingBinding
import com.matvappstudio.brrrum.presentation.main.MainActivity
import com.matvappstudio.brrrum.utils.applyBottomInsetAsPadding
import com.matvappstudio.brrrum.utils.changeStatusBarContrastStyle
import com.matvappstudio.brrrum.utils.makeStatusBarTransparent

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private val prefsRepo by lazy { PrefsRepo(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        makeStatusBarTransparent()
        changeStatusBarContrastStyle(true)
        
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pages = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra(EXTRA_PAGES, OnboardingPage::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra(EXTRA_PAGES)
        } ?: emptyList<OnboardingPage>()

        setupViewPager(pages)
        
        binding.btnSkip.setOnClickListener {
            prefsRepo.showOnboarding = false
            val intent = Intent(this@OnboardingActivity, MainActivity::class.java)
            startActivity(intent)
            finish()
            overridePendingTransition(0, 0)
        }
    }

    private fun setupViewPager(pages: List<OnboardingPage>) {
        binding.apply {
            indicator.applyBottomInsetAsPadding()
            btnSkip.applyBottomInsetAsPadding()
            
            viewPager.adapter = OnboardingAdapter(pages)
            indicator.setViewPager(viewPager)
            
            // Toggle Skip button visibility based on the current page
            viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    val isLast = position == pages.size - 1
                    btnSkip.isVisible = isLast
                    if (isLast) {
                        btnSkip.setText(R.string.btn_done)
                    } else {
                        btnSkip.setText(R.string.skip)
                    }
                }
            })
            
            // Set initial state
            val isInitialLast = viewPager.currentItem == pages.size - 1
            btnSkip.isVisible = isInitialLast
            if (isInitialLast) {
                btnSkip.setText(R.string.btn_done)
            } else {
                btnSkip.setText(R.string.skip)
            }
        }
    }

    companion object {
        const val EXTRA_PAGES = "extra_pages"
    }
}
