package com.socialseller.newclothcrew.ui.proplans

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.google.android.material.transition.MaterialSharedAxis
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.plans.PlansAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.data.viewmodel.globalstore.GlobalOrStoreViewModel
import com.socialseller.newclothcrew.data.viewmodel.plans.PlanViewModel
import com.socialseller.newclothcrew.databinding.FragmentProPlansBinding
import com.socialseller.newclothcrew.model.plan.BuyPlanRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanFormRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyRequest
import com.socialseller.newclothcrew.utility.DateTimeUtils
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class ProPlansFragment : Fragment() {

    private var _binding: FragmentProPlansBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var preferenceManager: PreferenceManager

    private val plansViewModel: PlanViewModel by viewModels()
    private val globalOrStoreViewModel: GlobalOrStoreViewModel by viewModels()

    private val authViewModel: AuthViewModel by viewModels()
    private val planViewModel: PlanViewModel by viewModels()

    lateinit var progressDialog: ProgressDialog
    private var isShow = false
    //planPhotoLayout

    var planId = 0

    var razorpayKey: String? = null

    var isVerified: Boolean = false

    var registerCertificateId = 0

    private val pickFileLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { selectedUri ->
                val file = uriToFile(requireContext(), selectedUri)
                file?.let { file -> authViewModel.uploadImage(file) }
            }
        }


    fun uriToFile(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile = File.createTempFile(
                "upload_${System.currentTimeMillis()}",
                ".jpg",
                context.cacheDir
            )
            tempFile.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun observeUploadResult() {
        authViewModel.uploadResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    // show loader (progress bar / dialog)
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    ToastUtil.showFancyToast(requireContext(), "Upload Success!")
                    // You can also save URL from response
                    val uploadedUrl = result.data.firstOrNull()?.url
                    registerCertificateId = result.data.firstOrNull()?.id ?: 0
                    Log.d("uploadedUrl", "observeUploadResult: $uploadedUrl")
                    // e.g. prefs.profileUrl = uploadedUrl
                }

                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), "Upload Failed: ${result.message}")
                    Log.d("uploadedUrl", "observeUploadResult: ${result.message}")
                }
            }
        }
    }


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
        _binding = FragmentProPlansBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferenceManager = PreferenceManager(requireContext())
        progressDialog = ProgressDialog(requireContext())


        aboutMe() //step 0


        observeGlobalData()

        observePlan()

        observeVerifyPlan()

        observePremiumPlanForm()

        observeUploadResult()

        binding.showPremium.setOnClickListener {
            if (!isShow) {
                isShow = true
                binding.showPremium.text = "Hide All Premium"
                binding.rvPlans.visibility = View.VISIBLE
            } else {
                isShow = false
                binding.showPremium.text = "Show All Premium"
                binding.rvPlans.visibility = View.GONE
            }

        }

        plansViewModel.getPlanPhoto()
        observePlanPhoto()

    }

    private fun observePlanPhoto() {
        plansViewModel.getPlanPhoto.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    val data = resource.data.data
                    progressDialog.dismiss()
                    Glide.with(requireContext()).load(data.planphotologo.url)
                        .placeholder(R.drawable.dummy_image).into(binding.logo)
                    Glide.with(requireContext()).load(data.planphoto.url)
                        .placeholder(R.drawable.dummy_image).into(binding.modelPhoto)
                    binding.planPhotoLayout.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun aboutMe() {
        authViewModel.getProfile()

        authViewModel.profileMeResponse.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Log.d("ObserveAbout me", "observeAboutMe: ${resource.message}")
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    if (resource.data.data.subscription != null) {
                        binding.apply {
                            selectedPlan.visibility = View.VISIBLE
                            binding.rvPlans.visibility = View.GONE
                            binding.showPremium.visibility = View.GONE
                            preferenceManager.isPremiumMember = resource.data.data.isPremium
                            preferenceManager.planName = resource.data.data.subscription.plan.name
                            tvPremiumPricing.text =
                                "Premium Pricing: " + if (resource.data.data.subscription?.plan!!.premium_pricing) "✓" else "✗"
                            tvPrepaidAllowed.text =
                                "Prepaid Allowed: " + if (resource.data.data.subscription?.plan!!.prepaid_allowed) "✓" else "✗"
                            tvCodAllowed.text =
                                "Cash on Delivery: " + if (resource.data.data.subscription?.plan!!.cod_allowed) "✓" else "✗"
                            validity.text = "Valid Till - " + DateTimeUtils.calculateReturnDate(
                                resource.data.data.subscription.valid_from,
                                resource.data.data.subscription.plan.validity
                            )
                        }
                    } else {
                        binding.selectedPlan.visibility = View.GONE
                        binding.rvPlans.visibility = View.GONE
                        plans()// Step 1
                    }


                }
            }

        }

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
                    }

                    Resource.Loading -> {
                        progressDialog.show()
                    }

                    is Resource.Success -> {
                        progressDialog.dismiss()
                        showSuccessDialog("You are now premium member!!")
                    }
                }
            }

        }

    }

    private fun showSuccessDialog(message: String = "Request successfully submitted") {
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
        val okButton = dialog.findViewById<Button>(R.id.noDataButton)
        val animationView = dialog.findViewById<LottieAnimationView>(R.id.noInternetAnimation)

        // Set message dynamically
        messageText.text = message

        // Start animation (optional, already autoplay in XML)
        animationView.playAnimation()

        // OK button click
        okButton.setOnClickListener {
            aboutMe()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun observePlan() {
        plansViewModel.buyPlans.observe(viewLifecycleOwner) { resource ->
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
                    val data = resource.data.data
                    startPayment(data.id, data.amount, data.currency) // Step 4 to start razor pay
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

    private fun plans() {
        plansViewModel.storesPlans()
        plansViewModel.storesPlans.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Log.d("Plans list", "plans: ${resource.message}")

                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()

                    val planList = resource.data.data ?: emptyList()

                    Log.d("Plans list", "plans: $planList")

                    val adapter = PlansAdapter(planList) { plan ->
                        // Handle Buy Now click
                        // You can navigate or call ViewModel action here
                        // showUserDetailsDialog()// TODO
                        planId = plan.id
                        showBusinessDialog()


                    }
                    binding.rvPlans.layoutManager = LinearLayoutManager(requireContext())
                    binding.rvPlans.adapter = adapter


                }
            }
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
                    if (planId > 0) {
                        plansViewModel.buyPlans(
                            BuyPlanRequest(
                                plan_id = planId,
                            )
                        )  //Step 3
                    }

                }
            }
        }
    }

    private fun showBusinessDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_business_details)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val etFullName = dialog.findViewById<EditText>(R.id.etFullName)
        val etContact = dialog.findViewById<EditText>(R.id.etContact)
        val etEmail = dialog.findViewById<EditText>(R.id.etEmail)
        val etCity = dialog.findViewById<EditText>(R.id.etCity)
        val etState = dialog.findViewById<EditText>(R.id.etState)
        val etPin = dialog.findViewById<EditText>(R.id.etPinCode)
        // NEW Spinner + Other
        val spServiceType = dialog.findViewById<Spinner>(R.id.spServiceType)
        val etOtherService = dialog.findViewById<EditText>(R.id.etOtherService)
