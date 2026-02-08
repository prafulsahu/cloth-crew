package com.socialseller.newclothcrew.ui

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.category.CategoryAdapter
import com.socialseller.newclothcrew.databinding.ActivityHomeBinding
import com.socialseller.newclothcrew.ui.buynow.BuyNowFragment
import com.socialseller.newclothcrew.ui.proplans.ProPlansFragment
import com.socialseller.newclothcrew.ui.rented.RentedFragment
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.core.view.isGone
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.socialseller.newclothcrew.adapter.collection.CollectionAdapter
import com.socialseller.newclothcrew.adapter.home.DateAdapter
import com.socialseller.newclothcrew.adapter.home.TimeAdapter
import com.socialseller.newclothcrew.data.networkstate.CategoryUiState
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.data.viewmodel.cart.AddToCartViewModel
import com.socialseller.newclothcrew.data.viewmodel.home.CategoryViewModel
import com.socialseller.newclothcrew.data.viewmodel.home.CollectionViewModel
import com.socialseller.newclothcrew.data.viewmodel.storedata.StoreDataViewModel
import com.socialseller.newclothcrew.model.appointments.AppointmentRequest
import com.socialseller.newclothcrew.model.home.CategoryModel
import com.socialseller.newclothcrew.ui.payondelivery.PayOnDeliveryFragment
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.getValue

@AndroidEntryPoint
class HomeActivity : AppCompatActivity(),PaymentResultWithDataListener {

    lateinit var binding: ActivityHomeBinding

    private lateinit var navController: NavController

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var collectionAdapter: CollectionAdapter
    private val cartViewModel: AddToCartViewModel by viewModels()
    private val categoryViewModel : CategoryViewModel by viewModels()
    private val collectionViewModel: CollectionViewModel by viewModels()


    // To track back-press for double exit
    private var backPressedTime: Long = 0
    private val backPressInterval = 2000 // 2 seconds

    lateinit  var drawerContent : View

    @Inject
    lateinit var prefs: PreferenceManager

    private val authViewModel : AuthViewModel by viewModels()

    private val storeDataViewModel: StoreDataViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
//            insets
//        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false // 👈 force white icons
        }

        binding.hamburger.setOnClickListener {
            binding.drawerLayout.open()
        }


        showNotification()

        drawerContent = binding.drawerContainer.findViewById<View>(R.id.drawer_content_root)

        val coinProgress = drawerContent.findViewById<CircularProgressIndicator>(R.id.coinProgress)
        val coinText = drawerContent.findViewById<TextView>(R.id.coinText)

        coinText.setOnClickListener {
            navController.navigate(R.id.coinsFragment)
            binding.drawerLayout.close()
        }

        coinProgress.apply {
            isIndeterminate = false
            setProgress(75, true)
            max = 100
        }

        drawerContent.findViewById<TextView>(R.id.walletBalance).text =
            "Wallet Balance - ${prefs.walletBalance}"
        drawerContent.findViewById<TextView>(R.id.drawerContentUserName).text =
            "Hi ${prefs.getFirstName()}!"
        drawerContent.findViewById<ImageView>(R.id.closeDrawer).setOnClickListener {
            binding.drawerLayout.close()
        }
