package com.socialseller.newclothcrew.ui.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.slider.RangeSlider
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.FragmentFilterBottomSheetBinding

class FilterBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentFilterBottomSheetBinding? = null
    private val binding get() = _binding!!
    val filterOptions = listOf("Price", "Brand", "Type", "New Arrival", "Trending", "Filter 1", "Filter 2")


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentFilterBottomSheetBinding.inflate(inflater, container, false)
        setupCategoryList()
        setupButtons()
        return binding.root
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }

    private fun setupCategoryList() {


        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.item_filter,
            R.id.filterText,
            filterOptions
        )
        binding.lvCategories.adapter = adapter
        binding.lvCategories.choiceMode = ListView.CHOICE_MODE_SINGLE

        binding.lvCategories.setOnItemClickListener { _, _, position, _ ->

            binding.lvCategories.setItemChecked(position, true) // highlight selection
            when (position) {
                0 -> showPriceFilter()
                1 -> showBrandFilter()
//                2 -> showTypeFilter()
//                3 -> showNewArrivalFilter()
//                4 -> showTrendingFilter()
            }
        }

        // Load default first filter (Price)
        showPriceFilter()
    }

    private fun showPriceFilter() {
        val slider = RangeSlider(requireContext()).apply {
            valueFrom = 0f
            valueTo = 100000f
            values = listOf(20000f, 80000f)
        }
        binding.rightContainer.removeAllViews()
        binding.rightContainer.addView(slider)
    }

    private fun showBrandFilter() {
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
        }

        val checkBox1 = CheckBox(requireContext()).apply { text = "Raymond" }
        val checkBox2 = CheckBox(requireContext()).apply { text = "Peter England" }

        container.addView(checkBox1)
        container.addView(checkBox2)

        binding.rightContainer.removeAllViews()
        binding.rightContainer.addView(container)
    }

    private fun setupButtons() {
        binding.btnClear.setOnClickListener {
            Toast.makeText(requireContext(), "Filters Cleared", Toast.LENGTH_SHORT).show()
        }
        binding.btnApply.setOnClickListener {
            dismiss()
            Toast.makeText(requireContext(), "Filters Applied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStart() {
        super.onStart()

        // Make sure first item is selected
        binding.lvCategories.setItemChecked(0, true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}