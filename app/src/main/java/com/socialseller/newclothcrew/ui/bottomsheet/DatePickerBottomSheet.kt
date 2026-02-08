package com.socialseller.newclothcrew.ui.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.datepicker.MaterialDatePicker
import com.socialseller.newclothcrew.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatePickerBottomSheet : BottomSheetDialogFragment() {

    private lateinit var dateRangeText: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_date_picker, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val selectDateBtn = view.findViewById<Button>(R.id.selectDateBtn)
        dateRangeText = view.findViewById(R.id.dateRangeText)

        selectDateBtn.setOnClickListener {
            showDateRangePicker()
        }
    }

    private fun showDateRangePicker() {
        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Select Date Range")
            .build()

        picker.show(parentFragmentManager, "DateRangePicker")

        picker.addOnPositiveButtonClickListener { dateRange ->
            val start = dateRange.first
            val end = dateRange.second

            val formatted = "${formatDate(start)} - ${formatDate(end)}"
            dateRangeText.text = formatted
            Toast.makeText(requireContext(), "Selected: $formatted", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatDate(timestamp: Long?): String {
        if (timestamp == null) return ""
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}