package com.socialseller.newclothcrew.ui.saved

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.saved.WishlistAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.wishlist.WishListViewModel
import com.socialseller.newclothcrew.databinding.FragmentSavedBinding
import com.socialseller.newclothcrew.model.saved.WishlistModel
import com.socialseller.newclothcrew.model.wishlist.WishListRequest
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SavedFragment : Fragment() {

    private var _binding: FragmentSavedBinding? = null
    private val binding get() = _binding!!

    private val wishlistViewModel: WishListViewModel by viewModels()
    private val progressDialog: ProgressDialog by lazy { ProgressDialog(requireContext()) }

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
        _binding = FragmentSavedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        wishlistViewModel.getWishList()
        observeWishList()

        onDeleteObserve()

    }

    private fun observeWishList() {
        wishlistViewModel.getWishList.observe(viewLifecycleOwner) { response ->
            when (response) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), response.message)
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    val list = response.data.wishlistItems

                    if (list.isEmpty()) {
                        binding.wishlistRecycler.visibility = View.GONE
                        binding.wishlistNotAvailable.visibility = View.VISIBLE
                    } else {
                        binding.wishlistRecycler.visibility = View.VISIBLE
                        binding.wishlistNotAvailable.visibility = View.GONE


                        val adapter =
                            WishlistAdapter(list, { item ->
                                wishlistViewModel.deleteWishList(
                                    WishListRequest(productId = item.productId.toInt())
                                )
                            }, { /*move to cart*/ }, { item ->
                                val action =
                                    SavedFragmentDirections.actionSavedFragmentToProductDetailsFragment(
                                        item.productId.toInt()
                                    )
                                findNavController().navigate(action)
                            })
                        binding.wishlistRecycler.layoutManager =
                            GridLayoutManager(requireContext(), 2)
                        binding.wishlistRecycler.adapter = adapter
                    }

                }
            }

        }
    }

    private fun onDeleteObserve(){
        wishlistViewModel.deleteWishList.observe(viewLifecycleOwner){ response ->
            when(response){
                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), response.message)
                    Log.d("Saved fragment", "onDeleteObserve: ${response.message}")
                }
                Resource.Loading -> {
                    progressDialog.show()
                }
                is Resource.Success -> {
                    ToastUtil.showFancyToast(requireContext(),"Item removed!!")
                    progressDialog.dismiss()
                    wishlistViewModel.getWishList()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}