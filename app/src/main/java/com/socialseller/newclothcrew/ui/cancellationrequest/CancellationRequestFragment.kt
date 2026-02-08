package com.socialseller.newclothcrew.ui.cancellationrequest

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.order.OrdersViewModel
import com.socialseller.newclothcrew.databinding.FragmentCancellationRequestBinding
import com.socialseller.newclothcrew.model.orderdetails.CancelOrderRequest
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue
@AndroidEntryPoint
class CancellationRequestFragment : Fragment() {

    private var _binding: FragmentCancellationRequestBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OrdersViewModel by viewModels()
    private lateinit var progressDialog: ProgressDialog

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCancellationRequestBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
         val args = CancellationRequestFragmentArgs.fromBundle(requireArguments())
        val orderVariantId = args.orderVariantId
        val orderId = args.orderId

        progressDialog = ProgressDialog(requireContext())
        binding.orderText.text = "You are about to cancel your order number : #ORD$orderId ,please let us know the reason for this cancellation."

        binding.backImageButton.setOnClickListener {
            requireActivity().onBackPressed()
        }

        val reasons = listOf(
            "Price was too high",
            "Changed my mind",
            "Too long to pack and ship",
            "Did not like the item",
            "Other (Please Specify)"
        )

        val adapter = ArrayAdapter(requireContext(), R.layout.dropdown_item, reasons)
        val dropdown = binding.dropdownReason
        dropdown.setAdapter(adapter)


// Button reference
        val submitBtn = binding.btnSubmit

        // Enable button only when a reason is selected
        dropdown.setOnItemClickListener { _, _, position, _ ->
            val selectedReason = reasons[position]
            submitBtn.isEnabled = true

            // Show or hide EditText based on selection
            if (selectedReason == "Other (Please Specify)") {
                binding.textInputOtherReason.visibility = View.VISIBLE
            } else {
                binding.textInputOtherReason.visibility = View.GONE
            }
        }

        // Handle submit
        submitBtn.setOnClickListener {
            val selectedReason = dropdown.text.toString()
            val finalReason = if (selectedReason == "Other (Please Specify)") {
                binding.etOtherReason.text.toString().trim()
            } else {
                selectedReason
            }

            if (finalReason.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a reason", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Pass final reason to ViewModel
            viewModel.cancelOrder(orderVariantId, CancelOrderRequest(finalReason))
            observeCancelOrder()
        }

//        submitBtn.setOnClickListener { findNavController().navigate(R.id.action_cancellationRequestFragment_to_cancellationConfirmFragment,null, NavOptions.Builder()
//            .setPopUpTo(R.id.cancellationRequestFragment, true) // removes it from back stack
//            .build()) }

//        viewModel.cancelOrder(order.id)

    }

    private fun observeCancelOrder() {
        viewModel.cancelOrder.observe(viewLifecycleOwner) { response ->
            when (response) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show()
                }
                Resource.Loading -> {
                    progressDialog.show()
                }
                is Resource.Success -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "Order Cancelled", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}