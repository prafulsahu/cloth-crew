package com.socialseller.newclothcrew.ui.returns.returnrequest

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.order.OldOrderAdapter
import com.socialseller.newclothcrew.adapter.rented.BookedProductAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.order.OrdersViewModel
import com.socialseller.newclothcrew.databinding.FragmentBookedProductBinding
import com.socialseller.newclothcrew.model.order.OrderModel
import com.socialseller.newclothcrew.ui.returns.BookingProductFragmentDirections
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BookedProductFragment : Fragment() {

    private var _binding: FragmentBookedProductBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var preferenceManager: PreferenceManager

    private val progressDialog : ProgressDialog by lazy {
        ProgressDialog(requireContext())
    }

    private val ordersViewModel: OrdersViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentBookedProductBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferenceManager = PreferenceManager(requireContext())

        ordersViewModel.getBookingOrder(preferenceManager.userId)
        setupObservers()

    }

    private fun setupObservers() {
        ordersViewModel.bookedProduct.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    progressDialog.show()
                    // show shimmer or progress
                }

                is Resource.Success -> {
                   val data = resource.data.bookings
                    progressDialog.dismiss()

                    if (data.isEmpty()) {
                        binding.returnRecycler.visibility = View.GONE
                        binding.allNotAvailable.visibility = View.VISIBLE
                    } else {
                        binding.allNotAvailable.visibility = View.GONE
                        binding.returnRecycler.visibility = View.VISIBLE

                        val adapter = BookedProductAdapter(data) { booking ->
                            val navController = requireParentFragment().findNavController()
                         val action = BookingProductFragmentDirections.actionReturnsFragmentToProductDetailsFragment(booking.productId)
                            navController.navigate(action)
                        }
                        binding.returnRecycler.layoutManager = LinearLayoutManager(requireContext())
                        binding.returnRecycler.adapter = adapter
                    }


                }

                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}