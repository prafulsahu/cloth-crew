package com.socialseller.newclothcrew.adapter.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.socialseller.newclothcrew.R

class RecentSearchAdapter(
private val items: MutableList<String>,
private val onItemClick: (String) -> Unit,
private val onItemRemove: (String) -> Unit
) : RecyclerView.Adapter<RecentSearchAdapter.ViewHolder>() {

    inner class ViewHolder(val chip: Chip) : RecyclerView.ViewHolder(chip)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val chip = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_search, parent, false) as Chip
        return ViewHolder(chip)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val query = items[position]
        holder.chip.text = query

        holder.chip.setOnClickListener {
            onItemClick(query)
        }

        holder.chip.setOnCloseIconClickListener {
            onItemRemove(query)
            items.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun getItemCount() = items.size
}