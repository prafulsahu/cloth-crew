package com.socialseller.newclothcrew.ui.deliveryaddress.addaddress

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.address.AddressViewModel
import com.socialseller.newclothcrew.databinding.FragmentAddAddressBinding
import com.socialseller.newclothcrew.model.address.AddressRequest
import com.socialseller.newclothcrew.model.address.MyAddress
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AddAddressFragment : Fragment() {

    private var _binding: FragmentAddAddressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddressViewModel by viewModels()

    private lateinit var progressDialog: ProgressDialog
    var wholeAddressLine: String = ""

    //    val addressModel: MyAddress? = AddAddressFragmentArgs.fromBundle(requireArguments()).addressModel
    var addressModel: MyAddress? = null

    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentAddAddressBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        val args = AddAddressFragmentArgs.fromBundle(requireArguments())
        val title = args.storeTitle
        addressModel = args.addressModel
        binding.headerTitle.text = title



        binding.btnSave.setOnClickListener {
            if (validateInput()) {
                val title = when (binding.radioGroup.checkedRadioButtonId) {
                    R.id.radioMr -> "Mr"
                    R.id.radioMs -> "Ms"
                    else -> ""
                }

                val firstName = binding.etFirstName.text.toString().trim()
                val lastName = binding.etLastName.text.toString().trim()
                val house = binding.etHouse.text.toString().trim()
                val addressLine2 =
                    binding.etLandmark.text.toString().trim() // Apt, Landmark (optional)
                val addressLine1 = binding.etColony.text.toString().trim()   // Colony / Street
                val city = binding.etTownCity.text.toString().trim()
                val pincode = binding.etPincode.text.toString().trim()
                val state = binding.etState.text.toString().trim()
                val country = binding.etCountry.text.toString().trim()
                val phone = binding.etMobile.text.toString().trim()

                // 🔧 Compose final address string
                wholeAddressLine = buildString {
                    append("$title $firstName $lastName, ")
                    append("$house")
                    if (addressLine2.isNotEmpty()) append(", $addressLine2")
                    if (addressLine1.isNotEmpty()) append(", $addressLine1")
                    append(", $city, $pincode, $state, $country")
                }

                if (addressModel != null) {

                    viewModel.editAddress(
                        AddressRequest(
                            name = "$title $firstName $lastName",
                            houseNumber = house,
                            city = city,
                            pincode = pincode,
                            state = state,
                            country = country,
                            addressLine1 = addressLine1,
                            addressLine2 = addressLine2,
                            countryCode = "+91",
                            phone = phone,
                            area = addressLine1
                        ), addressModel!!.id
                    )

                } else {
                    viewModel.addOrEditAddress(
                        AddressRequest(
                            name = "$title $firstName $lastName",
                            houseNumber = house,
                            city = city,
                            pincode = pincode,
                            state = state,
                            country = country,
                            addressLine1 = addressLine1,
                            addressLine2 = addressLine2,
                            countryCode = "+91",
                            phone = phone,
                            area = addressLine1
                        )
                    )

                }

            }
        }

        observeAddOrEditAddress()
        editAddress()

        binding.backImageButton.setOnClickListener { findNavController().navigateUp() }

        if (addressModel != null) {
            Toast.makeText(requireContext(), "Edit address", Toast.LENGTH_SHORT).show()
            splitName()
        } else {
            Toast.makeText(requireContext(), "Add address", Toast.LENGTH_SHORT).show()
        }
    }

    private fun splitName() {
        val fullName = addressModel!!.name
        val parts = fullName.trim().split("\\s+".toRegex()) // split by spaces

        // Step 1: Check prefix
        val prefix = if (parts.isNotEmpty() && (parts[0] == "Mr" || parts[0] == "Ms")) {
            parts[0]
        } else {
            ""
        }

        // Step 2: Extract first + last name
        val firstName: String
        val lastName: String

        if (parts.size > 2) {
            // Multiple names → join middle parts as firstName
            firstName = parts.subList(1, parts.size - 1).joinToString(" ")
            lastName = parts.last()
        } else if (parts.size == 2) {
            // Just first + last name
            firstName = parts[1]
            lastName = ""
        } else {
            firstName = ""
            lastName = ""
        }

        when (prefix) {
            "Mr" -> binding.radioMr.isChecked = true
            "Ms" -> binding.radioMs.isChecked = true
        }
        binding.etFirstName.setText(firstName)
        binding.etLastName.setText(lastName)
        binding.etMobile.setText(addressModel!!.phone)
        binding.etCountry.setText(addressModel!!.country)
        binding.etPincode.setText(addressModel!!.pincode)
        binding.etState.setText(addressModel!!.state)
        binding.etTownCity.setText(addressModel!!.city)
        binding.etHouse.setText(addressModel!!.houseNumber)
        binding.etColony.setText(addressModel!!.addressLine1)
        binding.etLandmark.setText(addressModel!!.addressLine2)
    }

    private fun observeAddOrEditAddress() {
        viewModel.addAddress.observe(viewLifecycleOwner) { addressData ->
            when (addressData) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), addressData.message.toString())
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()

                    ToastUtil.showFancyToast(requireContext(), addressData.data.message)
                    findNavController().navigateUp()
                    preferenceManager.addressId = addressData.data.data.id
                    preferenceManager.deliveryAddress = wholeAddressLine
                }
            }
        }
    }

    private fun editAddress() {
        viewModel.updateAddress.observe(viewLifecycleOwner) { addressData ->
            when (addressData) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), addressData.message.toString())
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()

                    ToastUtil.showFancyToast(requireContext(), "Address updated and selected successfully ")
                    findNavController().navigateUp()
                    preferenceManager.addressId = addressData.data.data.id
                    preferenceManager.deliveryAddress = wholeAddressLine
                }
            }
        }
    }

    private fun validateInput(): Boolean {
        // Title
        val selectedTitleId = binding.radioGroup.checkedRadioButtonId
        if (selectedTitleId == -1) {
            ToastUtil.showWarningToast(requireContext(), "Please select a title")
            return false
        }

        // First Name
        val firstName = binding.etFirstName.text.toString().trim()
        if (firstName.isEmpty()) {
            binding.etFirstName.error = "First name is required"
            return false
        }

        // Last Name
        val lastName = binding.etLastName.text.toString().trim()
        if (lastName.isEmpty()) {
            binding.etLastName.error = "Last name is required"
            return false
        }

        // Mobile
        val mobile = binding.etMobile.text.toString().trim()
        if (mobile.isEmpty() || mobile.length < 10) {
            binding.etMobile.error = "Valid mobile number is required"
            return false
        }

        // Country
        val country = binding.etCountry.text.toString().trim()
        if (country.isEmpty()) {
            binding.etCountry.error = "Country is required"
            return false
        }

        // Pincode
        val pincode = binding.etPincode.text.toString().trim()
        if (pincode.isEmpty()) {
            binding.etPincode.error = "Pincode is required"
            return false
        }

        // State
        val state = binding.etState.text.toString().trim()
        if (state.isEmpty()) {
            binding.etState.error = "State is required"
            return false
        }

        // City
        val city = binding.etTownCity.text.toString().trim()
        if (city.isEmpty()) {
            binding.etTownCity.error = "City is required"
            return false
        }

        // House Number
        val house = binding.etHouse.text.toString().trim()
        if (house.isEmpty()) {
            binding.etHouse.error = "House number is required"
            return false
        }

        // Colony/Street
        val colony = binding.etColony.text.toString().trim()
        if (colony.isEmpty()) {
            binding.etColony.error = "Colony/Street is required"
            return false
        }

        // Landmark is optional – no validation

        return true
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

    }
}