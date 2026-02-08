package com.socialseller.newclothcrew.ui.coins

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.coins.CoinsAdapter
import com.socialseller.newclothcrew.adapter.wallet.TransactionAdapter
import com.socialseller.newclothcrew.databinding.FragmentCoinsBinding
import com.socialseller.newclothcrew.model.wallet.Transaction
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CoinsFragment : Fragment() {

    private var _binding: FragmentCoinsBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var prefs: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCoinsBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backImageButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.tvBalanceAmount.text = prefs.coins.toString()

        val transactions = listOf(
            Transaction("debit", "Transaction", "Payment description", "11:02 am 12 Nov 2023", 900),
            Transaction("credit", "Transaction", "Payment description", "11:20 am 12 Mar 2023", 500),
            Transaction("debit", "Transaction", "Payment description", "11:02 am 12 Nov 2023", 900),
        )

        binding.rvCoinsTransactions.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rvCoinsTransactions.adapter = CoinsAdapter(transactions)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}