package com.socialseller.newclothcrew.ui.payondelivery

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieAnimationView
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.cart.AddToCartViewModel
import com.socialseller.newclothcrew.data.viewmodel.globalstore.GlobalOrStoreViewModel
import com.socialseller.newclothcrew.data.viewmodel.payment.PaymentViewModel
import com.socialseller.newclothcrew.data.viewmodel.plans.PlanViewModel
import com.socialseller.newclothcrew.databinding.FragmentPayOnDeliveryBinding
import com.socialseller.newclothcrew.model.buynow.BuyNowRequest
import com.socialseller.newclothcrew.model.buynow.Consumer
import com.socialseller.newclothcrew.model.buynow.VariantItem
import com.socialseller.newclothcrew.model.cart.Variant
import com.socialseller.newclothcrew.model.orderconfirmation.OrderPlacedResponse
import com.socialseller.newclothcrew.model.payondelivery.ConsumerRequest
import com.socialseller.newclothcrew.model.payondelivery.PayOnDeliveryRequest
import com.socialseller.newclothcrew.model.payondelivery.VariantRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyRequest
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import javax.inject.Inject

@AndroidEntryPoint
class PayOnDeliveryFragment : Fragment() {

    private var _binding: FragmentPayOnDeliveryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PaymentViewModel by viewModels()

    private val viewModelCart: AddToCartViewModel by activityViewModels()

    private val globalOrStoreViewModel: GlobalOrStoreViewModel by viewModels()

    private lateinit var progressDialog: ProgressDialog
    private val plansViewModel: PlanViewModel by viewModels()

    @Inject
    lateinit var preferenceManager: PreferenceManager

    private var isVerified = false
    private var vName: String? = null
    private var vEmail: String? = null
    private var vNumber: String? = null
    private var vAltNum: String? = null
    private var vAddress: String? = null
    var razorpayKey: String? = null
    var orderWithId: Int? = null
    var orderMessage: String? = "Order placed successfully!!"

    var orderPlacedResponse: OrderPlacedResponse? = null
    var orderId: Int? = null
    var payOnDeliveryRequest: PayOnDeliveryRequest? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentPayOnDeliveryBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        val args = PayOnDeliveryFragmentArgs.fromBundle(requireArguments())
        val grandTotal = args.grandTotal
        val subTotal = args.subTotal
        val totalItems = args.totalItems
        val securityDeposit = args.securityDeposit
        val walletCoin = args.walletCoin
        val discount = args.discount
        val shipping = args.shipping
        val variant: Array<Variant> = args.variants
        val variantsList: List<Variant> = variant.toList()
        val paymentMethod = args.paymentMethod
        var title = ""
        if (paymentMethod.equals(
                "COD",
                true
            )
        ) {
            title=  "Pay on Delivery"
            binding.verifyLayout.visibility = View.VISIBLE
        } else if (paymentMethod.equals(
                "WALLET",
                true
            )
        ) {
            title = "Wallet"
        }else {
            title = "Pay Online"
        }

        binding.titleActionbar.text = title

        val variantRequests: List<VariantRequest> = variantsList.map { variant ->
            VariantRequest(
                VariantId = variant.id,
                quantity = variant.CartVariant!!.quantity,
                sellingPrice = if (preferenceManager.isPremiumMember) variant.premium_price?.toIntOrNull()
                    ?: 0 else variant.price.toIntOrNull()
                    ?: 0,  // since price is String in Variant
                selectedSize = variant.CartVariant.selectedSize
            )
        }


        binding.apply {
            tvGrandTotal.text = grandTotal.toRupee()
            youPayGrandTotal.text = grandTotal.toRupee()
            totalItem.text = "Subtotal ($totalItems items)"
            subTotals.text = subTotal.toRupee()
            tvSecurityDeposit.text = securityDeposit.toRupee()
            tvWalletCoin.text = walletCoin.toString()
            tvDiscount.text = discount.toRupee()
            tvFreeShipping.text = shipping
        }
        binding.verifyButtonHuman.setOnClickListener {

            showUserDetailsDialog()
        }

