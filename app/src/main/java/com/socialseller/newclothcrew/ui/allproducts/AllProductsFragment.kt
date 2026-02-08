package com.socialseller.newclothcrew.ui.allproducts

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import com.socialseller.newclothcrew.adapter.allproduct.AllProductPagingAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.allproduct.AllProductViewModel
import com.socialseller.newclothcrew.data.viewmodel.wishlist.WishListViewModel
import com.socialseller.newclothcrew.databinding.FragmentAllProductsBinding
import com.socialseller.newclothcrew.model.wishlist.WishListRequest
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AllProductsFragment : Fragment() {

    private var _binding: FragmentAllProductsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AllProductViewModel by viewModels()

    private val wishListViewModel: WishListViewModel by viewModels()

    @Inject lateinit var preferenceManager: PreferenceManager

    private lateinit var progressDialog : ProgressDialog
    private lateinit var adapter: AllProductPagingAdapter
//    private val args: AllProductsFragmentArgs by navArgs()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentAllProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())
        preferenceManager = PreferenceManager(requireContext())


        val args = AllProductsFragmentArgs.fromBundle(requireArguments())
        val categoryId: Int = args.categoryId
        Log.d("categoryId", "onViewCreated: $categoryId")
        val productName: String = args.productName

        (requireActivity() as HomeActivity).binding.textViewStoreName.text = productName

        observeAddToWishList()

        adapter = AllProductPagingAdapter(preferenceManager,{
            wishListViewModel.addToWishList(WishListRequest(productId = it.id))
        }) {

            /*Toast.makeText(requireContext(), "Name - ${it.name}, Id - ${it.id}", Toast.LENGTH_SHORT).show()*/

            val action =
                AllProductsFragmentDirections.actionAllProductsFragmentToProductDetailsFragment(it.id)
            findNavController().navigate(action)
        }
        binding.recyclerAllProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerAllProducts.adapter = adapter

        lifecycleScope.launch {
            viewModel.getProducts(categoryId = categoryId).collectLatest { pagingData ->
                adapter.submitData(pagingData)
            }
        }

        // Optional: show loading state
        // Handle LoadStates (loading, error, empty)
        lifecycleScope.launch {
            adapter.loadStateFlow.collectLatest { loadStates ->
                val isListEmpty =
                    loadStates.refresh is LoadState.NotLoading && adapter.itemCount == 0

                binding.noProductsTextView.isVisible = isListEmpty
                binding.recyclerAllProducts.isVisible = !isListEmpty
                binding.progressBar.isVisible = loadStates.refresh is LoadState.Loading
            }
        }
    }

    private fun observeAddToWishList() {
        wishListViewModel.addToWishList.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), result.message)
                }
                Resource.Loading -> progressDialog.show()
                is Resource.Success -> {
                    progressDialog.dismiss()
                    ToastUtil.showFancyToast(requireContext(), result.data.message)
                }
            }
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}