package com.socialseller.newclothcrew.ui.notification

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.newclothcrew.adapter.notification.NotificationAdapter
import com.socialseller.newclothcrew.data.viewmodel.storedata.StoreDataViewModel
import com.socialseller.newclothcrew.databinding.FragmentNotificationBinding
import com.socialseller.newclothcrew.model.notitfication.NotificationsUI
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotificationFragment : Fragment() {

    private var _binding: FragmentNotificationBinding? = null
    private val binding get() = _binding!!

    private val storeDataViewModel: StoreDataViewModel by viewModels()


//    val dummyNotifications = listOf(
//        NotificationsUI(
//            title = "Your Order Has Shipped!",
//            body = "Your Black Kurta Set is on its way. Expected delivery: 13 Nov.",
//            createdAt = "10 Nov 2025, 11:45 AM"
//        )
//    )


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentNotificationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)



        binding.backImageButton.setOnClickListener {
            findNavController().navigateUp()
        }

        val adapter = NotificationAdapter(emptyList()) { notification ->
            Toast.makeText(requireContext(), notification.title, Toast.LENGTH_SHORT).show()
        }

        binding.recyclerViewNotifications.adapter = adapter
        binding.recyclerViewNotifications.layoutManager = LinearLayoutManager(requireContext())

        storeDataViewModel.mergedNotifications.observe(viewLifecycleOwner) { list ->


            // Hide progress bar when data is ready (whether empty or not)
            binding.progressBar.visibility = View.GONE
            if (list.isNullOrEmpty()) {
                binding.recyclerViewNotifications.visibility = View.GONE
                binding.noNotificationTextView.visibility = View.VISIBLE
            } else {
                binding.recyclerViewNotifications.visibility = View.VISIBLE
                binding.noNotificationTextView.visibility = View.GONE

                adapter.updateList(list)
            }
        }
        storeDataViewModel.loadAllNotifications()

    }
}