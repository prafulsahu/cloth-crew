package com.socialseller.newclothcrew.adapter.productdetails

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.databinding.ItemSizeBinding

class SizesAdapter(
    private val sizes: List<String>,
    private val onSizeClick: (String) -> Unit
) : RecyclerView.Adapter<SizesAdapter.SizeViewHolder>() {

    private var selectedPos = RecyclerView.NO_POSITION

    inner class SizeViewHolder(val binding: ItemSizeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(size: String, position: Int) {
            binding.tvSize.text = size

            // highlight selected
            binding.root.isSelected = selectedPos == position

            binding.root.setOnClickListener {
                val oldPos = selectedPos
                selectedPos = position
                notifyItemChanged(oldPos)
                notifyItemChanged(selectedPos)
                onSizeClick(size)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SizeViewHolder {
        val binding = ItemSizeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SizeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SizeViewHolder, position: Int) {
        holder.bind(sizes[position], position)
    }

    override fun getItemCount() = sizes.size
}