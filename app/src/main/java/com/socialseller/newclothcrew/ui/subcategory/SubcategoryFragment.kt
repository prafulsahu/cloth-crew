package com.socialseller.newclothcrew.ui.subcategory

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
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.subcategory.SubcategoryAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.subcategory.SubcategoryViewModel
import com.socialseller.newclothcrew.databinding.FragmentSubcategoryBinding
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SubcategoryFragment : Fragment() {

    @Inject
    lateinit var preferenceManager: PreferenceManager
    private var _binding: FragmentSubcategoryBinding? = null
    val binding get() = _binding!!

    lateinit var progressDialog: ProgressDialog
    lateinit var subcategoryAdapter : SubcategoryAdapter


    private val subcategoryViewModel: SubcategoryViewModel by viewModels()
    var categoryId = 0
    var categoryName = "Subcategory"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding= FragmentSubcategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progressDialog = ProgressDialog(requireContext())

        val args = SubcategoryFragmentArgs.fromBundle(requireArguments())
        categoryId = args.categoryId
        categoryName = args.categoryName

        binding.categoryName.text = categoryName

        subcategoryAdapter = SubcategoryAdapter(emptyList()){subcategories->
//            Toast.makeText(requireContext(), "${subcategories.id}", Toast.LENGTH_SHORT).show()
            val action = SubcategoryFragmentDirections.actionSubcategoryFragmentToAllProductsFragment(subcategories.id,subcategories.name ?: "Subcategory")
            findNavController().navigate(action)
        }

        subcategoryViewModel.getSubcategories(categoryId)
        observeSubcategory()

        binding.backImageButton.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeSubcategory() {
        subcategoryViewModel.getSubcategories.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    Log.d("Subcategory Fragment", "observeSubcategory: ${resource.message}")
                    progressDialog.dismiss()
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    if (resource.data.data.subCategories.isEmpty())
                    {
                        binding.noData.visibility = View.VISIBLE
                        binding.subcategoryRecyclerview.visibility = View.GONE
                    }else{
                        subcategoryAdapter.setData(resource.data.data.subCategories)
                        binding.noData.visibility = View.GONE
                        binding.subcategoryRecyclerview.visibility = View.VISIBLE
                    }

                    binding.subcategoryRecyclerview.apply {
                        layoutManager = GridLayoutManager(requireContext(),3)
                        adapter = subcategoryAdapter
                    }

                    Log.d("Subcategory Fragment", "observeSubcategory: ${resource.data.data}")
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}