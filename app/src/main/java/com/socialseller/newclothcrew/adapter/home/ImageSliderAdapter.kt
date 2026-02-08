package com.socialseller.newclothcrew.adapter.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.facebook.shimmer.ShimmerFrameLayout
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.model.home.banner.Banner

class ImageSliderAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {


    private var images: List<Banner> = emptyList()
    private var isLoading = true

    companion object {
        private const val VIEW_TYPE_SHIMMER = 0
        private const val VIEW_TYPE_IMAGE = 1
    }

    inner class ShimmerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val shimmer: ShimmerFrameLayout = view.findViewById(R.id.shimmer_banner)
    }
    inner class ImageViewHolder(val imageView: ImageView) : RecyclerView.ViewHolder(imageView)

    override fun getItemViewType(position: Int): Int {
        return if (isLoading) VIEW_TYPE_SHIMMER else VIEW_TYPE_IMAGE
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {

        return if (viewType == VIEW_TYPE_SHIMMER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.shimmer_banner, parent, false)
            ShimmerViewHolder(view)
        } else {
            val iv = ImageView(parent.context)
            iv.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            iv.scaleType = ImageView.ScaleType.CENTER_CROP
            ImageViewHolder(iv)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ShimmerViewHolder) {
            holder.shimmer.startShimmer()
        } else if (holder is ImageViewHolder) {
            val item = images[position]
            Glide.with(holder.itemView)
                .load(item.mobile_thumbnail.url)
                .placeholder(R.drawable.banner_dummy)
                .error(R.drawable.banner_dummy)
                .centerCrop()
                .into(holder.imageView)
        }
    }

    override fun getItemCount(): Int {
        return if (isLoading) 3 else images.size // show 3 shimmer placeholders
    }

    fun showShimmer() {
        isLoading = true
        notifyDataSetChanged()
    }

    fun updateList(newList: List<Banner>) {
        isLoading = false
        images = newList
        notifyDataSetChanged()
    }

}