//        val rgType = dialog.findViewById<RadioGroup>(R.id.rgBusinessType)
//        val etOtherBusiness = dialog.findViewById<EditText>(R.id.etOtherBusiness)

//        val etIndustry = dialog.findViewById<EditText>(R.id.etIndustry)
//        val etBusinessAddress = dialog.findViewById<EditText>(R.id.etBusinessAddress)


        // NEW FIELDS
        val etBrandName = dialog.findViewById<EditText>(R.id.etBrandName)
        val etWebsite = dialog.findViewById<EditText>(R.id.etWebsite)
        val etInstagram = dialog.findViewById<EditText>(R.id.etInstagram)
        val etContactNumber = dialog.findViewById<EditText>(R.id.etContactNumber)
        val etEmailAddress = dialog.findViewById<EditText>(R.id.etEmailAddress)
        val etOfficeAddress = dialog.findViewById<EditText>(R.id.etOfficeAddress)


//        val etGST = dialog.findViewById<EditText>(R.id.etGST)
//        val etPAN = dialog.findViewById<EditText>(R.id.etPAN)
//        val etCIN = dialog.findViewById<EditText>(R.id.etCIN)
//        val etMSME = dialog.findViewById<EditText>(R.id.etMSME)

//        val btnUpload = dialog.findViewById<Button>(R.id.btnUploadCertificate)
        val btnSubmit = dialog.findViewById<Button>(R.id.btnSubmit)
        val btnReset = dialog.findViewById<Button>(R.id.btnReset)
        val ivClose = dialog.findViewById<ImageView>(R.id.ivClose)

        // -----------------------------
        // SPINNER SETUP
        // -----------------------------
        val adapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.service_type_list,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spServiceType.adapter = adapter

        spServiceType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = parent.getItemAtPosition(position).toString()
                etOtherService.visibility = if (selected == "Other") View.VISIBLE else View.GONE
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // Select file
//        btnUpload.setOnClickListener {
//            pickFileLauncher.launch("*/*")   // PDF/JPG
//        }

        // Close
        ivClose.setOnClickListener { dialog.dismiss() }

        // Reset
        btnReset.setOnClickListener {
            etFullName.text.clear()
            etContact.text.clear()
            etEmail.text.clear()
            etCity.text.clear()
            etState.text.clear()
            etPin.text.clear()


            etBrandName.text.clear()
            etWebsite.text.clear()
            etInstagram.text.clear()
            etContactNumber.text.clear()
            etEmailAddress.text.clear()
            etOfficeAddress.text.clear()
        }

        // Submit
        btnSubmit.setOnClickListener {

            if (!validateForm(
                    etFullName,
                    etEmail,
                    etContact,
                    etCity,
                    etState,
                    etPin,
                    etBrandName,
                    etContactNumber,
                    etEmailAddress,
                    etOfficeAddress
                )
            ) {
                Toast.makeText(
                    requireContext(),
                    "Please fill required fields!!",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val fullName = etFullName.text.toString()
//            val businessType = getSelectedBusinessType(rgType, etOtherBusiness.text.toString())
//            val industry = etIndustry.text.toString()
//            val address = etBusinessAddress.text.toString()
            val email = etEmail.text.toString()
            val contact = etContact.text.toString()
            val city = etCity.text.toString()
            val state = etState.text.toString()
            val pin = etPin.text.toString()

            val serviceType =
                if (spServiceType.selectedItem.toString() == "Other")
                    etOtherService.text.toString()
                else spServiceType.selectedItem.toString()

            val brandName = etBrandName.text.toString()
            val website = etWebsite.text.toString()
            val instagram = etInstagram.text.toString()
            val contactNumber = etContactNumber.text.toString()
            val emailAddress = etEmailAddress.text.toString()
            val officeAddress = etOfficeAddress.text.toString()

//            val gst = etGST.text.toString()
//            val pan = etPAN.text.toString()
//            val cin = etCIN.text.toString()
//            val msme = etMSME.text.toString()

            planViewModel.premiumPlanForm(
                PremiumPlanFormRequest(
                    name = fullName,
                    email = email,
                    phone = contact,
                    city = city,
                    state = state,
                    pincode = pin,
                    // NEW FIELDS
                    brandName = brandName,
                    website = website,
                    instagramId = instagram,
                    contact_number = contactNumber,
                    brand_email =emailAddress ,
                    office_address =officeAddress ,
                    service_type = serviceType,
                    userId = preferenceManager.userId
                )
            )

            dialog.dismiss()
        }

        dialog.show()
    }


    private fun observePremiumPlanForm() {
        planViewModel.premiumPlanForm.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { resource ->
                when (resource) {
                    is Resource.Error -> {
                        progressDialog.dismiss()
                        Log.d(
                            "observePremiumPlanForm",
                            "observePremiumPlanForm: ${resource.message}"
                        )
                    }

                    Resource.Loading -> {
                        progressDialog.show()
                    }

                    is Resource.Success -> {
                        progressDialog.dismiss()
                        globalOrStoreViewModel.globalData()// Step 2
                    }
                }
            }
        }
    }

