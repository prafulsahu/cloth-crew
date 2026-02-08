package com.socialseller.newclothcrew.model.address

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class AddressModel(
    val id: Int,
    val label: String,
    val name: String,
    val phone: String,
    val address: String,
    var isDefault: Boolean = false
) : Parcelable
