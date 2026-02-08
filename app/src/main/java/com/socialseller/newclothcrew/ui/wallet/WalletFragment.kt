package com.socialseller.newclothcrew.ui.wallet

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.wallet.TransactionAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.databinding.FragmentWalletBinding
import com.socialseller.newclothcrew.model.wallet.Transaction
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.DateTimeUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletFragment : Fragment() {

    private var _binding: FragmentWalletBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels ()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentWalletBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backImageButton.setOnClickListener { findNavController().navigateUp() }
        binding.btnAddMoney.setOnClickListener { findNavController().navigate(R.id.addWalletBalanceFragment) }


        val transactions = listOf(
            Transaction("debit", "Transaction", "Payment description", "11:02 am 12 Nov 2023", 900),
            Transaction("credit", "Transaction", "Payment description", "11:20 am 12 Mar 2023", 1000),
            Transaction("debit", "Transaction", "Payment description", "11:02 am 12 Nov 2023", 900),
        )

        binding.rvTransactions.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rvTransactions.adapter = TransactionAdapter(transactions)

        aboutMe()
    }

    private fun aboutMe() {
        authViewModel.getProfile()

        authViewModel.profileMeResponse.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    binding.tvBalanceAmount.text = "Something went wrong"
                    Log.d("ObserveAbout me", "observeAboutMe: ${resource.message}")
                }

                Resource.Loading -> {
                    binding.tvBalanceAmount.text = "Loading..."
                }

                is Resource.Success -> {
                    binding.tvBalanceAmount.text = resource.data.data.wallet_balance.toRupee()


                }
            }

        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}