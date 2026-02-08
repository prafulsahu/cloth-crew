package com.socialseller.newclothcrew.ui.home.storelocation.singlestore

import android.R.attr.resource
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.home.DateAdapter
import com.socialseller.newclothcrew.adapter.home.StoresAdapter
import com.socialseller.newclothcrew.adapter.home.TimeAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.home.StoreViewModel
import com.socialseller.newclothcrew.data.viewmodel.storedata.StoreDataViewModel
import com.socialseller.newclothcrew.databinding.FragmentSingleStoreBinding
import com.socialseller.newclothcrew.model.appointments.AppointmentRequest
import com.socialseller.newclothcrew.model.home.StoreItem
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class SingleStoreFragment : Fragment() {

    private var _binding : FragmentSingleStoreBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var prefs: PreferenceManager
    private val storeDataViewModel: StoreDataViewModel by viewModels()
    private val  viewModel: StoreViewModel by viewModels()

    private lateinit var storesAdapter: StoresAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Shared Axis for enter/return
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)    // coming from StoreLocation
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)  // going back to StoreLocation
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSingleStoreBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = SingleStoreFragmentArgs.fromBundle(requireArguments())
        val title = args.storeTitle

        // Example: set it to TextView
        binding.storeName.text = title

//        storeList()

        viewModel.getStoresByCities(title)
        observeStoresByCities()

        storesAdapter = StoresAdapter({
            val latitude = it.latitude   // replace with your value
            val longitude = it.longitude  // replace with your value


            // "geo:lat,lng?q=lat,lng(label)" → opens with pin and label
            val gmmIntentUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${it.name})")


            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps") // Force Google Maps

            try {
                startActivity(mapIntent)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Google Maps not installed", Toast.LENGTH_SHORT).show()
            }
        }){
//            Toast.makeText(requireContext(), "$it Clicked", Toast.LENGTH_SHORT).show()
//            val action = SingleStoreFragmentDirections.actionSingleStoreFragmentToStoreHomeFragment(it.id,it.name)
//            findNavController().navigate(action)

            showAppointmentDialog()
        }
        binding.storesByCitiesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.storesByCitiesRecycler.adapter = storesAdapter



        binding.backImageButton.setOnClickListener {
            findNavController().navigateUp()
        }


    }

    private fun observeStoresByCities() {
        viewModel.storesByCity.observe(viewLifecycleOwner) {resource->
            when (resource) {
                is Resource.Loading -> {
                    storesAdapter.showShimmerLoading()
                }
                is Resource.Success -> {
                    val stores = resource.data.stores
                    storesAdapter.setData(stores.map {
                        StoreItem(
                            id = it.id,
                            name = it.name,
                            address = it.address,
                            phone = it.phone,
                            hours = "Working Hours: ${it.open_time}AM - ${it.close_time}PM",
                            imageResId = R.drawable.store_one ,// placeholder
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
                Toast.makeText(requireContext(), "Please select date and time", Toast.LENGTH_SHORT).show()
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
                Toast.makeText(requireContext(), "Error parsing date/time", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()

        storeDataViewModel.appointment.observe(this) { event->
            event.getContentIfNotHandled()?.let { resource ->
                when (resource) {
                    is Resource.Error -> {
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                    }
                    Resource.Loading -> {}
                    is Resource.Success -> {
                        Toast.makeText(requireContext(), resource.data.message, Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                }
            }

        }
    }
}