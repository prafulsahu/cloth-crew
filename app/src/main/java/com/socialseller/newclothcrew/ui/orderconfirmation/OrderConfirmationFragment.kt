package com.socialseller.newclothcrew.ui.orderconfirmation

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.cancellationconfrim.CancellationAdapter
import com.socialseller.newclothcrew.databinding.FragmentOrderConfirmationBinding
import com.socialseller.newclothcrew.model.cancellationconfirm.CancellationItem
import com.socialseller.newclothcrew.ui.dialog.FeedbackDialog

class OrderConfirmationFragment : Fragment() {

    private var _binding: FragmentOrderConfirmationBinding? = null
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentOrderConfirmationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = OrderConfirmationFragmentArgs.fromBundle(requireArguments())
        val orderPlacedResponse = args.orderId

        Log.d("OrderConfirmationFragment", "onViewCreated: ${orderPlacedResponse}")

        val cancellationList = listOf(
            CancellationItem(
                "Postal Floral Gold and Diamond Stud Earings",
                "₹20,425",
                1,
                "QR Code no. #A1234567890A",
                "₹2,000",
                "₹4,000",
                R.drawable.img_6
            )
        )

        FeedbackDialog().show(childFragmentManager, "FeedbackDialog")

        binding.rvCancellationConfirm.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rvCancellationConfirm.adapter = CancellationAdapter(cancellationList,true)

        binding.orderNumber.text = orderPlacedResponse.toString()

        binding.continueShopping.setOnClickListener {
//            val action = OrderConfirmationFragmentDirections.actionOrderConfirmationFragmentToOrdersFragment()
//            findNavController().navigate(action)
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.homeFragment, true) // remove MyCart + everything after it
                .build()

            findNavController().navigate(
                R.id.ordersFragment,
                null,
                navOptions
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}