        binding.payOnDeliveryButton.setOnClickListener {

            if (paymentMethod.equals("COD", ignoreCase = true)) {
                if (isVerified) {
                    viewModel.payOnDelivery(
                        PayOnDeliveryRequest(
                            payment_mode = paymentMethod,
                            variants = variantRequests,
                            consumer = ConsumerRequest(
                                name = preferenceManager.userName,
                                email = preferenceManager.email,
                                phone = preferenceManager.getPhone()
                            ),
                            AddressId = preferenceManager.addressId,
                            order_name = vName,
                            order_email = vEmail,
                            order_phone = vNumber,
                            order_alternate_phone = vAltNum,
                            order_address = vAddress,

                            )
                    )
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Please verify you are human!!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else if (paymentMethod.equals("WALLET", ignoreCase = true)) {
                viewModel.useWallet(
                    PayOnDeliveryRequest(
                        payment_mode = paymentMethod,
                        variants = variantRequests,
                        consumer = ConsumerRequest(
                            name = preferenceManager.userName,
                            email = preferenceManager.email,
                            phone = preferenceManager.getPhone()
                        ),
                        AddressId = preferenceManager.addressId,
                        order_name = vName,
                        order_email = vEmail,
                        order_phone = vNumber,
                        order_alternate_phone = vAltNum,
                        order_address = vAddress,

                        )
                )
            } else if (paymentMethod.equals("PREPAID", true)) {

                globalOrStoreViewModel.globalData()// Step 2
                payOnDeliveryRequest = PayOnDeliveryRequest(
                    payment_mode = paymentMethod,
                    variants = variantRequests,
                    consumer = ConsumerRequest(
                        name = preferenceManager.userName,
                        email = preferenceManager.email,
                        phone = preferenceManager.getPhone()
                    ),
                    AddressId = preferenceManager.addressId,
                    order_name = vName,
                    order_email = vEmail,
                    order_phone = vNumber,
                    order_alternate_phone = vAltNum,
                    order_address = vAddress,
                )
            }


//            findNavController().navigate(R.id.orderConfirmationFragment)

        }
        observePayOnDelivery()
        observeEmptyCart()
        observeGlobalData()

        observeVerifyPlan()

        binding.backImageButton.setOnClickListener { findNavController().navigateUp() }

        spannableText()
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


                    viewModel.payOnline(
                        payOnDeliveryRequest!!
                    )
                }
            }
        }
    }

    private fun observeEmptyCart() {
        viewModelCart.emptyCart.observe(viewLifecycleOwner) { response ->
            when (response) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(
                        requireContext(),
                        "Something went wrong! Order is not placed!!"
                    )
                }

                Resource.Loading -> progressDialog.show()
                is Resource.Success -> {
                    progressDialog.dismiss()
                    ToastUtil.showFancyToast(requireContext(), "Order placed successfully")
                    val action =
                        PayOnDeliveryFragmentDirections.actionPayOnDeliveryFragmentToOrderConfirmationFragment(
                            orderId ?: 0
                        )
                    findNavController().navigate(action)
                }
            }
        }
    }

    private fun showUserDetailsDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_user_details)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val etName = dialog.findViewById<EditText>(R.id.etName)
        val etNumber = dialog.findViewById<EditText>(R.id.etNumber)
        val etEmail = dialog.findViewById<EditText>(R.id.etEmail)
        val etAddress = dialog.findViewById<EditText>(R.id.etAddress)
        val etAltNumber = dialog.findViewById<EditText>(R.id.etAltNumber)

        val btnSubmit = dialog.findViewById<Button>(R.id.btnSubmit)
        val btnReset = dialog.findViewById<Button>(R.id.btnReset)
        val ivClose = dialog.findViewById<ImageView>(R.id.ivClose)

        ivClose.setOnClickListener {
            dialog.dismiss()
        }

        btnReset.setOnClickListener {
            etName.text.clear()
            etNumber.text.clear()
            etEmail.text.clear()
            etAddress.text.clear()
            etAltNumber.text.clear()
        }

        btnSubmit.setOnClickListener {
            vName = etName.text.toString()
            vNumber = etNumber.text.toString()
            vEmail = etEmail.text.toString()
            vAddress = etAddress.text.toString()
            vAltNum = etAltNumber.text.toString()

            Toast.makeText(requireContext(), "Submitted!", Toast.LENGTH_SHORT).show()

            isVerified = true

            dialog.dismiss()
        }

        dialog.show()
    }


    private fun observePayOnDelivery() {
        viewModel.payOnDelivery.observe(viewLifecycleOwner) { response ->
            when (response) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), "Something went wrong")
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    orderId = response.data.data.order_id
                    ToastUtil.showFancyToast(requireContext(), "Order placed successfully")
                    viewModelCart.emptyCart()
                }
            }
        }
        viewModel.payOnline.observe(viewLifecycleOwner) { response ->
            when (response) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), "Something went wrong")
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    orderId = response.data.data.order_id
//                    ToastUtil.showFancyToast(requireContext(), "Order placed successfully")
//                    viewModelCart.emptyCart()
                    val data = response.data.data
                    orderWithId = data.order_id
                    startPayment(data.id, data.amount, data.currency)
                }
            }
        }


        viewModel.useWallet.observe(viewLifecycleOwner) { response ->
            when (response) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Log.d("User wallet", "observePayOnDelivery: ${response.message}")
                    ToastUtil.showWarningToast(requireContext(), "Something went wrong")
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    orderId = response.data.data.order_id
                    ToastUtil.showFancyToast(requireContext(), "Order placed successfully")
                    viewModelCart.emptyCart()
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
            Toast.makeText(requireContext(), "Error in payment: " + e.message, Toast.LENGTH_LONG)
                .show()
        }
    }

    private fun spannableText() {
        val text =
            "By placing the order, you have read and agreed to Cloth Crew Terms and Conditions and Privacy Policy."

        val spannable = SpannableString(text)

// clickable spans
        val termsClick = object : ClickableSpan() {
            override fun onClick(widget: View) {
                Toast.makeText(widget.context, "Terms and Conditions clicked", Toast.LENGTH_SHORT)
                    .show()
                // you can open Activity or WebView here
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true  // underline link
                ds.color = Color.BLACK      // link color
            }
        }

        val privacyClick = object : ClickableSpan() {
            override fun onClick(widget: View) {
                Toast.makeText(widget.context, "Privacy Policy clicked", Toast.LENGTH_SHORT).show()
                // you can open Activity or WebView here
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true
                ds.color = Color.BLACK
            }
        }

// set spans
        spannable.setSpan(
            termsClick,
            text.indexOf("Terms and Conditions"),
            text.indexOf("Terms and Conditions") + "Terms and Conditions".length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannable.setSpan(
            privacyClick,
            text.indexOf("Privacy Policy"),
            text.indexOf("Privacy Policy") + "Privacy Policy".length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        val tv = binding.tvTerms
        tv.text = spannable
        tv.movementMethod = LinkMovementMethod.getInstance()  // make links clickable
        tv.highlightColor = Color.TRANSPARENT                // remove link background color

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
                when (resource) {
                    is Resource.Error -> {
                        progressDialog.dismiss()
                        Toast.makeText(
                            requireContext(),
                            "Something is wrong!! Please contact to admin!!",
                            Toast.LENGTH_SHORT
                        ).show()
//                        Log.d("CheckOutplan start", "observeVerifyPlan: ${resource.message}")
                    }

                    Resource.Loading -> {
                        progressDialog.show()
                    }

                    is Resource.Success -> {
                        progressDialog.dismiss()
//                        showSuccessDialog(orderMessage!!, orderWithId)
                        viewModelCart.emptyCart()
                    }
                }
            }

        }

    }

    private fun showSuccessDialog(
        message: String = "Request successfully submitted",
        orderWithId: Int? = null
    ) {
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}