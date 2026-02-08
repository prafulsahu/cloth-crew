package com.socialseller.newclothcrew.adapter.storehome

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.databinding.ItemBannersBinding
import com.socialseller.newclothcrew.model.home.banner.Banner

class StoreBannerAdapter(
    private val banners: List<Banner>
): RecyclerView.Adapter<StoreBannerAdapter.BannerViewHolder>() {

    inner class BannerViewHolder(val binding: ItemBannersBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(banner: Banner) {
            // Load image using Glide/Coil/Picasso
            Glide.with(binding.bannerImage.context)
                .load(banner.mobile_thumbnail.url) // 👈 use mobile or desktop based on your need
                .into(binding.bannerImage)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val binding = ItemBannersBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BannerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        holder.bind(banners[position])
    }

    override fun getItemCount(): Int = banners.size
}