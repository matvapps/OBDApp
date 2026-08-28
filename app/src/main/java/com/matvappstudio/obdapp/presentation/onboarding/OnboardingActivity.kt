package com.matvappstudio.obdapp.presentation.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.viewpager2.widget.ViewPager2
import com.matvappstudio.obdapp.databinding.ActivityOnboardingBinding
import com.matvappstudio.obdapp.presentation.main.MainActivity
import com.matvappstudio.obdapp.utils.applyBottomInsetAsPadding
import com.matvappstudio.obdapp.utils.changeStatusBarContrastStyle
import com.matvappstudio.obdapp.utils.makeStatusBarTransparent

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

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
                    btnSkip.isVisible = position == pages.size - 1
                }
            })
            
            // Set initial state
            btnSkip.isVisible = viewPager.currentItem == pages.size - 1
        }
    }

    companion object {
        const val EXTRA_PAGES = "extra_pages"
    }
}
