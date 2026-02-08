package com.socialseller.newclothcrew.adapter.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.databinding.ItemStoreBinding
import com.socialseller.newclothcrew.model.home.StoreItem

class StoreAdapter(private val storeList: List<StoreItem>): RecyclerView.Adapter<StoreAdapter.StoreViewHolder>() {

    inner class StoreViewHolder(val binding: ItemStoreBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoreViewHolder {
        val binding = ItemStoreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StoreViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StoreViewHolder, position: Int) {
        val store = storeList[position]
        with(holder.binding) {
            storeImage.setImageResource(store.imageResId)
            storeName.text = store.name
            storeAddress.text = store.address
            storePhone.text = store.phone
            storeHours.text = store.hours

            btnDirection.setOnClickListener {
                // Handle "Get Direction" click
            }

            btnAppointment.setOnClickListener {
                // Handle "Visit Store" click
            }
        }
    }

    override fun getItemCount(): Int = storeList.size
}