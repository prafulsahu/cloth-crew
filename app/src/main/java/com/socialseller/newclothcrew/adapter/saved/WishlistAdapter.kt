package com.socialseller.newclothcrew.adapter.saved

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemWishlistBinding
import com.socialseller.newclothcrew.model.saved.WishlistModel
import com.socialseller.newclothcrew.model.wishlist.WishlistItem
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee

class WishlistAdapter(
    private val list: List<WishlistItem>,
    private val onDeleteClick: (WishlistItem) -> Unit,
    private val onMoveToCart: (WishlistItem) -> Unit,
    private val itemClick: (WishlistItem) -> Unit
) : RecyclerView.Adapter<WishlistAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemWishlistBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWishlistBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.title.text = item.product.name
        holder.binding.price.text = item.product.variants.firstOrNull()?.price.toRupee()
        holder.binding.mrp.text = item.product.variants.firstOrNull()?.strike_price.toRupee()
        holder.binding.mrp.paintFlags =
            holder.binding.mrp.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
//        holder.binding.discount.text = item.discount

        Glide.with(holder.binding.image.context)
            .load(item.product.thumbnail.url)
            .placeholder(R.drawable.img)   // shown while loading
            .error(R.drawable.img)         // shown if load fails
            .into(holder.binding.image)
//        holder.binding.image.setImageResource(item.product.thumbnail.url)

        holder.binding.deleteBtn.setOnClickListener { onDeleteClick(item) }
        holder.binding.moveToCart.setOnClickListener { onMoveToCart(item) }
        holder.binding.root.setOnClickListener { itemClick(item) }
    }

    override fun getItemCount() = list.size
}