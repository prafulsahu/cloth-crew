package com.socialseller.newclothcrew.adapter.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.R

class DateAdapter(
    private val dates: List<Pair<String, String>>, // (Day, Date)
    private val onSelect: (Pair<String, String>) -> Unit
) : RecyclerView.Adapter<DateAdapter.DateViewHolder>() {

    private var selectedPosition = -1

    inner class DateViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val tvDay: TextView = view.findViewById(R.id.tvDay)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_date, parent, false)
        return DateViewHolder(view)
    }

    override fun getItemCount() = dates.size

    override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
        val (day, date) = dates[position]
        holder.tvDay.text = day
        holder.tvDate.text = date

        holder.view.isSelected = position == selectedPosition
        holder.view.setOnClickListener {
            selectedPosition = position
            notifyDataSetChanged()
            onSelect(dates[position])
        }
    }
}
