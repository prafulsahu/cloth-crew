package com.socialseller.newclothcrew.ui.rented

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
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.google.android.material.transition.MaterialSharedAxis
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.globalstore.GlobalOrStoreViewModel
import com.socialseller.newclothcrew.data.viewmodel.plans.PlanViewModel
import com.socialseller.newclothcrew.databinding.FragmentRentedBinding
import com.socialseller.newclothcrew.model.buynow.BuyNowRequest
import com.socialseller.newclothcrew.model.buynow.Consumer
import com.socialseller.newclothcrew.model.buynow.VariantItem
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyRequest
import com.socialseller.newclothcrew.model.rented.ProductRentRequest
import com.socialseller.newclothcrew.model.rented.RentNowModel
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.DeliveryType
import com.socialseller.newclothcrew.utility.PaymentModeTwo
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class RentedFragment : Fragment() {

    private var _binding: FragmentRentedBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var preferenceManager: PreferenceManager
    private val globalOrStoreViewModel: GlobalOrStoreViewModel by viewModels()
    private val paymentViewModel: PlanViewModel by viewModels()
    var razorpayKey: String? = null
    var orderMessage: String? = "Order placed successfully!!"
    private var paymentMethod: String? = null
    lateinit var progressDialog: ProgressDialog
    private var deliveryType: String? = null

    var rentNowModel: RentNowModel? = null
    var orderWithId : Int? = null

    var storeId : String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Shared Axis for enter/return
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)   // coming from Home
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false) // going back to Home

        exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)    // going to SingleStore
        reenterTransition =
            MaterialSharedAxis(MaterialSharedAxis.X, false) // coming back from SingleStore
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentRentedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferenceManager = PreferenceManager(requireContext())
        progressDialog = ProgressDialog(requireContext())

        binding.deliveryAddress.text = preferenceManager.deliveryAddress

        val args = RentedFragmentArgs.fromBundle(requireArguments())
        rentNowModel = args.rentNowModel
        storeId = args.storeId

        /*      Payment method      */
        val radioGroup = binding.variantRadioGroup
        binding.rbRazor.isChecked = true
        paymentMethod = PaymentModeTwo.RAZORPAY
        radioGroup.setOnCheckedChangeListener { group, checkedId ->
            paymentMethod = when (checkedId) {
                R.id.rbWallet -> PaymentModeTwo.WALLET
                R.id.rbRazor -> PaymentModeTwo.RAZORPAY
                else -> null
            }
        }

        /*       Delivery type */
        val radioGroupDelivery = binding.deliveryRadioGroup
        binding.rbStorePickUp.isChecked = true
        deliveryType = DeliveryType.STORE_PICKUP
        radioGroupDelivery.setOnCheckedChangeListener { group, checkedId ->
            deliveryType = when (checkedId) {
                R.id.rbStorePickUp -> DeliveryType.STORE_PICKUP
                R.id.rbHomeDelivery -> DeliveryType.HOME_DELIVERY
                else -> null
            }
        }

        binding.apply {
            Glide.with(requireContext()).load(rentNowModel?.imageUrl)
                .placeholder(R.drawable.dummy_image)
                .error(R.drawable.dummy_image)
                .into(imgProduct)
            tvProductName.text = rentNowModel!!.productName
            tvPrice.text = "${rentNowModel!!.price.toRupee()} / days"
            tvQuantity.text = rentNowModel!!.quantity.toString()
            tvVariant.text = rentNowModel!!.variant
            tvSelected.text = rentNowModel!!.selectedSize
            startDate.text = rentNowModel!!.startDate
            endDate.text = rentNowModel!!.endDate
            val totalDay = rentNowModel!!.numberOfDays
            totalDays.text = "$totalDay Days"
            subTotal.text = rentNowModel!!.price.toRupee()
            securityDeposit.text = rentNowModel!!.securityPrice.toRupee()
            val grandTotals = ((rentNowModel!!.price?.toInt() ?: 0) * (totalDay ?: 0) )+ (rentNowModel!!.securityPrice ?: 0)
            grandTotal.text = grandTotals.toRupee()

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

                val rentNowRequest = ProductRentRequest(
                    userId = preferenceManager.userId,
                    variantId = rentNowModel?.variantId ?: 0,
                    productId = rentNowModel?.productId ?: 0,
                    productQuantity = rentNowModel?.quantity ?: 0,
                    booking_price = grandTotals.toString(),
                    bookingDate = rentNowModel?.startDate ?: "",
                    numberOfDays = rentNowModel?.numberOfDays ?: 0,
                    paymentMethod = paymentMethod ?: "",
                    deliveryType = deliveryType ?: "",
                    addressId = preferenceManager.addressId,
                    storeId = storeId?.toIntOrNull(),
                    selectedSize = rentNowModel?.selectedSize ?: ""
                )

                if (paymentMethod.equals(PaymentModeTwo.WALLET, ignoreCase = true)) {
                    Log.d("BuyNowFragment", "onViewCreated: $rentNowRequest")
                    paymentViewModel.productRent(rentNowRequest)
                } else {
                    globalOrStoreViewModel.globalData()
                }

            }
        }

        observeGlobalData()
        observeRentNow()
        observeVerifyRentNow()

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
                    Log.d("CheckOutplan start", "razor key: $razorpayKey")

                    val rentNowRequest = ProductRentRequest(
                        userId = preferenceManager.userId,
                        variantId = rentNowModel?.variantId ?: 0,
                        productId = rentNowModel?.productId ?: 0,
                        productQuantity = rentNowModel?.quantity ?: 0,
                        booking_price = rentNowModel?.price ?: "0",
                        bookingDate = rentNowModel?.startDate ?: "",
                        numberOfDays = rentNowModel?.numberOfDays ?: 0,
                        paymentMethod = paymentMethod ?: "",
                        deliveryType = deliveryType ?: "",
                        addressId = preferenceManager.addressId,
                        storeId = storeId?.toIntOrNull(),
                        selectedSize = rentNowModel?.selectedSize ?: ""
                    )
                    paymentViewModel.productRent(rentNowRequest)

                }
            }
        }
    }

    private fun observeRentNow() {
        paymentViewModel.productRent.observe(viewLifecycleOwner) { resource ->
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


                    Log.d("CheckOutplan start", "observeRentNow: ${resource.data.message}")

                    if (resource.data.success){
                        if (paymentMethod.equals(PaymentModeTwo.RAZORPAY, ignoreCase = true)){
                            val data = resource.data
                            orderWithId = data.bookingId
                            Log.d("CheckOutplan start", "razor key: $razorpayKey")
                            startPayment(data.orderId,data.amount,data.currency,data.key)
                        }else{
                            orderWithId = resource.data.bookingId
                            showSuccessDialog(orderMessage!!,orderWithId)
                        }
                    }else{
                        Toast.makeText(requireContext(), resource.data.message, Toast.LENGTH_SHORT).show()
                    }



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


    private fun startPayment(orderId: String, amount: Int, currency: String,key:String) {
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

    private fun observeVerifyRentNow() {
        paymentViewModel.planVerify.observe(viewLifecycleOwner) { event ->

            event.getContentIfNotHandled()?.let { resource ->
                when(resource){
                    is Resource.Error -> {
                        progressDialog.dismiss()
                        Toast.makeText(requireContext(), "Something is wrong!! Please contact to admin!!", Toast.LENGTH_SHORT).show()
                        Log.d("CheckOutplan start", "observeVerifyRent: ${resource.message}")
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

    fun onPaymentSuccess(p0: String?, p1: PaymentData?) {
        val request = PremiumPlanVerifyRequest(
            razorpay_signature = p1?.signature ?: "",
            razorpay_order_id = p1?.orderId ?: "",
            razorpay_payment_id = p1?.paymentId ?: "",
            bookingId = orderWithId ?: 0
        )

        paymentViewModel.productBookingVerify(request) // Step 5 to verify payment

        Log.d("CheckOutplan start", "onPaymentError: $p1")
        Log.d("CheckOutplan start", "onPaymentError: $p0")
    }

    fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {
        Toast.makeText(requireContext(), "Payment Failed: $p1", Toast.LENGTH_LONG).show()
        Log.d("CheckOutplan start", "onPaymentError: $p1")
        Log.d("CheckOutplan start", "onPaymentError: $p2")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}