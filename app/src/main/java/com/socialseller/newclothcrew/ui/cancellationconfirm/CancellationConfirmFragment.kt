package com.socialseller.newclothcrew.ui.cancellationconfirm

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.cancellationconfrim.CancellationAdapter
import com.socialseller.newclothcrew.databinding.FragmentCancellationConfirmBinding
import com.socialseller.newclothcrew.model.cancellationconfirm.CancellationItem

class CancellationConfirmFragment : Fragment() {


    private var _binding: FragmentCancellationConfirmBinding? = null
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCancellationConfirmBinding.inflate(inflater, container, false)
        return binding.root


    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backImageButton.setOnClickListener {findNavController().navigateUp()}


        val cancellationList = listOf(
            CancellationItem(
                "Postal Floral Gold and Diamond Stud Earings",
                "₹20,425",
                1,
                "QR Code no. #A1234567890A",
                "₹2,000",
                "₹4,000",
                R.drawable.img_6
            )
        )

        binding.rvCancellationConfirm.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rvCancellationConfirm.adapter = CancellationAdapter(cancellationList,false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}