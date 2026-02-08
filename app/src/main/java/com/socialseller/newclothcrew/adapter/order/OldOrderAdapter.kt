package com.socialseller.newclothcrew.adapter.order

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.databinding.ItemOrderBinding
import com.socialseller.newclothcrew.model.order.OrderModel

class OldOrderAdapter(
    private val list: List<OrderModel>,
    private val onClick: (OrderModel) -> Unit
) : RecyclerView.Adapter<OldOrderAdapter.ViewHolder>(){
    inner class ViewHolder(val binding: ItemOrderBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.orderNo.text     = item.orderNo
        holder.binding.title.text       = item.title
        holder.binding.orderDate.text   = item.date
        holder.binding.image.setImageResource(item.imageResId)

        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = list.size


}