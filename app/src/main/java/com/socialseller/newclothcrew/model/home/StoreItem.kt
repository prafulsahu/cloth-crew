package com.socialseller.newclothcrew.model.home

data class StoreItem(
    val id : String,
    val name: String,
    val address: String,
    val phone: String,
    val hours: String,
    val imageResId: Int,
    val longitude: String,
    val latitude: String,
    val url : String
)
//Store