//    private fun getSelectedBusinessType(rg: RadioGroup, otherText: String): String {
//        return when (rg.checkedRadioButtonId) {
//            R.id.rbProprietorship -> "Proprietorship"
//            R.id.rbPartnership -> "Partnership"
//            R.id.rbPvtLtd -> "Pvt. Ltd. Company"
//            R.id.rbLLP -> "LLP"
//            R.id.rbOther -> "Other: $otherText"
//            else -> ""
//        }
//    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun validateForm(
        etFullName: EditText,
        etEmail: EditText,
        etContact: EditText,
        etCity: EditText,
        etState: EditText,
        etPin: EditText,
        etBrandName: EditText,
        etContactNumber: EditText,
        etEmailAddress: EditText,
        etOfficeAddress: EditText,
    ): Boolean {

        var isValid = true

        // Business Name
        if (etFullName.text.toString().trim().isEmpty()) {
            etFullName.error = "Full name required"
            isValid = false
        }
        if (etEmail.text.toString().trim().isEmpty()) {
            etEmail.error = "Email id required"
            isValid = false
        }
        if (etContact.text.toString().trim().isEmpty()) {
            etContact.error = "Email id required"
            isValid = false
        }

        // Business Type
//        if (rgType.checkedRadioButtonId == -1) {
//            Toast.makeText(requireContext(), "Please select business type", Toast.LENGTH_SHORT)
//                .show()
//            isValid = false
//        } else if (rgType.checkedRadioButtonId == R.id.rbOther &&
//            etOtherBusiness.text.toString().trim().isEmpty()
//        ) {
//            etOtherBusiness.error = "Specify business type"
//            isValid = false
//        }

        // Industry
        if (etBrandName.text.toString().trim().isEmpty()) {
            etBrandName.error = "Brand name required"
            isValid = false
        }
        if (etContactNumber.text.toString().trim().isEmpty()) {
            etContactNumber.error = "Contact number required"
            isValid = false
        }
        if (etEmailAddress.text.toString().trim().isEmpty()) {
            etEmailAddress.error = "Email required"
            isValid = false
        }
        if (etOfficeAddress.text.toString().trim().isEmpty()) {
            etOfficeAddress.error = "Office address required"
            isValid = false
        }

        // Address
        if (etOfficeAddress.text.toString().trim().isEmpty()) {
            etOfficeAddress.error = "Address required"
            isValid = false
        }

        // City
        if (etCity.text.toString().trim().isEmpty()) {
            etCity.error = "City required"
            isValid = false
        }

        // State
        if (etState.text.toString().trim().isEmpty()) {
            etState.error = "State required"
            isValid = false
        }

        // PIN validation (6 digits)
        val pinCode = etPin.text.toString().trim()
        if (pinCode.isEmpty()) {
            etPin.error = "PIN required"
            isValid = false
        } else if (pinCode.length != 6) {
            etPin.error = "PIN must be 6 digits"
            isValid = false
        }

        return isValid
    }


    fun onPaymentSuccess(p0: String?, p1: PaymentData?) {
        val request = PremiumPlanVerifyRequest(
            razorpay_signature = p1?.signature ?: "",
            razorpay_order_id = p1?.orderId ?: "",
            razorpay_payment_id = p1?.paymentId ?: ""
        )

        plansViewModel.planVerify(request) // Step 5 to verify payment

        Log.d("CheckOutplan start", "onPaymentError: $p1")
        Log.d("CheckOutplan start", "onPaymentError: $p0")
    }

    fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {
        Toast.makeText(requireContext(), "Payment Failed: $p1", Toast.LENGTH_LONG).show()
        Log.d("CheckOutplan start", "onPaymentError: $p1")
        Log.d("CheckOutplan start", "onPaymentError: $p2")
    }
}