package com.socialseller.newclothcrew.adapter.storehome

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.databinding.ItemSliderCategoryBinding
import com.socialseller.newclothcrew.databinding.ShimmerCategoriesBinding
import com.socialseller.newclothcrew.model.storehome.Collection

class StoreCollectionAdapter(
    private var list: List<Collection>,
    private val onClick: (Collection) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var isLoading = false

    fun showLoading() {
        isLoading = true
        notifyDataSetChanged()
    }

    fun hideLoading() {
        isLoading = false
        notifyDataSetChanged()
    }

    fun updateList(newList: List<Collection>) {
        list = newList
        isLoading = false
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (isLoading) 0 else 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 0) {
            val binding = ShimmerCategoriesBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            ShimmerViewHolder(binding)
        } else {
            val binding = ItemSliderCategoryBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            SliderCategoryViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is SliderCategoryViewHolder && !isLoading) {
            val item = list[position]
            holder.binding.categoryText.text = item.name

            Glide.with(holder.itemView.context)
                .load(item.thumbnail)
                .into(holder.binding.categoryImage)

            holder.binding.root.setOnClickListener { onClick(item) }
        }
    }
    override fun getItemCount(): Int {
        return if (isLoading) 5 else list.size // show 5 shimmer placeholders
    }

    inner class SliderCategoryViewHolder(val binding: ItemSliderCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ShimmerViewHolder(val binding: ShimmerCategoriesBinding) :
        RecyclerView.ViewHolder(binding.root)
}