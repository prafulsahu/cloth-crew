package com.socialseller.newclothcrew.ui.order

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.transition.MaterialSharedAxis
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.FragmentOrdersBinding
import com.socialseller.newclothcrew.ui.order.all.AllFragment
import com.socialseller.newclothcrew.ui.order.accept.AcceptedFragment
import com.socialseller.newclothcrew.ui.order.delivered.DeliveredFragment
import com.socialseller.newclothcrew.ui.order.intransit.InTransitFragment
import com.socialseller.newclothcrew.ui.order.rejected.RejectedFragment
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!
    private var dialogShown = false
    var selectedIndex: Int? = null

    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Shared Axis for enter/return
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)   // coming from Home
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false) // going back to Home

        exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)    // going to SingleStore
        reenterTransition =
            MaterialSharedAxis(MaterialSharedAxis.X, false) // coming back from SingleStore

        Log.d("OrdersFragment", "onCreate: 1")
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        Log.d("OrdersFragment", "onCreateView: 2")
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("OrdersFragment", "onViewCreated: 3")
        binding.tabLayout.isVisible = false
        binding.viewPager.isVisible = false


        // ViewPager2 + TabLayout
        val fragments = listOf(
            AllFragment(),
            AcceptedFragment(),
            InTransitFragment(),
        )

        val titles = listOf(
            "Current Order",
            "Past Order",
            "Store Past Order",
        )

        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = fragments.size
            override fun createFragment(position: Int): Fragment = fragments[position]
        }

        binding.backImageButton.setOnClickListener {
            findNavController().navigateUp()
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
        Log.d("OrdersFragment", "onDestroyView: 5")
        _binding = null

    }

    override fun onResume() {
        super.onResume()

        Log.d("OrdersFragment", "onResume: 4")
        showOrderSelectionDialog()
//        if (!dialogShown) {
//            dialogShown = true
//
//        }
    }

    private fun showOrderSelectionDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_orders, null)
        val dialog = Dialog(requireContext())
        dialog.setContentView(dialogView)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)

        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        // Hide pager & tabs while dialog is visible
        binding.tabLayout.isVisible = false
        binding.viewPager.isVisible = false

        val tabCurrent = dialogView.findViewById<TextView>(R.id.tabCurrent)
        val tvUserName = dialogView.findViewById<TextView>(R.id.userNameTv)
        val tabPastOnline = dialogView.findViewById<TextView>(R.id.tabPastOnline)
        val tabPastStore = dialogView.findViewById<TextView>(R.id.tabPastStore)
        val close = dialogView.findViewById<ImageView>(R.id.ivClose)
        val btnGo = dialogView.findViewById<Button>(R.id.btnGo)

        tvUserName.text = preferenceManager.userName

        // Disable GO initially
        btnGo.isEnabled = false
        btnGo.alpha = 0.4f   // dimmed when disabled

        var selectedIndex: Int? = null

        fun updateSelection(selected: TextView, index: Int) {
            selectedIndex = index

            // Reset backgrounds
            tabCurrent.setBackgroundResource(R.drawable.bg_tab_unselected)
            tabPastOnline.setBackgroundResource(R.drawable.bg_tab_unselected)
            tabPastStore.setBackgroundResource(R.drawable.bg_tab_unselected)

            // Reset text color
            tabCurrent.setTextColor(Color.DKGRAY)
            tabPastOnline.setTextColor(Color.DKGRAY)
            tabPastStore.setTextColor(Color.DKGRAY)

            // Set selected
            selected.setBackgroundResource(R.drawable.bg_tab_selected)
            selected.setTextColor(Color.WHITE)

            // Enable GO button
            btnGo.isEnabled = true
            btnGo.alpha = 1f
        }

        // Tab click listeners
        tabCurrent.setOnClickListener { updateSelection(tabCurrent, 0) }
        tabPastOnline.setOnClickListener { updateSelection(tabPastOnline, 1) }
        tabPastStore.setOnClickListener { updateSelection(tabPastStore, 2) }

        // GO button click
        btnGo.setOnClickListener {
            selectedIndex?.let {
                binding.viewPager.setCurrentItem(it, true)
            }

            // Show main content again
            binding.tabLayout.isVisible = true
            binding.viewPager.isVisible = true

            dialog.dismiss()
        }

        // close button
        close.setOnClickListener {
            dialog.dismiss()
            findNavController().navigateUp()
        }
    }


}


//fun showOrderDialog() {
//    val dialogView = layoutInflater.inflate(R.layout.dialog_orders, null)
//    val dialog = Dialog(requireContext())
//    dialog.setContentView(dialogView)
//    dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//    dialog.setCancelable(true)
//
//    val close = dialogView.findViewById<ImageView>(R.id.ivClose)
//    close.setOnClickListener { dialog.dismiss() }
//
//    dialog.show()
//}