package com.socialseller.newclothcrew.adapter.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemCategoryBinding
import com.socialseller.newclothcrew.databinding.ShimmerCategoriesBinding
import com.socialseller.newclothcrew.model.home.category.Category

class NewCategoryAdapter(
    private var list: List<Category>,
    private val onClick: (Category) -> Unit,
    private val onViewAllClick: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var isLoading = false

    private val TYPE_SHIMMER = 0
    private val TYPE_CATEGORY = 1
    private val TYPE_VIEW_ALL = 2

    fun showLoading() {
        isLoading = true
        notifyDataSetChanged()
    }

    fun hideLoading() {
        isLoading = false
        notifyDataSetChanged()
    }

    fun updateList(newList: List<Category>) {
        list = newList
        isLoading = false
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        if (isLoading) return TYPE_SHIMMER

        return if (list.size > 4 && position == 4)
            TYPE_VIEW_ALL
        else
            TYPE_CATEGORY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {

            TYPE_SHIMMER -> {
                val binding = ShimmerCategoriesBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                ShimmerViewHolder(binding)
            }

            TYPE_VIEW_ALL -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_view_all, parent, false)
                ViewAllViewHolder(view)
            }

            else -> {
                val binding = ItemCategoryBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                CategoryViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is CategoryViewHolder && !isLoading) {
            val item = list[position]
            holder.binding.categoryText.text = item.name

            Glide.with(holder.itemView.context)
                .load(item.thumbnail.url)
                .placeholder(R.drawable.category_dummy)
                .error(R.drawable.category_dummy)
                .into(holder.binding.categoryImage)

            holder.binding.root.setOnClickListener { onClick(item) }
        }

        if (holder is ViewAllViewHolder) {
            holder.itemView.setOnClickListener { onViewAllClick() }
        }
    }

    override fun getItemCount(): Int {
        return if (isLoading) {
            5 // shimmer count
        } else {
            if (list.size > 4) 5 else list.size   // show 4 + view all
        }
    }

    inner class CategoryViewHolder(val binding: ItemCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ViewAllViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    inner class ShimmerViewHolder(val binding: ShimmerCategoriesBinding) :
        RecyclerView.ViewHolder(binding.root)
}
