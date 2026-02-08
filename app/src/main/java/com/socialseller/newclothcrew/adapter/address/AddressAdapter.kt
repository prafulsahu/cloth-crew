package com.socialseller.newclothcrew.adapter.address

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.databinding.ItemAddressBinding
import com.socialseller.newclothcrew.model.address.AddressModel
import com.socialseller.newclothcrew.model.address.MyAddress
import com.socialseller.newclothcrew.utility.PreferenceManager

class AddressAdapter(
    private val addresses: MutableList<MyAddress>,
    private val preferenceManager: PreferenceManager,
    private val onDeliver: (MyAddress) -> Unit,
    private val onEdit: (MyAddress) -> Unit,
    private val onDelete: (MyAddress) -> Unit
) : RecyclerView.Adapter<AddressAdapter.AddressViewHolder>(){

    private var selectedPosition = -1
    var fullAddress = ""

    inner class AddressViewHolder(val binding: ItemAddressBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressViewHolder {
        val binding = ItemAddressBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AddressViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) {
        val item = addresses[position]
        with(holder.binding) {
            rbDefault.text = item.pincode
            tvName.text = item.name
            tvGSTNumber.text = "GST No - ${preferenceManager.gstNumber ?: "" }"
            tvPhone.text =  "${item.countryCode} ${item.phone}"
            tvAddress.text =  "${item.houseNumber}, ${item.addressLine1}, ${item.addressLine2}, " +
                    " ${item.city}, ${item.state} - ${item.pincode}, ${item.country}"

            // Check radio if default or selected
            rbDefault.isChecked = position == selectedPosition

            // ✅ Show button only if selected
            btnDeliver.visibility = if (position == selectedPosition) View.VISIBLE else View.GONE

            rbDefault.setOnClickListener {
                if (selectedPosition != -1) {
                    notifyItemChanged(selectedPosition) // uncheck previous
                }
                selectedPosition = holder.adapterPosition
                notifyItemChanged(selectedPosition)
            }

            btnDeliver.setOnClickListener {
                preferenceManager.addressId = item.id
                preferenceManager.deliveryAddress =  "${item.name} "+tvAddress.text.toString()
                onDeliver(item)
            }

            btnEdit.setOnClickListener { onEdit(item) }
            btnDelete.setOnClickListener { onDelete(item) }
        }
    }

    override fun getItemCount() = addresses.size

}