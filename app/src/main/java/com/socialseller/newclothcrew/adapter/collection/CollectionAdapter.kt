package com.socialseller.newclothcrew.adapter.collection

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.model.home.category.Category
import com.socialseller.newclothcrew.model.home.collection.CollectionData

class CollectionAdapter(
    private var categories: List<CollectionData>,
    private val onCategoryClick: (CollectionData) -> Unit
) : RecyclerView.Adapter<CollectionAdapter.CategoryViewHolder>() {

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_collection_for_drawer, parent, false)
        return CategoryViewHolder(view)
    }

    override fun getItemCount() = categories.size

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.tvCategoryName.text = category.name
        holder.itemView.setOnClickListener { onCategoryClick(category) }
    }

    fun updateList(newList: List<CollectionData>) {
        categories = newList
        notifyDataSetChanged()
    }
}
