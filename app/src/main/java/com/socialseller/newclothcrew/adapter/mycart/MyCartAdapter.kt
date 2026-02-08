package com.socialseller.newclothcrew.adapter.mycart

import android.graphics.Paint
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemMyCartBinding
import com.socialseller.newclothcrew.model.cart.Variant
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.PreferenceManager

class MyCartAdapter(
    private val preferenceManager: PreferenceManager,
    private val items: List<Variant>,
    private val onRemoveClicked: (Variant) -> Unit,
    private val onWishlistClicked: (Variant) -> Unit
) : RecyclerView.Adapter<MyCartAdapter.CartViewHolder>(){

    inner class CartViewHolder(val binding: ItemMyCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemMyCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }


    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            Log.d("My cart", "onBindViewHolder:id ${item.id}")
            tvProductName.text = item.Product?.name ?: ""
            tvPrice.text = if (preferenceManager.isPremiumMember) item.premium_price.toRupee() else item.price.toRupee()
            tvOriginalPrice.text = item.strike_price.toRupee()
            tvOriginalPrice.paintFlags = tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            tvDiscount.text = calculateDiscount(item.strike_price, if (preferenceManager.isPremiumMember) item.premium_price ?: "0" else item.price)
            tvQuantity.text = item.CartVariant?.quantity.toString()
            tvSelected.text = item.CartVariant?.selectedSize ?: "-"
            tvSecurityDeposit.text = item.security_price.toRupee()
            if (item.quantity == 0) {
                outOfStock.visibility = View.VISIBLE
                productRow.alpha = 0.4f      // fade product section
            } else {
                outOfStock.visibility = View.GONE
                productRow.alpha = 1f        // normal
            }

            Glide.with(imgProduct.context)
                .load(item.Product?.thumbnail?.url)
                .placeholder(R.drawable.img_6)
                .into(imgProduct)

            btnRemove.setOnClickListener { onRemoveClicked(item) }
            btnWishlist.setOnClickListener { onWishlistClicked(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    private fun calculateDiscount(original: String, current: String): String {
        return try {
            val originalPrice = original.toInt()
            val currentPrice = current.toInt()
            val discount = ((originalPrice - currentPrice) * 100) / originalPrice
            "$discount% off"
        } catch (e: Exception) {
            ""
        }
    }
}