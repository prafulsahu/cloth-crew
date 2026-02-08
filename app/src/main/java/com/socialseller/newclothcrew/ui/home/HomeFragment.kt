package com.socialseller.newclothcrew.ui.home

import com.socialseller.newclothcrew.adapter.home.NewCategoryAdapter
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.home.DateAdapter
import com.socialseller.newclothcrew.adapter.home.FirstCollectionProductAdapter
import com.socialseller.newclothcrew.adapter.home.ImageSliderAdapter
import com.socialseller.newclothcrew.adapter.home.SpecialCollectionAdapter
import com.socialseller.newclothcrew.adapter.home.StoresAdapter
import com.socialseller.newclothcrew.adapter.home.TimeAdapter
import com.socialseller.newclothcrew.data.networkstate.CategoryUiState
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.collectionproduct.CollectionProductViewModel
import com.socialseller.newclothcrew.data.viewmodel.home.BannerViewModel
import com.socialseller.newclothcrew.data.viewmodel.home.CategoryViewModel
import com.socialseller.newclothcrew.data.viewmodel.home.CollectionViewModel
import com.socialseller.newclothcrew.data.viewmodel.home.StoreViewModel
import com.socialseller.newclothcrew.data.viewmodel.storedata.StoreDataViewModel
import com.socialseller.newclothcrew.databinding.FragmentHomeBinding
import com.socialseller.newclothcrew.model.appointments.AppointmentRequest
import com.socialseller.newclothcrew.model.collection.FirstCollectionProduct
import com.socialseller.newclothcrew.model.home.CategoryModel
import com.socialseller.newclothcrew.model.home.StoreItem
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.ui.login.LogInFragmentDirections
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var handler: Handler
    private lateinit var runnable: Runnable
    private var currentPage = 0
    private val delay: Long = 3000 // 3 seconds

    private val categoryViewModel: CategoryViewModel by activityViewModels()
    private val bannerViewModel: BannerViewModel by viewModels()
    private val storeViewModel: StoreViewModel by viewModels()

    @Inject
    lateinit var prefs: PreferenceManager
    private val storeDataViewModel: StoreDataViewModel by viewModels()

    private val collectionViewModel: CollectionViewModel by activityViewModels() //CollectionProductViewModel
    private val collectionProductViewModel: CollectionProductViewModel by activityViewModels() //CollectionProductViewModel
    private lateinit var categoryAdapter: NewCategoryAdapter

    private lateinit var bannerAdapter: ImageSliderAdapter

    private lateinit var collectionAdapter: SpecialCollectionAdapter
    private lateinit var firstCollectionProductAdapter: FirstCollectionProductAdapter
    private lateinit var storesAdapter: StoresAdapter
    private lateinit var festivalAdapter: SpecialCollectionAdapter

    private val images = listOf(
        R.drawable.img_1,
        R.drawable.img_1,
        R.drawable.img_1
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.swipeRefresh.setOnRefreshListener {
            refreshData()
        }


        // Forward animation when entering
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
        // Reverse animation when reentering (back)
        reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)
        // Exit animation
        exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
        // Return animation
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)

        /*    --------------------Category starts here-------------------           */
        categoryViewModel.fetchCategories()
        observeCategories()

        categoryAdapter = NewCategoryAdapter(emptyList(), { item ->
//            val action = HomeFragmentDirections
//                .actionHomeFragmentToAllProductsFragment2(
//                    categoryId = item.id,
//                    productName = item.name
//                )

            val action = HomeFragmentDirections.actionHomeFragmentToSubcategoryFragment(
                categoryId = item.id,
                categoryName = item.name
            )

            findNavController().navigate(action)
            // handle click here
        }) {
            (requireActivity() as HomeActivity).binding.bottomNavigation.selectedItemId =
                R.id.categoryFragment
        }
        binding.categoriesHorizontalRecyclerView.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter

        }
        /*        ----------------------Category Ends here -------------------------     */

        /* ----------------------------- Banner starts here ------------------------- */
        setupImageSlider()
        /* -------------------------------- Banner ends here ------------------------- */

        /* --------------------------- Best Seller Start here ---------------------------*/

        storeViewModel.getStores()
        observeStores()

        storesAdapter = StoresAdapter({
            val latitude = it.latitude  // replace with your value
            val longitude = it.longitude  // replace with your value


            // "geo:lat,lng?q=lat,lng(label)" → opens with pin and label
            val gmmIntentUri =
                Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${it.name})")


            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps") // Force Google Maps

            try {
                startActivity(mapIntent)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Google Maps not installed", Toast.LENGTH_SHORT)
                    .show()
            }
        }) {
//            Toast.makeText(requireContext(), "$it Clicked", Toast.LENGTH_SHORT).show()
//            val action = HomeFragmentDirections.actionHomeFragmentToStoreHomeFragment(it.id,it.name)
//            findNavController().navigate(action)
            showAppointmentDialog()

        }
        binding.recyclerViewStores.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewStores.adapter = storesAdapter

        /*  --------------------------Best Seller Ends here -----------------------------*/



        collectionSliderPager()
        festivalSliderPager(binding.recyclerViewFestivalCollection)
