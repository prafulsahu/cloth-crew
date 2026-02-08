package com.socialseller.newclothcrew.adapter.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.R

class TimeAdapter(
    private val times: List<String>,
    private val onSelect: (String) -> Unit
) : RecyclerView.Adapter<TimeAdapter.TimeViewHolder>() {

    private var selectedPosition = -1

    inner class TimeViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val tvTime: TextView = view.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_time, parent, false)
        return TimeViewHolder(view)
    }

    override fun getItemCount() = times.size

    override fun onBindViewHolder(holder: TimeViewHolder, position: Int) {
        holder.tvTime.text = times[position]
        holder.view.isSelected = position == selectedPosition
        holder.view.setOnClickListener {
            selectedPosition = position
            notifyDataSetChanged()
            onSelect(times[position])
        }
    }
}
