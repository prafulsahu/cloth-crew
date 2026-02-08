package com.socialseller.newclothcrew.adapter.category

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemCollectionCategoryBinding
import com.socialseller.newclothcrew.databinding.ItemSliderCategoryBinding
import com.socialseller.newclothcrew.model.home.CategoryModel

class CategoryCollection(
    private var list: List<CategoryModel>,
    private val onClick: (CategoryModel) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var showShimmer = true
    private val shimmerItemCount = 5  // show 5 shimmer placeholders

    inner class CollectionViewHolder(val binding: ItemCollectionCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ShimmerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun getItemViewType(position: Int): Int {
        return if (showShimmer) 0 else 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 0) {
            // shimmer layout
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.shimmer_collection, parent, false)
            ShimmerViewHolder(view)
        } else {
            val binding = ItemCollectionCategoryBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            CollectionViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is CollectionViewHolder && !showShimmer) {
            val item = list[position]
            holder.binding.categoryText.text = item.name

            if (!item.thumbnail.isNullOrEmpty()) {
                Glide.with(holder.itemView)
                    .load(item.thumbnail)
                    .placeholder(R.drawable.image_1) // fallback
                    .into(holder.binding.categoryImage)
            } else {
                holder.binding.categoryImage.setImageResource(R.drawable.image_1)
            }

            holder.binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun getItemCount(): Int {
        return if (showShimmer) shimmerItemCount else list.size
    }

    fun setData(newList: List<CategoryModel>) {
        showShimmer = false
        list = newList
        notifyDataSetChanged()
    }

    fun showShimmerEffect() {
        showShimmer = true
        notifyDataSetChanged()
    }
}