//        storeList()
//        festivalSliderPager(binding.recyclerViewFestivalCollection)

    }

    private fun refreshData() {

        // Categories
        categoryViewModel.fetchCategories()

        // Banners
        bannerViewModel.fetchBanners()

        // Stores
        storeViewModel.getStores()

        // Collections
        collectionViewModel.fetchCollections()

        // Stop refresh after small delay
        Handler(Looper.getMainLooper()).postDelayed({
            binding.swipeRefresh.isRefreshing = false
        }, 1200)
    }


    private fun observeStores() {

        storeViewModel.stores.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    storesAdapter.showShimmerLoading()
                }

                is Resource.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    val stores = resource.data?.stores ?: emptyList()
                    storesAdapter.setData(stores.map {
                        StoreItem(
                            id = it.id,
                            name = it.name,
                            address = it.address,
                            phone = it.phone,
                            hours = "Working Hours: ${it.open_time}AM - ${it.close_time}PM",
                            imageResId = R.drawable.store_one, // placeholder
                            url = it.thumbnail.url,
                            latitude = it.latitude,
                            longitude = it.longitude
                        )
                    })
                }

                is Resource.Error -> {
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeCategories() {
        categoryViewModel.categoriesResult.observe(viewLifecycleOwner) { state ->

            when (state) {
                is CategoryUiState.Loading -> {
                    categoryAdapter.showLoading()
                }

                is CategoryUiState.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    categoryAdapter.updateList(state.categories)
                }

                is CategoryUiState.Error -> {
                    categoryAdapter.hideLoading()
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    private fun collectionSliderPager() {

        collectionAdapter = SpecialCollectionAdapter(emptyList()) { item ->
            Toast.makeText(requireContext(), "${item.name} Clicked", Toast.LENGTH_SHORT).show()
            val action = HomeFragmentDirections.actionHomeFragmentToCollectionProductFragment(
                item.id,
                item.name
            )

            findNavController().navigate(action)
        }
        //This is for special collection
        binding.collectionRecycler.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.collectionRecycler.adapter = collectionAdapter

        //This is for festival collection
        binding.recyclerViewFestivalCollection.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerViewFestivalCollection.adapter = collectionAdapter

        // shimmer first

        collectionViewModel.fetchCollections()

        collectionAdapter.showShimmerEffect()
        collectionViewModel.collections.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> collectionAdapter.showShimmerEffect()
                is Resource.Success -> {
                    val mapped = it.data.data.map { c ->
                        CategoryModel(
                            id = c.id,
                            name = c.name,
                            thumbnail = c.thumbnail.url,
                            products = c.products,
                            ProductId = c.ProductId.toString(),
                            ThumbnailId = c.ThumbnailId.toString()
                        )
                    }
                    collectionAdapter.setData(mapped)
                    val festivalId = it.data.data
                        .firstOrNull { c -> c.name.equals("festival collection", true) }
                        ?.id
                    if (festivalId != null) {
                        collectionProductViewModel.getFirstCollectionProducts(festivalId)

                    } else {
                        // fallback if not found
                        collectionProductViewModel.getFirstCollectionProducts(it.data.data.first().id)
                        binding.collectionName.text = it.data.data.first().name
                    }
                }

                is Resource.Error -> {
                    collectionAdapter.setData(emptyList())
                }
            }
        }

    }

    private fun festivalSliderPager(recyclerView: RecyclerView) {

        firstCollectionProductAdapter = FirstCollectionProductAdapter(emptyList()) { item ->
            val action = HomeFragmentDirections.actionHomeFragmentToProductDetailsFragment(item.productId)
            findNavController().navigate(action)
        }

        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
//            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = firstCollectionProductAdapter

//        // shimmer first
//        festivalAdapter.showShimmerEffect()

        collectionProductViewModel.getFirstCollectionProducts.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { resource ->
                when (resource) {
                    is Resource.Loading -> {
//                        // show progress bar
//                        progressDialog.show()
//                        binding.buttonRequestOTP.isEnabled = false
//                        Toast.makeText(requireContext(), "Loading....", Toast.LENGTH_SHORT).show()
                    }

                    is Resource.Success -> {
//                        Toast.makeText(requireContext(), "Success....", Toast.LENGTH_SHORT).show()
//                        progressDialog.dismiss()
                        Log.d("First festival", "festivalSliderPager: ")
                        val mapped = resource.data.data.products.map { product ->
                            FirstCollectionProduct(
                                productId = product.id,
                                title = product.name,
                                imageUrl = product.thumbnail.url,
                                price = if (prefs.isPremiumMember) product.variants.firstOrNull()?.premium_price?.toIntOrNull()
                                    ?: 0 else product.variants.firstOrNull()?.price?.toIntOrNull()
                                    ?: 0,
                                mrp = product.variants.firstOrNull()?.strike_price?.toIntOrNull()
                                    ?: 0
                            )
                        }

                        if (mapped.isEmpty()) {
                            Toast.makeText(requireContext(), "THis is empty", Toast.LENGTH_SHORT)
                                .show()
                            binding.firstCollectionLayout.visibility = View.GONE
                        } else {
                            firstCollectionProductAdapter.updateData(mapped)
                        }

                    }

                    is Resource.Error -> {

                        // show error message
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }


        }


    }

    private fun observeSendOtpResult() {
        // Observe LiveData

    }

    private fun setupImageSlider() {
        bannerAdapter = ImageSliderAdapter()
        binding.imageSlider.adapter = bannerAdapter

        // shimmer at first
        bannerAdapter.showShimmer()

        // call fetch
        bannerViewModel.fetchBanners()

        bannerViewModel.banners.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> bannerAdapter.showShimmer()
                is Resource.Success -> bannerAdapter.updateList(state.data.data)
                is Resource.Error -> {
                    bannerAdapter.showShimmer() // fallback
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Circular scroll
        binding.imageSlider.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentPage = position
            }
        })

        // Auto scroll
        handler = Handler(Looper.getMainLooper())
        runnable = object : Runnable {
            override fun run() {
                if (currentPage == images.size) currentPage = 0
                binding.imageSlider.setCurrentItem(currentPage++, true)
                handler.postDelayed(this, delay)
            }
        }

        // Dot Indicator
        TabLayoutMediator(binding.tabIndicator, binding.imageSlider) { _, _ -> }.attach()

//        for (i in 0 until binding.tabIndicator.tabCount) {
//            val tab = (binding.tabIndicator.getChildAt(0) as ViewGroup).getChildAt(i)
//            val layoutParams = tab.layoutParams as ViewGroup.MarginLayoutParams
//            layoutParams.setMargins(8, 0, 8, 0) // spacing between indicators
//            tab.layoutParams = layoutParams
//        }


    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed(runnable, delay)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(runnable)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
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
                        userId = prefs.userId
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

}