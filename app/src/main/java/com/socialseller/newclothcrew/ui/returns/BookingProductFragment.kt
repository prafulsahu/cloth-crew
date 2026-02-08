package com.socialseller.newclothcrew.ui.returns

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.databinding.FragmentReturnsBinding
import com.socialseller.newclothcrew.ui.returns.returnrequest.BookedProductFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BookingProductFragment : Fragment() {
    private var _binding: FragmentReturnsBinding? = null
    private val binding get() = _binding!!
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Shared Axis for enter/return
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)   // coming from Home
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false) // going back to Home

        exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)    // going to SingleStore
        reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, false) // coming back from SingleStore
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentReturnsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ViewPager2 + TabLayout
        val fragments = listOf(
            BookedProductFragment(),
//            ReturnDeclineFragment(),
//            ReturnReceivedFragment(),
//            ReturnPendingFragment()
        )

        val titles = listOf(
            "Booked Product",
//            "Return Decline",
//            "Return Received",
//            "ReturnPending"
        )

        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = fragments.size
            override fun createFragment(position: Int): Fragment = fragments[position]
        }

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = titles[position]
        }.attach()

        val marginInPx = (14 * resources.displayMetrics.density).toInt()

        // add spacing between tabs
        for (i in 0 until binding.tabLayout.tabCount) {
            val tab = (binding.tabLayout.getChildAt(0) as ViewGroup).getChildAt(i)
            val params = tab.layoutParams as ViewGroup.MarginLayoutParams
            params.marginEnd = marginInPx // gap in px (use 12dp converted to px if needed)
            tab.requestLayout()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}