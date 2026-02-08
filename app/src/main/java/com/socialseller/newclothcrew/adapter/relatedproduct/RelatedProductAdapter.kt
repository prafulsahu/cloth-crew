package com.socialseller.newclothcrew.adapter.relatedproduct

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.databinding.ItemProductBinding
import com.socialseller.newclothcrew.model.saved.WishlistModel

class RelatedProductAdapter(
    private val list: List<WishlistModel>,
    private val onDeleteClick: (WishlistModel) -> Unit
) : RecyclerView.Adapter<RelatedProductAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.title.text = item.title
        holder.binding.price.text = item.price
        holder.binding.mrp.text = item.mrp
        holder.binding.discount.text = item.discount
        holder.binding.image.setImageResource(item.image)

        holder.binding.root.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount() = list.size
}