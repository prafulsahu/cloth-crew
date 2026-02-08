package com.socialseller.newclothcrew.ui.order.orderdetails

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.orderdetails.OrderIDetailsAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.order.OrdersViewModel
import com.socialseller.newclothcrew.databinding.FragmentOrderDetailsBinding
import com.socialseller.newclothcrew.model.orderdetails.OrderDetailsData
import com.socialseller.newclothcrew.model.orderdetails.ordervariant.OrderVariantData
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.DateTimeUtils
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class OrderDetailsFragment : Fragment() {

    private var _binding: FragmentOrderDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OrdersViewModel by viewModels()
    private lateinit var progressDialog: ProgressDialog
    private var orderId: Int = -1 // get from safe args if passed
    private var fragmentStatus: String? = null // get from safe args if passed

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentOrderDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        // read orderId from arguments (SafeArgs recommended)
        orderId = arguments?.getInt("orderId") ?: -1
        fragmentStatus = arguments?.getString("status") ?: ""
//        viewModel.getOrdersDetails(orderId)
        viewModel.getOrderVariantDetails(orderId)
        setupObservers()

        binding.backImageButton.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.btnCancelOrder.setOnClickListener { findNavController().navigate(R.id.cancellationRequestFragment) }

        observeCancelOrder()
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

    private fun setupObservers() {
        viewModel.orderVariantDetails.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    progressDialog.show()
                    // show shimmer or progress
                }

                is Resource.Success -> {
                    val orderData = resource.data.data
                    bindOrderDetails(orderData)
                    progressDialog.dismiss()
                    binding.orderDetails.visibility = View.VISIBLE
                }

                is Resource.Error -> {
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun bindOrderDetails(order: OrderVariantData) {
        // set basic details
        // Example: order number, status, total
        // (you already have TextViews in XML for these, use binding directly)

        // Items Recycler
//        val adapter = OrderIDetailsAdapter(order) { order ->
////            Toast.makeText(requireContext(), "Item cancelled ${order.id}", Toast.LENGTH_SHORT)
////                .show()
////            viewModel.cancelOrder(order.id)
//            val action = OrderDetailsFragmentDirections.actionOrderDetailsFragmentToCancellationRequestFragment(order.id)
//            findNavController().navigate(action)
//
//
//        }
//        binding.recyclerView.adapter = adapter
//        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        binding.itemCancellationLayout.setOnClickListener {
            val action = OrderDetailsFragmentDirections.actionOrderDetailsFragmentToCancellationRequestFragment(order.id,order.id)
            findNavController().navigate(action)
        }
        if (order.status.equals("cancelled", ignoreCase = true)){
            binding.itemCancelled.visibility = View.VISIBLE
            binding.itemCancellationLayout.visibility = View.GONE
        }
        else{
            binding.itemCancelled.visibility = View.GONE
            binding.itemCancellationLayout.visibility = View.VISIBLE
        }

        if (fragmentStatus.equals("new", ignoreCase = true) && !order.status.equals("cancelled", ignoreCase = true)){
            binding.itemCancellationLayout.visibility = View.VISIBLE
        }
        else{
            binding.itemCancellationLayout.visibility = View.GONE
        }



        // Contact & delivery details
        Glide.with(requireContext()).load(order.variant?.thumbnail?.url).into(binding.imgProduct)
        binding.tvProductName.text = order.variant?.product?.name ?: "N/A"
        binding.tvPrice.text = order.variant?.price.toRupee()
        binding.orderStatus.text = order.status ?: "N/A"
        binding.tvVariant.text = order.variant?.name ?: "N/A"
        binding.tvQuantity.text = order.quantity.toString()
        binding.orderNumber.text = "#ORD${order.id}"
        binding.contactMobile.text = order.order?.address?.phone ?: "N/A"
        binding.contactEmailId.text = order.order?.consumer_email ?: "N/A"
        binding.deliveryDetailsUserName.text = order.order?.consumer_name ?: "N/A"
        binding.deliveryDetailsAddress.text =
            "${order.order?.address?.houseNumber}, ${order.order?.address?.addressLine1}, ${order.order?.address?.city}, ${order.order?.address?.state} - ${order.order?.address?.pincode}"

        // Breakdown
        binding.totalPrice.text = order.price.toRupee()
        binding.orderQuantity.text = order.quantity.toString()
        binding.paymentMode.text = order.order?.payment_mode
        binding.subTotalPrice.text = order.price.toRupee()
        binding.orderPlacedDate.text = DateTimeUtils.formatToLocalDate(order.createdAt)

        binding.textViewTotalOrder.text = order.price.toRupee()
        binding.grandTotalPrice.text = order.price.toRupee()
        //        binding.orderReturnTime.text = order.return_time

//        binding.grandTotal.text = "₹${order.price}"
//        binding.tvCod.text = "₹${order.price}"
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}