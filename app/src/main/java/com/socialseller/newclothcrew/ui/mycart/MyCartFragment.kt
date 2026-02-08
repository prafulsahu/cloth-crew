package com.socialseller.newclothcrew.ui.mycart

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.mycart.MyCartAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.cart.AddToCartViewModel
import com.socialseller.newclothcrew.databinding.FragmentMyCartBinding
import com.socialseller.newclothcrew.model.cart.Variant
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MyCartFragment : Fragment() {

    private var _binding: FragmentMyCartBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddToCartViewModel by activityViewModels ()
    private lateinit var cartAdapter: MyCartAdapter
    private lateinit var dialog: ProgressDialog
    var subTotal = 0
    var securityDeposit = 0
    var discountPrice = 0
    var grandTotal = 0
    var totalItem = 0

    lateinit  var variantsOfProducts : List<Variant>

    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Shared Axis for enter/return
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentMyCartBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog = ProgressDialog(requireContext())

        cartAdapter = MyCartAdapter(
            preferenceManager,
            emptyList(),
            onRemoveClicked = { variant -> /* handle remove */ },
            onWishlistClicked = { variant -> /* handle wishlist */ }
        )
        binding.myCartRecycler.adapter = cartAdapter

        viewModel.getMyCart()
        observeMyCart()

        observeRemoveCart()

        binding.addAddressIcon.setOnClickListener {
            if (preferenceManager.deliveryAddress == null || preferenceManager.addressId == 0){
                findNavController().navigate(R.id.deliveryAddressFragment)
            }else{
                val action = MyCartFragmentDirections.actionMyCartFragmentToAddAddressFragment(
                    "Add New Address",
                    addressModel = null
                )
                findNavController().navigate(action)
            }
        }
        Log.d("MyFragment", "onViewCreated: ${preferenceManager.addressId}")

        binding.changeAddress.setOnClickListener { findNavController().navigate(R.id.deliveryAddressFragment) }
        binding.backImageButton.setOnClickListener { findNavController().navigateUp() }
        binding.buttonProceedToCheckout.setOnClickListener {
            if (variantsOfProducts.any { it.quantity == 0 }) {
                ToastUtil.showWarningToast(requireContext(), "Item is out of stock")
                return@setOnClickListener
            }
            if (preferenceManager.deliveryAddress == null || preferenceManager.addressId == 0) {
                ToastUtil.showWarningToast(requireContext(), "Please select or add an address")
            } else {
                val action = MyCartFragmentDirections.actionMyCartFragmentToPaymentFragment(
                    grandTotal = grandTotal,
                    securityDeposit = securityDeposit,
                    subTotal = subTotal,
                    discount = discountPrice,
                    shipping = "Free",
                    totalItems = totalItem,
                    walletCoin = 0,
                    variants =  variantsOfProducts.toTypedArray()
                )
                findNavController().navigate(action)
            }
        }
    }

    private fun observeRemoveCart() {
        viewModel.removeFromCart.observe(viewLifecycleOwner) { cart ->
            when (cart) {
                is Resource.Error -> {
                    dialog.dismiss()
                    ToastUtil.showWarningToast(
                        requireContext(),
                        "Something went wrong"
                    )
                }
                Resource.Loading -> {
                    dialog.show()
                }
                is Resource.Success -> {
                    dialog.dismiss()
//                    ToastUtil.showFancyToast(
//                        requireContext(),
//                        "Removed from cart"
//                    )
                    viewModel.getMyCart()
                }
            }

        }
    }

    private fun observeMyCart() {
        viewModel.getMyCart.observe(viewLifecycleOwner) { cart ->
            when (cart) {
                is Resource.Error -> {
                    dialog.dismiss()
                    ToastUtil.showWarningToast(
                        requireContext(),
                        "Something went wrong"
                    )
                    binding.allNotAvailable.visibility = View.VISIBLE
                    binding.cartLayout.visibility = View.GONE
                    binding.addressLayout.visibility = View.GONE
                    binding.addAddressIcon.visibility = View.GONE
                }

                Resource.Loading -> {
                    dialog.show()
                }

                is Resource.Success -> {
                    dialog.dismiss()
                    val cartData = cart.data.data
                    if (cartData == null || cartData.Variants.isEmpty()) {
                        // No items in cart → show empty state
                        binding.allNotAvailable.visibility = View.VISIBLE
                        binding.cartLayout.visibility = View.GONE
                        binding.addressLayout.visibility = View.GONE
                        binding.addAddressIcon.visibility = View.GONE
                        return@observe
                    }


                    variantsOfProducts = cartData.Variants

                    cartAdapter = MyCartAdapter(preferenceManager,
                        cartData.Variants,
                        onRemoveClicked = { variant ->
                            viewModel.removeFromCart(variant.id)
                        },
                        onWishlistClicked = { variant ->
                            ToastUtil.showFancyToast(
                                requireContext(),
                                "Added to wishlist"
                            )
                        }
                    )
                    binding.myCartRecycler.layoutManager = LinearLayoutManager(requireContext())
                    binding.myCartRecycler.adapter = cartAdapter

//                    subTotal = cartData.totalPrice
                    subTotal = if (preferenceManager.isPremiumMember){
                        cartData.Variants.sumOf {
                            (it.premium_price?.toIntOrNull() ?: 0) * (it.CartVariant?.quantity ?: 0)
                        }
                    }else{
                        cartData.Variants.sumOf {
                            (it.price?.toIntOrNull() ?: 0) * (it.CartVariant?.quantity ?: 0)
                        }
                    }

                    binding.topTotalPrice.text = subTotal.toRupee()
                    binding.subTotal.text = subTotal.toRupee()

                    totalItem = cartData.Variants.size
                    binding.countItem.text = "Count ($totalItem)"

                    if (totalItem > 0){
                        Log.d("Total items if", "observeMyCart: $totalItem")
                        binding.allNotAvailable.visibility = View.GONE
                        binding.cartLayout.visibility = View.VISIBLE
                        if (preferenceManager.deliveryAddress != null) {
                            binding.addressLayout.visibility = View.VISIBLE
                            binding.addAddressIcon.visibility = View.GONE
                            binding.deliveryAddress.text = "Deliver to ${preferenceManager.deliveryAddress}"
                        } else {
                            binding.addressLayout.visibility = View.GONE
                            binding.addAddressIcon.visibility = View.VISIBLE
                        }
                    }else{
                        Log.d("Total items else", "observeMyCart: $totalItem")
                        binding.allNotAvailable.visibility = View.VISIBLE
                        binding.cartLayout.visibility = View.GONE
                    }
                    Log.d("Total items", "observeMyCart: $totalItem")

                    // ✅ Calculate and show total security deposit
//                    securityDeposit = cartData.Variants.sumOf {
//                        it.security_price * (it.CartVariant?.quantity ?: 0)
//                    }

                    binding.securityDeposit.text = securityDeposit.toRupee()

                    // ✅ Calculate grand total and display it
                    grandTotal = subTotal + securityDeposit
                    binding.grandTotal.text = grandTotal.toRupee()

                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}