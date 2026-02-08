package com.socialseller.newclothcrew.ui.productdetails

import android.os.Bundle
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.view.ContextThemeWrapper
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.home.DateAdapter
import com.socialseller.newclothcrew.adapter.home.TimeAdapter
import com.socialseller.newclothcrew.adapter.productdetails.SizesAdapter
import com.socialseller.newclothcrew.adapter.productdetails.VariantsAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.data.viewmodel.cart.AddToCartViewModel
import com.socialseller.newclothcrew.data.viewmodel.productdetails.ProductDetailsViewModel
import com.socialseller.newclothcrew.data.viewmodel.storedata.StoreDataViewModel
import com.socialseller.newclothcrew.databinding.FragmentProductDetailsBinding
import com.socialseller.newclothcrew.model.appointments.AppointmentRequest
import com.socialseller.newclothcrew.model.buynow.BuyNowModel
import com.socialseller.newclothcrew.model.cart.AddToCartRequest
import com.socialseller.newclothcrew.model.productdetails.Variant
import com.socialseller.newclothcrew.model.productdetails.productvariants.Variants
import com.socialseller.newclothcrew.model.rented.RentNowModel
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class ProductDetailsFragment : Fragment() {

    private var _binding: FragmentProductDetailsBinding? = null
    private val binding get() = _binding!!
    private val args: ProductDetailsFragmentArgs by navArgs()
    private val viewModel: ProductDetailsViewModel by viewModels()
    private val storeDataViewModel: StoreDataViewModel by viewModels()
    private lateinit var adapter: VariantsAdapter
    private val authViewModel: AuthViewModel by viewModels()

    @Inject lateinit var preferenceManager: PreferenceManager

    private lateinit var dialog: ProgressDialog
    private lateinit var variant: List<Variant>
    private var variantId: Int = 0
    private var productId: Int = 0
    var quantityOfVariant = 0
    var productName = ""
    var brandName = ""
    var variantName: String? = null
    var shippingValue = 0
    var sellingPrice = 0
    var totalDays : Int = 0
    var imageUrl: String? = null
    var selectedSize: String? = null
    var securityPrice : Int = 0
    var startDate : String? = null
    var endDate :String? = null
    var isStock : Int = 0
    private val addToCartViewModel: AddToCartViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentProductDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        dialog = ProgressDialog(requireContext())
        productId = args.productId

        viewModel.fetchProductDetails(productId = productId)
        observeProductDetails()

//        FeedbackDialog().show(parentFragmentManager, "FeedbackDialog") // This is just for testing.

        binding.backImageButton.setOnClickListener { findNavController().navigateUp() }
        binding.backToShop.setOnClickListener { findNavController().navigateUp() }

        binding.addToCart.setOnClickListener {
            if (isStock == 0){
                Toast.makeText(requireContext(), "Out of stock", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            addToCartViewModel.addToCart(
                AddToCartRequest(
                    VariantId = variantId,
                    selectedSize = selectedSize ?: ""
                )
            )
        }
        observeAddToCart()

        binding.apply {
            qrScanner.setOnClickListener {
                Toast.makeText(requireContext(), "Coming soon...", Toast.LENGTH_SHORT).show()
            }
            notificationIcon.setOnClickListener {
                findNavController().navigate(R.id.notificationFragment)
            }
            myCart.setOnClickListener {
                findNavController().navigate(R.id.myCartFragment)
            }
        }

        addToCartViewModel.cartCount.observe(viewLifecycleOwner) { count ->
            val badge = binding.cartBadge

            if (count > 0) {
                badge.visibility = View.VISIBLE
                badge.text = count.toString()
            } else {
                badge.visibility = View.GONE
            }
        }


        binding.chartSize.setOnClickListener {
            findNavController().navigate(R.id.mainMeasurementFragment)
        }

        binding.selectDateLayout.setOnClickListener {
            showDateRangePicker()
        }

        binding.buyNow.setOnClickListener {
            if (isStock == 0){
                Toast.makeText(requireContext(), "Out of stock", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (variantName == null && selectedSize == null) {
                Toast.makeText(requireContext(), "Please select variant and size!!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val buyNow = BuyNowModel(
                imageUrl = imageUrl,
                productName = productName,
                variantId = variantId,
                productId = productId,
                quantity = 1,
                price = sellingPrice,
                selectedSize = selectedSize,
                variant = variantName
            )
            val action =
                ProductDetailsFragmentDirections.actionProductDetailsFragmentToBuyNowFragment(buyNow)
            findNavController().navigate(action)
        }

        binding.rentNow.setOnClickListener {
            if (isStock == 0){
                Toast.makeText(requireContext(), "Out of stock", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (totalDays > 0){
                val rentNow = RentNowModel(
                    imageUrl = imageUrl,
                    productName = productName,
                    variantId = variantId,
                    productId = productId,
                    quantity = 1,
                    price = sellingPrice.toString(),
                    selectedSize = selectedSize,
                    securityPrice =  securityPrice,
                    variant = variantName,
                    numberOfDays = totalDays,
                    startDate = startDate ?: "",
                    endDate = endDate ?: ""
                )
                val action = ProductDetailsFragmentDirections.actionProductDetailsFragmentToRentedFragment(null,rentNow)
                findNavController().navigate(action)
            }else{
                Toast.makeText(requireContext(), "Please select date range", Toast.LENGTH_SHORT).show()
            }
        }

        binding.bookAppointment.setOnClickListener {
            showAppointmentDialog()
        }

    }

    private fun aboutMe() {
        authViewModel.getProfile()

        authViewModel.profileMeResponse.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {

                }
                Resource.Loading -> {

                }
                is Resource.Success -> {

                    if (resource.data.data.measurements != null){
                        binding.apply {
                            armpitTextView.text = resource.data.data.measurements.armpit.toString()
                            bicepsTextView.text = resource.data.data.measurements.biceps.toString()
                            chestTextView.text = resource.data.data.measurements.chest.toString()
                            waistTextView.text = resource.data.data.measurements.waist.toString()
                            hipsTextView.text = resource.data.data.measurements.hips.toString()
                        }
                    }else{
                        binding.apply {
                            armpitTextView.text = "-"
                            bicepsTextView.text = "-"
                            chestTextView.text = "-"
                            waistTextView.text = "-"
                            hipsTextView.text = "-"
                        }
                    }


                }
            }

        }

    }

    private fun observeProductDetails() {
        viewModel.productDetails.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    binding.allNotAvailable.visibility = View.VISIBLE
                    dialog.dismiss()
                }

                Resource.Loading -> {
                    dialog.show()
                }

                is Resource.Success -> {

                    dialog.dismiss()
                    binding.productDetailsNested.visibility = View.VISIBLE
                    binding.allNotAvailable.visibility = View.GONE
                    val product = resource.data.data.product
                    variantName = product.variants.firstOrNull()?.name
                    isStock = product.variants.firstOrNull()?.quantity ?: 0
                    selectedSize = product.variants.firstOrNull()?.secondary_attribute?.value?.firstOrNull()

                    sellingPrice = if (preferenceManager.isPremiumMember){
                        product.variants.firstOrNull()?.premium_price?.toIntOrNull() ?: 0
                    }else{
                        product.variants.firstOrNull()?.price?.toIntOrNull() ?: 0
                    }

                    securityPrice = product.variants.firstOrNull()?.security_price ?: 0
                    variantId = product.variants.firstOrNull()?.id ?: 0
                    imageUrl = product.variants.firstOrNull()?.thumbnail?.url ?: ""
                    productName = product.name
                    binding.productName.text = productName
                    binding.brandName.text =product.brand_name ?: ""
                    binding.returnDaysTextView.text = "For ${product.return_days} Days"
                    val plainText = Html.fromHtml(product.description).toString()
                    binding.description.text = plainText
                    // set thumbnail
                    Glide.with(this)
                        .load(product.thumbnail?.url)
                        .into(binding.thumbnailImage)

                    // set gallery
                    binding.galleryImageLayout.removeAllViews()
                    product.gallery.forEach { media ->
                        val imageView = ImageView(requireContext()).apply {
                            layoutParams = LinearLayout.LayoutParams(200, 200).apply {
                                marginEnd = 8
                            }
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            Glide.with(this)
                                .load(media.url)
                                .into(this)
                        }
                        // Click → set this image as the main thumbnail
                        imageView.setOnClickListener {
                            Glide.with(this)
                                .load(media.url)
                                .into(binding.thumbnailImage)
                        }
                        binding.galleryImageLayout.addView(imageView)
                    }

                    val variantList = product.variants.map { variant ->
                        Variants(
                            id = variant.id,
                            name = variant.name,
                            price = variant.price,
                            bookingPrice = variant.booking_price,
                            premiumPrice = variant.premium_price,
                            cutPrice = variant.strike_price,
                            imageUrl = variant.thumbnail?.url,
                            stock = variant.quantity ?: 0,
                            securityPrice = variant.security_price ?: 0,
                            primaryAttribute = variant.primary_attribute,
                            secondaryAttribute = variant.secondary_attribute
                        )
                    }

                    setupVariants(variantList)


                }
            }
        }
    }

    private fun updateVariantUI(variant: Variants) {
        variantId = variant.id
        binding.priceTextView.text = if (preferenceManager.isPremiumMember) variant.premiumPrice.toRupee() else  variant.price?.toRupee()
        binding.stockTextView.text =
            if (variant.stock > 0) "Only ${variant.stock} left in stock" else "Out of stock"
        binding.securityDepositTextView.text = variant.securityPrice.toRupee()
    }

    private fun setupVariants(variantList: List<Variants>) {
        adapter = VariantsAdapter(variantList) { selected ->
            isStock = selected.stock
            binding.tvSize.visibility = View.VISIBLE
            variantId = selected.id
            quantityOfVariant = 1
            imageUrl = selected.imageUrl ?: ""
            variantName = selected.name ?: "Unknown"
            sellingPrice = selected.price?.toIntOrNull() ?: 0
            securityPrice = selected.securityPrice ?: 0
            selectedSize = null

            // ✅ Now setup sizes for this variant
            val sizes =
                selected.secondaryAttribute?.value ?: emptyList() // depends on your API model
            val sizesAdapter = SizesAdapter(sizes) { selectedSize ->

                this.selectedSize = selectedSize
                Toast.makeText(requireContext(), selectedSize, Toast.LENGTH_SHORT).show()
                Log.d("selectedSize", "setupVariants: $selectedSize")
            }

            binding.rvSizes.layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            binding.rvSizes.adapter = sizesAdapter


            binding.priceTextView.text =  if (preferenceManager.isPremiumMember){ "₹${ selected.premiumPrice}.00" } else{ "₹${ selected.price}.00"}

            updateVariantUI(selected)
//            binding.priceCutTextView.text =
//                "₹${selected.cutPrice}.00"
        }

        binding.rvVariants.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        binding.rvVariants.adapter = adapter

        // ✅ Auto-select first variant after loading
        if (variantList.isNotEmpty()) {
            adapter.setSelectedVariant(0) // select first item visually
            val firstVariant = variantList.first()
            updateVariantUI(firstVariant)

            // setup its sizes
            val sizes = firstVariant.secondaryAttribute?.value ?: emptyList()
            val sizesAdapter = SizesAdapter(sizes) { selectedSize ->
                this.selectedSize = selectedSize
            }
            binding.rvSizes.layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            binding.rvSizes.adapter = sizesAdapter

            binding.tvSize.visibility = View.VISIBLE
        }
    }


    private fun observeAddToCart() {
        addToCartViewModel.addToCart.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    dialog.dismiss()
                }

                Resource.Loading -> {
                    dialog.show()
                }

                is Resource.Success -> {
                    dialog.dismiss()
                    ToastUtil.showFancyToast(requireContext(), resource.data.message!!)
                }
            }
        }
    }


