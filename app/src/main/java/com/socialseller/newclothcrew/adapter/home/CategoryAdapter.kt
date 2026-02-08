package com.socialseller.newclothcrew.adapter.home

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.databinding.ItemCategoriesBinding
import com.socialseller.newclothcrew.databinding.ItemCategoryBinding
import com.socialseller.newclothcrew.model.home.category.Category

class CategoryAdapter(
    private var list: List<Category>,
    private val onClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    inner class CategoryViewHolder(val binding: ItemCategoriesBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoriesBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding)
    }
    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val item = list[position]

        Log.d("Category Adapter", "onBindViewHolder: ${item.name}")
        holder.binding.categoryText.text = item.name

        // for drawable
//        holder.binding.categoryImage.setImageResource(item.imageResId)

        //  later for URL
         Glide.with(holder.itemView).load(item.thumbnail.url).into(holder.binding.categoryImage)

        holder.binding.root.setOnClickListener { onClick(item) }
        holder.binding.linearLayout.setBackgroundColor(Color.parseColor(item.hexCode))
    }

    override fun getItemCount() = list.size

    // helper to update list when API data arrives
    fun updateList(newList: List<Category>) {
        this.list = newList
        notifyDataSetChanged()
    }

}