package com.socialseller.newclothcrew.adapter.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.socialseller.newclothcrew.R

class SortAdapter(
    private val options: List<String>
) : BaseAdapter() {

    var selectedPosition = 0

    override fun getCount() = options.size
    override fun getItem(position: Int) = options[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(parent?.context)
            .inflate(R.layout.item_sort_option, parent, false)

        val tvOption = view.findViewById<TextView>(R.id.tvSortOption)
        val ivCheck = view.findViewById<ImageView>(R.id.ivCheck)

        tvOption.text = options[position]

        if (position == selectedPosition) {
//            ivCheck.visibility = View.VISIBLE
            // Highlight selected
            tvOption.setTextColor(ContextCompat.getColor(parent?.context!!, android.R.color.black))
            ivCheck.visibility = View.VISIBLE
        } else {
            // Normal
            tvOption.setTextColor(ContextCompat.getColor(parent?.context!!, android.R.color.darker_gray))
            ivCheck.visibility = View.GONE
        }

        return view
    }
}