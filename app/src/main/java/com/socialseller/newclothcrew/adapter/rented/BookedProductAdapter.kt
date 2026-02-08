package com.socialseller.newclothcrew.adapter.rented

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.model.rented.Booking

class BookedProductAdapter(
    private val items: List<Booking>,
    private val onItemClick: (Booking) -> Unit
) : RecyclerView.Adapter<BookedProductAdapter.BookedProductViewHolder>() {

    inner class BookedProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgThumbnail: ImageView = itemView.findViewById(R.id.imgThumbnail)
        val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvVariantName: TextView = itemView.findViewById(R.id.tvVariantName)
        val tvSelectedSize: TextView = itemView.findViewById(R.id.tvSelectedSize)
        val tvBookingDates: TextView = itemView.findViewById(R.id.tvBookingDates)
        val tvDays: TextView = itemView.findViewById(R.id.tvDays)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val tvTotalAmount: TextView = itemView.findViewById(R.id.tvTotalAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookedProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booked_product, parent, false)
        return BookedProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookedProductViewHolder, position: Int) {
        val item = items[position]

        holder.tvProductName.text = item.product?.name ?: "N/A"
        holder.tvVariantName.text = "Variant: ${item.variant?.name ?: "-"}"
        holder.tvSelectedSize.text = "Size: ${item.selectedSize}"
        holder.tvBookingDates.text = "From: ${item.bookingDate.take(10)} To: ${item.expireDate.take(10)}"
        holder.tvDays.text = "Days: ${item.numberOfDays}"
        holder.tvQuantity.text = "Quantity: ${item.currentQuantity}"
        holder.tvTotalAmount.text = "Total: ₹${item.totalAmount}"
        holder.tvStatus.text = "Status: ${item.status}"

        // Load image with Glide
        Glide.with(holder.itemView.context)
            .load(item.product?.thumbnail?.url)
            .placeholder(R.drawable.dummy_image)
            .into(holder.imgThumbnail)

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}