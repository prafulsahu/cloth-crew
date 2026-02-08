package com.socialseller.newclothcrew.ui.deliveryaddress

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.address.AddressAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.address.AddressViewModel
import com.socialseller.newclothcrew.databinding.FragmentDeliveryAddressBinding
import com.socialseller.newclothcrew.model.address.AddressModel
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DeliveryAddressFragment : Fragment() {

    private var _binding: FragmentDeliveryAddressBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: AddressAdapter

    private lateinit var progressDialog: ProgressDialog

    @Inject
    lateinit var preferenceManager : PreferenceManager

    private val viewModel: AddressViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentDeliveryAddressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        binding.backImageButton.setOnClickListener { findNavController().navigateUp() }

        binding.button.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.addAddress.setOnClickListener {
            val action = DeliveryAddressFragmentDirections.actionDeliveryAddressFragmentToAddAddressFragment(storeTitle = "Add New Address", addressModel = null)

            findNavController().navigate(action)
        }

        viewModel.getMyAddress()
        observeMyAddress()

    }

    private fun observeMyAddress() {
       viewModel.myAddress.observe(viewLifecycleOwner) { response ->
           when(response){
               is Resource.Error -> {
                   progressDialog.dismiss()
                   Log.e("DeliveryAddress", "observeMyAddress: ${response.message}")
                   ToastUtil.showWarningToast(requireContext(), response.message)
               }
               Resource.Loading -> {
                   progressDialog.show()
               }
               is Resource.Success -> {
                   progressDialog.dismiss()
                   val addresses  = response.data.data
                   if (addresses.isNullOrEmpty()) {
                       binding.noAddressFound.visibility = View.VISIBLE
                       binding.button.visibility = View.GONE
                       binding.recyclerView.visibility = View.GONE
                       // Optionally: show empty state UI
                       binding.recyclerView.adapter = null
                       return@observe
                   }
                   // ✅ Safe: list is not empty
                   val firstAddress = addresses[0]
                   Log.d("DeliveryAddress", "observeMyAddress: $firstAddress")

                   adapter = AddressAdapter(
                       addresses.toMutableList(),
                       preferenceManager = preferenceManager, // inject via Hilt
                       onDeliver = { addr ->
                           Toast.makeText(
                               requireContext(),
                               "Deliver to ${addr.name}",
                               Toast.LENGTH_SHORT
                           ).show()
                           findNavController().navigateUp()
                       },
                       onEdit = { addr ->
                           val action = DeliveryAddressFragmentDirections.actionDeliveryAddressFragmentToAddAddressFragment(storeTitle = "Edit Address", addressModel = addr)
                           findNavController().navigate(action)
                       },
                       onDelete = { addr ->
                           ToastUtil.showFancyToast(requireContext(), "Delete Address")
                       }
                   )

                   binding.recyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
                   binding.recyclerView.adapter = adapter
                   binding.noAddressFound.visibility = View.GONE
                   binding.button.visibility = View.VISIBLE
                   binding.recyclerView.visibility = View.VISIBLE
               }
           }
       }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}