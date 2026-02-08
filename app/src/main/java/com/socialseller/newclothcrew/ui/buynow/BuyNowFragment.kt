package com.socialseller.newclothcrew.ui.buynow

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.globalstore.GlobalOrStoreViewModel
import com.socialseller.newclothcrew.data.viewmodel.payment.PaymentViewModel
import com.socialseller.newclothcrew.data.viewmodel.plans.PlanViewModel
import com.socialseller.newclothcrew.databinding.FragmentBuyNowBinding
import com.socialseller.newclothcrew.model.buynow.BuyNowModel
import com.socialseller.newclothcrew.model.buynow.BuyNowRequest
import com.socialseller.newclothcrew.model.buynow.Consumer
import com.socialseller.newclothcrew.model.buynow.VariantItem
import com.socialseller.newclothcrew.model.plan.BuyPlanRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyRequest
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class BuyNowFragment : Fragment() {
    @Inject
    lateinit var preferenceManager: PreferenceManager
    private var _binding: FragmentBuyNowBinding? = null
    private val binding get() = _binding!!
    private var paymentMethod: String? = null
    var buyNowModel: BuyNowModel? = null
    lateinit var progressDialog: ProgressDialog
    var razorpayKey: String? = null
    var orderMessage: String? = "Order placed successfully!!"

    private val globalOrStoreViewModel: GlobalOrStoreViewModel by viewModels()
    private val paymentViewModel: PaymentViewModel by viewModels()
    private val plansViewModel: PlanViewModel by viewModels()

    var orderWithId : Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentBuyNowBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progressDialog = ProgressDialog(requireContext())

        preferenceManager = PreferenceManager(requireContext())
        val args = BuyNowFragmentArgs.fromBundle(requireArguments())
        buyNowModel = args.buyNowModel

        binding.deliveryAddress.text = preferenceManager.deliveryAddress

        val radioGroup = binding.variantRadioGroup

        // Set default value (Pay Online by default)
        binding.rbPayOnline.isChecked = true
        paymentMethod = "PREPAID"

        radioGroup.setOnCheckedChangeListener { group, checkedId ->
            paymentMethod = when (checkedId) {
                R.id.rbCOD -> "COD"
                R.id.rbPayOnline -> "PREPAID"
                else -> null
            }
        }

        binding.apply {
            Glide.with(requireContext()).load(buyNowModel?.imageUrl)
                .placeholder(R.drawable.dummy_image)
                .error(R.drawable.dummy_image)
                .into(imgProduct)
            tvProductName.text = buyNowModel!!.productName
            tvPrice.text = buyNowModel!!.price.toRupee()
            tvQuantity.text = buyNowModel!!.quantity.toString()
            tvVariant.text = buyNowModel!!.variant
            tvSelected.text = buyNowModel!!.selectedSize
            subTotal.text = buyNowModel!!.price.toRupee()
            grandTotal.text = buyNowModel!!.price.toRupee()

            backImageButton.setOnClickListener {
                findNavController().navigateUp()
            }
            changeAddress.setOnClickListener {
                findNavController().navigate(R.id.deliveryAddressFragment)
            }

            buttonProceedToCheckout.setOnClickListener {
                if (preferenceManager.addressId == 0) {
                    Toast.makeText(
                        requireContext(),
                        "Please select delivery address",
                        Toast.LENGTH_SHORT
                    ).show()
                    findNavController().navigate(R.id.deliveryAddressFragment)
                    return@setOnClickListener
                }
                if (paymentMethod == null) {
                    Toast.makeText(
                        requireContext(),
                        "Please select payment method",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val buyNowRequest = BuyNowRequest(
                    variants = listOf(
                        VariantItem(VariantId = buyNowModel?.variantId ?: 0, quantity = 1)
                    ),
                    consumer = Consumer(
                        name = preferenceManager.userName,
                        phone = preferenceManager.mobileNumber,
                        email = preferenceManager.email,
                        isResellerOrder = false
                    ),
                    StoreUserID = preferenceManager.userId,
                    AddressId = preferenceManager.addressId,
                    payment_mode = paymentMethod ?: "",
                    selectedSize = buyNowModel?.selectedSize ?: ""
                )

                if (paymentMethod.equals("COD", ignoreCase = true)) {
                    Log.d("BuyNowFragment", "onViewCreated: $buyNowRequest")
                    paymentViewModel.buyNow(buyNowRequest)
                } else {
                    globalOrStoreViewModel.globalData()
                }

            }
        }

        observeGlobalData()
        observeBuyNow()
        observeVerifyPlan()
    }

    private fun observeBuyNow() {
        paymentViewModel.buyNow.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "Something is wrong!!", Toast.LENGTH_SHORT)
                        .show()
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()

                    if (paymentMethod.equals("PREPAID", ignoreCase = true)){
                        val data = resource.data.data
                        orderWithId = data.order_id
                        startPayment(data.id,data.amount,data.currency)
                    }else{
                        orderWithId = resource.data.data.order_id
                        showSuccessDialog(orderMessage!!,orderWithId)
                    }

                }
            }
        }
    }

    private fun startPayment(orderId: String, amount: Int, currency: String) {
        val checkout = Checkout()
        checkout.setKeyID(razorpayKey)

        try {  // ✅ Must be activity, not context

            val options = JSONObject()
            options.put("name", "Cloth Crew")
            options.put("description", "Buy Premium membership")
            options.put("order_id", orderId) // ✅ important: pass orderId from backend
            options.put("currency", currency)
            options.put("amount", amount) // Razorpay needs amount in paise

            // ✅ Get color from resources and convert to hex string
            val maroonColor = ContextCompat.getColor(requireContext(), R.color.maroon)
            val maroonHex = String.format("#%06X", 0xFFFFFF and maroonColor)
            options.put("theme.color", maroonHex)

            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 2)
            options.put("retry", retryObj)

            val prefill = JSONObject()
            prefill.put("email", preferenceManager.email ?: "user@gmail.com")
            prefill.put("contact", preferenceManager.mobileNumber ?: "9999999999")
            options.put("prefill", prefill)

            Log.d("CheckOutplan start", "startPayment: $options")

            checkout.open(activity, options)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error in payment: " + e.message, Toast.LENGTH_LONG).show()
        }
    }


    private fun observeGlobalData() {
        globalOrStoreViewModel.globalOrStore.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "Something is wrong!!", Toast.LENGTH_SHORT)
                        .show()
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    razorpayKey = resource.data.data.razorpay_key

                    val buyNowRequest = BuyNowRequest(
                        variants = listOf(
                            VariantItem(VariantId = buyNowModel?.variantId ?: 0, quantity = 1)
                        ),
                        consumer = Consumer(
                            name = preferenceManager.userName,
                            phone = preferenceManager.mobileNumber,
                            email = preferenceManager.email,
                            isResellerOrder = false
                        ),
                        StoreUserID = preferenceManager.userId,
                        AddressId = preferenceManager.addressId,
                        payment_mode = paymentMethod ?: "",
                        selectedSize = buyNowModel?.selectedSize ?: ""
                    )
                    paymentViewModel.buyNow(buyNowRequest)

                }
            }
        }
    }

    private fun showSuccessDialog(message: String = "Request successfully submitted",orderWithId:Int? = null) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_success)
        dialog.setCancelable(true)

        // Transparent rounded corners
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        // Access views
        val messageText = dialog.findViewById<TextView>(R.id.message)
        val orderId = dialog.findViewById<TextView>(R.id.orderId)
        val okButton = dialog.findViewById<Button>(R.id.noDataButton)
        val animationView = dialog.findViewById<LottieAnimationView>(R.id.noInternetAnimation)
        if (orderId != null) {
            orderId.visibility = View.VISIBLE
            orderId.text = "Order ID: $orderWithId"
        }
        // Set message dynamically
        messageText.text = message

        // Start animation (optional, already autoplay in XML)
        animationView.playAnimation()

        // OK button click
        okButton.setOnClickListener {
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.homeFragment, true) // remove MyCart + everything after it
                .build()

            findNavController().navigate(
                R.id.ordersFragment,
                null,
                navOptions
            )
            dialog.dismiss()
        }

        dialog.show()
    }

    fun onPaymentSuccess(p0: String?, p1: PaymentData?) {
        val request = PremiumPlanVerifyRequest(
            razorpay_signature = p1?.signature ?: "",
            razorpay_order_id = p1?.orderId ?: "",
            razorpay_payment_id = p1?.paymentId ?: ""
        )

        plansViewModel.buyOrderVerify(request) // Step 5 to verify payment

        Log.d("CheckOutplan start", "onPaymentError: $p1")
        Log.d("CheckOutplan start", "onPaymentError: $p0")
    }

    fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {
        Toast.makeText(requireContext(), "Payment Failed: $p1", Toast.LENGTH_LONG).show()
        Log.d("CheckOutplan start", "onPaymentError: $p1")
        Log.d("CheckOutplan start", "onPaymentError: $p2")
    }

    private fun observeVerifyPlan() {
        plansViewModel.planVerify.observe(viewLifecycleOwner) { event ->

            event.getContentIfNotHandled()?.let { resource ->
                when(resource){
                    is Resource.Error -> {
                        progressDialog.dismiss()
                        Toast.makeText(requireContext(), "Something is wrong!! Please contact to admin!!", Toast.LENGTH_SHORT).show()
//                        Log.d("CheckOutplan start", "observeVerifyPlan: ${resource.message}")
                    }
                    Resource.Loading -> {
                        progressDialog.show()
                    }
                    is Resource.Success -> {
                        progressDialog.dismiss()
                        showSuccessDialog(orderMessage!!,orderWithId)
                    }
                }
            }

        }

    }
}