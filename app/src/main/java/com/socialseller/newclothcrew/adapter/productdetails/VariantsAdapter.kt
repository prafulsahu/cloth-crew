package com.socialseller.newclothcrew.adapter.productdetails

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemVariantBinding
import com.socialseller.newclothcrew.model.productdetails.productvariants.Variants

class VariantsAdapter(
    private val variants: List<Variants>,
    private val onVariantClick: (Variants) -> Unit
) : RecyclerView.Adapter<VariantsAdapter.VariantViewHolder>() {

    private var selectedPosition = RecyclerView.NO_POSITION

    inner class VariantViewHolder(val binding: ItemVariantBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(variant: Variants, position: Int) {
            // Load image (Glide or any other library)
            Glide.with(binding.imgVariant.context)
                .load(variant.imageUrl)
                .placeholder(R.drawable.dummy_image)
                .into(binding.imgVariant)
//            binding.imgVariant.setImageResource(variant.imageUrl)

            binding.tvVariantName.text = variant.name

            binding.tvStockCount.text = if (variant.stock > 0) {
                "${variant.stock} left"
            } else {
                "Out of Stock"
            }

            // Highlight selection
            binding.imgVariant.isSelected = (selectedPosition == position)


            binding.root.setOnClickListener {
                val oldPosition = selectedPosition
                selectedPosition = position

                notifyItemChanged(oldPosition) // unselect old
                notifyItemChanged(selectedPosition) // select new

                onVariantClick(variant) // callback
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VariantViewHolder {
        val binding = ItemVariantBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VariantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VariantViewHolder, position: Int) {
        holder.bind(variants[position], position)
    }

    override fun getItemCount() = variants.size

    fun setSelectedVariant(position: Int) {
        val oldPosition = selectedPosition
        selectedPosition = position
        notifyItemChanged(oldPosition)
        notifyItemChanged(selectedPosition)
    }


}
