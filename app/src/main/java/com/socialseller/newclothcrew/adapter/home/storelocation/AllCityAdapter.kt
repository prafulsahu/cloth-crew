package com.socialseller.newclothcrew.adapter.home.storelocation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.databinding.ItemAllCityBinding
import com.socialseller.newclothcrew.model.home.storelocation.CityModel
import com.socialseller.newclothcrew.model.storelocation.CityList

class AllCityAdapter(
    private val onClick: (CityList) -> Unit
) : RecyclerView.Adapter<AllCityAdapter.ViewHolder>(){

    private val list = mutableListOf<CityList>()

    inner class ViewHolder(val binding: ItemAllCityBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAllCityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.name.text  = item.cityName
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = list.size

    fun updateList(newList: List<CityList>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}