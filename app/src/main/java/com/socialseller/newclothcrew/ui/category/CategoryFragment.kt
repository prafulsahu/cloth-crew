package com.socialseller.newclothcrew.ui.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.models.SlideModel
import com.google.android.material.chip.Chip
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.category.CategoryCollection
import com.socialseller.newclothcrew.adapter.home.CategoryAdapter
import com.socialseller.newclothcrew.data.networkstate.CategoryUiState
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.home.CategoryViewModel
import com.socialseller.newclothcrew.data.viewmodel.home.CollectionViewModel
import com.socialseller.newclothcrew.databinding.FragmentCategoryBinding
import com.socialseller.newclothcrew.model.home.CategoryModel
import com.socialseller.newclothcrew.model.home.category.Category
import com.socialseller.newclothcrew.utility.SmoothScrollLinearLayoutManager

class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var layoutManager: LinearLayoutManager
    private var isScrollingFromChip = false
    private lateinit var collectionAdapter: CategoryCollection

    lateinit var categoryAdapter: CategoryAdapter
    private val categoryViewModel: CategoryViewModel by activityViewModels()
    private val collectionViewModel: CollectionViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.categoryRecyclerView.isNestedScrollingEnabled = false
        binding.anotherRecyclerView.isNestedScrollingEnabled = false


        categoryAdapter = CategoryAdapter(emptyList()) { item ->

//            val action = CategoryFragmentDirections
//                .actionCategoryFragmentToAllProductsFragment(categoryId = item.id, productName = item.name)

            val action = CategoryFragmentDirections.actionCategoryFragmentToSubcategoryFragment(categoryId = item.id, categoryName = item.name)
            findNavController().navigate(action)


        }
        layoutManager = SmoothScrollLinearLayoutManager(requireContext())
        binding.categoryRecyclerView.layoutManager = layoutManager
        binding.categoryRecyclerView.adapter = categoryAdapter
        attachRecyclerScrollListener()
        observeCategories()


        collectionAdapter = CategoryCollection(emptyList()) { item ->
            val action = CategoryFragmentDirections.actionCategoryFragmentToCollectionProductFragment(item.id,item.name)
            findNavController().navigate(action)
        }
        //This is for special collection
        binding.anotherRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)

        binding.anotherRecyclerView.adapter = collectionAdapter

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
                }

                is Resource.Error -> {
                    collectionAdapter.setData(emptyList())
                }
            }
        }
    }

    private fun observeCategories() {
        categoryViewModel.categoriesResult.observe(viewLifecycleOwner) { state ->

            when (state) {
                is CategoryUiState.Loading -> {
//                    categoryAdapter.showLoading()
                }

                is CategoryUiState.Success -> {

                    categoryAdapter.updateList(state.categories)

                    // Create dynamic chips
                    addDynamicChips(state.categories)

                    val imageList = ArrayList<SlideModel>() // Create image list
                    state.banner?.forEach { banner ->
                        imageList.add(
                            SlideModel(
                                banner.categorybanner.url, ScaleTypes.CENTER_CROP
                            )
                        )
                    }
                    binding.imageSlider.setImageList(imageList)
                }

                is CategoryUiState.Error -> {
//                    categoryAdapter.hideLoading()
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun addDynamicChips(categories: List<Category>) {
        val chipGroup = binding.chipGroupOrders
        chipGroup.removeAllViews()

        categories.forEachIndexed { index, category ->
            val chip = layoutInflater.inflate(R.layout.chip_item, chipGroup, false) as Chip
            chip.text = category.name

            chip.setOnClickListener {
                isScrollingFromChip = true
                // 1) ensure the adapter/layout is positioned to the item
                // use scrollToPositionWithOffset to make RecyclerView layout the target child
                layoutManager.scrollToPositionWithOffset(index, 0)
                // 2) post a little later to allow RecyclerView to layout its children
                scrollToCategory(index)

                centerChip(index)
            }

            chipGroup.addView(chip)
        }
    }
    private fun scrollToCategory(index: Int) {
        val nested = binding.rootNestedScrollView
        val recycler = binding.categoryRecyclerView

        recycler.post {
            val itemView = layoutManager.findViewByPosition(index)
            if (itemView == null) {
                recycler.postDelayed({ scrollToCategory(index) }, 30)
                return@post
            }

            val activityHeaderHeight = getActivityHeaderHeight()
            val chipHeight = binding.chipScroll.height

            val totalHeaderHeight = activityHeaderHeight + chipHeight

            val recyclerTop = recycler.top
            val itemTop = itemView.top

            val scrollY = recyclerTop + itemTop - totalHeaderHeight

            nested.smoothScrollTo(0, if (scrollY < 0) 0 else scrollY)
        }
    }


    private fun getActivityHeaderHeight(): Int {
        val activitySearchBar = requireActivity().findViewById<View>(R.id.searchLayout)
        return activitySearchBar?.height ?: 0
    }


    private fun centerChip(position: Int) {
        val chip = binding.chipGroupOrders.getChildAt(position) ?: return
        val scrollView = binding.chipScroll

        scrollView.post {
            val scrollX = chip.left - (scrollView.width / 2) + (chip.width / 2)
            scrollView.smoothScrollTo(scrollX, 0)
        }
    }


    private fun attachRecyclerScrollListener() {
        binding.categoryRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (isScrollingFromChip) return

                val firstVisible = layoutManager.findFirstVisibleItemPosition()
                if (firstVisible != RecyclerView.NO_POSITION) {
                    val chip = binding.chipGroupOrders.getChildAt(firstVisible) as? Chip
                    chip?.isChecked = true
                    centerChip(firstVisible)
                }
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    isScrollingFromChip = false
                }
            }
        })
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}