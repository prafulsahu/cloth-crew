package com.socialseller.newclothcrew.ui.order.all

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.order.OrderAdapter
import com.socialseller.newclothcrew.adapter.order.OrdersLoadStateAdapter
import com.socialseller.newclothcrew.data.viewmodel.order.OrdersViewModel
import com.socialseller.newclothcrew.databinding.FragmentAllBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class AllFragment : Fragment() {
    private var _binding: FragmentAllBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OrdersViewModel by viewModels()
    private lateinit var adapter: OrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentAllBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = OrderAdapter{ order ->
            val bundle = Bundle().apply {
                putInt("orderId", order.id) // pass orderId to details fragment
                putString("status", order.status)
            }
            findNavController().navigate(R.id.orderDetailsFragment, bundle)
//            Toast.makeText(requireContext(), "${order.id}", Toast.LENGTH_SHORT).show()
        }


        binding.ordersRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.ordersRecycler.adapter = adapter.withLoadStateFooter(
            footer = OrdersLoadStateAdapter { adapter.retry() }
        )


        // Observe adapter load state
        lifecycleScope.launchWhenStarted {
            adapter.loadStateFlow.collectLatest { loadStates ->
                val isLoading = loadStates.refresh is LoadState.Loading
                val isError = loadStates.refresh is LoadState.Error
                val isNotLoading = loadStates.refresh is LoadState.NotLoading
                val isListEmpty = isNotLoading && adapter.itemCount == 0

                when {
                    isLoading -> {
                        binding.progressbar.visibility = View.VISIBLE
                        binding.ordersRecycler.visibility = View.GONE
                        binding.allNotAvailable.visibility = View.GONE
                    }

                    isListEmpty -> {
                        binding.progressbar.visibility = View.GONE
                        binding.ordersRecycler.visibility = View.GONE
                        binding.allNotAvailable.visibility = View.VISIBLE
                    }

                    isError -> {
                        binding.progressbar.visibility = View.GONE
                        binding.ordersRecycler.visibility = View.GONE
                        binding.allNotAvailable.visibility = View.VISIBLE
                    }

                    else -> {
                        binding.progressbar.visibility = View.GONE
                        binding.ordersRecycler.visibility = View.VISIBLE
                        binding.allNotAvailable.visibility = View.GONE
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        lifecycleScope.launchWhenStarted {
            viewModel.orders("current").collectLatest { pagingData ->
                Log.d("OrdersPagingSource", "onViewCreated: $pagingData.")
                adapter.submitData(pagingData )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

    }
}