//
        drawerContent.findViewById<View>(R.id.storeLocationLayout).setOnClickListener {
            navController.navigate(R.id.storeLocationFragment)
            binding.drawerLayout.close()
        }

        drawerContent.findViewById<View>(R.id.myOrderLayout).setOnClickListener {
//            binding.bottomNavigation.selectedItemId = R.id.ordersFragment
            navController.navigate(R.id.ordersFragment)
            binding.drawerLayout.close()
        }



        drawerContent.findViewById<View>(R.id.myProfileLayout).setOnClickListener {
            navController.navigate(R.id.profileFragment)
            binding.drawerLayout.close()
        }

        drawerContent.findViewById<View>(R.id.logOutLayout).setOnClickListener {
            showCustomDialog(
                title = "Confirm Logout",
                message = "Are you sure you want to Logout?",
                outlineText = "Cancel",
                filledText = "Logout",
                onOutlineClick = {
//                    Toast.makeText(this, "Cancelled!", Toast.LENGTH_SHORT).show()
                },
                onFilledClick = {
                    prefs.logout()
                    ToastUtil.showFancyToast(this, "Logout successfully done!!")
                    startActivity(Intent(this, LoginSignUpActivity::class.java))
                    finish()
                    // your logout logic here
                }
            )
        }


        // ✅ Setup NavController with BottomNav
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.apply {
            setupWithNavController(navController)

            // ✅ Prevent fragment reload on reselection
            setOnItemReselectedListener { /* no-op */ }
        }
        binding.backArrow.setOnClickListener {
            navController.navigateUp()
        }

        binding.notificationIcon.setOnClickListener {
            navController.navigate(R.id.notificationFragment)
        }

        binding.qrScanner.setOnClickListener {
//            navController.navigate(R.id.qrScannerFragment)
            Toast.makeText(this, "Coming soon..", Toast.LENGTH_SHORT).show()
        }

        // ✅ Back press handling
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleCustomBackPress()
            }
        })

        val hiddenFragments = setOf(
            R.id.storeLocationFragment,
            R.id.profileFragment,
            R.id.profileDetailsFragment,
            R.id.orderDetailsFragment,
            R.id.productDetailsFragment,
            R.id.singleStoreFragment,
            R.id.myCartFragment,
            R.id.deliveryAddressFragment,
            R.id.paymentFragment,
            R.id.payOnDeliveryFragment,
            R.id.cancellationRequestFragment,
            R.id.cancellationConfirmFragment,
            R.id.orderConfirmationFragment,
            R.id.walletFragment,
            R.id.addWalletBalanceFragment,
            R.id.addAddressFragment,
            R.id.coinsFragment,
            R.id.searchFragment,
            R.id.newSearchFragment,
            R.id.buyNowFragment,
            R.id.rentedFragment,
            R.id.notificationFragment,
            R.id.mainMeasurementFragment,
            R.id.scannerFragment,
            R.id.proPlansFragment,
            R.id.ordersFragment,
            R.id.subcategoryFragment,
        )
        // Fragments where BottomNavigation should be hidden
        val hiddenBottomNavFragments = hiddenFragments + setOf(
            R.id.storeHomeFragment, // keep here so only bottom nav hides
            R.id.allProductsFragment,
            R.id.collectionProductFragment,
        )

        val visibleFabFragments = setOf(
            R.id.homeFragment,
            R.id.savedFragment,
            R.id.categoryFragment,
            R.id.returnsFragment,
        )


        navController.addOnDestinationChangedListener { _, destination, _ ->
            val shouldHide = destination.id in hiddenFragments
            binding.header.visibility = if (shouldHide) View.GONE else View.VISIBLE

            // BottomNavigation visibility
            val hideBottomNav = destination.id in hiddenBottomNavFragments
            binding.bottomNavigation.visibility = if (hideBottomNav) View.GONE else View.VISIBLE

            // 🟢 Show/hide floating chat button
            if (destination.id in visibleFabFragments) {
                binding.fabLiveChat.show()
            } else {
                binding.fabLiveChat.hide()
                // also close the menu if open
                if (isChatMenuOpen) {
                    binding.liveChatMenuRoot.background = null
                    listOf(
                        binding.optionVideoCall,
                        binding.optionAppointment,
                        binding.optionChat,
                        binding.optionWhatsApp
                    ).forEach { it.visibility = View.GONE }
                    isChatMenuOpen = false
                }
            }

            // Special case: StoreHomeFragment → show logo instead of title
            if (destination.id == R.id.storeHomeFragment || destination.id == R.id.allProductsFragment || destination.id == R.id.collectionProductFragment) {
                binding.textViewStoreName.visibility = View.VISIBLE
                binding.backArrow.visibility = View.VISIBLE
                binding.imageViewLogo.visibility = View.GONE
                binding.hamburger.visibility = View.GONE
            } else {
                binding.textViewStoreName.visibility = View.GONE
                binding.backArrow.visibility = View.GONE
                binding.imageViewLogo.visibility = View.VISIBLE
                binding.hamburger.visibility = View.VISIBLE
            }
        }


        binding.storeLocations.setOnClickListener {
            navController.navigate(R.id.action_global_to_storeLocationFragment)
        }
        binding.qrScanner.setOnClickListener {
            navController.navigate(R.id.scannerFragment)
        }

        binding.myCart.setOnClickListener {
            navController.navigate(R.id.myCartFragment)
        }

        binding.searchLayout.setOnClickListener { navController.navigate(R.id.newSearchFragment) }

        setupCategoryList()

        setupCollectionList()

        setupLiveChatMenu()


        cartViewModel.getMyCart()

        cartViewModel.cartCount.observe(this) { count ->
            val badge = findViewById<TextView>(R.id.cartBadge)

            if (count > 0) {
                badge.visibility = View.VISIBLE
                badge.text = count.toString()
            } else {
                badge.visibility = View.GONE
            }
        }

        observeAboutMe()

    }


    private val backPressFragments = setOf(
        R.id.storeLocationFragment,
        R.id.profileFragment,
        R.id.profileDetailsFragment,
        R.id.orderDetailsFragment,
        R.id.productDetailsFragment,
        R.id.singleStoreFragment,
        R.id.myCartFragment,
        R.id.deliveryAddressFragment,
        R.id.paymentFragment,
        R.id.payOnDeliveryFragment,
        R.id.cancellationRequestFragment,
        R.id.cancellationConfirmFragment,
        R.id.orderConfirmationFragment,
        R.id.walletFragment,
        R.id.addWalletBalanceFragment,
        R.id.addAddressFragment,
        R.id.coinsFragment,
        R.id.searchFragment,
        R.id.storeHomeFragment,
        R.id.allProductsFragment,
        R.id.newSearchFragment,
        R.id.collectionProductFragment,
        R.id.buyNowFragment,
        R.id.rentedFragment,
        R.id.notificationFragment,
        R.id.mainMeasurementFragment,
        R.id.scannerFragment,
        R.id.subcategoryFragment,
    )

    private fun handleCustomBackPress() {
        val currentDest = navController.currentDestination?.id ?: return

        when {
            currentDest == R.id.orderConfirmationFragment -> {
                val navOptions = NavOptions.Builder()
                    .setPopUpTo(R.id.homeFragment, true) // remove MyCart + everything after it
                    .build()
                navController.navigate(
                    R.id.ordersFragment,
                    null,
                    navOptions
                )
            }
            // Case 1: If we are on one of the special fragments → just navigate up
            currentDest in backPressFragments -> {
                navController.navigateUp()
            }

            // Case 2: If not on home → switch to home tab
            currentDest != R.id.homeFragment -> {
                binding.bottomNavigation.selectedItemId = R.id.homeFragment
            }

            // Case 3: Already on home → double press to exit
            else -> {
                if (backPressedTime + backPressInterval > System.currentTimeMillis()) {
                    finish() // Exit app
                } else {
                    Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
                backPressedTime = System.currentTimeMillis()
            }
        }
    }


    fun showCustomDialog(
        title: String,
        message: String,
        outlineText: String,
        filledText: String,
        onOutlineClick: (() -> Unit)? = null,
        onFilledClick: (() -> Unit)? = null
    ) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.item_dialog)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val titleTv = dialog.findViewById<TextView>(R.id.title)
        val messageTv = dialog.findViewById<TextView>(R.id.message)
        val outlineBtn = dialog.findViewById<Button>(R.id.outlineButton)
        val filledBtn = dialog.findViewById<Button>(R.id.filledButton)

        // set values dynamically
        titleTv.text = title
        messageTv.text = message
        outlineBtn.text = outlineText
        filledBtn.text = filledText

        outlineBtn.setOnClickListener {
            dialog.dismiss()
            onOutlineClick?.invoke()
        }

        filledBtn.setOnClickListener {
            dialog.dismiss()
            onFilledClick?.invoke()
        }

        dialog.show()
    }

    private fun setupCategoryList() {
        categoryAdapter = CategoryAdapter(emptyList()) { category ->
//            Toast.makeText(this, "Clicked: ${category.name}", Toast.LENGTH_SHORT).show()
            val bundle = Bundle().apply {
                putInt("categoryId", category.id)
                putString("categoryName", category.name)
            }
            navController.navigate(R.id.subcategoryFragment, bundle)
            binding.drawerLayout.close()
            // navigate to category screen or close drawer
        }

        val recyclerView = drawerContent.findViewById<RecyclerView>(R.id.categoryRecyclerView)
        val arrowImage = drawerContent.findViewById<ImageView>(R.id.imageArrow)
        recyclerView.layoutManager = LinearLayoutManager(this@HomeActivity)
        recyclerView.adapter = categoryAdapter


        // Toggle on click
        drawerContent.findViewById<LinearLayout>(R.id.categoryLayout).setOnClickListener {
            if (recyclerView.isGone) {
                recyclerView.visibility = View.VISIBLE
                arrowImage.setImageResource(R.drawable.chevron_right_24px)
               // categoryViewModel.fetchCategories() // load if not already loaded
            } else {
                recyclerView.visibility = View.GONE
                arrowImage.setImageResource(R.drawable.chevron_right_24px)
            }
        }

        categoryViewModel.categoriesResult.observe(this) { state ->
            when (state) {
                is CategoryUiState.Success -> {
                    categoryAdapter.updateList(state.categories)
                }
                is CategoryUiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                CategoryUiState.Loading -> { /* optional loading */ }
            }
        }
    }

    private fun setupCollectionList() {
        collectionAdapter = CollectionAdapter(emptyList()) { category ->

            val bundle = Bundle().apply {
                putInt("collectionId", category.id)
                putString("collectionName", category.name)
            }
            navController.navigate(R.id.collectionProductFragment, bundle)
            binding.drawerLayout.close()
        }

        val recyclerView = drawerContent.findViewById<RecyclerView>(R.id.collectionRecyclerView)
        val arrowImage = drawerContent.findViewById<ImageView>(R.id.imageArrow)
        recyclerView.layoutManager = LinearLayoutManager(this@HomeActivity)
        recyclerView.adapter = collectionAdapter


        // Toggle on click
        drawerContent.findViewById<LinearLayout>(R.id.collectionLayout).setOnClickListener {
            if (recyclerView.isGone) {
                recyclerView.visibility = View.VISIBLE
                arrowImage.setImageResource(R.drawable.chevron_right_24px)
                // categoryViewModel.fetchCategories() // load if not already loaded
            } else {
                recyclerView.visibility = View.GONE
                arrowImage.setImageResource(R.drawable.chevron_right_24px)
            }
        }

        collectionViewModel.collections.observe(this) { state ->
            when (state) {
                is Resource.Loading ->{}
                is Resource.Success -> {
                    collectionAdapter.updateList(state.data.data)
                }
                is Resource.Error -> {

                }
            }
        }

//        collectionViewModel.collections.observe(this) { state ->
//            when (state) {
//                is CategoryUiState.Success -> {
//                    categoryAdapter.updateList(state.categories)
//                }
//                is CategoryUiState.Error -> {
//                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
//                }
//                CategoryUiState.Loading -> { /* optional loading */ }
//            }
//        }
    }

    override fun onPaymentSuccess(p0: String?, p1: PaymentData?) {
        // Delegate to fragment if needed
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        val fragment = navHost?.childFragmentManager?.primaryNavigationFragment
        when (fragment) {
            is ProPlansFragment -> fragment.onPaymentSuccess(p0, p1)
            is BuyNowFragment -> fragment.onPaymentSuccess(p0, p1)
            is RentedFragment -> fragment.onPaymentSuccess(p0, p1)
            is PayOnDeliveryFragment -> fragment.onPaymentSuccess(p0, p1)
        }
    }

    override fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        val fragment = navHost?.childFragmentManager?.primaryNavigationFragment
        when (fragment) {
            is ProPlansFragment -> fragment.onPaymentError(p0, p1, p2)
            is BuyNowFragment -> fragment.onPaymentError(p0, p1, p2)
            is RentedFragment -> fragment.onPaymentError(p0, p1, p2)
            is PayOnDeliveryFragment -> fragment.onPaymentError(p0, p1, p2)
        }
    }

    private var isChatMenuOpen = false

    private fun showNotification(){
        storeDataViewModel.getNotification()

        storeDataViewModel.getNotification.observe(this){ event ->
            event.getContentIfNotHandled()?.let { resource ->
                when(resource) {
                    is Resource.Error -> {}
                    Resource.Loading -> {}
                    is Resource.Success -> {
                        Log.d("Notification main", "showNotification: ${resource.data.data.firstOrNull()}")
                        storeDataViewModel.myAppNotification()
                    }
                }
            }

        }
    }

    private fun showMyNotification(){
        storeDataViewModel.myAppNotification()

        storeDataViewModel.myAppNotification.observe(this){ event ->
            event.getContentIfNotHandled()?.let { resource ->
                when(resource) {
                    is Resource.Error -> {}
                    Resource.Loading -> {}
                    is Resource.Success -> {
                        Log.d("Notification main", "showNotification: ${resource.data.data.firstOrNull()}")

                    }
                }
            }

        }
    }

    private fun setupLiveChatMenu() {
        var mobileNumber : String? = null
        storeDataViewModel.storeData()

        storeDataViewModel.storeData.observe(this){ resource ->
            when(resource) {
                is Resource.Error -> {}
                Resource.Loading -> {}
                is Resource.Success -> {
                    val data = resource.data.data
                    mobileNumber = data.whatsapp_number
                }
            }
        }

        val fab = findViewById<FloatingActionButton>(R.id.fabLiveChat)
        makeFabDraggable(fab)
        val options = listOf(
            findViewById<LinearLayout>(R.id.optionVideoCall),
            findViewById<LinearLayout>(R.id.optionAppointment),
            findViewById<LinearLayout>(R.id.optionChat),
            findViewById<LinearLayout>(R.id.optionWhatsApp)
        )

        fab.setOnClickListener {
            isChatMenuOpen = !isChatMenuOpen
            if (isChatMenuOpen) {
                binding.liveChatMenuRoot.background = ColorDrawable(Color.parseColor("#80000000"))
                options.forEachIndexed { index, view ->
                    view.visibility = View.VISIBLE
                    view.alpha = 0f
                    view.animate()
                        .alpha(1f)
                        .setStartDelay((index * 100).toLong())
                        .setDuration(200)
                        .start()
                }
            } else {
                binding.liveChatMenuRoot.background = null
                options.reversed().forEachIndexed { index, view ->
                    view.animate()
                        .alpha(0f)
                        .setStartDelay((index * 100).toLong())
                        .setDuration(150)
                        .withEndAction { view.visibility = View.GONE }
                        .start()
                }
            }
        }

        // Example click actions
        findViewById<LinearLayout>(R.id.optionVideoCall).setOnClickListener {
            openWhatsApp(mobileNumber!!)
        }
        findViewById<LinearLayout>(R.id.optionAppointment).setOnClickListener {
            showAppointmentDialog()
        }
        findViewById<LinearLayout>(R.id.optionChat).setOnClickListener {
            openWhatsApp(mobileNumber!!)
        }
        findViewById<LinearLayout>(R.id.optionWhatsApp).setOnClickListener {
            openWhatsApp(mobileNumber!!)
        }
    }

    private fun openWhatsApp(number: String) {
        try {
            // Remove spaces, + sign, etc.
            val formattedNumber = number.replace("+", "").replace(" ", "")

            // Create WhatsApp intent
            val url = "https://wa.me/$formattedNumber"  // Official API link
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            intent.setPackage("com.whatsapp") // open in WhatsApp app directly

            // Verify that WhatsApp is installed
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAppointmentDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_book_appointment, null)
        val dialog = AlertDialog.Builder(this, R.style.RoundedDialog)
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
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerDates.adapter = DateAdapter(daysList.map { it.first to it.second }) { selected ->
            // find the matching triple for API value
            selectedDate =
                daysList.find { it.first == selected.first && it.second == selected.second }
        }

        recyclerTimes.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerTimes.adapter = TimeAdapter(timeSlots) { selectedTime = it }

        btnBook.setOnClickListener {

//            btnBook.visibility = View.GONE
//            dialogView.findViewById<Button>(R.id.progressbar).visibility = View.VISIBLE


            if (selectedDate == null || selectedTime == null) {
                Toast.makeText(this, "Please select date and time", Toast.LENGTH_SHORT).show()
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
                Toast.makeText(this, "Error parsing date/time", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()

        storeDataViewModel.appointment.observe(this) { event->
            event.getContentIfNotHandled()?.let { resource ->
                when (resource) {
                    is Resource.Error -> {
                        Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                    }
                    Resource.Loading -> {}
                    is Resource.Success -> {
                        Toast.makeText(this, resource.data.message, Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                }
            }

        }
    }


    private fun makeFabDraggable(fab: View) {
        var dX = 0f
        var dY = 0f
        var downX = 0f
        var downY = 0f
        var downTime = 0L

        val CLICK_THRESHOLD = ViewConfiguration.get(this).scaledTouchSlop
        val CLICK_TIME = 200L

        fab.setOnTouchListener { view, event ->

            when (event.actionMasked) {

                MotionEvent.ACTION_DOWN -> {
                    dX = view.x - event.rawX
                    dY = view.y - event.rawY
                    downX = event.rawX
                    downY = event.rawY
                    downTime = System.currentTimeMillis()
                }

                MotionEvent.ACTION_MOVE -> {
                    val parent = view.parent as View
                    val newX = event.rawX + dX
                    val newY = event.rawY + dY

                    val maxX = parent.width - view.width
                    val maxY = parent.height - view.height

                    view.x = newX.coerceIn(0f, maxX.toFloat())
                    view.y = newY.coerceIn(0f, maxY.toFloat())
                }

                MotionEvent.ACTION_UP -> {
                    val diffX = kotlin.math.abs(event.rawX - downX)
                    val diffY = kotlin.math.abs(event.rawY - downY)
                    val time = System.currentTimeMillis() - downTime

                    val isClick = diffX < CLICK_THRESHOLD &&
                            diffY < CLICK_THRESHOLD &&
                            time < CLICK_TIME

                    if (isClick) {
                        view.performClick()   // VERY IMPORTANT → triggers your fab.setOnClickListener {}
                    }
                }
            }

            true  // Consume touch events
        }
    }


    private fun observeAboutMe() {
        authViewModel.getProfile()
        authViewModel.profileMeResponse.observe(this) { resource ->
            when (resource) {
                is Resource.Error -> {

                }
                Resource.Loading -> {
//                    progressDialog.show()
                }
                is Resource.Success -> {
//                    progressDialog.dismiss()

                    prefs.gstNumber = resource.data.data.gst_Number
                    prefs.userName = resource.data.data.name
                    prefs.isPremiumMember = resource.data.data.isPremium
                    prefs.walletBalance = resource.data.data.wallet_balance.toInt()
                    prefs.coins = resource.data.data.coins

                }
            }

        }
    }


}