package com.matvappstudio.brrrum.presentation.onboarding

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.matvappstudio.brrrum.databinding.ItemOnboardingPageBinding

class OnboardingAdapter(private val pages: List<OnboardingPage>) :
    RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

    class OnboardingViewHolder(val binding: ItemOnboardingPageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
        val binding = ItemOnboardingPageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OnboardingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
        val page = pages[position]
        holder.binding.apply {
            imgOnboarding.setImageResource(page.imageRes)
            
            val isTop = page.titleGravity == TitleGravity.TOP
            txtTitleTop.isVisible = isTop
            txtTitleBottom.isVisible = !isTop
            
            if (isTop) {
                txtTitleTop.setText(page.titleRes)
            } else {
                txtTitleBottom.setText(page.titleRes)
            }
        }
    }

    override fun getItemCount(): Int = pages.size
}
