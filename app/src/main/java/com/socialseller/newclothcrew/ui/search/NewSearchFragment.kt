package com.socialseller.newclothcrew.ui.search

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.searchproduct.ProductLoadStateAdapter
import com.socialseller.newclothcrew.adapter.searchproduct.SearchProductAdapter
import com.socialseller.newclothcrew.data.viewmodel.searchproduct.ProductViewModel
import com.socialseller.newclothcrew.databinding.FragmentNewSearchBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NewSearchFragment : Fragment() {

    private var _binding: FragmentNewSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductViewModel by viewModels()
    private lateinit var pagingAdapter: SearchProductAdapter

    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentNewSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecycler()
        setupSearchBar()

        binding.imageButtonBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecycler() {
        pagingAdapter = SearchProductAdapter { product ->
           val action = NewSearchFragmentDirections.actionNewSearchFragmentToProductDetailsFragment(product.id)
            findNavController().navigate(action)
        }

        binding.rvDebounceResults.apply {
            layoutManager = GridLayoutManager(requireContext(), 2) // 2 columns
            adapter = pagingAdapter.withLoadStateFooter(
                footer = ProductLoadStateAdapter { pagingAdapter.retry() }
            )
        }
    }
    private fun setupSearchBar() {
        binding.searchEditText.addTextChangedListener { query ->
            searchJob?.cancel()
            if (!query.isNullOrBlank()) {
                searchJob = lifecycleScope.launch {
                    delay(400) // debounce
                    viewModel.searchProducts(query.toString()).collectLatest {
                        pagingAdapter.submitData(it)
                    }
                }
            }
        }

        lifecycleScope.launch {
            pagingAdapter.loadStateFlow.collectLatest { loadStates ->
                binding.progressBar.visibility =
                    if (loadStates.refresh is LoadState.Loading) View.VISIBLE else View.GONE


                // Empty state check (when not loading + no items)
                val isListEmpty =
                    loadStates.refresh is LoadState.NotLoading && pagingAdapter.itemCount == 0

                binding.tvEmpty.visibility = if (isListEmpty) View.VISIBLE else View.GONE
                binding.rvDebounceResults.visibility = if (isListEmpty) View.GONE else View.VISIBLE

            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}