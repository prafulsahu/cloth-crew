package com.socialseller.newclothcrew.ui.search

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.saved.WishlistAdapter
import com.socialseller.newclothcrew.adapter.search.Product
import com.socialseller.newclothcrew.adapter.search.ProductAdapter
import com.socialseller.newclothcrew.adapter.search.RecentSearchAdapter
import com.socialseller.newclothcrew.adapter.search.SearchProductAdapter
import com.socialseller.newclothcrew.databinding.FragmentSearchBinding
import com.socialseller.newclothcrew.model.saved.WishlistModel
import com.socialseller.newclothcrew.ui.bottomsheet.FilterBottomSheetFragment
import com.socialseller.newclothcrew.ui.bottomsheet.SortBottomSheet
import com.socialseller.newclothcrew.utility.SearchHistoryManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ProductAdapter
    private lateinit var historyManager: SearchHistoryManager

    private lateinit var recentAdapter: RecentSearchAdapter

    private lateinit var gridAdapter: SearchProductAdapter

    private var searchJob: Job? = null

    private var lastSortIndex = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Shared Axis for enter/return
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)   // coming from Home
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false) // going back to Home

        exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)    // going to SingleStore
        reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, false) // coming back from SingleStore
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        historyManager = SearchHistoryManager(requireContext())
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchBar()
        loadRecentSearches()

        binding.filterLayout.setOnClickListener {
            val sheet = FilterBottomSheetFragment()
            sheet.show(parentFragmentManager, "FilterBottomSheet")
        }
        binding.sortBottomSheet.setOnClickListener {
            openSortSheet()
        }

        binding.imageButtonBack.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupSearchBar() {
        binding.searchEditText.addTextChangedListener { query ->
            searchJob?.cancel()
            if (query.isNullOrBlank()) {

                // Show recent searches, hide results
                binding.rvRecentSearches.visibility = View.VISIBLE
                binding.tvRecentLabel.visibility = View.VISIBLE
                binding.rvDebounceResults.visibility = View.GONE
                binding.searchedProductAsGrid.visibility = View.GONE
                binding.filterAndSortLayout.visibility = View.GONE
                loadRecentSearches()
                return@addTextChangedListener
            }

            // Hide recent searches, show results
            binding.rvRecentSearches.visibility = View.GONE
            binding.tvRecentLabel.visibility = View.GONE
            binding.rvDebounceResults.visibility = View.VISIBLE
            binding.searchedProductAsGrid.visibility = View.GONE
            binding.filterAndSortLayout.visibility = View.GONE

            searchJob = lifecycleScope.launch {
                delay(400) // debounce
                performSearch(query.toString())
            }
        }

        binding.searchEditText.setOnEditorActionListener { v, _, _ ->
            val query = v.text.toString()
            if (query.isNotBlank()) {
                historyManager.saveSearch(query)
                performSearch(query)
                // Hide recent after searching
                binding.rvRecentSearches.visibility = View.GONE
                binding.tvRecentLabel.visibility = View.GONE
                binding.rvDebounceResults.visibility = View.VISIBLE
                binding.searchedProductAsGrid.visibility = View.GONE
                binding.filterAndSortLayout.visibility = View.GONE
            }
            true
        }
    }

    private fun loadRecentSearches() {
        val recentList = historyManager.getSearches().toMutableList()
        binding.tvRecentLabel.visibility = if (recentList.isEmpty()) View.GONE else View.VISIBLE

        recentAdapter = RecentSearchAdapter(
            recentList,
            onItemClick = { query ->
                binding.searchEditText.setText(query)
                performSearch(query)

                // Hide recent after searching
                binding.rvRecentSearches.visibility = View.GONE
                binding.tvRecentLabel.visibility = View.GONE
                binding.rvDebounceResults.visibility = View.VISIBLE
                binding.searchedProductAsGrid.visibility = View.GONE
                binding.filterAndSortLayout.visibility = View.GONE
            },
            onItemRemove = { query ->
                historyManager.clearSearch(query) // implement in your manager
            }
        )

        binding.rvRecentSearches.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = recentAdapter
            visibility = if (recentList.isEmpty()) View.GONE else View.VISIBLE
        }
    }


    //ProductPagingSource , ProductRepository , ProductViewModel ,SearchProductAdapter ,ProductLoadStateAdapter

    private fun performSearch(query: String) {
        // Simulate API call
        lifecycleScope.launch {
            delay(500) // simulate network
            val results = fakeApiSearch(query)
            adapter.submitList(results)
        }
    }

    // Fake API simulation
    private fun fakeApiSearch(query: String): List<Product> {
        return listOf(
            Product("1", "$query Fancy Dress", 1999.0),
            Product("2", "$query Party Wear", 2499.0),
            Product("3", "$query Casual Style", 1499.0)
        )
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter { clickedProduct ->
            Toast.makeText(requireContext(), clickedProduct.name, Toast.LENGTH_SHORT).show()
            showGridProducts(clickedProduct)
        }
        binding.rvDebounceResults.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rvDebounceResults.adapter = adapter
    }

    private fun showGridProducts(clickedProduct: Product) {
        // Call another API or filter products related to clicked one
        // val gridItems = fakeGridApi(selectedProduct) // returns List<WishlistModel>

        val list = listOf(
            WishlistModel(
                "Charming 22 Karat Yellow...",
                "₹58,720",
                "₹59,919",
                "2% OFF",
                R.drawable.image_1
            ),
            WishlistModel("Pastel Gown", "₹48,200", "₹51,999", "7% OFF", R.drawable.image_2),
            WishlistModel("Pastel Gown", "₹48,200", "₹51,999", "7% OFF", R.drawable.image_3),
            WishlistModel("Pastel Gown", "₹48,200", "₹51,999", "7% OFF", R.drawable.image_4),
            // add more items...
        )

        gridAdapter = SearchProductAdapter(list) { product ->
//            openProductDetails(product)
            Toast.makeText(requireContext(), "Clicked on ${product.title}", Toast.LENGTH_SHORT)
                .show()
        }
        binding.searchedProductAsGrid.visibility = View.VISIBLE
        binding.filterAndSortLayout.visibility = View.VISIBLE
//        binding.rvRecentSearches.visibility = View.GONE
//        binding.tvRecentLabel.visibility = View.GONE
        binding.rvDebounceResults.visibility = View.GONE

        binding.searchedProductAsGrid.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.searchedProductAsGrid.adapter = gridAdapter
    }

    private fun openSortSheet() {
        SortBottomSheet(lastSortIndex) { selectedSort, position ->
            lastSortIndex = position  // save last selected
            Toast.makeText(requireContext(), "Selected: $selectedSort", Toast.LENGTH_SHORT).show()
            // Apply sorting logic here
        }.show(parentFragmentManager, "SortBottomSheet")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}