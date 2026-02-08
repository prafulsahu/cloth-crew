package com.socialseller.newclothcrew.adapter.subcategory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.model.subcategory.Subcategories

class SubcategoryAdapter(
    private var list: List<Subcategories>,
    private val onItemClick: (Subcategories) -> Unit
) : RecyclerView.Adapter<SubcategoryAdapter.CategoryViewHolder>() {

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.categoryImage)
        val name: TextView = itemView.findViewById(R.id.categoryText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val item = list[position]

        holder.name.text = item.name

        // Load image using Glide
        Glide.with(holder.itemView.context)
            .load(item.thumbnail.url)
            .placeholder(R.drawable.category_dummy)
            .into(holder.image)

        // Click listener
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = list.size

    fun setData(newList: List<Subcategories>) {
        list = newList
        notifyDataSetChanged()
    }
}

//Category