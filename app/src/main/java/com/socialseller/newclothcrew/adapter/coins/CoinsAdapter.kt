package com.socialseller.newclothcrew.adapter.coins

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.databinding.ItemCoinsBinding
import com.socialseller.newclothcrew.model.wallet.Transaction

class CoinsAdapter(private val list: List<Transaction>):
    RecyclerView.Adapter<CoinsAdapter.TransactionViewHolder>() {

    inner class TransactionViewHolder(val binding: ItemCoinsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemCoinsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val item = list[position]
        with(holder.binding) {
            tvTransactionTitle.text = item.title
            tvTransactionDesc.text = item.description
            dollerCoins.setImageResource(R.drawable.dollar)
            tvTransactionDate.text = item.date
            tvTransactionAmount.text = "₹${item.amount}"

            if (item.type == "credit") {
                tvTransactionAmount.setTextColor(Color.parseColor("#00A300")) // Green
                ivTransactionType.setImageResource(R.drawable.call_made_24px)
            } else {
                tvTransactionAmount.setTextColor(Color.parseColor("#D00000")) // Red
                ivTransactionType.setImageResource(R.drawable.call_received_24px)
            }
        }
    }

    override fun getItemCount() = list.size
}