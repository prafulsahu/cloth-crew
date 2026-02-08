package com.socialseller.newclothcrew.ui.profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.databinding.FragmentProfileBinding
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.Authenticator
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var prefs: PreferenceManager


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (prefs.isPremiumMember) {
            binding.premiumLayout.visibility = View.VISIBLE
            binding.premiumIcon.visibility = View.VISIBLE
        }
        binding.walletBalance.text = "WALLET BALANCE - ${prefs.walletBalance.toRupee()}"
        binding.logoutLayout.setOnClickListener {
            (requireActivity() as HomeActivity).showCustomDialog(
                title = "Confirm Logout",
                message = "Are you sure you want to Logout?",
                outlineText = "Cancel",
                filledText = "Logout",
                onOutlineClick = {
                    Toast.makeText(requireContext(), "Cancelled!", Toast.LENGTH_SHORT).show()
                },
                onFilledClick = {
                    Toast.makeText(
                        requireContext(),
                        "Logout successfully done!!",
                        Toast.LENGTH_SHORT
                    ).show()
                    // your logout logic here
                }
            )
        }
        binding.apply {
            clickProfileLayout.setOnClickListener { findNavController().navigate(R.id.profileDetailsFragment) }
            clickWalletLayout.setOnClickListener { findNavController().navigate(R.id.walletFragment) }
            myOrderLayout.setOnClickListener {
//                (requireActivity() as HomeActivity).binding.bottomNavigation.selectedItemId =
//                    R.id.ordersFragment
                findNavController().navigate(R.id.ordersFragment)
            }
            wishlistLayout.setOnClickListener {
                (requireActivity() as HomeActivity).binding.bottomNavigation.selectedItemId =
                    R.id.savedFragment
            }
            yourMeasurementLayout.setOnClickListener {
                findNavController().navigate(R.id.mainMeasurementFragment)
            }
            savedAddressLayout.setOnClickListener { findNavController().navigate(R.id.deliveryAddressFragment) }

            myCart.setOnClickListener { findNavController().navigate(R.id.myCartFragment) }
            qrScanner.setOnClickListener {
                Toast.makeText(
                    requireContext(),
                    "Coming soon!!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            notification.setOnClickListener { findNavController().navigate(R.id.notificationFragment) }






            backImageButton.setOnClickListener { findNavController().navigateUp() }
        }


        binding.userName.text = prefs.userName ?: ""
        binding.userNumber.text = "Contact : +91 ${prefs.getPhone()}"

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}