package com.socialseller.newclothcrew.ui.collectionproduct

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.allproduct.ProductLoadStateAdapter
import com.socialseller.newclothcrew.adapter.collectionproduct.CollectionProductAdapter
import com.socialseller.newclothcrew.data.viewmodel.collectionproduct.CollectionProductViewModel
import com.socialseller.newclothcrew.databinding.FragmentCollectionProductBinding
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CollectionProductFragment : Fragment() {

    private var _binding: FragmentCollectionProductBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CollectionProductViewModel by viewModels()
    private lateinit var pagingAdapter: CollectionProductAdapter

    @Inject lateinit var preferenceManager: PreferenceManager


    var collectionId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCollectionProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = CollectionProductFragmentArgs.fromBundle(requireArguments())
         collectionId = args.collectionId
        val collectionName = args.collectionName

        (requireActivity() as HomeActivity).binding.textViewStoreName.text = collectionName

        setupRecycler()
        loadProducts()
    }

    private fun setupRecycler() {
        pagingAdapter = CollectionProductAdapter(preferenceManager = preferenceManager) { product ->
            val action = CollectionProductFragmentDirections.actionCollectionProductFragmentToProductDetailsFragment(product.id)
            findNavController().navigate(action)
        }

        binding.recyclerCollectionProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = pagingAdapter.withLoadStateFooter(
                footer = ProductLoadStateAdapter { pagingAdapter.retry() }
            )
        }
    }

    private fun loadProducts() {
        lifecycleScope.launch {
            viewModel.getCollectionProducts(collectionId).collectLatest {
                pagingAdapter.submitData(it)
            }
        }

        lifecycleScope.launch {
            pagingAdapter.loadStateFlow.collectLatest { loadStates ->
                binding.progressBar.visibility =
                    if (loadStates.refresh is LoadState.Loading) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}