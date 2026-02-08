package com.socialseller.newclothcrew.adapter.collectionproduct

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.model.allproduct.collectionproduct.ProductData
import com.socialseller.newclothcrew.utility.PreferenceManager

class CollectionProductAdapter(
    private val preferenceManager: PreferenceManager,
    private val onClick: (ProductData) -> Unit
) : PagingDataAdapter<ProductData, CollectionProductAdapter.ProductViewHolder>(PRODUCT_COMPARATOR) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_all_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val image: ImageView = itemView.findViewById(R.id.image)
        private val title: TextView = itemView.findViewById(R.id.title)
        private val price: TextView = itemView.findViewById(R.id.price)
        private val mrp: TextView = itemView.findViewById(R.id.mrp)
        private val discount: TextView = itemView.findViewById(R.id.discount)

        fun bind(product: ProductData) {
            title.text = product.name
            price.text = if (preferenceManager.isPremiumMember)  "₹${product.variants.firstOrNull()?.premium_price ?: "0"}"  else  "₹${product.variants.firstOrNull()?.price ?: "0"}"
            mrp.text = "₹${product.variants.firstOrNull()?.strike_price ?: "0"}"
            mrp.paintFlags =
                mrp.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            val actualPrice = if (!preferenceManager.isPremiumMember) product.variants.firstOrNull()?.price?.toFloatOrNull() ?: 0f else  product.variants.firstOrNull()?.premium_price?.toFloatOrNull() ?: 0f
            val strikePrice = product.variants.firstOrNull()?.strike_price?.toFloatOrNull() ?: 0f
            if (strikePrice > 0) {
                val discountPercent = ((strikePrice - actualPrice) / strikePrice * 100).toInt()
                discount.text = "$discountPercent% OFF"
            } else {
                discount.text = ""
            }

            Glide.with(itemView).load(product.thumbnail.url).into(image)

            itemView.setOnClickListener { onClick(product) }
        }
    }

    companion object {
        private val PRODUCT_COMPARATOR = object : DiffUtil.ItemCallback<ProductData>() {
            override fun areItemsTheSame(oldItem: ProductData, newItem: ProductData) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: ProductData, newItem: ProductData) =
                oldItem == newItem
        }
    }
}