package com.matvappstudio.obdapp.presentation.onboarding

import android.content.Context
import android.content.Intent

class Onboarding {
    class Builder(private val context: Context) {
        private val pages = mutableListOf<OnboardingPage>()

        fun addPage(page: OnboardingPage) = apply {
            pages.add(page)
        }

        fun build(): Intent {
            return Intent(context, OnboardingActivity::class.java).apply {
                putParcelableArrayListExtra(OnboardingActivity.EXTRA_PAGES, ArrayList(pages))
            }
        }
        
        fun start() {
            context.startActivity(build())
        }
    }
}
