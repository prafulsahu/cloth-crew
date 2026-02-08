package com.socialseller.newclothcrew.ui.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.search.SortAdapter

class SortBottomSheet(
    private val preSelected: Int = -1,
    private val onSortSelected: (String,Int) -> Unit
) : BottomSheetDialogFragment()  {


    private lateinit var adapter: SortAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.bottom_sheet_sort, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val listView = view.findViewById<ListView>(R.id.sortListView)

        val options = listOf(
            "Best Seller",
            "New Arrival",
            "Popularity",
            "Best Matches",
            "Price : Low to High",
            "Price : High to Low"
        )

        adapter = SortAdapter(options)
        adapter.selectedPosition = if (preSelected == -1) 0 else preSelected
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            adapter.selectedPosition = position
            adapter.notifyDataSetChanged()
            onSortSelected(options[position],position)
            dismiss()
        }
    }

}