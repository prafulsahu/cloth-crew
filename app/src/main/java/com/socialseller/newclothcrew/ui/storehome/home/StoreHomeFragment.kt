package com.socialseller.newclothcrew.ui.storehome.home

import com.socialseller.newclothcrew.adapter.home.NewCategoryAdapter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.adapter.gridproduct.GridProductAdapter
import com.socialseller.newclothcrew.adapter.storehome.StoreBannerAdapter
import com.socialseller.newclothcrew.adapter.storehome.StoreCollectionAdapter
import com.socialseller.newclothcrew.adapter.storehome.StoreHomeCategoryAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.GridProductViewModel
import com.socialseller.newclothcrew.data.viewmodel.home.BannerViewModel
import com.socialseller.newclothcrew.data.viewmodel.storedata.StoreDataViewModel
import com.socialseller.newclothcrew.data.viewmodel.storehome.StoreHomeViewModel
import com.socialseller.newclothcrew.databinding.FragmentStoreHomeBinding
import com.socialseller.newclothcrew.model.home.banner.Banner
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.ui.home.HomeFragmentDirections
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlin.rem

@AndroidEntryPoint
class StoreHomeFragment : Fragment() {

    private var _binding: FragmentStoreHomeBinding? = null
    private val binding get() = _binding!!

    private val gridProductViewmodel: GridProductViewModel by viewModels()

    private val storeHomeViewmodel: StoreHomeViewModel by viewModels()

    private val bannerViewModel : BannerViewModel by viewModels()

    private lateinit var categoryAdapter: StoreHomeCategoryAdapter
    private lateinit var collectionAdapter: StoreCollectionAdapter

    private val handler = Handler(Looper.getMainLooper())
    private var currentPage = 0

    private val bannerRunnable = object : Runnable {
        override fun run() {
            val adapter = binding.bannerViewPager.adapter
            if (adapter != null && adapter.itemCount > 0) {
                currentPage = (currentPage + 1) % adapter.itemCount
                binding.bannerViewPager.currentItem = currentPage
                handler.postDelayed(this, 3000)
            }
        }
    }


    // Adapter (with shimmer support if you want)
    private lateinit var adapter: GridProductAdapter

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
        _binding = FragmentStoreHomeBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = StoreHomeFragmentArgs.fromBundle(requireArguments())
        val storeId: String = args.storeId
        val storeName: String = args.storeName

        Log.d("storeId", "onViewCreated: storeId $storeId")

        (requireActivity() as HomeActivity).binding.textViewStoreName.text = storeName

        /*This section starts for categories */
        storeHomeViewmodel.getStoreCategories(storeId.toInt())
        observeStoreCategories()

        categoryAdapter = StoreHomeCategoryAdapter(emptyList()) { item ->
            val action = StoreHomeFragmentDirections
                .actionStoreHomeFragmentToAllProductsFragment(
                    categoryId = item.id,
                    productName = item.name
                )

            findNavController().navigate(action)
            Toast.makeText(requireContext(), "${item.name} Clicked", Toast.LENGTH_SHORT).show()
            // handle click here
        }
        binding.categoriesHorizontalRecyclerView.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter

        }

        /*End of section for categories */

        /*This section starts for banner slider */
             bannerViewModel.fetchBanners()
            observeBanners()
        /* End of section for banner slider */

        /*This section starts for special collection*/
        storeHomeViewmodel.getStoreCollection(storeId.toInt())
        observeStoreCollection()

        collectionAdapter = StoreCollectionAdapter(emptyList()) { item ->
            val action = HomeFragmentDirections
                .actionHomeFragmentToAllProductsFragment2(
                    categoryId = item.id,
                    productName = item.name
                )

            findNavController().navigate(action)
            Toast.makeText(requireContext(), "${item.name} Clicked", Toast.LENGTH_SHORT).show()
            // handle click here
        }
        binding.collectionRecycler.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = collectionAdapter

        }


        /* End of section for special collection */

        /*This section starts for trending products*/

        // setup RecyclerView
        adapter = GridProductAdapter { item ->
            Toast.makeText(requireContext(), "Clicked on ${item.name}", Toast.LENGTH_SHORT).show()

            val action = StoreHomeFragmentDirections
                .actionStoreHomeFragmentToProductDetailsFragment(item.id)
            findNavController().navigate(action)

            // handle click
        }
        binding.recyclerTrendingProducts.adapter = adapter
        binding.recyclerTrendingProducts.layoutManager = GridLayoutManager(requireContext(), 2)


        gridProductViewmodel.getGridProduct(storeId.toInt())
        observeGridProduct()

        /*This section ends for trending products*/


    }

    private fun observeBanners() {
        bannerViewModel.banners.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> {}
                is Resource.Success -> {
                    imageSlider(state.data.data)
                }
                is Resource.Error -> {
                    // fallback
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeStoreCollection() {
        storeHomeViewmodel.storeCollection.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    collectionAdapter.showLoading()
                    ToastUtil.showWarningToast(requireContext(), resource.message)
                }
                Resource.Loading -> {
                    collectionAdapter.showLoading()
                }
                is Resource.Success ->{
                    collectionAdapter.updateList(resource.data.collections)
                }
            }
        }
    }

    private fun observeStoreCategories() {
        storeHomeViewmodel.storeCategory.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // nothing to do, shimmer already showing by default
                    categoryAdapter.showLoading()
                }

                is Resource.Success -> {
                    categoryAdapter.updateList(resource.data.categories)
                }

                is Resource.Error -> {
                    categoryAdapter.hideLoading()
                    ToastUtil.showWarningToast(requireContext(), resource.message)
                }
            }
        }
    }

    private fun observeGridProduct() {
        gridProductViewmodel.gridProduct.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // nothing to do, shimmer already showing by default
                }

                is Resource.Success -> {
                    adapter.stopShimmer(resource.data.products)
                }

                is Resource.Error -> {
                    adapter.stopShimmer(emptyList()) // stop shimmer, show empty state
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(bannerRunnable) // stop auto-scroll
        _binding = null
    }

    private fun imageSlider(banners: List<Banner>) {
        val adapter = StoreBannerAdapter(banners)
        binding.bannerViewPager.adapter = adapter

        // Attach TabLayout as dot indicator
        TabLayoutMediator(binding.bannerIndicator, binding.bannerViewPager) { _, _ -> }.attach()

        // Add spacing between dots
                for (i in 0 until binding.bannerIndicator.tabCount) {
                    val tab = (binding.bannerIndicator.getChildAt(0) as ViewGroup).getChildAt(i)
                    val params = tab.layoutParams as ViewGroup.MarginLayoutParams
                    params.setMargins(8, 0, 8, 0) // 8dp space left & right
                    tab.layoutParams = params
                }

        // Start auto scroll
        handler.postDelayed(bannerRunnable, 3000)
    }


}


