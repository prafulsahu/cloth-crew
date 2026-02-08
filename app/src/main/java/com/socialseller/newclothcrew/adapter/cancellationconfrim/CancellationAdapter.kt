package com.socialseller.newclothcrew.adapter.cancellationconfrim

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.databinding.ItemCancellationBinding
import com.socialseller.newclothcrew.model.cancellationconfirm.CancellationItem

class CancellationAdapter( private val items: List<CancellationItem>, private val isRemove: Boolean
): RecyclerView.Adapter<CancellationAdapter.CancellationViewHolder>() {

    inner class CancellationViewHolder(val binding: ItemCancellationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CancellationViewHolder {
        val binding = ItemCancellationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CancellationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CancellationViewHolder, position: Int) {
        val item = items[position]


        with(holder.binding) {
            // Binding data to views
            tvProductName.text = item.productName
            tvPrice.text = item.price
            tvQuantity.text = item.quantity.toString()
            tvQrCode.text = item.qrCode
            tvDamageCharge.text = item.damageCharge
            tvSecurityDeposit.text = item.securityDeposit
            itemCancellationLayout.visibility = if (isRemove) ViewGroup.GONE else ViewGroup.VISIBLE
            imgProduct.setImageResource(item.imageResId) // if drawable resource
            // OR use Glide/Picasso if image comes from URL
            // Glide.with(imgProduct).load(item.imageUrl).into(imgProduct)
        }
    }

    override fun getItemCount(): Int = items.size

}