package com.socialseller.newclothcrew.model.login

data class User(
    val id: Int,
    val name: String?,
    val email: String?,
    val phone: String,
    val wallet_balance : Double,
    val avatar : Avatar?,
    val AvatarId : Int,
    val isPremium : Boolean,
)

data class Avatar(
    val id: Int,
    val url: String
)
