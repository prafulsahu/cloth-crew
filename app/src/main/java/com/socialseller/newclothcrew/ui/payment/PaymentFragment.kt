package com.socialseller.newclothcrew.ui.payment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.FragmentPaymentBinding
import com.socialseller.newclothcrew.model.cart.Variant
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PaymentFragment : Fragment() {

    private var _binding: FragmentPaymentBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var preferenceManager: PreferenceManager

    private var isWalletSelected = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentPaymentBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = PaymentFragmentArgs.fromBundle(requireArguments())
        val grandTotal = args.grandTotal
        val subTotal = args.subTotal
        val totalItems = args.totalItems
        val securityDeposit = args.securityDeposit
        val walletCoin = args.walletCoin
        val discount = args.discount
        val shipping = args.shipping
        val variant : Array<Variant> = args.variants
        val variantsList: List<Variant> = variant.toList()

        binding.walletBalance.text = "Wallet (${preferenceManager.walletBalance.toRupee()})"

//        binding.walletBalance.setOnClickListener {
//            isWalletSelected = !isWalletSelected
//            val icon = if (isWalletSelected)
//                R.drawable.check_box_24px
//            else
//                R.drawable.check_box_outline_blank_24px
//
//            binding.walletBalance.setCompoundDrawablesWithIntrinsicBounds(0, 0, icon, 0)
//        }

        binding.tvGrandTotal.text = grandTotal.toRupee()
        binding.tvSubTotal.text = subTotal.toRupee()
        binding.tvTotalItems.text = "Subtotal ($totalItems items)"
        binding.securityDeposit.text = securityDeposit.toRupee()
        binding.walletCoin.text = walletCoin.toString()
        binding.discount.text = discount.toRupee()
        binding.freeShipping.text = shipping.toString()

        binding.backImageButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.walletBalance.setOnClickListener {
            val action = PaymentFragmentDirections.actionPaymentFragmentToPayOnDeliveryFragment(
                grandTotal = grandTotal,
                subTotal = subTotal,
                totalItems = totalItems,
                securityDeposit = securityDeposit,
                walletCoin = walletCoin,
                discount = discount,
                shipping = shipping,
                variants = variant,
                paymentMethod = "WALLET"
            )
            findNavController().navigate(action)
        }
        binding.tvPayOnDelivery.setOnClickListener {
            val action = PaymentFragmentDirections.actionPaymentFragmentToPayOnDeliveryFragment(
                grandTotal = grandTotal,
                subTotal = subTotal,
                totalItems = totalItems,
                securityDeposit = securityDeposit,
                walletCoin = walletCoin,
                discount = discount,
                shipping = shipping,
                variants = variant,
                paymentMethod = "COD"
            )
            findNavController().navigate(action)
        }
        binding.payOnline.setOnClickListener {
            val action = PaymentFragmentDirections.actionPaymentFragmentToPayOnDeliveryFragment(
                grandTotal = grandTotal,
                subTotal = subTotal,
                totalItems = totalItems,
                securityDeposit = securityDeposit,
                walletCoin = walletCoin,
                discount = discount,
                shipping = shipping,
                variants = variant,
                paymentMethod = "PREPAID"
            )
            findNavController().navigate(action)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}