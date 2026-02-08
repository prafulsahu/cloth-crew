package com.socialseller.newclothcrew.adapter.searchproduct

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.databinding.ItemProductBinding
import com.socialseller.newclothcrew.model.searchproduct.SearchProduct
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee

class SearchProductAdapter(
    private val onItemClick: (SearchProduct) -> Unit
) :
    PagingDataAdapter<SearchProduct, SearchProductAdapter.ProductViewHolder>(DiffCallback){

    object DiffCallback : DiffUtil.ItemCallback<SearchProduct>() {
        override fun areItemsTheSame(oldItem: SearchProduct, newItem: SearchProduct) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: SearchProduct, newItem: SearchProduct) =
            oldItem == newItem
    }

    inner class ProductViewHolder(private val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: SearchProduct) {
            binding.root.setOnClickListener { onItemClick(product) }
            binding.title.text = product.name
            binding.price.text = product.variants.firstOrNull()?.price.toRupee()
            binding.mrp.text = product.variants.firstOrNull()?.strike_price.toRupee()

            Glide.with(binding.image.context)
                .load(product.thumbnail.url)
                .into(binding.image)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

}