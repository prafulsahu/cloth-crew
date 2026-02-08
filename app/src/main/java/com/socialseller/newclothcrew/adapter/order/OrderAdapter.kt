package com.socialseller.newclothcrew.adapter.order

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemOrderBinding
import com.socialseller.newclothcrew.model.order.OrderData
//import com.socialseller.newclothcrew.model.ordelist.Order
import com.socialseller.newclothcrew.utility.DateTimeUtils

class OrderAdapter(
    private val onItemClick: (OrderData) -> Unit
) : PagingDataAdapter<OrderData, OrderAdapter.OrderViewHolder>(DiffCallback) {

    object DiffCallback : DiffUtil.ItemCallback<OrderData>() {
        override fun areItemsTheSame(oldItem: OrderData, newItem: OrderData) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: OrderData, newItem: OrderData) = oldItem == newItem
    }

    inner class OrderViewHolder(
        val binding: ItemOrderBinding,
        private val onItemClick: (OrderData) -> Unit
    ) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: OrderData) {


            val variant = order.variant
            val product = variant.product

            binding.title.text = product?.name ?: "N/A"
            binding.priceTv.text = "₹${order.price}"
            binding.orderNo.text = "Order No : ${order.id}"
            binding.variantName.text = "Variant : ${variant.name}"
            binding.status.text = order.status

            binding.orderDate.text = DateTimeUtils.formatToLocalDate(order.createdAt)


            Glide.with(binding.image.context)
                .load(variant.thumbnail?.url)
                .placeholder(R.drawable.img)
                .error(R.drawable.img)
                .into(binding.image)

            binding.root.setOnClickListener { onItemClick(order) }
        }
//        fun bind(order: Order) {
//            binding.orderNo.text = "#ORD${order.id}"
//            binding.title.text = order.orderVariants[0].variant.product.name
////            binding.size.text = "Size: ${order.orderVariants[0].variant.name}"
//            binding.price.text = "₹${order.price}"
//            val securityPrice = order.orderVariants.sumOf { it.security_price }
//            binding.security.text = "Security: ₹$securityPrice"
//
//            binding.orderDate.text = DateTimeUtils.formatToLocalDate(order.createdAt) // format properly later
//            binding.returnDate.text = DateTimeUtils.calculateReturnDate(order.createdAt,order.orderVariants[0].variant.product.return_days)
//
//            Glide.with(binding.image.context)
//                .load(order.orderVariants[0].variant.product.thumbnail?.url)
//                .into(binding.image)
//
//            binding.root.setOnClickListener { onItemClick(order) }
//        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }
}
