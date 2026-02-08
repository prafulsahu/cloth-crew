package com.socialseller.newclothcrew.adapter.home.storelocation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.databinding.ItemPopularCityBinding
import com.socialseller.newclothcrew.model.home.storelocation.CityModel
import com.socialseller.newclothcrew.model.storelocation.PopularCity

class PopularCityAdapter(
    private val onClick:(PopularCity)->Unit
) : RecyclerView.Adapter<PopularCityAdapter.ViewHolder>() {

    private val list = mutableListOf<PopularCity>()

    inner class ViewHolder(val binding: ItemPopularCityBinding) :
        RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPopularCityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.name.text = item.cityName
        holder.binding.stores.text = "${item.storeCount} stores"
//        holder.binding.icon.setImageResource(item.iconResId!!)
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = list.size


    // ✅ Function to update list
    fun updateList(newList: List<PopularCity>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}