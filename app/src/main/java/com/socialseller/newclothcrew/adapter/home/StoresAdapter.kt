package com.socialseller.newclothcrew.adapter.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemStoreBinding
import com.socialseller.newclothcrew.model.home.StoreItem
import com.socialseller.newclothcrew.model.product.Product

class StoresAdapter(private val onGetDirection: (StoreItem) -> Unit,private val onItemClicked: (StoreItem) -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var storeList: List<StoreItem> = emptyList()
    private var showShimmer = true  // by default shimmer is shown

    companion object {
        private const val VIEW_TYPE_SHIMMER = 0
        private const val VIEW_TYPE_STORE = 1
        private const val SHIMMER_ITEM_COUNT = 5
    }

    inner class StoreViewHolder(val binding: ItemStoreBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ShimmerViewHolder(val view: View) : RecyclerView.ViewHolder(view)

    override fun getItemViewType(position: Int): Int {
        return if (showShimmer) VIEW_TYPE_SHIMMER else VIEW_TYPE_STORE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_SHIMMER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.shimmer_store, parent, false)
            ShimmerViewHolder(view)
        } else {
            val binding = ItemStoreBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            StoreViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is StoreViewHolder && !showShimmer) {
            val store = storeList[position]
            with(holder.binding) {
//                storeImage.setImageResource(store.imageResId)
                storeName.text = store.name
                storeAddress.text = store.address
                storePhone.text = "Phone: +91 ${store.phone}"
                storeHours.text = store.hours

                Glide.with(holder.binding.root).load(store.url).placeholder(R.drawable.store_one).into(storeImage)

                btnDirection.setOnClickListener {
                    // Handle "Get Direction" click
                    onGetDirection(store)
                }
                btnAppointment.setOnClickListener {
                    onItemClicked(store)
                }

            }
        }
        // no binding needed for shimmer
    }

    override fun getItemCount(): Int {
        return if (showShimmer) SHIMMER_ITEM_COUNT else storeList.size
    }

    fun setData(newList: List<StoreItem>) {
        storeList = newList
        showShimmer = false
        notifyDataSetChanged()
    }

    fun showShimmerLoading() {
        storeList = emptyList()
        showShimmer = true
        notifyDataSetChanged()
    }


}