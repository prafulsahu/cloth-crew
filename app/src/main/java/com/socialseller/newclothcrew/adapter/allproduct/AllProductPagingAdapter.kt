package com.socialseller.newclothcrew.adapter.allproduct

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.databinding.ItemAllProductBinding
import com.socialseller.newclothcrew.model.allproduct.Product
import com.socialseller.newclothcrew.utility.PreferenceManager

class AllProductPagingAdapter(
    private val preferenceManager: PreferenceManager,
    private val onWishListClick: (Product) -> Unit,
    private val onClick:(Product) -> Unit
) :
    PagingDataAdapter<Product, AllProductPagingAdapter.ProductViewHolder>(DiffCallback()) {

    inner class ProductViewHolder(private val binding: ItemAllProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.title.text = product.name

            val price = if (preferenceManager.isPremiumMember){
                product.variants.firstOrNull()?.premium_price ?: "N/A"
            }else{
                product.variants.firstOrNull()?.price ?: "N/A"
            }
//            price = product.variants.firstOrNull()?.price ?: "N/A"
            binding.price.text = "₹$price"
            val mrp = product.variants.firstOrNull()?.strike_price ?: "N/A"
            binding.mrp.text = "₹$mrp"
            binding.mrp.paintFlags =
                binding.mrp.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            val prices: Double = if(!preferenceManager.isPremiumMember) product.variants.firstOrNull()?.price?.toDouble() ?: 0.0 else product.variants.firstOrNull()?.premium_price?.toDouble() ?: 0.0
            val strikePrice: Double = product.variants.firstOrNull()?.strike_price?.toDouble() ?: 0.0

            val discountPercent = if (strikePrice > 0) {
                ((strikePrice - prices) / strikePrice) * 100
            } else {
                0.0
            }

            binding.discount.text = "${discountPercent.toInt()}% OFF"

            Glide.with(binding.image.context)
                .load(product.thumbnail?.url)
                .into(binding.image)
            binding.root.setOnClickListener { onClick(product)  }

            binding.buttonWishList.setOnClickListener { onWishListClick(product) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemAllProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    class DiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean =
            oldItem == newItem
    }
}