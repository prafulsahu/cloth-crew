package com.socialseller.newclothcrew.ui.bottomsheet

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.navigation.fragment.navArgs
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.BottomSheetSizeChartBinding
import com.socialseller.newclothcrew.model.productdetails.Variant

class SizeChartBottomSheet : BottomSheetDialogFragment(){
    private var _binding: BottomSheetSizeChartBinding? = null
    private val binding get() = _binding!!

    private val args: SizeChartBottomSheetArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = BottomSheetSizeChartBinding.inflate(inflater, container, false)
        binding.closeCharSize.setOnClickListener { dismiss() }
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val variants: Array<Variant> = args.variants
        // you can also convert to List
        val variantList = variants.toList()
        val tableLayout = view.findViewById<TableLayout>(R.id.variantTable)

        // Clear old rows except header
        if (tableLayout.childCount > 1) {
            tableLayout.removeViews(1, tableLayout.childCount - 1)
        }

        // Add rows for each variant
        for (variant in variants) {
            val row = TableRow(requireContext())

            // Size
            row.addView(makeCell(variant.name ?: "-"))

            // Armpit
            row.addView(makeCell(variant.armpit?.toString() ?: "-"))

            // Biceps
            row.addView(makeCell(variant.biceps?.toString() ?: "-"))

            // Chest
            row.addView(makeCell(variant.chest?.toString() ?: "-"))

            // Waist
            row.addView(makeCell(variant.waist?.toString() ?: "-"))

            // Hips
            row.addView(makeCell(variant.hips?.toString() ?: "-"))

            tableLayout.addView(row)
        }
    }

    private fun makeCell(text: String): TextView {
        val tv = TextView(ContextThemeWrapper(requireContext(), R.style.TableCell), null, 0)
        tv.text = text
        return tv
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}