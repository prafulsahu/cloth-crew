package com.socialseller.newclothcrew.ui.home.storelocation

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.home.storelocation.AllCityAdapter
import com.socialseller.newclothcrew.adapter.home.storelocation.PopularCityAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.storelocation.StoreLocationViewModel
import com.socialseller.newclothcrew.databinding.FragmentStoreLocationBinding
import com.socialseller.newclothcrew.model.home.storelocation.CityModel
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StoreLocationFragment : Fragment() {

    private var _binding: FragmentStoreLocationBinding? = null
    private val binding get() = _binding!!
    private val viewmodel: StoreLocationViewModel by viewModels()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var allCityAdapter: AllCityAdapter
    private lateinit var popularCityAdapter: PopularCityAdapter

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
        _binding = FragmentStoreLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        binding.backImageButton.setOnClickListener {
            findNavController().navigateUp()
        }



        allCityAdapter = AllCityAdapter() { item ->
            val action = StoreLocationFragmentDirections
                .actionStoreLocationFragmentToSingleStoreFragment(storeTitle = item.cityName)

            findNavController().navigate(action)
        }
        binding.allCitiesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.allCitiesRecycler.adapter = allCityAdapter

        viewmodel.getStoreLocation()
        observeStoreLocation()

        popularCities()
//        allCities()

    }

    private fun observeStoreLocation() {
        viewmodel.storeLocation.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Error -> {
//                    ToastUtil.showWarningToast(requireContext(), "Something went wrong")
                    ToastUtil.showWarningToast(requireContext(), it.message)
                    progressDialog.dismiss()
                }

                Resource.Loading -> progressDialog.show()
                is Resource.Success -> {
                    progressDialog.dismiss()
                    allCityAdapter.updateList(it.data.cityList)
                    popularCityAdapter.updateList(it.data.popularCities)
                    Log.d("StoreLocation", "observeStoreLocation: ${it.data}")
                }
            }
        }
    }

    private fun allCities() {
        // list of all cities (can be same list or a bigger one)
        val allCities = listOf(
            CityModel("Jaipur"),
            CityModel("Hyderabad"),
            CityModel("Chennai"),
            CityModel("Ahmedabad"),
            CityModel("Lucknow"),
            CityModel("Chandigarh"),
            CityModel("Bhopal"),
            CityModel("Indore"),
            CityModel("Surat"),
            CityModel("Patna"),
            CityModel("Vadodara"),
            CityModel("Kanpur"),
            CityModel("Ranchi"),
            CityModel("Nagpur"),
            CityModel("Amritsar"),
            CityModel("Varanasi"),
            CityModel("Coimbatore"),
            CityModel("Noida"),
            CityModel("Guwahati"),
            CityModel("Raipur")
        )


    }

    private fun popularCities() {

        popularCityAdapter = PopularCityAdapter { item ->
            val action = StoreLocationFragmentDirections
                .actionStoreLocationFragmentToSingleStoreFragment(storeTitle = item.cityName)

            findNavController().navigate(action)
        }

        binding.popularCitiesRecycler.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.popularCitiesRecycler.adapter = popularCityAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}