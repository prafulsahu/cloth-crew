package com.socialseller.newclothcrew.adapter.plans

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemPlanBinding
import com.socialseller.newclothcrew.model.plan.PlanResponse

class PlansAdapter(
    private val plans: List<PlanResponse.PlanData>,
    private val onBuyClick: (PlanResponse.PlanData) -> Unit
) : RecyclerView.Adapter<PlansAdapter.PlanViewHolder>() {

    inner class PlanViewHolder(private val binding: ItemPlanBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(plan: PlanResponse.PlanData) {
            with(binding) {
                tvPlanName.text = plan.name
                tvPlanPrice.text = "₹${plan.price} / ${plan.validity} Days One-time payment"
                tvDescription.text = plan.description

                // Status texts
                tvPremiumPricing.text = "Premium Pricing: " + if (plan.premium_pricing) "✓" else "✗"
                tvPrepaidAllowed.text = "Prepaid Allowed: " + if (plan.prepaid_allowed) "✓" else "✗"
                tvCodAllowed.text = "Cash on Delivery: " + if (plan.cod_allowed) "✓" else "✗"

                // Change color based on status
                tvPremiumPricing.setTextColor(
                    ContextCompat.getColor(root.context, if (plan.premium_pricing) R.color.green else R.color.red)
                )
                tvPrepaidAllowed.setTextColor(
                    ContextCompat.getColor(root.context, if (plan.prepaid_allowed) R.color.green else R.color.red)
                )
                tvCodAllowed.setTextColor(
                    ContextCompat.getColor(root.context, if (plan.cod_allowed) R.color.green else R.color.red)
                )

                btnBuyNow.setOnClickListener {
                    onBuyClick(plan)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlanViewHolder {
        val binding = ItemPlanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PlanViewHolder(binding)
    }

    override fun getItemCount() = plans.size

    override fun onBindViewHolder(holder: PlanViewHolder, position: Int) {
        holder.bind(plans[position])
    }
}