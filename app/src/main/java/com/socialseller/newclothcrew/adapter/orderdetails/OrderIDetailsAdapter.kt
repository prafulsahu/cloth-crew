package com.socialseller.newclothcrew.adapter.orderdetails

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.databinding.ItemCancellationBinding
import com.socialseller.newclothcrew.model.orderdetails.ordervariant.OrderVariantData
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee

class OrderIDetailsAdapter (
    private var items: List<OrderVariantData>,
    private val onItemClick: (OrderVariantData) -> Unit
) : RecyclerView.Adapter<OrderIDetailsAdapter.OrderDetailsViewHolder>(){

    inner class OrderDetailsViewHolder(
        private val binding: ItemCancellationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: OrderVariantData) {
            binding.apply {

                root.setOnClickListener {
                    if (!item.status.equals("CANCELLED",ignoreCase = false)){
                        onItemClick(item)
                    }

                }
                // product image
                // If you use Glide/Picasso/Coil
                 Glide.with(imgProduct.context).load(item.variant?.thumbnail?.url).into(imgProduct)

                tvProductName.text = item.variant?.product?.name
                tvPrice.text = item.price.toRupee()
                tvQuantity.text = item.quantity.toString()

                // show cancellation layout if item is cancelled
                itemCancellationLayout.visibility = if (item.status.equals("CANCELLED",ignoreCase = false)) View.VISIBLE else View.GONE

                // optional: damage charge
//                if (item.damageCharge > 0) {
//                    tvDamageCharge.text = "₹${item.damageCharge}"
//                    tvDamageCharge.visibility = View.VISIBLE
//                } else {
//                    tvDamageCharge.visibility = View.GONE
//                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderDetailsViewHolder {
        val binding = ItemCancellationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderDetailsViewHolder(binding)
    }


    override fun onBindViewHolder(holder: OrderDetailsViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    fun submitList(newItems: List<OrderVariantData>) {
        items = newItems
        notifyDataSetChanged()
    }

}