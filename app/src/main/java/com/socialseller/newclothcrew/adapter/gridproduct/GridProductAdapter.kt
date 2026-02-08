package com.socialseller.newclothcrew.adapter.gridproduct

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemProductBinding
import com.socialseller.newclothcrew.model.product.Product

class GridProductAdapter(
    private val onDeleteClick: (Product) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var list: MutableList<Product> = mutableListOf()
    private var showShimmer = true
    private val SHIMMER_TYPE = 0
    private val PRODUCT_TYPE = 1

    inner class ProductViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ShimmerViewHolder(val view: View) : RecyclerView.ViewHolder(view)

    override fun getItemViewType(position: Int): Int {
        return if (showShimmer) SHIMMER_TYPE else PRODUCT_TYPE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == SHIMMER_TYPE) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_product_shimmer, parent, false)
            ShimmerViewHolder(view)
        } else {
            val binding = ItemProductBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            ProductViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ProductViewHolder && list != null) {
            val item = list!![position]
            holder.binding.title.text = item.name
//            holder.binding.price.text = "₹${item.variants.get(0).price}"
//            holder.binding.mrp.text = "₹${item.variants.get(0).strike_price}"
            holder.binding.mrp.paintFlags =
                holder.binding.mrp.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

//            val price = item.variants[0].price.toDouble()
//            val strikePrice = item.variants[0].strike_price.toDouble()
//
//            val discountPercent = if (strikePrice > 0) {
//                ((strikePrice - price) / strikePrice) * 100
//            } else {
//                0.0
//            }
//            holder.binding.discount.text = "${discountPercent.toInt()}% OFF"

            Glide.with(holder.itemView.context).load(item.thumbnail.url).into(holder.binding.image)

            holder.binding.root.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun getItemCount(): Int {
        return if (showShimmer) 6 else list?.size ?: 0 // show 6 shimmer placeholders
    }

    fun stopShimmer(newList: List<Product>) {
        showShimmer = false
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}