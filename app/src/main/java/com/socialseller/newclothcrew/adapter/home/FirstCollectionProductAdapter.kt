package com.socialseller.newclothcrew.adapter.home

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.model.collection.FirstCollectionProduct

class FirstCollectionProductAdapter(
    private var products: List<FirstCollectionProduct>,
    private val onItemClick: (FirstCollectionProduct) -> Unit
) : RecyclerView.Adapter<FirstCollectionProductAdapter.ProductViewHolder>() {

    fun updateData(newList: List<FirstCollectionProduct>) {
        products = newList
        notifyDataSetChanged()
    }

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.image)
        val title: TextView = itemView.findViewById(R.id.title)
        val price: TextView = itemView.findViewById(R.id.price)
        val mrp: TextView = itemView.findViewById(R.id.mrp)
        val discount: TextView = itemView.findViewById(R.id.discount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun getItemCount(): Int = products.size

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val item = products[position]

        // Title
        holder.title.text = item.title

        // Price
        holder.price.text = "₹${item.price}"

        // MRP (if available)
        holder.mrp.text = "₹${item.mrp}"
        holder.mrp.paintFlags = holder.mrp.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        // Discount (Optional)
//        holder.discount.text = item.discount

        // Load image
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .placeholder(R.drawable.image_1)
            .into(holder.image)

        // Click listener
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }
}