//    private fun showDateRangePicker() {
//
//        // Disable past dates
//        val constraintsBuilder = CalendarConstraints.Builder()
//            .setValidator(DateValidatorPointForward.now()) // only future (>= today)
//
//
//        val builder = MaterialDatePicker.Builder.dateRangePicker()
//
//        val picker = builder.build()
//
//        picker.show(parentFragmentManager, "DateRangePicker")
//
//        picker.addOnPositiveButtonClickListener { dateRange ->
//            val start = dateRange.first
//            val end = dateRange.second
//
//            startDate = formatDate(start)
//            endDate = formatDate(end)
//
//            val formatted = "$startDate - $endDate"
//            binding.selectedDate.text = formatted
//
//            totalDays = calculateDays(start, end)
//            binding.selectedDays.text = "$totalDays Days"
//
//        }
//    }

    private fun showDateRangePicker() {

        // Disable past dates
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.now())

        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setCalendarConstraints(constraintsBuilder.build())
            .setTheme(R.style.CustomMaterialDatePicker)
            .build()

        picker.show(parentFragmentManager, "DateRangePicker")

        picker.addOnPositiveButtonClickListener { dateRange ->
            val start = dateRange.first
            val end = dateRange.second

            startDate = formatDate(start)
            endDate = formatDate(end)

            binding.selectedDate.text = "$startDate - $endDate"

            totalDays = calculateDays(start, end)
            binding.selectedDays.text = "$totalDays Days"
        }
    }


    private fun calculateDays(start: Long?, end: Long?): Int {
        if (start == null || end == null) return 0
        val oneDayMillis = 24 * 60 * 60 * 1000
        return ((end - start) / oneDayMillis).toInt() + 1
    }

    private fun formatDate(timestamp: Long?): String {
        if (timestamp == null) return ""
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    private fun showAppointmentDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_book_appointment, null)
        val dialog = AlertDialog.Builder(requireContext(), R.style.RoundedDialog)
            .setView(dialogView)
            .create()


        val recyclerDates = dialogView.findViewById<RecyclerView>(R.id.recyclerDates)
        val recyclerTimes = dialogView.findViewById<RecyclerView>(R.id.recyclerTimes)
        val btnBook = dialogView.findViewById<Button>(R.id.btnBookAppointment)

        // 1️⃣ Generate next 7 days
        val daysList = mutableListOf<Triple<String, String, String>>() // day, dateText, dateForApi
        val calendar = Calendar.getInstance()
        val displayDateFormat =
            SimpleDateFormat("dd MMM", Locale.getDefault()) // for UI e.g. "15 Nov"
        val displayDayFormat = SimpleDateFormat("EEE", Locale.getDefault()) // for UI e.g. "Sat"
        val apiDateFormat =
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) // for API e.g. "2025-11-15"

        for (i in 0 until 7) {
            val day = displayDayFormat.format(calendar.time)
            val dateText = displayDateFormat.format(calendar.time)
            val apiDate = apiDateFormat.format(calendar.time)
            daysList.add(Triple(day, dateText, apiDate))
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        // 2️⃣ Generate times (9 AM → 6 PM)
        val timeSlots = (9..17).map { hour ->
            val time = if (hour < 12) "$hour:00 AM"
            else if (hour == 12) "12:00 PM"
            else "${hour - 12}:00 PM"
            time
        }

        var selectedDate: Triple<String, String, String>? = null
        var selectedTime: String? = null

        recyclerDates.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recyclerDates.adapter = DateAdapter(daysList.map { it.first to it.second }) { selected ->
            // find the matching triple for API value
            selectedDate =
                daysList.find { it.first == selected.first && it.second == selected.second }
        }

        recyclerTimes.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recyclerTimes.adapter = TimeAdapter(timeSlots) { selectedTime = it }

        btnBook.setOnClickListener {

//            btnBook.visibility = View.GONE
//            dialogView.findViewById<Button>(R.id.progressbar).visibility = View.VISIBLE


            if (selectedDate == null || selectedTime == null) {
                Toast.makeText(requireContext(), "Please select date and time", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            try {
                // Parse date (dd MMM → yyyy-MM-dd)
                val inputDateFormat = SimpleDateFormat("dd MMM", Locale.ENGLISH)
                val outputDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
                val parsedDate = inputDateFormat.parse(selectedDate!!.second)
                val formattedDate = outputDateFormat.format(parsedDate!!)

                // Parse time ("hh:mm a" → "HH:mm:ss")
                val inputTimeFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
                val outputTimeFormat = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH)
                val parsedTime = inputTimeFormat.parse(selectedTime!!)
                val formattedTime = outputTimeFormat.format(parsedTime!!)

                storeDataViewModel.appointment(
                    AppointmentRequest(
                        date = formattedDate,
                        time = formattedTime,
                        userId = preferenceManager.userId
                    )
                )

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Error parsing date/time", Toast.LENGTH_SHORT)
                    .show()
            }
        }

        dialog.show()

        storeDataViewModel.appointment.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { resource ->
                when (resource) {
                    is Resource.Error -> {
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT)
                            .show()
                    }

                    Resource.Loading -> {}
                    is Resource.Success -> {
                        Toast.makeText(requireContext(), resource.data.message, Toast.LENGTH_SHORT)
                            .show()
                        dialog.dismiss()
                    }
                }
            }

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()

        aboutMe()
    }
}